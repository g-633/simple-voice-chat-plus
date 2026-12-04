# Development status — 2026-12-03

- Initial pure Java core was compiled and passed 41 checks on the workstation before publication. This imported GitHub revision still needs its own local verification.
- Fabric bootstrap was prepared in local development history, using Gradle 9.8.0 and Loom 1.18.1. Full build failed before compilation when the Fabric Maven TLS handshake terminated resolving loader and API dependencies. Independent HTTPS connection probe timed out. Root cause unknown; do not disable certificate verification.
- Bootstrap has not yet been imported into the canonical GitHub history.
- No installable mod, game runtime verification, release, or GitHub Actions run.
- Next gate: synchronize the workstation with GitHub in a separate clean checkout, rerun the core tests and import the bootstrap in a feature branch.

## Integration follow-up

The integration branch combines the earlier prototypes and Fabric bootstrap.
Local offline dev packaging and standalone checks pass; see
docs/runtime-integration.md. No game launch, full Gradle build, Mixin runtime
verification, compatibility certification or release yet.

## Client startup smoke

The integrated developer artifact from bef3eb7 passed headless startup
with clean SVC and with the installed AmbientSounds/SPR stack. See
docs/verification/2026-12-04-client-startup.md for the exact artifact,
scope, warnings and isolation correction. Functional voice/input and
acoustic compatibility tests, settings UI and full Gradle build remain open.

## Settings and volume UI

The integration branch implements a native profile editor, optional Mod Menu
entrypoint, SVC main-menu entry, rebindable volume modifier and crosshair
feedback. See docs/profile-ui.md. Local dev build and 309 standalone checks
pass; visual and functional runtime tests remain open. Rules apply after
client restart in this build.

## Distance settings integration

Current integration includes live profile saves, the native OpenAL correction
candidate, registered software/native distance Mixins and distance settings
GUI. 1646 local assertions passed (434 core/SVC and 1212 loopback).
SPR presence conservatively selects Native; custom curves with SPR and
full buffered/local audio suppression remain open. See docs/distance-settings.md.

## Queued playback gate

The integration branch adds epoch-based admission/decoded-frame checks
and source-local OpenAL queue draining. 1679 standalone assertions pass,
including real isolated queue playback. See docs/playback-gate.md.
Full voice-session and acoustic compatibility tests remain release gates.

## Client GUI functional probe

27 checks passed in a running isolated client, exercising native widgets,
both menu entrypoints, live synthetic-context policy changes and persisted
distance settings with the SPR Native fallback. See
docs/verification/2026-12-04-gui-probe.md and tests/qa/client.
Physical input, visual layout and connected voice remain release gates.

## SVC speaker functional probe

19 assertions passed against all three real SVC speaker implementations
in a running isolated client without SPR. Verified native/Comfort source
gain, static gain, explicit flush, local playback suppression and resume.
See docs/verification/2026-12-04-speaker-probe.md and tests/qa/speakers.
Network voice, automatic flush timing, input/HUD and SPR acoustic
cooperation remain open.

## Individual volume functional probe

Fixed connected-state admission and native username-cache registration.
447 core/SVC assertions and 27 in-client volume/config/key-mapping
assertions passed. See docs/verification/2026-12-04-volume-probe.md.
Actual target/input/HUD, connected voice, SPR acoustic cooperation
and full Gradle build remain open.

## Network QA checkpoint

Isolated localhost Purpur/SVC server and one real client connected;
SVC authentication and three actual-context assertions passed.
Synthetic tone startup observed; receive/disable/restore probe remains
incomplete. See docs/verification/2026-12-04-network-probe.md.

## Network receive gate

The prior receive admission blocker was incomplete SVC onboarding in
the QA client. With onboarding finished and native mute retained, the
unchanged artifact passed all 10 real connection/receive/disable/restore
assertions. See docs/verification/2026-12-04-network-receive-pass.md.
Actual microphone transmit, dimension changes, physical input/HUD,
SPR acoustic cooperation and release build remain unverified.

