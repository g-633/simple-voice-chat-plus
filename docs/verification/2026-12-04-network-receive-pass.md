# Network QA receive/disable/restore PASS

Follow-up to 2026-12-04-network-probe.md. Identical addon artifact:
b2256d4a8ac846f573e271deaff8c3c01b5648b7e146065331a637259529ac13
(code efc5dca6c856dccee70b5c396c971520c85e8cfa).
Probe sources and server artifacts unchanged from prior attempt.

SVC 2.6.27 binary inspection: ClientPlayerStateManager.isDisabled()
returns true whenever canEnable() is false. canEnable() requires
completed onboarding and an available SoundManager. The isolated
client's native config had onboarding_finished=false. This explains
the receive admission blocker even with disabled=false.
For attempt 3 changed only the isolated SVC client's
onboarding_finished=true; kept muted=true, PTT and disabled=false.
No change to the addon or live instance. Prior logs preserved.

TCP/UDP bound solely to 127.0.0.1:25575; same whitelisted synthetic
offline identity. Server Purpur 26.3 / SVC Bukkit 2.6.24; client
Minecraft 26.3 / Fabric Loader 0.20.1 / SVC 2.6.27 / Java 25.
One client, null audio, no SPR or AmbientSounds.

Observed VOICEPLUS_NETWORK=PASS checks=10:
- real Fabric server context
- real Fabric overworld dimension
- initial receive policy
- actual SVC UDP audio channel received
- disable policy active
- SVC connection preserved
- original channel closed
- incoming packets blocked (channel absent or closed at assertion)
- new network audio channel after restore
- receive restored

The server generated a synthetic tone; no microphone input was used.
No reconnect between disable and restore. Actual native channel
creation and closure confirmed. No claim of per-frame physical
silence, measured automatic OpenAL flush latency, microphone
transmission, two-player target/input/HUD, dimension transition,
or acoustic cooperation with SPR. No crash report observed.
