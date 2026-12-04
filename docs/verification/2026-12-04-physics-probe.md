# Sound Physics compatibility with native fallback

Baseline 3ea4e377b3b87556a6029170890f2f001a761268 plus outgoing
event priority fix accompanying this record. Developer JAR SHA256:
6ecb25579603be75e1aae61e1f62556efeaae8ebc9a340827ef6ed7a8752158b.

SVC 2.6.27 EventBuilder sorts priorities descending, and PluginManager
stops invoking subsequent listeners when an event is cancelled.
SPR 1.5.2 registers its ClientSoundEvent handler at default priority
0 and may initiate own-voice playback. Voice Chat Plus now registers
outgoing cancellation with Integer.MAX_VALUE. Real SVC EventBuilder
regression test proves ordering ahead of a default-priority listener
registered first, cancellation under MIC_MUTED/DISABLED, and normal
dispatch after restoration. Equal maximum-priority listeners and
already submitted echo are not covered by this ordering guarantee.

1688 local assertions passed (456 core/SVC including nine added
priority checks; 1232 OpenAL). Developer compilation passed.

Separate localhost Purpur 26.3 / SVC Bukkit 2.6.24 and Minecraft
26.3 / SVC Fabric 2.6.27, Java 25, Loader 0.20.1. SPR 1.5.2+26.3,
AmbientSounds 6.3.11 and dependencies. SVC integration enabled,
SPR Hear Self disabled. Native SVC onboarding complete, muted,
null audio output. Generated positional tone, no microphone.
QA client requested Comfort, effective Native. Observed real
positional SVC UDP channel, OpenALSoundEvent.Post, and SPR
lastPos for that channel; actual SPR processing confirmed.
15 assertions passed, including disabling and restoring the
network channel without disconnecting. No crash report observed.
QA source preserved under tests/qa/physics.

This is compatibility in the existing Native fallback, not proof
of combined custom curves, physical acoustic output or measured EFX
reverb/occlusion. Hear Self enabled was not tested end-to-end.
No change to the user's real instance, production or CI.
