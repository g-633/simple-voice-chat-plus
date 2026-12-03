# EFX loopback and explicit experimental SPR curve opt-in

Baseline dc7a746ac7bbec4b8bb5428a828db99b768c8cee plus the
configuration/UI changes and EFX test accompanying this record.
Developer artifact SHA256:
249a6d4b1d51506a58a8006fbef3253e276e83a09748daae5d2abb2d995c38cc.

## Isolated EFX

Real OpenAL Soft Loopback via pinned LWJGL 3.4.3, Java 25.
A fresh context per measurement, 48 kHz mono float output, synthetic
750/6000 Hz tone at distance 24 and range 48, base gain 0.25.
The new OpenALEfxDistanceTest uses a direct lowpass filter and,
in separate measurements, wet-only EFX reverb with a lowpass send.
All five modes preserve filter gain/HF settings and reverb decay.
Measured direct and wet steady-state RMS ratios versus Native:
Native 1.0, Comfort 1.5, Linear 1.0, Local 0.58579, Normalize 2.0.
The reverb tail after source stop remains nonzero and scales with gain.
No source/slot-wide effect reset is introduced. This is not a guarantee
of instantaneous silence or a measurement of actual SPR ray tracing.
152 new assertions pass, plus prior 1212 distance and 20 queue checks.
No physical audio or microphone capture. PipeWire/Unsafe warnings
do not cause loopback failure.

## Explicit experimental setting

Preserve default Native fallback with SPR. A user can explicitly opt in
to custom curves through the distance screen; disabling restores fallback.
Native correction continues to bypass unsupported source parameters.
No changes to SPR configuration or global audio state.
Distance config v2 stores requested mode and experimentalPhysics flag
in a single atomic file; v1 loads with opt-in false. Corrupt files remain
preserved, and an older build cannot read v2. 45 additional settings
assertions pass (73 total), 501 core/SVC assertions total. Combined
standalone count across the tested changes is 1885; the EFX adapter was
unchanged by the subsequent settings work. Developer compilation passes.

## Running-client GUI

Same target Fabric/SVC and pinned SPR/AmbientSounds dependencies.
Fresh headless Gamescope client, null audio, seeded v1 COMFORT.
37 assertions passed through native widgets, including both entrypoints,
profile transitions, opt-in selection and persistence, effective Comfort,
restoration of Native and persisted opt-out. Expected external timeout
124, no crash report. Probe source in tests/qa/physics-optin.

Previous real positional network gain observations used 6ecb2557 with
a QA-only mode override; no new connected acoustic probe on 249a6d4b.
Actual SPR EFX/ray tracing under diverse environments, Hear Self enabled,
microphone transmission, physical target/scroll/HUD and release Gradle
build remain unverified. No change to production or working PepeLite.
