# Passive server World ID probe

QA only, separate from the Voice Chat Plus artifact. Target Minecraft
26.3 / Xaero World Map 1.47.2. Observe ordinary incoming custom payload
channel identifiers at ClientboundCustomPayloadPacket.handle HEAD
and calls to LevelMapPropertiesConsumer.accept(LevelMapProperties).
The latter passes the server-provided int to MapProcessor.onServerLevelId.
No payload body decoding beyond Xaero's existing public-facing handler,
no requests, outgoing packets, registration of new network channels,
audio processing or rule changes. Log only unique channel names (128
maximum) and up to 128 level-property IDs per launch. Keep local logs
private. The packet hook can miss paths handled elsewhere; absence
of evidence is not proof of absence of a server protocol.

Install in isolated PepeLite-VoicePlus-QA only, run ordinary manual
hub -> MR1 -> MR2 -> MP1 -> MP2 -> hub visits. Note approximate times
and exact displayed world names. Compare repeated numeric IDs and
their stability, not merely channel registration. No automated
commands or server probing. Remove probe from mods while closed
after research; never distribute as a normal addon dependency.
