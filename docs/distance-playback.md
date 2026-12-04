# Distance playback prototype

Target inspected: SVC 2.6.27+26.3, SHA256
9e1c93144a3f7498e546102f6786aea6e4992866c4c5d21bd2e0edb702399153.

AudioChannel chooses player/category and master volume before calling the
speaker. MonoALSpeaker and FakeALSpeaker multiply that volume by the native
software distance factor from PositionalAudioUtils.getDistanceVolume.
Their static (null position) paths do not call this helper. FakeALSpeaker
also converts to stereo separately. Replace only this one helper call;
leave native volume, channel routing and stereo conversion unchanged.
A single camera snapshot supplies both native and custom distance.

Modes are native passthrough (default), comfort, linear, local and bounded
distance normalization (up to 2x native distance factor, maximum factor 1).
No range extension; native zero stays zero. This is distance compensation,
not automatic loudness leveling or microphone processing. Invalid custom
inputs fall back to the native factor.

The native ALSpeaker path delegates distance attenuation to OpenAL, so the
software hook does NOT cover it. Do not change the global AL distance model
from a plugin. Need a separately verified per-source strategy and runtime
tests, or explicitly expose software-only support. A setting must not claim
to work on the native path before verification.

Candidate Mixin is not registered, settings are not wired and audio runtime
behavior is not verified. Standalone javac is not Mixin application or Gradle
build validation. No game instance, upstream binary or network configuration
changed.
