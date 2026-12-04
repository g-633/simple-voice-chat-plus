# Real dimension transitions and outgoing event gate

Artifact code efc5dca6c856dccee70b5c396c971520c85e8cfa.
Repository baseline a3adc7b7226fb84130b7b36fd32a6ba1969fe9ac.
Developer artifact SHA256:
b2256d4a8ac846f573e271deaff8c3c01b5648b7e146065331a637259529ac13.

Same pinned local Purpur 26.3 / SVC Bukkit 2.6.24 and Minecraft
26.3 / Fabric Loader 0.20.1 / SVC 2.6.27 / Java 25 as the preceding
network QA. Fresh isolated loopback-only test server and client,
TCP/UDP 127.0.0.1:25575; one whitelisted synthetic offline identity.
Native onboarding finished, muted=true, PTT; null audio output.
No SPR or AmbientSounds. Source probes preserved in tests/qa/dimensions.

PASS: VOICEPLUS_DIMENSION=PASS checks=22. Server confirmed successful
teleports NETHER, THE_END, NORMAL. Real client dimension sequence:
overworld NORMAL, nether MIC_MUTED, end DISABLED, overworld NORMAL.
Verified context, effective policy and receive/transmit gate values.
The actual SVC ClientPluginManager.onClientSound dispatcher accepted
synthetic frames in NORMAL and cancelled them in MIC_MUTED/DISABLED.
Native mute remained true at each stage. Network audio channel
observed restored after returning to Overworld. No production code change.

Scope: actual Fabric world transition and outgoing event gate, not actual
microphone capture, encoder or outgoing UDP transmission. Receive policy
during transitions was checked as a state value, not physical audio
silence or queue latency in each world. Actual network receive/disable/
restore was independently verified in the prior dated record. No
same-dimension proxy backend identification, SPR acoustic cooperation,
two-player input/HUD or final Gradle build tested. Working PepeLite and
production unchanged. No crash report observed.
