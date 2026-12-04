# Experimental queued playback gate

SVC 2.6.27+26.3 binary audit: ClientVoicechat.processSoundPacket checks
native disabled state under the channel-map monitor. AudioChannel.run
checks it again and closes its own channel; calling closeAndKill from
another thread can wait up to three seconds. ALSpeakerBase schedules work
on each speaker's existing context executor.

PacketPlaybackMixin extends the existing disabled admission condition.
ChannelPlaybackMixin captures the playback epoch at channel construction
and extends the native run-loop condition, plus a decoded-frame check.
A permission transition increments the epoch in the same immutable
session publication. Mic-only mute does not invalidate incoming audio.
Native settings remain untouched.

SpeakerPlaybackMixin tracks opened SVC sources weakly and removes them
on close. The existing per-speaker executor receives a flush on the next
client tick after an epoch change. It stops and detaches buffers from
that source, without deleting SVC-owned buffers or altering the global
model, listener, other source, filters or device. A queued task also
checks its captured epoch and drains older buffers before new playback.
Closed or invalid sources are not mutated. No client-thread join or
global audio shutdown. This covers the SVC speaker implementation used
by local plugin channels as well as network voice, but not arbitrary
audio played outside SVC.

## Verification and limits

447 core/SVC assertions and 1232 OpenAL loopback assertions passed.
New coverage: 13 epoch assertions including a rapid disable/enable
cycle; 20 real OpenAL queue assertions including silence, repeat drain,
refill, a separate source remaining audible, an unstarted queue and
buffer ownership preservation.

Local dev compilation against 111 target classpath entries passed.
Repeat-build SHA256:
c95a5d39ce5b6cc698dcd563d1dee1c8b0835eacbbcf9f7ed59c9158f5807690.

This is not a hard privacy boundary. Real audio callback/executor races,
device latency, effects tails, microphone transmission timing, SPR
hear-self and functional reconnect behavior are still unverified.
The loopback test has no environmental reverb or real voice connection.
A frame already in progress during an extremely rapid transition may
cross a boundary. This build must not be described as instantaneous
guaranteed silence. No changes to the working instance.
