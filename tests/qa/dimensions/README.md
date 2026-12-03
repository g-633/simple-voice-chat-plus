# Isolated dimension-transition QA

Use the network QA setup in ../network/README.md, substituting these
server and client probes. Compile and package each separately. Never
install these probes in a production server or real player instance.
The loopback-only server whitelists the one synthetic offline UUID.
The server sends synthetic PCM and teleports that test player to Nether,
End and Overworld. The client applies in-memory rules and observes actual
Fabric level changes; it calls the native SVC outgoing event dispatcher
with synthetic samples only, not the microphone capture/send path.
Keep native muted=true, PTT and onboarding_finished=true.
Expected marker: VOICEPLUS_DIMENSION=PASS checks=22.
See the dated verification record for precise scope.
