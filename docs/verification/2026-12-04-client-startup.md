# Client startup smoke — 2026-12-04 workstation time

Tested code: bef3eb751b328b4e9110ba4df3bc9968bc8e867d.
Developer JAR SHA256:
b12b9d5333ef46520045ce9cfe28161e1664717b8ab2ee1b4b06cfaf2eb28e13.

Minecraft 26.3, Java 25, Fabric Loader 0.20.1, Fabric API
0.166.2+26.3, SVC 2.6.27+26.3, Linux x86_64.
Headless Gamescope, Vulkan, SDL X11, OpenAL null output, synthetic local
test identity. No connection to a Minecraft server; Realms authentication
errors from the synthetic token were expected. Each launch ended at the
65-second test timeout (124), not a crash or a graceful game exit.

## Clean SVC stack

PASS: Fabric discovery, SVC plugin registration, client entrypoint
(profile gate=false, config error=false), resource loading and sound engine
startup. No crash report or fatal Mixin error found.

## Combined sound-mod stack

Additional installed versions: AmbientSounds 6.3.11, Sound Physics Remastered
1.5.2+26.3, CreativeCore 2.14.25, Cloth Config 26.3.159, Mod Menu 21.0.1.
A synthetic example.invalid profile was used.

PASS: discovery, both SVC plugin registrations, profile gate=true,
config error=false, explicit verbose application of Voice Chat Plus
MouseHandlerMixin, initialization of Sound Physics, sound engine startup
and AmbientSounds OggAudioStreamMixin application. No crash report or
fatal Mixin error found. Mixin compatibility-level/class-version warnings
from AmbientSounds and SPR did not prevent startup in this run.

The first run produced untracked config/ and logs/ under the repository
working directory despite --gameDir. These test outputs were preserved under
the first QA directory's cwd-output; the next launch used the isolated game
directory as its working directory. Working PepeLite was not modified.

Scope: startup only. No actual player input, connected voice session,
microphone/audio playback, world transitions, SPR hear-self, occlusion,
reverb, or dynamic distance curve verification. Distance Mixin remained
unregistered. Full Gradle build still blocked by Fabric Maven connectivity.
No release or GitHub Actions run. Evidence does not transfer automatically
to a different artifact hash.
