# Experimental runtime integration

Consolidated the Fabric bootstrap and feature stack into one branch.
Initial client and voicechat entrypoints share a single startup profile snapshot.
A missing/empty profile file registers no automatic audio gate; this preserves
the native defaults. A nonempty profile file enables the experimental gate.
Malformed/unreadable config leaves the experimental gate restricted and logs
an error rather than resetting settings. The current gate cannot guarantee
suppression of previously queued or independently created local audio.
Do not rely on this dev build as a privacy boundary.

Only MouseHandlerMixin is registered. Custom distance Mixin remains unregistered
on ALL installations until the native and mod compatibility gates are complete.
This is a dev scope limitation, not the previously proposed SPR-aware fallback.
No global OpenAL changes. Minecraft 26.3 uses SDL; shift detection now uses
Minecraft InputConstants rather than old GLFW classes from other game versions.
Profile lifecycle ordering, actual Mixin application, UI, native playback,
and combined sound-mod behavior are not runtime-verified yet.
No install into the working PepeLite instance. No release or CI trigger.

Local packaging, when used, is a developer artifact only, not a Gradle/Loom
release. Dependency JARs remain external.

## Local packaging evidence

291 standalone checks passed. Exact launcher metadata selected Minecraft 26.3,
Fabric Loader 0.20.1, LWJGL 3.4.3, and verified target SVC/Fabric API binaries.
Local dev builder compiled against 110 classpath entries; two consecutive
builds produced the identical SHA256:
b12b9d5333ef46520045ce9cfe28161e1664717b8ab2ee1b4b06cfaf2eb28e13.
Entrypoints, Mixin resources and license files validated in the archive.
No upstream JARs are bundled. Fabric Maven remains unavailable.
The prior compatibility audit is recorded in PR #7; SPR-specific runtime
fallback was not implemented. Custom distance Mixin is not registered at all.
