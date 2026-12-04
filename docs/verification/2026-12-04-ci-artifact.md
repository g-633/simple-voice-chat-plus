# Successful Gradle candidate and exact binary GUI verification

CI run: https://github.com/g-633/simple-voice-chat-plus/actions/runs/47235917135
Source commit: 4df34bb6a1d0241c4e4241291c4d638584771e15.
All 11 executable Java/SVC checks ran (501 assertions); build succeeded.
Uploaded artifact ID 15788992971, expires 2026-12-11.
Archive SHA256: d218de1d8895121391c11087d5613a38ecf8a2a4aafe9c4293d1b7e9b7c75a6c.

Downloaded the CI archive to the isolated local build directory.
Both SHA256SUMS entries match.
Binary simple-voice-chat-plus-0.1.0-alpha.1.jar (84845 bytes):
10555ecdaad754566567b71399bdfc25a7159ceff2af4a109dac6409bfdaf835.
Sources JAR (47774 bytes):
0ff1249088aea409fc21976290671d48ba5af60adcfab9a8d6b758ea6534fe5d.

Archive integrity, unique entries, client metadata, all entrypoint
and six mixin classes, localization parity and both license files
passed. No bundled third-party JARs, foreign classes or QA classes.
All 35 Java source files match the checked-out CI commit byte-for-byte.

The exact CI binary passed 37 existing GUI/opt-in assertions in
a fresh headless Minecraft 26.3 client with the pinned SVC,
Sound Physics and AmbientSounds mods. Probe tests both entrypoints,
profiles, live save, compatibility opt-in and restore, and migration.
External timeout 124 was intentional; no crash report.
Local QA directory build/qa-ci-gui-4TqlLgmn.

Remaining: real two-player microphone and target/scroll/HUD acceptance,
Hear Self enabled, exact-candidate connected audio checks and final
release review. No physical input or microphone used in GUI QA.
No release published or modification of working PepeLite.
