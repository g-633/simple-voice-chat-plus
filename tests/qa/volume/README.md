# Isolated volume probe

QA-only Fabric entrypoint. Compile against target Minecraft/Fabric/SVC and
the developer JAR. Package separately with the adjacent fabric.mod.json.
Use ONLY a fresh isolated client with null audio, no server connection,
and a bounded external launch timeout. Do not combine with other probes
sharing the Java class name. The probe writes synthetic UUIDs to native
SVC config, explicitly saves synchronously for serialization testing,
and modifies the test instance's in-memory key mapping. Never run in
a real player instance. Expected marker: VOICEPLUS_VOLUME=PASS checks=27.
