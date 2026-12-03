# Native OpenAL distance correction candidate

Target SVC 2.6.27+26.3. Binary call-site inspection: ALSpeakerBase opens
sources with reference distance zero and AL_LINEAR_DISTANCE. writeSync
sets positional state and dispatches OpenALSoundEvent before calling
getVolume and writing AL_GAIN. SVC sets AL_MAX_GAIN independently.
The candidate NativeSpeakerMixin targets the base getVolume return for
ALSpeaker instances only, not the software speaker overrides.

OpenALDistanceAdapter reads the existing source and listener positions
in the current OpenAL context; it does not write any AL property.
It checks valid source, the linear distance model, disabled per-source
distance-model override, absolute source position, expected maximum
distance, zero reference/minimum gain and unit rolloff. A mismatch leaves
the native gain unchanged. Static/group sources and Native mode bypass
correction. Correction is bounded to 2x; OpenAL still applies distance
attenuation and SVC's gain limits. This is a candidate hook, not a
registered runtime feature. It must not be used as evidence of SPR
compatibility or full voice-disable behavior.

## Local verification

scripts/test-openal-distance.sh uses installed LWJGL 3.4.3 on Linux.
Synthetic mono sine wave, isolated OpenAL Soft loopback context, no
physical playback or microphone. 1212 assertions passed (RMS comparison
against expected distance gains, native zero, gain bounds, source
parameter preservation, reference-distance fallback, max-gain clamp).
The test covers the actual read-only adapter, not only its pure math.
OpenAL reported a PipeWire event-context warning and Java reported a
deprecated Unsafe warning; neither prevented the loopback test.

Local developer compilation passed with 111 target classpath entries.
Artifact SHA256 289bf138be8c7da0b8309949027308df9b1c6988dc5c7de99d550451cd6958b1
includes the pending live-profile changes. The native and software distance
Mixins are still unregistered and the artifact has not been game-launched.
Previous live-profile changes are not published; this work remains in the
local working tree. Full Gradle build, settings wiring, runtime injection,
Sound Physics coexistence, and buffered-audio suppression remain open.