## Dimension and outgoing event gate

22 assertions passed on actual Overworld/Nether/End/Overworld
transitions, including the native SVC outgoing event dispatcher,
native mute preservation and network channel restoration. See
docs/verification/2026-12-04-dimension-probe.md. Synthetic frames
did not traverse microphone capture/encoder/outgoing UDP; that
end-to-end transmission remains a separate release gate.

## Sound Physics native-fallback verification

Outgoing event cancellation now precedes default-priority listeners;
nine additional real SVC EventBuilder regression assertions pass.
1688 total standalone checks. 15 actual positional network assertions
passed with SPR and AmbientSounds loaded, including observed SPR
positional processing and disable/restore. Custom curves with SPR
remain guarded by the Native fallback; actual Hear Self enabled,
microphone transmission, physical input/HUD and release build remain
open. See docs/verification/2026-12-04-physics-probe.md.

## Experimental SPR + custom curves

On the unchanged 6ecb2557 developer artifact, 11 QA assertions passed
with a positional UDP stream and explicit test-only mode override.
Observed Native/Comfort/Local source gains matched expected correction
and sampled source parameters remained unchanged. This does not yet
establish EFX/occlusion/reverb compatibility; shipped Native fallback
retained. See docs/verification/2026-12-04-physics-curves-probe.md.

## EFX and experimental SPR opt-in

152 new real OpenAL loopback EFX assertions pass, with proportional
filtered/direct and wet RMS and unchanged effect parameters. Reverb
tails remain after stopping sources. Added explicit experimental
SPR curve opt-in, default off; v1 settings load safely and v2 saves
mode and opt-in atomically. 501 core/SVC assertions pass, 37 GUI
assertions on the new developer JAR. See
docs/verification/2026-12-04-efx-and-physics-optin.md. Actual diverse
SPR acoustics, Hear Self, transmit, physical scroll/HUD and full
Gradle release build remain unverified.

## Alpha release checkpoint

At a34aafc, all 1885 standalone checks passed together and two
developer builds reproduced SHA256 249a6d4b1d51506a58a8006fbef3253e276e83a09748daae5d2abb2d995c38cc.
Artifact metadata audit passed (48 entries, 45 translation keys, six
mixins). Gradle offline build failed because required Loader, Fabric API
and Mod Menu versions were not cached; direct Fabric Maven HEAD timed
out. No CI launched. A proposed combined Hear Self/network probe could
not be started because the remote tool call was blocked; no evidence
from that attempt. Consolidated manual acceptance and release gates are
in docs/alpha-release.md. Working PepeLite and production unchanged.

## First hosted CI run

Run 47234261704 at cabb1b1 compiled and assembled successfully, but
Gradle :test failed on empty framework discovery. Corrected the
test task configuration while retaining the main-based check
dependencies. Native OpenAL tests remain separately verified.
See docs/verification/2026-12-04-first-ci.md. Awaiting successful
CI on the corrected commit; no release artifacts uploaded.

## Successful hosted build and CI artifact

Run 47235917135 succeeded at 4df34bb6 (501 Java/SVC assertions).
Downloaded binary and sources JARs passed checksums, content and
source parity audits. Exact CI binary 10555ecd passed 37 isolated
GUI checks with SPR/AmbientSounds present.
See docs/verification/2026-12-04-ci-artifact.md.
The Gradle dependency/build blocker is resolved. Final connected
and manual acceptance and publication remain outstanding.

## Pre-acceptance release preparation

Release copy (EN/RU), draft notes, Modrinth listing fields, bug report
template, Russian acceptance checklist and scoped license/security
reviews are in docs/release/. No binary/source code changes, new CI,
installation or public release. ARR SVC license and public API-addon
documentation verified; explicit coverage of internal Mixins is not
established, so publication review remains open. Actual artwork and
final platform metadata, acceptance and publication remain pending.

