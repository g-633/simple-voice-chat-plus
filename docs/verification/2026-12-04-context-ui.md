# Context-first GUI verification

Exact local developer binary:
cb8d60c8e55c4d69f520bc8c878101fe10e14c6e509ea54870b57059597c4c7e.
Minecraft 26.3 / Fabric Loader 0.20.1, pinned SVC, SPR, AmbientSounds,
Mod Menu, headless Gamescope 1280x720 and null audio.

Isolated directory build/qa-context-ui-clUQp0Jz. Synthetic registry
for example.invalid:25565, five group IDs. English run passed 48
assertions; Russian run passed 48, confirmed actual localized Hub and
Microphone muted labels. Both reached startup and the expected marker,
timed out intentionally (124), no crash reports. All 799 core/SVC
assertions and binary archive/localization audit (72 matching keys)
passed. Probe invokes native widget callbacks directly, not physical
mouse or keyboard; bounds checked only at actual tested scale.
No server connection or group recognition from real packets tested.
Earlier GUI probes adapted to reach technical fields via Advanced;
those modified probes not rerun here. No new hosted Gradle CI.
No installed instance changed. No public release.
