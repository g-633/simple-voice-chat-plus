# Experimental simultaneous SPR/curve probe
Use the isolated network setup and server probe from ../physics.
Substitute this client probe. Native mute and SPR SVC integration
must remain enabled. The probe explicitly switches the in-memory
adapter mode despite the normal fallback; this is QA-only, not a
supported user configuration. Never install in a real player instance.
It samples OpenAL source properties on OpenALSoundEvent.Post for the
synthetic positional channel. Expected marker:
VOICEPLUS_CURVE=PASS checks=11.
This tests parameter preservation and gain observations, not audible
EFX behavior. See the dated verification record.
