# Experimental backend-context provider

Scope: independent implementation informed by owner-provided passive
Minecraft 26.3 / Fabric 0.20.1 research. No private research code,
raw TAB content, real endpoint or production fingerprint table copied
into this public project. Classification is heuristic, not identity
authentication or authorization.

## Evidence and limits

Seven sampled gameplay contexts yield five distinguishable groups:
hub, MR1/MR2, MP1/MP2, TZ, MF. Shared dimension, address, brand,
scoreboard and footer do not distinguish individual backends. Hub
is Adventure with mayBuild=false; sampled survival groups are Survival
with mayBuild=true. Digit-run normalization is lossy. Observed
transitions temporarily lose client identity for roughly 400–650 ms.
Live hub -> survival -> hub validation in the independent diagnostic
project is evidence for its binary only, not Voice Chat Plus.

## First implementation gate

BackendContextClassifier is a pure, client-thread-confined classifier
using an immutable mapping from exact observation signatures to
context group keys. Signature includes canonical endpoint, normalized
TAB header/footer digests, brand/dimension digests, mode and four
ability flags. It requires fresh evidence tied to current objects and
epoch, and no contradictory signals. Forty consecutive distinct tick
samples with the same signature in the same epoch yield CANDIDATE.
Null, stale, contradictory and unknown evidence immediately reset.
A duplicate/gapped tick, changed signature or epoch starts over.
No separate MR1/MR2 or MP1/MP2 key is invented.

223 synthetic assertions passed, covering all five synthetic groups,
normalization, endpoint isolation, mode mismatch, unknown evidence,
stale TAB, contradictory evidence, boundaries and stabilization.
Existing 316 pure core assertions passed (539 total). Included in
standalone and Gradle check wiring. No runtime hook or audio policy
change in this gate; no new JAR installed or hosted CI started.

## Next implementation gates

1. Implement client evidence collection with packet/lifecycle barriers
   at login, respawn, configuration start, transfer and disconnect;
   observe listener/player/level identity changes. Associate TAB
   packets with the exact current objects and epoch. Check actual
   client-thread injection ordering, including handlers rescheduled
   from the network thread. A HEAD injection guarded by isSameThread
   is not by itself proof of a timely audio boundary. Revalidate
   rendered TAB against packet evidence; missing fresh TAB stays
   UNKNOWN. Do not retain raw TAB, player data or network traffic.
2. Load an explicitly enabled, bounded local signature registry for
   supported endpoint(s), separate from generic profiles. Validate
   schema, reject conflicting signatures, allow future rule updates.
   No implicit address aliases; no guessing from mutable player
   lists, coordinates or display labels. Unknown stays unknown.
3. Extend existing ContextTracker/ProfileSession, not a second audio
   gate. Distinguish dimension and group keys, define precedence
   server -> dimension -> confirmed group and restrictive resolution
   while unknown when group rules exist. Preserve normal native
   behavior with no profiles, existing profile format and manual mute.
   Publish transition invalidation atomically to audio readers and
   audit old playback epochs/queues. Do not claim instant silence
   or privacy guarantees. Stable candidate is not permission to
   perform any gameplay action.
4. Context-first RU/EN GUI: server display name, automatic address,
   friendly group label, explicit heuristic/unknown status, server or
   dimension or group scope, saved profile list, advanced raw details.
   Offer MR1/MR2 and MP1/MP2 as shared groups only.
5. Verify exact new candidate in isolated client and real transitions,
   including stale/missing TAB, reconnect, configuration phase, unknown
   group, rapid hops, manual mute, receive and queued audio. Keep
   existing alpha artifact and test instance unchanged until authorized
   replacement. No publication until the new gates and prior release
   gates are satisfied.

## Second implementation gate — packet evidence

BackendEvidence binds the most recent TAB digests to the exact
listener, level and player identities. Invalidation clears evidence
even if all three objects are reused. The passive Fabric adapter
samples the tuple, rendered TAB, endpoint, game mode, brand, dimension
and ability flags once per end-of-tick; it retains only a latest
in-memory observation. No raw TAB content is retained by this adapter.

