# Playback Mixin class-loading smoke

Code a36e03d2ee1a199b2c82b152cd3cb0440d4b7ba0.
Developer JAR SHA256:
c95a5d39ce5b6cc698dcd563d1dee1c8b0835eacbbcf9f7ed59c9158f5807690.

Minecraft 26.3, Fabric 0.20.1, Java 25, SVC 2.6.27+26.3,
AmbientSounds 6.3.11, SPR 1.5.2+26.3, their previously tested dependencies.
Separate headless Gamescope instance, null audio, synthetic identity.
A QA-only Fabric client entrypoint loaded ClientVoicechat, AudioChannel,
ALSpeakerBase, ALSpeaker, MonoALSpeaker and FakeALSpeaker using
Class.forName(name, false, classLoader). The probe was not part of the
tested mod JAR. All six target classes loaded. Verbose Mixin logs confirmed
PacketPlaybackMixin, ChannelPlaybackMixin, NativeSpeakerMixin,
SpeakerPlaybackMixin, SoftwareSpeakerMixin (both targets), MouseHandlerMixin.
Sound Physics and the game sound engine initialized. Test ended at the
planned 45-second timeout (124); no crash report or fatal injection
error found.

Scope: class transformation and startup, not invocation of audio hooks,
connected voice, GUI interaction, recording, EFX tails or actual acoustic
compatibility. No claim of guaranteed instant silence. See playback-gate.md
for remaining risks and standalone loopback verification.
Working PepeLite unchanged.