Pre-release housekeeping: all seven original feature PR heads verified
as ancestors of 4a1583f and PRs #1–7 closed as superseded, with comments;
branches retained. PR #8 is the sole open integration PR. LWJGL 3.4.3
license checked against its upstream tag (BSD-3-Clause).
Test instance PepeLite-VoicePlus-QA has not yet been created; defer
launcher-managed copy and exact candidate installation to owner
acceptance. No binary changes. Leet RDC transient busy/empty wait
response observed and documented in g-633/leet-rdc#8; the process
completed and its final output was consumed, without mutation retry.

## Manual QA instance

PepeLite-VoicePlus-QA created and statically audited with exact
CI binary 10555ecd. Original instance selected-file manifest unchanged;
no automatic launch or connection. Native attenuation and muted PTT
default, no profiles. See
docs/verification/2026-12-04-manual-qa-instance-prepared.md.
User acceptance and upstream internal-hook licensing clarification
remain open.

## Backend context research follow-up

Separate feat/context-provider branch starts from 0484a0c. Owner's
passive research establishes five heuristic context groups among
seven gameplay contexts, not authenticated backend identity. Added
pure classifier and 223 synthetic assertions; existing 316 pure core
assertions pass. See docs/backend-context.md. Runtime evidence adapter,
policy integration, local registry, context-first GUI and exact binary
tests still open. No change to existing alpha binary or test instance.

Context-provider follow-up: passive packet evidence collector and
three additional Mixin classes compile against Minecraft 26.3.
18 new evidence assertions pass; 742 core/SVC assertions total.
See docs/backend-context.md for exact developer JAR and scope.
No registry, runtime classification or audio-policy change yet.

Context-provider third gate: optional strict local registry and atomic
dimension/group policy resolution implemented, 799 core/SVC assertions
passed, developer JAR compiled. Private five-group fixture replay
passed but is not live classification evidence. No fingerprints
published, no instance modified. GUI and runtime verification remain
open; see docs/backend-context.md.

Context-first GUI gate: primary screen, saved/registry group list and
advanced editor implemented in feat/context-provider. 799 core/SVC
assertions and 48 GUI checks per locale (EN/RU) pass on exact developer
artifact cb8d60c8. See docs/verification/2026-12-04-context-ui.md.
Physical UI, live proxy transitions and connected voice acceptance
remain open. No change to installed alpha or release CI.

## Alpha.2 QA candidate

Version bumped to 0.1.0-alpha.2. Reproducible local developer JAR
65df411d, 2183 standalone assertions passed, content audit passed.
Installed only into closed PepeLite-VoicePlus-QA with the local
five-group registry; previous alpha.1 retained for rollback and
existing profile/distance settings unchanged. Another running
instance was left untouched. Exact new runtime and live transitions
not yet tested, hosted CI and publication remain pending. See
docs/verification/2026-12-04-alpha2-qa-prepared.md and
docs/release/manual-qa-alpha2-ru.md.

Alpha.2 owner live feedback: MP1/MP2 remain unknown, other visited
groups recognized. Exact installed binary and registry verified.
Do not relax matching; alpha.3 adds opt-in bounded diagnostic
snapshots, no policy changes. 936 core/SVC assertions pass.
See docs/verification/2026-12-04-alpha2-live-context.md.

Diagnostic alpha.3 installed in closed QA instance only; previous
alpha.2 retained for rollback. Local diagnostic marker enabled;
registry and existing settings unchanged. Awaiting MP1/MP2
observations. No runtime fix claimed.

Alpha.3 live diagnostics: MP group reached CANDIDATE with original
signature; hub fresh TAB differed only in footer. Original MP failure
not explained; deduplicated records do not prove both MP visits.
Added one exact local hub signature variant (six records, five
groups), parser/replay passed. Prior registry backed up; no binary
or policy change. Restart QA for renewed acceptance.
See docs/verification/2026-12-04-alpha3-live-context.md.

Alpha.3 registry retest: owner reports correct GUI names; logs confirm
hub (added footer variant), MP group and TZ candidates. Exact binary
and registry verified. Per-visit attribution remains limited by
deduplication. See docs/verification/2026-12-04-alpha3-registry-retest.md.
Next gate: manual voice policy and transition acceptance; variable TAB
remains an unresolved robustness concern.

