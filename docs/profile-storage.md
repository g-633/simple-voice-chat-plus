# Profile persistence

Version 1 uses a bounded UTF-8 line format with canonical URL-safe base64 keys,
explicit server and world records and a schema header. Keys may contain Unicode.
This is internal storage, not a proposed hand-editable UI. Base64 is not encryption.
No external dependencies. Deterministic sorted output, 1 MiB file limit, 1024
UTF-16 code units per key. Reject malformed UTF-8, unknown versions and enum
values, duplicate records, missing parents, noncanonical keys and truncation
without a final newline. No auto-reset or overwrite of corrupt existing data.
Missing configuration is first-run state. The future runtime must keep voice
restricted and visibly report a configuration load error rather than use empty
profiles on error.

Save uses a same-directory temporary file, file force, and atomic replacement.
If atomic replacement is unsupported, report failure; no non-atomic fallback.
This is not a guarantee of persistence after power loss (directory fsync is not
implemented). Single writer per path; external concurrent edits are unsupported.
Direct file symlinks are rejected by reads. The future client chooses a trusted
local config directory. Runtime integration, UI and migration are separate gates.

No actual launcher config or voice state is modified by tests.
