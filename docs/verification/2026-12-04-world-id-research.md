# Alternative context source research

At source checkpoint 850c489, owner screenshot showed the explicit
TAB field "Мир: Постройки #1". Existing digit normalization loses
the world number; shared normalized fingerprints do not demonstrate
identical raw world names. Structural provider is the fallback plan.

Installed Xaero Minimap 26.6.2 and World Map 1.47.2 inspected.
World Map LevelMapPropertiesConsumer.accept(LevelMapProperties)
reads getId() and invokes MapProcessor.onServerLevelId(int).
Existing client log registers xaeroworldmap:main; this is local
registration, not evidence of received server world IDs.
Upstream server-plugin documentation describes world IDs delivered
on xaeroworldmap:main / xaerominimap:main:
https://github.com/wqlfz/XaeroMultiWorld/blob/main/README.md
https://modrinth.com/project/xaeromultiworld
This does not establish PepeLand deployment or wire compatibility.

Built separate QA probe (tests/qa/world-id) against exact installed
Minecraft and Xaero classes. It passively logs bounded channel names
and Xaero LevelMapPropertiesConsumer invocations with numeric IDs.
No payload body dump or outgoing network activity, no production
addon dependency or policy change. Compilation/archive audit passed.
Probe SHA256 644ce8e81bf931907e274246a3cbed16318bbaa4225999f9f94f4bec6da8c382.
Installed in closed PepeLite-VoicePlus-QA only; verified existing
alpha.3 binary and registry unchanged. No launch or runtime hook
verification yet. Observation covers this particular packet dispatch
and Xaero consumer; missing log events cannot prove protocol absence.
Next: manually visit worlds and repeat a visit; evaluate whether
stable server IDs actually arrive and distinguish worlds. If not,
prefer strict semantic TAB parsing rather than volatile footer hashes.
Remove QA probe after research. No public release.
