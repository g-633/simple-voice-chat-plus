# World ID reconnect/reordered visit validation

Owner completed the requested fresh Minecraft launch and ordered
non-hub visits MP2, MR2, MP1, MR1. Inspected latest.log updated
2026-12-05 03:59:24 workstation local time. Exact probe 0.0.2 SHA256
1dc216e2d6de4f9a3b04de35cb2c5daf691a302b80f8ff3f2926f6d3f6412c8f.
Main alpha.3 and six-record local registry hashes unchanged.

Collapsed consecutive identical level callbacks:
hub, mp2, hub, mr2, hub, mp1, hub, mr1, hub.
All nine visit blocks match the previous owner-confirmed local
mapping; five hub visits, four distinct non-hub visits, two identical
callbacks per block. No probe transformation errors in inspected log.
PASS: hub, MP2, MR2, MP1, MR1 across new client connection and
reordered visits. MF/TZ have one-run evidence only. Server restarts,
dimension changes and future ID reassignment remain unverified.
Server-provided context is not authenticated backend authorization.

Select server World ID as preferred provider for the next integration
gate, with optional Xaero compatibility, explicit endpoint-scoped
local mapping, conservative unknown/conflict handling and structural
TAB fallback. Do not silently infer a new world from an unknown ID
or carry old ID evidence across a transition. Retain group defaults
as inheritance for individual-world rules. No runtime implementation,
binary, registry or probe change in this gate.
