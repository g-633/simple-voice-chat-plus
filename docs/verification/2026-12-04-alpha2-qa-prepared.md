# Alpha.2 local QA candidate

Code base 4e7ef79ba77711438f8ce8437b247056667bf69f, with only
mod_version bumped to 0.1.0-alpha.2. Two local builds reproduced
voicechatplus-0.1.0-alpha.2+local.jar, SHA256:
65df411d3d71456ef77d0576f05fe5a844fd2f1ce4a32288f025b4b6f0b2ba98.
799 core/SVC + 1384 OpenAL assertions passed (2183 total).
OpenAL loopback reported nonfatal PipeWire context and Unsafe
warnings. Archive audit: 64 entries, nine Mixin classes, matching
localization keys, both license files, no foreign classes,
nested JARs, registry or QA classes. Local packaging only;
not a new hosted Gradle release or publication.

Owner authorized updating PepeLite-VoicePlus-QA. A running client
was detected by preflight; checked process working directory and
game directory, confirmed it belonged to a different instance,
and repeated the instance-specific guard before controlled
replacement. The other running client was not stopped or modified.
Exactly one addon JAR verified in QA mods after installation.
The local five-group research registry was installed separately
at config/voicechatplus/backends, permissions 0600; no raw TAB,
endpoint or signature table committed. Registry provenance is the
private local fixture documented in docs/backend-context.md.
Existing profiles and distance files remained byte-identical.
Prior CI alpha.1 binary and copies of both config files retained
outside mods in .voiceplus-alpha1-backup-1e0ozn9t inside the QA
instance. Previous binary checksum confirmed. No original PepeLite
change, client launch, server connection or CI action by this gate.

This exact binary has not yet been launched. Prior EN/RU GUI
checks were on the same implementation before version bump, not
evidence of a new exact-binary runtime pass. Live group detection,
packet barriers, connected voice, physical input and publication
review remain open. See docs/release/manual-qa-alpha2-ru.md.