Exact Minecraft 26.3 bytecode inspection confirmed that handleLogin,
handleRespawn, handleConfigurationStart and handleTransfer call
PacketUtils.ensureRunningOnSameThread. Three play-handler injections
and one transfer injection run immediately after that call returns.
TAB is sampled at handleTabListCustomisation TAIL, only for the current
play listener on the client thread. Join/disconnect also invalidate.
This is a client-thread barrier, not a network-arrival barrier.
Rendered TAB accessors and runtime injection ordering still need
isolated launch and actual transition verification. Evidence freshness
means current identity and matching packet/rendered digests, not age.

BackendEvidenceTest adds 18 assertions for stale tuples, reused
objects, digests, missing context and explicit invalidation.
The full core/SVC suite passes 742 assertions (557 core, 185 SVC).
Local development packaging against the exact installed dependencies
passes; artifact SHA256:
7e701d0d92936fa7bdaac08646435a88e08eab1268230b107e111a751c21f060.
All nine registered Mixin classes are present. No hosted CI or game
launch for this artifact.

The adapter deliberately does not instantiate the classifier or apply
voice policies. The local signature registry, contradictory evidence
checks, classifier wiring, atomic policy transition handling and GUI
remain next gates. No default endpoint is added and no existing
installed instance is modified.

## Third implementation gate — local registry and group policies

Optional local config/voicechatplus/backends is read once on startup.
UTF-8, max 64 KiB, 128 records, exact header
voicechatplus-backends-v1 and newline-terminated tab-separated rows:
group ID, canonical DNS/IPv4 endpoint with explicit port, dimension
digest, brand digest, TAB header digest, TAB footer digest, game mode,
four binary ability flags (invulnerable, mayFly, instantBuild, mayBuild).
Duplicate signatures, malformed digests/ports/flags, invalid encoding
and final-component symlinks are rejected. Missing registry disables
classification; a rejected registry leaves group context unknown.
The profile configuration is not rewritten or relaxed on registry error.
Registry currently does not support IPv6 endpoints, runtime reload,
automatic discovery or independent contradictory-label rules.

Group keys use group:<id> in the existing profile format. Resolution
is server -> known dimension -> stabilized group override. Unknown
group includes the strictest applicable group policy and previous
restriction until stable evidence arrives; unknown dimension or legacy
opaque keys use conservative whole-profile resolution. Explicit profile
save recomputes policy without discarding unrelated rules. Native user
mute remains separate. Current client-thread boundary invalidates the
group and advances playback epoch for profiles with group rules, even
if receive admission is unchanged. No configured rules preserves
native operation. TAB digest change invalidates before next tick.
Loss/change of player/level/listener invalidates observed identity;
the tracker can invalidate its previously active connection even if
the Minecraft listener is already unavailable. This is not a guarantee
of instantaneous silence or packet-arrival synchronization.

Private local QA fixture prepared from the independently observed
five groups. Registry parsed and all five signatures replayed through
40 ticks successfully. It is ignored by Git, not installed in the
existing instance, not bundled or published. MR1/MR2 and MP1/MP2
remain shared groups. No live classification established by replay.

18 new registry and 39 new group-policy assertions pass. Total
614 pure core and 185 SVC assertions (799). Exact local developer
artifact SHA256:
5853daa225d445dda71c30e62768d1f989249b0f8d367079680d52fc09ebc3a5.
Compilation only for the new runtime integration; actual Mixin
application, packet timing, conflicting labels, connected voice
behavior, local registry installation and user-facing profile editing
remain unverified. Next: isolated runtime smoke and context-first GUI,
then live transition acceptance. No CI triggered, no installed
instance or production change.

## Fourth implementation gate — context-first settings

Quick settings no longer expose technical text fields. They display
the saved multiplayer server name (host fallback), dimension, heuristic
world group and current automatic policy, not native microphone status.
Default scope is the identified group when available, otherwise the
entire server; explicit scope selection cycles the available server,
dimension and group targets. Unknown group is not offered as current
world. A context change while the editor is open resets the pending
quick selection; saving checks the current tuple again. The old
technical editor remains available through Advanced.

