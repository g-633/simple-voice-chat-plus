# Isolated Sound Physics network probe

Use the isolated localhost-only single-client setup documented in
../network/README.md. Substitute these QA probes, include the pinned
SPR, AmbientSounds and their dependencies in the client, and keep
native SVC onboarding finished and muted. Request COMFORT in
voicechatplus/distance and enable SPR's normal SVC integration.
The server plays a generated positional tone near the synthetic
test player. No microphone capture or production use.
The QA client observes OpenALSoundEvent.Post and reads the SPR
channel's lastPos on the event thread to establish positional
processing. Expected marker: VOICEPLUS_PHYSICS=PASS checks=15.
Do not install these probes in a real player instance or release.
