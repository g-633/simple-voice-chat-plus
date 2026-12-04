# Passive World ID live evidence

Owner completed the manual visit sequence with QA probe 0.0.2
(SHA256 1dc216e2d6de4f9a3b04de35cb2c5daf691a302b80f8ff3f2926f6d3f6412c8f).
Latest log updated 2026-12-05 02:42:13 workstation local time.
The corrected probe logged ordinary inbound xaeroworldmap:main and
xaerominimap:main packets, and 26 LevelMapPropertiesConsumer callbacks.
Seven distinct integer IDs; after collapsing consecutive duplicates,
13 visits: initial hub and six distinct non-hub IDs, each separated
by a return to the same hub ID. Each visit had two identical callbacks.
Seven hub visits, same value throughout. No previous helper loading
error in the inspected log. Raw numerical IDs and channel-only
evidence retained in ignored local build storage, not committed.

This establishes that the installed Xaero World Map actually receives
server-supplied level IDs on this network and that they distinguish
the sampled contexts within this run. It does not establish the exact
mapping of all six other IDs to named worlds: owner visit order must
be confirmed, not inferred from the requested route. TAB diagnostics
correlate the first non-hub visit with MR group, second with MP group,
fourth with MF, fifth with TZ; diagnostic deduplication limits other
correlations. Volatile footer mismatches recur despite received IDs.
Non-hub revisit/reconnect stability and dimension behavior still open.
The IDs are server-advertised context, not authentication or security
authorization; collisions/reuse or changes across restarts/seasons
remain possible.

Recommended next design: optional Xaero-backed context provider using
observed level IDs, scoped to canonical endpoint, with explicit local
ID-to-world mapping and transition invalidation. Keep generic TAB
provider and unknown handling; do not introduce a mandatory Xaero
dependency or outgoing network queries. Confirm label mapping, repeat
visits, reconnect and dimensions before relying on ID-based policies.
No production addon, installed probe or registry changed in this gate.

## Owner-confirmed visit order

Owner clarified the non-hub visit order as MR1, MP1, MP2, MF, TZ,
MR2. The existing 13 consecutive visit blocks match the seven
distinct IDs and repeated hub returns. Local ignored mapping fixture
records all seven labels paired with their observed numeric IDs,
scoped to the configured canonical endpoint. The four available
group-level TAB correlations agree with this order. Mapping is
owner-confirmed for this single run; non-hub revisit, fresh
connection and dimension stability still need verification. No
numeric IDs or raw endpoint data added to the public source tree.
No runtime provider or new policies enabled.
