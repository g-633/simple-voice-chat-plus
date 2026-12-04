# Structural TAB and individual-world UI verification

Exact local alpha.5 artifact SHA256:
986be169c16433f10fa2d13872e043b6827d7e78edb780dccc2ab7b272cf8398.
Repeated local build identical; archive audit passes, 78 matching
RU/EN translation keys, project-owned classes and license files,
no bundled upstream JAR, QA probe or live registry.

1182 standalone core/SVC assertions PASS: 751 existing core,
209 World ID/arbitration, 37 structural TAB, 185 SVC. Tests cover
literal numbered labels, horizontal space, bounded grammar,
ambiguous/malformed field rejection, strict registry loading,
endpoint and mode guard, footer independence, identity freshness,
40-tick stabilization, source priority and parent/child compatibility.
OpenAL not rerun here; no audio processing code changed.

Isolated headless Minecraft 26.3, exact alpha.5, Fabric API, SVC,
Mod Menu, 1280x720, GUI scale 2, synthetic endpoint example.invalid
and synthetic registries. tests/qa/world-id-ui/client:
97 checks PASS en_us without Xaero; 97 PASS ru_ru with Xaero
World Map 1.47.2 / Minimap 26.6.2. Both intentional timeout 124.
Merged registry and individual labels, paginated saved profiles,
parent and child rule persistence/removal, sibling inheritance,
coarse conservative resolution, advanced child-key validation,
widget bounds, both menu entrypoints and parent restoration.
No physical input or connected game/provider/audio test here.

Real server label grammar is not yet fully established. Only
screenshot-derived example plus synthetic labels tested; obtain
fresh extracted labels with explicit QA marker before installing
a real structural registry. World ID runtime acceptance and
transition/audio behavior still require live QA on exact artifact.
No public publication, hosted CI, or working PepeLite change.
