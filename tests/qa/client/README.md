# Isolated GUI probe
QA-only Fabric entrypoint. Compile against the exact Minecraft/Fabric/SVC/
Mod Menu and Voice Chat Plus development JARs, package its compiled class
and adjacent fabric.mod.json in a separate JAR, and install ONLY in an
isolated test instance with fresh configuration. Do not put this probe in
a real player instance: it invokes actual settings buttons and saves
synthetic profiles and distance settings. Requires Sound Physics Remastered
for the fallback assertion. The probe emits VOICEPLUS_UI=PASS checks=27.
Use a bounded external launch timeout; it does not stop Minecraft itself.
See docs/verification/2026-12-04-gui-probe.md for test scope.
