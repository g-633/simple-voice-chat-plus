# Isolated network QA

Compile the client probe against target Minecraft/Fabric/SVC and Voice
Chat Plus. Compile the server probe against Purpur API and the Bukkit SVC
JAR. Package separately with the matching metadata file. Neither probe
is a release component. Never install on a real player or production
server. Use a fresh loopback-only server and synthetic account; both
TCP and UDP are 127.0.0.1:25575, max-players=1, whitelist only the
synthetic offline UUID, no RCON/query/recording. Offline mode is strictly
for this isolated test. Confirm ports are free before launch and after
shutdown. Use an external bounded timeout and terminate the QA server
after the client exits. Null audio output, no actual microphone needed.

Server sends a 30-second generated tone to the connected client only.
Client checks real Fabric context, network audio channel, disable and
restore. Before joining, finish SVC onboarding in the isolated client (native
config onboarding_finished=true), keep muted=true, PTT and disabled=false.
Expected marker: VOICEPLUS_NETWORK=PASS checks=10. See
docs/verification/2026-12-04-network-receive-pass.md for exact scope.
