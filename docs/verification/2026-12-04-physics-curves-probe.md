# Experimental custom curves with SPR

Baseline 725c88f1f2b21bee7295944b68c1b52f66885a4f.
Unchanged developer JAR SHA256:
6ecb25579603be75e1aae61e1f62556efeaae8ebc9a340827ef6ed7a8752158b.
Same pinned Purpur/SVC server artifacts and client sound mods as the
preceding physics probe. Fresh isolated loopback-only server and
client, TCP/UDP 127.0.0.1:25575, synthetic account, muted PTT,
null audio output. Same server positional tone probe; client probe
preserved in tests/qa/physics-curves/client.

Observed 11 assertions PASS. SPR enabled with SVC integration,
Hear Self disabled. Requested Comfort initially effective Native.
QA probe explicitly selected Comfort and Local using the in-memory
adapter setter, then restored Native. No production code changes.

Source samples at distance 4.047764651698299, range 48:
| mode | AL_GAIN |
|---|---:|
| Native | 1.0 |
| Comfort | 1.0843284 |
| Local | 0.77495736 |
| Native restored | 1.0 |

Observed gain values agree with the verified gain-only correction
for this linear model. Source AL_REFERENCE_DISTANCE=0,
AL_MAX_DISTANCE=48, AL_ROLLOFF_FACTOR=1,
AL_AIR_ABSORPTION_FACTOR=1, AL_DISTANCE_MODEL=53251 and sampled
AL error=0 throughout. Connection remained established.
The SPR reference-distance workaround is conditional on the
OpenAL implementation; it can set reference distance to half range.
The current adapter conservatively bypasses unsupported source
parameters rather than overriding this workaround.

Limitations: these are source-gain observations, not acoustic RMS,
occlusion, EFX filter/send state or reverberation measurements.
Only one distance, platform and audio configuration exercised.
No claim of general simultaneous acoustic compatibility.
The shipped Native fallback is unchanged; determine EFX behavior
and safe user-facing availability before relaxing it.
No modification of working PepeLite, production or CI.
