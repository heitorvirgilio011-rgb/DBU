# DBU TX118 — schema-version validation

Date: 2026-12-25
Scope: isolated laboratory branch; no official integration.

## Finding
Python treats bool as a subclass of int. The previous envelope check therefore accepted JSON `true` as schema version `1`. That could classify a malformed profile as valid and permit writes against it.

## Change
- Reject boolean schemaVersion values during decode.
- Reject boolean schemaVersion values during save.
- Add two regression tests: boolean version on load and on save.

## Evidence
- Local command: `python -m unittest discover -s tests -v`
- Result: 9 tests passed, 0 failed.
- Source SHA-256: `181250b436f26fd749e74ee749a9caf5c0659e0d7fb3617b351af56eb2c67eb9`
- Test SHA-256: `ef41818b7b73dff9c1295dd9805d3ced15d30844e51479c7124552f4a1f580b0`

## Boundaries
This remains a Python reference model, not Java/Forge persistence. No cross-process locking, multiplayer, dedicated-server, power-loss, or real-save test is claimed. OMEGA and ARGUS independent validation remains pending.

## Next
OMEGA: replay all 9 tests from a clean checkout.
ARGUS: inspect write safety and schema classification independently.
CODEX/VAULT: define Java persistence contract only after Gate 2 review.
