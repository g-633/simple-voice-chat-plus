# Requirements and implementation gates

Accepted product scope, 2026-12-03: independent open-source client add-on; GitHub and Modrinth distribution; first target Minecraft 26.3 Fabric; any compatible server; automatic microphone-only or full voice mute; both configurable attenuation and distance compensation; vanilla entity targeting distance; global UUID volume; Shift + scroll.

## Safety and compatibility

- Automatic mute must never clear a user mute, including disconnects and reconnects. Model automatic policy as a separate restriction, not a command that enables transmission.
- Server default, optional world override; distinguish worlds only when the client can identify them. Do not guess backend identities behind proxies. Unknown context must not silently release an active automatic restriction within a connection.
- Scroll is consumed only when adjustment actually applies to a targeted player. Do not affect GUI scrolling. Preserve normal hotbar scroll otherwise.
- Reuse the native SVC player volume where safe; never apply personal gain twice. Persist by UUID.
- Default distance mode is native passthrough. Custom curves and normalization only affect proximity voice, preserve stereo/group behavior, respect server distance and zero gain, and bound compensation. No audio capture or upload.
- SVC jar metadata declares All Rights Reserved. No upstream source or binaries redistributed. Public API first; isolate version-specific integration. Original code is GPL-3.0-only with the narrow additional permission in LINKING-EXCEPTION.md. Review remaining dependency licenses before release.
- No GitHub Actions until separately authorized; local builds only for now.

## Gates

1. Target inventory verified: Java 25 available; exact target SVC jar identified. Pure Java core and tests.
2. Pin Fabric Loom / Gradle and dependency sources; inspect actual SVC integration signatures.
3. Implement and verify mute policy/context detection and safe lifecycle.
4. Implement scroll targeting, native volume and HUD; test input compatibility.
5. Implement attenuation/compensation integration; verify actual audio pipeline and group bypass.
6. Settings, RU/EN, isolated in-game smoke, release metadata and publication.

The core is not an installable mod. No production or game instance changes.
