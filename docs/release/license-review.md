# Distribution review — 2026-12-04

Scope: CI binary 10555ecdaad754566567b71399bdfc25a7159ceff2af4a109dac6409bfdaf835,
CI source 4df34bb6a1d0241c4e4241291c4d638584771e15.
Engineering review, not a legal opinion.

| Component | Evidence / license | Distribution decision |
| --- | --- | --- |
| Simple Voice Chat Plus | GPL-3.0-only with section 7 linking exception | Ship our code and corresponding source; include both license files |
| Minecraft 26.3 | Minecraft EULA and Usage Guidelines | Do not ship game or modified game JAR |
| SVC 2.6.27+26.3 | Installed metadata and upstream 26.3/license: All Rights Reserved | Required separate download; do not redistribute source, classes or assets |
| Fabric Loader 0.20.1 | Upstream repository Apache-2.0 | Separate dependency |
| Fabric API 0.166.2+26.3 | Installed metadata Apache-2.0 | Required separate dependency |
| Mod Menu 21.0.1 | Installed metadata MIT | Optional separate dependency |
| Sound Physics Remastered 1.5.2+26.3 | Installed metadata GPL; upstream GPL-3.0 | Optional compatibility target, no bundled code |
| AmbientSounds 6.3.11 | Installed metadata LGPL-3.0-only; upstream LGPL-3.0 | Optional compatibility target, no bundled code |
| LWJGL 3.4.3 | Upstream 3.4.3/LICENSE.md: BSD-3-Clause | Do not bundle |
| Gradle wrapper | Apache-2.0, license retained | Build tooling only |

Primary sources:
- https://www.minecraft.net/en-us/eula
- https://www.minecraft.net/en-us/usage-guidelines
- https://github.com/henkelmax/simple-voice-chat/blob/26.3/license
- https://modrepo.de/minecraft/voicechat/faq
- https://modrepo.de/minecraft/voicechat/addons
- https://github.com/FabricMC/fabric
- https://github.com/FabricMC/fabric-loader
- https://github.com/TerraformersMC/ModMenu
- https://github.com/henkelmax/sound-physics-remastered
- https://github.com/CreativeMD/AmbientSounds
- https://github.com/LWJGL/lwjgl3/blob/3.4.3/LICENSE.md

Minecraft permits independently authored mods under its conditions,
not redistribution of modified game binaries. The SVC author supports
third-party API addons, but the upstream ARR notice does not itself
provide broad permission for internal runtime modifications. This addon
contains independently authored Mixins targeting internal SVC classes
as well as public API calls. Do not equate public API permission with
explicit approval of these hooks. Our linking exception does not grant
rights to SVC code. Seek clarification if applicable permission remains
unclear before public distribution; do not claim affiliation.

Exact CI binary passed foreign-class/nested-JAR audits. Source JAR
contains 35 matching Java files and both license texts. For GPL
corresponding source also provide durable immutable source tag or
commit archive including Gradle files, wrapper, scripts and resources.
The sources JAR alone is not the full buildable source tree.
Use original artwork, no copied SVC/Minecraft icons.

Status: packaging checks PASS; upstream internal-hook permission remains open. No publication authorized.
