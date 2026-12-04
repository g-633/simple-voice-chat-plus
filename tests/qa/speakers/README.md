# Isolated SVC speaker probe

QA-only Fabric entrypoint. Compile against the exact target Minecraft,
Fabric, LWJGL, SVC and Voice Chat Plus developer JARs. Package the compiled
class and adjacent fabric.mod.json in a separate JAR, and install ONLY
in a fresh isolated client. Do not combine with the GUI probe (same
Java class name). Run with null audio output (ALSOFT_DRIVERS=null),
without Sound Physics Remastered, and with an external bounded timeout.
No microphone or Minecraft server is needed. The probe creates synthetic
PCM, a separate SVC SoundManager and three real SVC speaker implementations.
It uses reflection only to read queue/gain state on the existing speaker
executor. It explicitly requests the flush rather than testing automatic
tick delivery. Expected marker: VOICEPLUS_SPEAKERS=PASS checks=19.
Not a release component. See the dated verification document for scope.
