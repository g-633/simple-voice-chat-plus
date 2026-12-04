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
