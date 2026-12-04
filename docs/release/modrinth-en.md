# Simple Voice Chat Plus

Client-side quality-of-life addon for Simple Voice Chat.

Adjust a nearby player's volume directly in the game, configure
automatic voice policies for servers and dimensions, and choose a
distance volume curve without requiring an additional server mod.

## Features
- Hold Shift and scroll while targeting a player. Rebind the modifier
  in Controls. A crosshair indicator shows the new volume.
- Server/dimension profiles: normal, microphone muted, voice disabled.
  Native manual SVC mute is preserved.
- Five distance modes: Native, Comfort, Linear, Local, Normalize.
  Group/static audio is unaffected by distance curves.
- Settings through the SVC menu or optional Mod Menu.
- English and Russian; no added recording or telemetry.

## Installation
Minecraft 26.3, Java 25, Fabric Loader 0.20.1, Fabric API
0.166.2+26.3, Simple Voice Chat 2.6.27+26.3. Install dependencies
separately, then place the addon JAR in the client mods folder.
Mod Menu 21.0.1 is optional. A working SVC server is required for
multiplayer voice; no extra server addon.

## Alpha limitations
Only the listed versions are tested targets. Sound Physics Remastered
defaults to native attenuation; custom curves with SPR require
explicit experimental opt-in. Unsupported native audio sources retain
native gain. AmbientSounds was present in isolated testing.

Profiles cannot distinguish proxy backend worlds with identical
dimension identifiers. Voice disable is not a privacy guarantee;
buffered frames and reverb tails may remain briefly.

Independent project, not affiliated with Mojang or Simple Voice Chat.
Source: https://github.com/g-633/simple-voice-chat-plus
Issues: https://github.com/g-633/simple-voice-chat-plus/issues
GPL-3.0-only with Minecraft/SVC linking exception.
