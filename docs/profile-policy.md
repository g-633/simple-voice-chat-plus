# Context profile policy

Pure Java model only; no Minecraft or SVC runtime hooks yet.

Server keys and world keys are opaque canonical identifiers supplied by a future
adapter. Do not equate dimension IDs with backend world identities unless verified.
A known unmatched world inherits the server default; an unknown world is null.
Explicit world policy overrides server default, including NORMAL. Manual mute
and disable always take precedence over automatic permissions.

For an unknown world, choose the strictest effective rule on the identified
server, and retain any stronger restriction already applied within that
connection. This intentionally may mute more than necessary until a known
world is reported. If the adapter cannot distinguish worlds on a network,
per-world automation cannot reliably be offered for that network.

Disconnected state denies both send and receive. Connection generations reject
stale world/disconnect events from earlier connections; adapter must capture the
generation at event origin and serialize writes on the client thread.
Audio readers receive one immutable volatile snapshot; no native user mute is
modified by this model. Persistence and integration are separate gates.

No production, launcher, audio or network settings changed.