Alternative world ID research: screenshot reveals explicit numbered
world field erased by numeric normalization. Installed Xaero World
Map 1.47.2 has server level ID consumer. A separate passive QA-only
probe compiled and installed in closed test instance; actual server
support and hook application unverified. No addon/registry changes.
See docs/verification/2026-12-04-world-id-research.md.

2026-12-05: passive probe 0.0.1 caused a configuration disconnect
because its helper was in the Mixin package. Fixed package/access
in 0.0.2; isolated synthetic transformed-packet smoke passed.
Only probe updated in closed QA instance. Real Xaero level callback
and server World ID availability remain unverified. See
docs/verification/2026-12-05-world-id-probe-disconnect.md.

2026-12-05 live World ID research: corrected QA probe confirms
incoming Xaero channels and seven distinct server-supplied numeric
level IDs (26 callbacks, seven repeated hub visits, six other visits).
TAB footer variability reproduced. Exact named mapping for six
non-hub IDs, revisit/reconnect/dimension stability still open.
Prefer optional server-ID provider with local mapping over full TAB
hashes if validation succeeds. No policy changes or publication.
See docs/verification/2026-12-05-world-id-live.md.

Owner confirmed visit order MR1, MP1, MP2, MF, TZ, MR2. Seven
World ID-to-world mappings are now established for the sampled run
and preserved in a local ignored fixture. Next verify the same
IDs on fresh connection and repeated world visits; then integrate
optional Xaero provider and per-world overrides of group defaults.

2026-12-05 fresh-client/reordered-visit check PASS: hub, MP2,
MR2, MP1 and MR1 repeat the previous World IDs. MF/TZ not revisited;
server restart and dimension behavior remain open. Select server
World ID as preferred provider for next implementation gate, with
optional Xaero and structural TAB fallback. See
docs/verification/2026-12-05-world-id-reconnect.md.

2026-12-05 World ID core implemented: explicit bounded registry,
identity-scoped stabilization, hierarchical group/individual policy
inheritance and conservative coarse-group fallback. 2508 standalone
assertions PASS; all seven local registry mappings replay PASS.
No runtime bridge, new binary or GUI integration yet; installed
alpha.3 remains on TAB fingerprints. Next gate: optional Xaero
callback bridge and provider arbitration. See docs/backend-context.md
and docs/verification/2026-12-05-world-id-core.md.

2026-12-05 alpha.4 optional Xaero provider integrated and built.
1140 core/SVC assertions PASS; headless startup PASS both with
and without Xaero, transformed hook verified. ID expected but
unknown/contradicted remains conservative. Previous TAB fallback
retained for clients without supported Xaero; semantic parsing
and friendly individual labels remain next gates. Live bridge
acceptance and actual audio behavior not verified. Installed
alpha.3 and research probe unchanged. See
docs/verification/2026-12-05-world-id-provider.md.

2026-12-05 alpha.5: structural TAB provider and individual-world
GUI implemented. 1182 core/SVC checks PASS; 97 EN and 97 RU
headless GUI checks PASS, without/with Xaero respectively.
Repeated local build identical. Real structural label mapping
not yet configured; needs opt-in live label observation. Next
gate: exact alpha.5 manual QA replacement with private World ID
fixture, live bridge acceptance and label collection; then
structural registry and no-Xaero acceptance and connected audio
regression. See docs/backend-context.md and
docs/verification/2026-12-05-semantic-tab-world-ui.md.

Alpha.5 manual QA installation PASS: exact tested artifact and
private seven-world ID registry installed in closed isolated
instance, existing profile/distance/legacy registry preserved.
Independent probe retained and label diagnostic enabled. Await
manual all-world visit sequence, provider acceptance, label
collection and GUI confirmation. No live semantic registry
yet. See docs/verification/2026-12-05-alpha5-qa-install.md.
