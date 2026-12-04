# Experimental SVC client audio boundary

Target: installed SVC 2.6.27+26.3. Public API prototype only; no Fabric/SVC
entrypoint registration or runtime lifecycle wiring yet.

Signature and call-site inspection of the installed artifact established:

- MicrophonePacketEvent is dispatched on the server, so is unsuitable for a
  client-only microphone gate.
- ClientSoundEvent is cancellable and dispatched after the merge-audio hook;
  cancellation causes the client send path to discard that frame.
- EntitySound, LocationalSound, and StaticSound are separate receive event
  dispatch types. They are noncancellable; same-size silent PCM is accepted by
  the receive path. Static sound includes group voice.
- The API permits replacing received PCM. A later listener could replace the
  silent frame, and previously queued playback may still be audible. The
  prototype is not a hard playback boundary and must not be presented as one.
- Native mute and disable are not mutated by this adapter.

The standalone test uses the real SVC event implementation classes from a
locally installed JAR with a test registration dispatcher. It does not execute
the actual SVC dispatch, microphone thread or audio playback. No third-party
source or binary is redistributed. A complete runtime lifecycle and stronger
playback boundary must be verified before release.

Run with Java 25 and SVC_JAR pointing at the local target artifact:
  ./scripts/test-core.sh
  ./scripts/test-svc-gate.sh
