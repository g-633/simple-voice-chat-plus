# Alpha.2 live context acceptance — partial failure

Owner report on 2026-12-04: MP1 and MP2 display unknown world
group; other tested worlds detected. Screenshot shows PepeLand,
unknown group, Overworld and normal automatic policy. No measured
transition timing or physical voice acceptance claimed.
Installed binary SHA256 65df411d3d71456ef77d0576f05fe5a844fd2f1ce4a32288f025b4b6f0b2ba98
and local registry SHA256 43e7d8728d73c2f9dae44b491180cc8b118232ea7a714af8ece50f6f1d28dbc1
verified. Client log confirms alpha.2 and SVC event registration.
Original PepeFishing checkpoint 24626a0 documents the shared MP
signature; transferred registry and TAB normalization agree with
that research. Actual MP runtime mismatch is not observable in
alpha.2 logs. Do not infer a changed header or relax matching.

Alpha.3 diagnostic candidate: classification and policies unchanged.
Optional regular marker file config/voicechatplus/backend-diagnostics
enables up to 128 distinct local log records per launch, for configured
endpoints only. Records contain hashes, mode, four ability flags,
freshness, phase, group and per-group field mismatch names. No raw
TAB, address, player identifiers or audio. Hashes are not anonymous;
keep logs local and do not publish raw diagnostics. Remove marker
while closed and restart to disable. No automatic learning.

137 new diagnostic assertions; 936 total core/SVC assertions pass.
Local developer binary SHA256:
323c473c9e585266840d53a97a11556f6c08b8f9bacfd01941c14d88bb739d35.
Not yet installed or runtime-tested at this checkpoint.
Next: capture MP1/MP2 after normal manual joins, compare with a
recognized group, identify the exact failing condition before fixing.

Follow-up: installed exact diagnostic alpha.3 in the closed
PepeLite-VoicePlus-QA instance only. Another running instance
was left untouched. Enabled the local diagnostic marker.
Previous alpha.2 preserved in .voiceplus-alpha2-backup-8xo4b6oa.
Profiles, distance and registry checksums unchanged; exactly one
active addon JAR verified. Awaiting actual diagnostic observations,
not a fix for MP classification. No client launched by assistant.
