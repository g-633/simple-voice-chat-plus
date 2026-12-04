# Alpha 0.1.0 release gate

Status: integrated candidate, not published. Code checkpoint
a34aafca795f8af9d2b936b186221af2614050ee.
Local developer JAR:
`build/local-dev/voicechatplus-0.1.0-alpha.1+local.jar`.
SHA256:
249a6d4b1d51506a58a8006fbef3253e276e83a09748daae5d2abb2d995c38cc.

## Evidence and remaining gates

- PASS: 1885 standalone checks (501 core/SVC, 1212 distance,
  20 queue drain, 152 EFX), repeated together at the code checkpoint.
- PASS: two deterministic offline builds, archive integrity,
  six registered mixins, 45 matching localization keys, client
  metadata, license and linking exception, no upstream binaries
  or test classes in the developer artifact.
- PASS on exact current artifact: 37 isolated GUI checks including
  opt-in and restore of the SPR fallback.
- Historical evidence on earlier hashes: real receive/disable/restore,
  world transitions, outgoing event dispatcher, native UUID config,
  speaker hooks and SPR positional processing. These are not claims
  that the final binary has passed those exact runtime checks.
- OPEN: real microphone UDP transmit and two-player target/scroll/HUD;
  actual SPR Hear Self with enabled config, and final combined runtime
  regression. Diverse SPR environments are exploratory alpha coverage.
- BLOCKED: Gradle build, due to missing offline dependency cache and
  unreachable Fabric Maven on the workstation. Full CI build requires
  separate owner approval per AGENTS.md.
- OPEN: review release license/dependency metadata, source archive,
  release notes, artifact SHA and final user-facing acceptance.

## One consolidated manual acceptance session

Use a separate launcher instance, not the working PepeLite instance.
Use a private/local test server with SVC and a consenting second player.
Do not install any QA probe. Start with Sound Physics Native fallback.
Use only the exact candidate JAR; record its SHA and mod versions.

1. Open both settings entrypoints; inspect UI at normal GUI scale,
   then test Russian/English. Verify no widgets are cut off.
2. With two real players, use Shift+wheel while targeting the other
   player, check HUD and actual received volume; verify hotbar does not
   scroll when adjustment succeeds. Without the modifier, target,
   or established SVC connection, normal scrolling must remain.
   Rebind/unbind modifier and check persisted UUID volume after restart.
3. Speak using PTT with the other player consenting to listen. Check
   NORMAL, MIC_MUTED and DISABLED; ensure peer cannot hear restricted
   transmission, mic-only mode still receives, DISABLED stops new audio,
   restore returns normal operation without clearing a pre-existing
   manual mute. Record any audible tails separately, not as guaranteed
   instant silence. No recording needed.
4. Configure distinct dimension rules and traverse those dimensions;
   reconnect and check server-level default. Same-dimension proxy
   backends are explicitly unsupported, not an acceptance failure.
5. Compare positional and group audio in Native and all custom curves.
   With SPR loaded, verify Native fallback, explicitly opt in, compare
   near/far and around an obstruction, then revert. Enable SPR Hear Self:
   check local feedback works in NORMAL, no new feedback in restricted
   states, and restores after policy removal. Do not confuse an existing
   reverb tail with a newly admitted frame. AmbientSounds must continue
   to work. Return to fallback on any abnormal behavior.

Collect one result table (PASS/FAIL/not tested, version/SHA, minimal
reproduction and relevant sanitized log excerpts). No recordings,
credentials, private player identifiers or unrelated configuration.
Do not publish if a regression affects native mute or blocks normal
voice in the default configuration.

## Build and publication

Obtain explicit owner approval for a GitHub Actions build if local
dependency access remains blocked. Use pinned Java 25 and the checked-in
Gradle wrapper. Run `./gradlew --no-daemon clean build`; review dependency
resolution, tests, JAR and sources archive. Repeat final runtime smoke
against the exact produced artifact. Do not label the offline developer
packaging as a verified Gradle release. Publish alpha (not stable) only
after review and acceptance; include the known limitations and precise
Minecraft/Fabric/SVC compatibility. No CI or publication was initiated
by this checkpoint.

## Hosted build result — 2026-12-04

The earlier Gradle blocker is resolved by successful GitHub-hosted CI.
Use the exact audited CI candidate from run 47235917135 (artifact
15788992971; expires 2026-12-11), not the local developer JAR.
Binary SHA256:
10555ecdaad754566567b71399bdfc25a7159ceff2af4a109dac6409bfdaf835.
37 isolated GUI checks passed on this binary. Remaining real-player
acceptance remains as above. See the dated CI artifact record.
