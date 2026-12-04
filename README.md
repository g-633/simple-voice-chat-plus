# Simple Voice Chat Plus

Independent client-side Fabric add-on for Simple Voice Chat. Integrated
alpha candidate; public release not yet available. Not affiliated with
the Simple Voice Chat project.

## Target and features

Minecraft 26.3, Java 25, Fabric Loader 0.20.1, Fabric API
0.166.2+26.3 and Simple Voice Chat 2.6.27+26.3. Mod Menu 21.0.1 is
optional. Settings can also be opened from the SVC menu.

- Automatic microphone-only mute or complete voice disable by server
  and identifiable dimension, without modifying native manual mute.
- Hold Shift (rebindable) and scroll over the targeted player to adjust
  native SVC per-UUID volume; crosshair feedback.
- Native, Comfort, Linear, Local and Normalize distance modes.
  Group/static audio is unaffected by distance curves.
- Sound Physics Remastered: Native fallback by default; optional
  experimental simultaneous curves.
- Russian and English UI. No server add-on required, recording or
  telemetry.

Restrictions: same-dimension proxy backend worlds cannot be reliably
distinguished. Full voice disable is not a privacy boundary or guarantee
of instantaneous silence (queued/device/effect tails may persist).
Experimental acoustic combinations have limited test coverage.

## Development and verification

See [requirements](docs/requirements.md), [status](docs/status.md),
[distance settings](docs/distance-settings.md), and the
[alpha release checklist](docs/alpha-release.md).

The standalone Java checks and offline developer builder are documented
in [runtime integration](docs/runtime-integration.md). All six Mixins
are registered. A Linux x86_64 local developer build is reproducible and
has been exercised in isolated clients. Full Gradle release build and
final real-player acceptance are still required. Do not treat the
developer JAR as a published release.

## License

Original project code is licensed under GNU GPL version 3 only. See
[LICENSE](LICENSE). The [linking exception](LINKING-EXCEPTION.md)
provides additional permission under GPLv3 section 7 for Minecraft and
Simple Voice Chat. Their own licensing terms remain applicable.
Other dependency and distribution permissions must be reviewed before
release. No upstream JARs are bundled.

Gradle wrapper components are licensed under Apache-2.0; see
[LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt).
