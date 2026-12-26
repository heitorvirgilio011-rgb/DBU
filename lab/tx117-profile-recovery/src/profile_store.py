"""Experimental crash-conscious JSON profile store; standard library only."""
from __future__ import annotations
import json, os, tempfile
from dataclasses import dataclass
from enum import Enum
from pathlib import Path
from typing import Any

CURRENT_SCHEMA = 1

class LoadState(str, Enum):
    ABSENT = "ABSENT"
    VALID = "VALID"
    INVALID = "INVALID"
    FUTURE = "FUTURE"
    RECOVERED_BACKUP = "RECOVERED_BACKUP"

@dataclass(frozen=True)
class LoadResult:
    state: LoadState
    profile: dict[str, Any] | None = None
    detail: str = ""

class UnsafeProfileWrite(ValueError):
    pass

class AtomicProfileStore:
    """Single-process reference implementation; cross-process locking is not provided."""
    def __init__(self, path: str | Path):
        self.path = Path(path)
        self.backup = self.path.with_suffix(self.path.suffix + ".bak")

    @staticmethod
    def _decode(path: Path) -> LoadResult:
        try:
            raw = path.read_text(encoding="utf-8")
            data = json.loads(raw)
            if (not isinstance(data, dict)
                    or not isinstance(data.get("schemaVersion"), int)
                    or isinstance(data.get("schemaVersion"), bool)):
                return LoadResult(LoadState.INVALID, detail="missing envelope/schemaVersion")
            version = data["schemaVersion"]
            if version > CURRENT_SCHEMA:
                return LoadResult(LoadState.FUTURE, detail=f"schema {version} is newer than {CURRENT_SCHEMA}")
            if version != CURRENT_SCHEMA:
                return LoadResult(LoadState.INVALID, detail=f"unsupported schema {version}")
            if not isinstance(data.get("playerId"), str) or not data["playerId"].strip():
                return LoadResult(LoadState.INVALID, detail="invalid playerId")
            if not isinstance(data.get("attributes"), dict):
                return LoadResult(LoadState.INVALID, detail="attributes must be an object")
            return LoadResult(LoadState.VALID, data)
        except (OSError, UnicodeError, json.JSONDecodeError) as exc:
            return LoadResult(LoadState.INVALID, detail=type(exc).__name__)

    def load(self) -> LoadResult:
        if self.path.exists():
            primary = self._decode(self.path)
            if primary.state in (LoadState.VALID, LoadState.FUTURE):
                return primary
            if self.backup.exists():
                backup = self._decode(self.backup)
                if backup.state == LoadState.VALID:
                    return LoadResult(LoadState.RECOVERED_BACKUP, backup.profile, "primary preserved; backup is a recovery candidate")
            return primary
        if self.backup.exists():
            backup = self._decode(self.backup)
            if backup.state == LoadState.VALID:
                return LoadResult(LoadState.RECOVERED_BACKUP, backup.profile, "primary absent; backup is a recovery candidate")
        return LoadResult(LoadState.ABSENT)

    def save(self, profile: dict[str, Any], *, fail_before_replace: bool = False) -> None:
        if (not isinstance(profile, dict)
                or isinstance(profile.get("schemaVersion"), bool)
                or profile.get("schemaVersion") != CURRENT_SCHEMA):
            raise UnsafeProfileWrite("only current schema envelopes may be written")
        if not isinstance(profile.get("playerId"), str) or not profile["playerId"].strip() or not isinstance(profile.get("attributes"), dict):
            raise UnsafeProfileWrite("invalid profile envelope")
        # Inspect the primary independently: load() may expose a backup candidate
        # while the primary is still corrupt. Never let that status authorize a write.
        if self.path.exists():
            primary = self._decode(self.path)
            if primary.state != LoadState.VALID:
                raise UnsafeProfileWrite(f"refusing to overwrite primary in state {primary.state.value}")
        elif self.backup.exists():
            raise UnsafeProfileWrite("backup exists without primary; explicit recovery is required")
        self.path.parent.mkdir(parents=True, exist_ok=True)
        payload = (json.dumps(profile, sort_keys=True, separators=(",", ":")) + "\n").encode()
        fd, temp_name = tempfile.mkstemp(prefix=self.path.name + ".", suffix=".tmp", dir=self.path.parent)
        temp = Path(temp_name)
        try:
            with os.fdopen(fd, "wb") as stream:
                stream.write(payload)
                stream.flush()
                os.fsync(stream.fileno())
            if fail_before_replace:
                raise RuntimeError("injected interruption before atomic replace")
            if self.path.exists():
                backup_tmp = self.backup.with_suffix(self.backup.suffix + ".tmp")
                backup_tmp.write_bytes(self.path.read_bytes())
                with backup_tmp.open("rb") as stream:
                    os.fsync(stream.fileno())
                os.replace(backup_tmp, self.backup)
            os.replace(temp, self.path)
            dir_fd = os.open(self.path.parent, os.O_RDONLY)
            try:
                os.fsync(dir_fd)
            finally:
                os.close(dir_fd)
        finally:
            try:
                temp.unlink()
            except FileNotFoundError:
                pass
