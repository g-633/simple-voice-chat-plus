# Integrated experimental distance settings

Both candidate distance Mixins are registered in the current developer build.
The persisted requested mode is independent of the effective mode: Native
by default, and Native when Sound Physics Remastered is installed unless
the user explicitly opts into experimental cooperation. The opt-in
does not change SPR configuration. Unsupported native source properties
retain their original gain. The GUI shows requested and effective modes,
including the fallback reason. The v2 settings store mode and opt-in
atomically; v1 loads with opt-in false. Older builds cannot read v2.
The selected mode is saved in a bounded versioned file with atomic replacement.
Malformed files are preserved and Native is used; failed writes retain the
previous mode. Single-writer local configuration, no automatic external reload.

Explicit profile saves also apply immediately through the shared session
snapshot, superseding the earlier restart requirement. The registered
audio gate leaves native manual mute settings untouched. See the prior
profile UI and native OpenAL documents for historical scope.
Epoch admission and source-local queue draining are implemented.
Reverb tails and already submitted frames may remain; see
[playback-gate.md](playback-gate.md) and
[EFX verification](verification/2026-12-04-efx-and-physics-optin.md).


Historical initial integration evidence (superseded by dated records): 434 standalone core/SVC assertions (including 30 live-profile,
67 additional live SVC event checks and 28 distance settings checks), 1212
OpenAL loopback assertions. Developer compile against 111 target classpath
entries passed, SHA256 f9bbb7f2aa8d2a4feabe5ec72f8b13c3e14ec84873dd794bf9afafe56f63ee9a.
No physical audio or server connection in these checks. Runtime injection
of speaker hooks, GUI operation and real combined audio remain unverified.
No full Gradle build, release, CI, or modification of working PepeLite.
