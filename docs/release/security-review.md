# Scoped source review — 2026-12-04

Source checkpoint 4df34bb6a1d0241c4e4241291c4d638584771e15,
binary 10555ecdaad754566567b71399bdfc25a7159ceff2af4a109dac6409bfdaf835.
Not a penetration test or complete dependency vulnerability audit.

- Main source scan found no direct network client/socket, process
  spawning or environment-variable access. No added telemetry, audio
  recording or file persistence of PCM. SVC retains its own behavior.
- Config storage: bounded profile read (1 MiB) and distance read (128
  bytes), strict UTF-8/format, reject malformed files, atomic replacement,
  no-follow final file read, preserve invalid original. Single-writer
  assumption; not a defense against local hostile directory/symlink
  replacement or simultaneous external edits. No directory fsync.
- Profiles: immutable volatile policy snapshot, serialized updates,
  generation guards, fail-closed on invalid profile config; unknown
  dimension uses restrictive resolution. Empty configuration leaves
  native SVC behavior intact. Same-dimension proxy worlds unsupported.
- Audio: outgoing cancellation at maximum event priority, incoming
  policy, epoch gate and source-local queue drain. No claim of privacy
  isolation against other mods, earlier merge callbacks, competing
  listeners or already queued audio/EFX tails.
- Input: vanilla target, other live player, connected SVC, grabbed
  mouse, no menu/overlay, finite nonzero vertical scroll and held
  modifier. Native UUID volume retained; real physical input pending.
- Compatibility: exact SVC dependency pin; internal hooks can break
  on changed internals. Unsupported native OpenAL source properties
  bypass gain correction. SPR opt-in off by default.

No release-blocking defect established by this scoped review.
Not proof of safety, comprehensive code provenance or a substitute
for two-player acceptance. No code change or rebuild.