Profiles and worlds lists existing rules and configured registry groups
(including inherited/unsaved groups), with paging and a fixed-target
editor for offline changes. Server host is a fallback in the list,
with the standard port omitted. Explicit INHERIT removes the rule.
The registry is loaded locally on startup; no public fingerprint
table or automatic registry download. Reserved friendly group labels
are hub, mr-group, mp-group, tz and mf; generic keys remain literal.
The profile storage format is unchanged.

Local artifact SHA256:
cb8d60c8e55c4d69f520bc8c878101fe10e14c6e509ea54870b57059597c4c7e.
799 core/SVC assertions pass, 72 matching translation keys, archive
and ownership audit passes. Isolated headless client with SVC,
SPR, AmbientSounds and Mod Menu: 48 GUI assertions in English and
48 in Russian on the same developer binary. Synthetic five-group
registry, no server connection. Both entrypoints, offline rule save/
remove, widget bounds at the tested resolution, advanced and distance
navigation, safe SPR fallback. See dated verification.
Physical layout/input, live identity classification and transition
ordering, connected voice regression, contradictory evidence and
release CI are not established by this GUI test. Existing PepeLite
and its alpha QA copy remain unchanged.

## Fifth implementation gate — server World ID core

The earlier five-group limitation is historical: later live research
found seven distinct server-provided Xaero level IDs, with hub and
four numbered worlds repeated after reconnect and reordered visits.
See the 2026-12-05 World ID verification records. Prefer server IDs
once a validated runtime bridge exists. Current installed alpha.3
still uses the older TAB signature provider.

WorldIdRegistry defines a separate optional local registry
(config/voicechatplus/world-ids, planned runtime path). Format:
voicechatplus-world-ids-v1 followed by LF-terminated TSV rows:
canonical endpoint, signed decimal int32 ID, context name. Names
are lowercase ASCII identifiers or parent/child pairs (each up to
64 characters). The parser rejects duplicate endpoint/ID and
endpoint/name pairs, invalid encoding, noncanonical endpoints and
numbers, malformed names, oversize input (16 KiB/128 records) and
final-component symlinks. Missing file yields an empty registry.
No automatic learning or real endpoint/ID defaults in source.

WorldIdContext is a pure client-thread state machine. A future
adapter must establish the provenance of each current-session
server callback before calling receive. Evidence is tied to exact
listener/level/player references and endpoint; any identity change
or explicit boundary clears it. New/changed ID revokes prior
candidate immediately; duplicate same-ID callbacks do not restart
stabilization. Forty contiguous tick samples are required; gaps
or duplicate ticks restart. Unknown IDs and contradictory evidence
remain UNKNOWN, distinct from absence of evidence. This core does
not establish packet provenance, hook timing or fallback selection.

Existing group rules remain unchanged in storage. A child key
group:parent/child inherits server -> dimension -> parent -> child.
A coarse parent-only match uses the strictest parent/child policy,
rather than granting a particular child's override. Unknown group
retains existing conservative resolution. No automatic migration
of saved rules. Unrelated existing flat groups retain their meaning.

Next: bridge exact supported Xaero callback to the current play
session with optional dependency/compatibility checks, coordinate
provider invalidation and fallback without relaxing an unknown or
conflicting received ID, implement semantic TAB label parsing after
confirming the actual labels, expose friendly child scopes in GUI.
Test with and without Xaero, then verify the exact new binary and
transition/audio behavior. These are not implemented in this gate.

## Sixth implementation gate — optional Xaero runtime bridge

The adapter loads the separate local world-ids registry and merges
its named profile choices with the legacy TAB registry. A separate
optional Mixin config enables the MapProcessor.onServerLevelId(int)
TAIL hook only for Xaero World Map version 1.47.2. The normal build
has no Xaero classes on its compile classpath and bundles none.
The bridge uses reflection to check getForPlayer(current local player)
and processor reference identity against the callback receiver.
Client thread, active listener, current player connection and
configured endpoint must match. No new network channel or request.
This validates the current processor, not origin provenance of a
possibly queued callback; actual connected callback order is still
a required test. Compatibility checks use exact metadata version,
not a mandatory hash or authenticated server ID.

