# Optional World ID provider integration

Built alpha.4 local developer artifact against the pinned Minecraft,
Fabric, SVC and Mod Menu dependencies, without Xaero on compiler
classpath. SHA256:
71cc3a5709bc6c74856e36ed94e927a4d0d4a533f9176ed44f6e4838b8020036.
Two identical builds; archive audit passes 10 registered mixins,
project-owned classes, licenses, no QA, foreign JAR or ID registry.
1140 core/SVC assertions pass (955 core + 185 SVC, including
204 World ID assertions). New checks cover source preference,
unknown/unstable ID not falling back, coarse corroboration,
contradiction latching and same-ID duplicate behavior.
OpenAL suite previously passed on the core checkpoint; no audio
code changed in this integration, not rerun in this gate.

Isolated headless startup tests/qa/world-id-provider/client used
synthetic endpoint and merged registries. No game connection.
Without Xaero: PASS, expected false support, three configured
group choices, no active group. With Xaero World Map 1.47.2
(SHA256 815fbfd7da1e0c3b6a7a05227b7b342c7857fe6ab0fe42f072e14f8dfc19e1f8)
and Minimap 26.6.2: PASS, expected true support, same registry
choices, MapProcessor class loaded. Mixin debug export and javap
confirmed invocation of XaeroWorldIdBridge.accept(Object,int)
in the transformed MapProcessor. Both intentional timeouts 124.
First smoke attempt aborted before Java launch: Gamescope UNIX
socket path exceeded 108 bytes. Corrected test runtime directory
to a short private /tmp path; same artifact then passed both modes.

Not yet exercised: real connected bridge acceptance, actual
callback ordering and lifetime, wrong-session rejection in game,
missing or unknown server IDs at runtime, individual policy audio,
unsupported Xaero version launch, friendly GUI, semantic TAB
fallback. Server restarts/dimensions remain research limits.
The existing alpha.3 manual test binary, six-signature registry
and QA probe hashes remain unchanged. No release or hosted CI.
