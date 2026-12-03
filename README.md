# Simple Voice Chat Plus

Independent client-side Fabric add-on for Simple Voice Chat. Work in progress; not an installable Minecraft mod yet.

Target: Minecraft 26.3, Java 25, Fabric Loader 0.20.1, Fabric API 0.166.2+26.3, Simple Voice Chat 2.6.27+26.3. Mod Menu 21.0.1 is an optional UI target.

Planned features: per-server and per-world automatic microphone mute or full voice disable; Shift + mouse wheel on the vanilla targeted player; global per-UUID volume; configurable distance attenuation and bounded distance compensation. No server add-on required for identifiable contexts. Group audio remains unchanged by distance effects. No recording or network telemetry.

See [requirements](docs/requirements.md). The initial Java core can be verified without Minecraft dependencies:

```sh
JAVA_HOME=/path/to/jdk25 ./scripts/test-core.sh
```

No release, runtime integration or compatibility claim yet. Not affiliated with the Simple Voice Chat project.

## License

Original project code is licensed under GNU GPL version 3 only. See [LICENSE](LICENSE).
The [linking exception](LINKING-EXCEPTION.md) provides additional permission under GPLv3 section 7 for Minecraft and Simple Voice Chat. Their own licensing terms remain applicable. Other dependency and distribution permissions must be reviewed before release.

The Gradle wrapper components are licensed under Apache-2.0, see
[LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt). The full Fabric build is not yet verified.

## Experimental integrated developer build

See [runtime integration](docs/runtime-integration.md) for the local offline
builder, tested scope and limitations. The integration branch is not a release.
The distance Mixin is intentionally unregistered pending compatibility work.
