# SVC speaker functional probe

Artifact code a36e03d2ee1a199b2c82b152cd3cb0440d4b7ba0; repository
checkpoint 7c01044b61581f21bd41df76ec397e4d92cc0821.
Developer JAR SHA256:
c95a5d39ce5b6cc698dcd563d1dee1c8b0835eacbbcf9f7ed59c9158f5807690.

Minecraft 26.3, Java 25, Fabric Loader 0.20.1, Fabric API
0.166.2+26.3, SVC 2.6.27+26.3, Linux x86_64.
Separate headless Gamescope instance, null audio output, synthetic
identity, no actual network voice session or microphone. Sound Physics
and AmbientSounds deliberately absent. QA-only Fabric probe preserved
under tests/qa/speakers.

PASS: 19 assertions, using actual ALSpeaker, MonoALSpeaker and
FakeALSpeaker instances and their normal play methods. For each,
verified queued buffers, Comfort source gain increase, unchanged
static source gain, explicit epoch flush, suppression of local playback
while disabled, and playback resumption. Read source state on its own
executor; no AL errors in sampled assertions.

At distance 24 / range 48 and requested volume 0.5:
- ALSpeaker source AL_GAIN: Native 0.5, Comfort 0.75. OpenAL applies
  remaining linear distance attenuation separately.
- MonoALSpeaker and FakeALSpeaker: Native 0.25, Comfort 0.375.
- Static source gain: 0.5 in all three modes.

This proves actual speaker hook invocation and queue behavior in the
tested isolated client, not physical RMS measurement in game, automatic
tick flush timing, network packet/channel hooks, actual microphone mute,
concurrent transitions, player scroll/HUD, or SPR acoustic compatibility.
Synthetic tracker connection and direct test mode selection were used.
No changes to working PepeLite, production, or CI.
