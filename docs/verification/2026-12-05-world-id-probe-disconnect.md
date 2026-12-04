# Passive World ID probe — configuration disconnect

Owner supplied a network error report dated 2026-12-05 01:24:00.
Probe 0.0.1 (644ce8e8) failed while handling an ordinary inbound
configuration custom payload. Root cause: IllegalClassLoadError,
ProbeLog belongs to the Mixin-reserved package and cannot be loaded
as a normal helper. This is a defect in the QA probe, not evidence
of a server fault or a failure of the main Voice Chat Plus addon.
No conclusion about server World ID support follows from this run.

Corrected package separation: mixins in voiceplus.qa.worldid.mixin,
public helper in voiceplus.qa.worldid with public static entrypoints.
Probe version 0.0.2. Compilation and archive/package audit passed.
Actual transformed packet invocation still requires runtime validation;
the previously installed probe must not be used for a new login.
No changes to the main addon or its voice policies.

Follow-up: exact corrected probe 0.0.2 SHA256
1dc216e2d6de4f9a3b04de35cb2c5daf691a302b80f8ff3f2926f6d3f6412c8f.
Isolated headless Minecraft 26.3 with Fabric API and installed
Xaero versions: separate smoke entrypoint invoked the transformed
ClientboundCustomPayloadPacket.handle on a synthetic BrandPayload
and a local mock listener. Log showed minecraft:brand channel and
WORLDID_SMOKE=PASS; mock listener invoked exactly once. Xaero consumer
class also loaded; its actual server level callback was not exercised.
Intentional timeout 124. No connection or packet sent.
Replaced only probe JAR in closed manual QA instance, preserving
old defective JAR outside mods for evidence (not for use).
Main alpha.3 binary and local registry hashes unchanged.
Live world-ID support still unverified.