For a supported Xaero installation and endpoint explicitly configured
in world-ids, ID is authoritative for profile selection. Missing,
unknown, unready or rejected ID never downgrades to TAB; unsupported
or absent Xaero retains the legacy TAB classifier. Exact fresh
legacy TAB signature matching a different coarse group is positive
contradiction, latched until a changed ID or identity/boundary reset.
Unrecognized/changed footer is not required to match and alone
does not revoke ID context. New ID clears old TAB evidence and
revokes prior context; existing lifecycle and packet barriers reset
both providers. Forty contiguous stable ticks remain required.
Optional diagnostics emit at most 128 ID phase/group/evidence/conflict
records per launch, without numeric IDs. A failed optional injection
or bridge can leave an explicitly configured ID endpoint unknown;
we deliberately do not guess a fallback when an ID is expected.

The GUI now receives individual keys from the same adapter, but
friendly child labels, parent selection in quick settings, advanced
editor child-key support and structural TAB fallback are still open.
No new binary or registry is installed in the manual QA instance
yet. See dated provider verification for startup and hook evidence.

## Seventh implementation gate — structural TAB and individual-world UI

SemanticTab extracts exactly one dedicated "Мир:" or "World:" line
from a bounded header, optionally surrounded by centered dots.
It normalizes horizontal space but preserves case and all digits.
Labels are bounded to 80 characters of letters/marks/numbers,
spaces and limited punctuation. Malformed, missing, duplicate or
ambiguous fields are rejected. The screenshot-derived example
"Мир: Постройки #1" is a synthetic parser fixture, not confirmation
of the exact Component.getString() content of every live world.

Optional local config/voicechatplus/tab-worlds is bounded to
64 KiB and 128 rows, with header voicechatplus-tab-worlds-v1.
Each LF-terminated TSV row contains:
context name (flat or parent/child), canonical endpoint,
dimension SHA256, brand SHA256, exact canonical world label,
game mode, four ability flags (invulnerable, mayFly, instantBuild,
mayBuild). The decoder hashes the label and uses a constant empty
footer digest internally. It rejects duplicate signatures, malformed
names/labels/ports/digests/flags, oversize files and final-component
symlinks. No real server mapping is bundled. A missing or rejected
file leaves that provider unconfigured.

The adapter maintains a separate packet-to-rendered semantic evidence
tuple. Only a fresh exact registered label and matching dimension,
brand, mode and ability flags can stabilize for 40 consecutive ticks.
Header decoration and footer changes do not reset structural
stabilization. Changed label, identity and lifecycle boundaries
invalidate it. On supported Xaero plus a configured ID endpoint,
server ID remains preferred, with no downgrade when ID is expected
but unresolved. Otherwise, a configured structural endpoint selects
semantic TAB; missing/unknown/conflicting semantic evidence cannot
downgrade to the old signature provider. Unconfigured endpoints
retain the legacy behavior. Positive known-group disagreement is
latched; parent/child agreement is compatible, sibling disagreement
is not. ID and semantic classifiers still provide heuristic context,
not authorization. Actual connected timing needs acceptance.

Optional QA marker config/voicechatplus/tab-label-diagnostics
enables bounded (128 per launch) logs of only the extracted canonical
label plus a local evidence epoch, on configured endpoints with
active player/level. No raw header/footer, player list or payload
body is logged. This opt-in local diagnostic is separate from the
normal backend-diagnostics marker. Use to confirm all exact live
labels before constructing the local structural registry. Do not
guess labels or publish the real endpoint/IDs/logs.

Quick settings offer server, dimension, parent group and individual
world where available; the current individual world is the default.
The saved-profile list includes registry and saved parent/child
keys, even offline. Friendly RU/EN MR1/MR2/MP1/MP2 labels, source
indicator (World ID / TAB / legacy heuristic), advanced editor
validation for one parent/child segment. Existing policy storage
and inheritance remain unchanged. Offline list display is not proof
of live provider classification or audio behavior.
