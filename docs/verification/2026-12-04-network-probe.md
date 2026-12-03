# Network QA checkpoint (partial)

Code efc5dca6c856dccee70b5c396c971520c85e8cfa.
Developer artifact SHA256:
b2256d4a8ac846f573e271deaff8c3c01b5648b7e146065331a637259529ac13.

Local separate Purpur 26.3 server, previously cached custom server JAR
09a2a8ec3cc46e1f7f5ac1a8cb22a5141588abb44553a337b586bf890cf3805d,
SVC Bukkit 2.6.24
af3d4e2ad318d3065959248c1370ae32a619752cb4d2a4fec2f7a79b10067769.
Client Minecraft 26.3, SVC 2.6.27, Java 25, Fabric 0.20.1.
No SPR or AmbientSounds in this network probe. One client only due
resource constraints. TCP and UDP verified bound exclusively to
127.0.0.1:25575, offline synthetic account, max one player, no recording.
Server/client QA sources preserved in tests/qa/network.

Attempt 1: server startup passed; client rejected by test whitelist.
Attempt 2: explicitly whitelisted only synthetic offline UUID.
Minecraft join, SVC authentication and connection validation succeeded
on both server/client. Three client assertions passed: actual server key,
actual overworld dimension, initial receive policy. Server logged
VOICEPLUS_NETWORK_TONE_STARTED. No receive-channel assertion or final
PASS marker before external 80-second client timeout (124). Client
reported OpenAL microphone open failure and Java fallback; native
config shows muted=true, disabled=false. The cause of missing receive
assertion is not established; tone-start marker is not proof of receipt
or even of successful UDP audio transmission. Next diagnose the
synthetic stream, native client state and channel creation, including
whether the probe's readiness condition is sufficient. No microphone
transmission, disable/restore, automatic flush, two-player target or
acoustic compatibility test passed in this run.

Both test processes ended; TCP and UDP port 25575 free afterwards.
No changes to working PepeLite, production, or prior QA server.
