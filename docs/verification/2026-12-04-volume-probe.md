# Individual volume functional probe

Baseline repository d0b1251b1f0a3d0566a1e8058c457365f0b7015c plus the
volume adjustment changes accompanying this record. Developer JAR SHA256:
b2256d4a8ac846f573e271deaff8c3c01b5648b7e146065331a637259529ac13.

Minecraft 26.3, Java 25, Fabric Loader 0.20.1, Fabric API
0.166.2+26.3, SVC 2.6.27+26.3, AmbientSounds and SPR.
Separate headless Gamescope instance, null audio, synthetic identity,
no network voice or actual player target. External timeout 124.

Binary inspection confirmed that SVC selects UUID volume only if its
username cache knows the UUID; the native player config default is 1.0.
The new helper updates the cache when saving a changed personal volume
or repairing a missing name for an existing entry. The scroll handler
now additionally requires an established SVC connection, not just a
non-null connection object. Native storage and gain are retained.

PASS: 447 core/SVC regression assertions, developer compilation, 27
client probe assertions covering UUID adjustment, cache recognition,
bounds, fractional steps, invalid values, independent player volume,
native serialization/reload, no-world scroll passthrough, default
Shift registration, unbind and rebind. The QA probe uses explicit
saveSync for serialization verification, not measurement of normal
asynchronous save completion. Source: tests/qa/volume.
No crash report in the test instance. No changes to working PepeLite.

Not evidence of physical input, targeting a real player, crosshair HUD
rendering, actual remote voice, or acoustic cooperation. Previous
speaker/GUI tests used an older artifact hash; repeat release gates
as appropriate. Full Gradle build remains unverified.
