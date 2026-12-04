# Manual acceptance instance prepared

Owner requested a separate test build before manual acceptance.
Created FreesmLauncher instance PepeLite-VoicePlus-QA based on
PepeLite. Exact CI binary:
simple-voice-chat-plus-0.1.0-alpha.1.jar
SHA256 10555ecdaad754566567b71399bdfc25a7159ceff2af4a109dac6409bfdaf835
(run 47235917135, source 4df34bb6).

Source client was not running. Copied component metadata, mods,
client config, options, resource/shader packs and selected supporting
directories to private staging, verified SHA256 manifest of 711
selected source files before/after copying and of the copy before
QA-specific changes, then published the new instance. 107 JAR files,
approximately 509 MiB. No changes to the original source.
No world saves, server list, bulk logs, recordings, screenshots or
world caches copied; copied local config may retain per-mod settings.
No account binding, managed-pack updates, instance launch commands
or automatic server join. Shared launcher libraries are unchanged.

Exactly one Voice Chat Plus mod, no QA probe, pinned SVC/Fabric
API/Mod Menu hashes checked; original Minecraft component metadata
retained. Native SVC microphone starts muted, PTT selected,
SPR Hear Self off, default Native distance with experimental SPR off,
empty profiles. These are isolated settings, not a privacy guarantee.

Final static instance audit passed. Strict JSON parser rejected
inherited EMF 3.3.12 and ETF 7.2.7 metadata; both copies matched
original bytes, permissive JSON inspection succeeded, neither changed.
This is not evidence of a Fabric runtime failure.

Launcher discovery and full PepeLite runtime not tested; user should
refresh/reopen launcher if required. Manually add private test server,
select normal account, deliberately unmute during consented PTT
test, and follow docs/release/manual-qa-ru.md. No client launched,
no server connection initiated, no public release. Rollback by
removing addon from test copy only while closed.
