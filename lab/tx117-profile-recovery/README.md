# DBU TX117 — Profile recovery reference (laboratory only)

Standard-library Python reference model for a versioned player-profile envelope. This is not Forge/Java integration or a production save adapter.

Run: `python -m unittest discover -s tests -v`

Exercised: ABSENT/VALID/INVALID/FUTURE classifications; refusal to overwrite invalid/future primary; temp-file write + flush/fsync + atomic replace; previous primary backup; explicit recovery candidate (never silently restored); injected interruption before replace.

Limitations: single-process only; no inter-process lock; no proof under power loss, storage-controller failure, filesystem corruption, or every operating system; backup and primary are not one multi-file transaction; no Forge, Java, Minecraft, server, multiplayer, or real-save tests. Do not point at legacy DBU saves or a real Minecraft installation.
