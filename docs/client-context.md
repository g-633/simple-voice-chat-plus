# Experimental client context adapter

The exact installed Minecraft 26.3 and Fabric API 0.166.2+26.3 JARs were
inspected. Fabric provides ClientPlayConnectionEvents.JOIN/DISCONNECT and
ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE. The Minecraft client exposes
ServerData.ip, ServerAddress parsing and Level.dimension().identifier().

The adapter uses the entered server address (not the resolved IP), lowercased
host and explicit port. Different aliases are distinct profiles. Unknown
address and integrated singleplayer are not supported yet; they remain
restricted in this prototype. ContextTracker binds events to the identity of
the play listener, not a string or the remote socket.

Dimension-scoped rules are explicitly named dimension:<identifier>. They
apply to that dimension, not an arbitrary backend world. If a configured
profile contains any other world-key type, the client dimension is treated
as insufficient to resolve it and the conservative unknown-world rule applies.
Two backend worlds behind the same proxy with the same dimension cannot be
distinguished by this adapter. No guess based on tab list or server brand.
Profile edits/reloads require a future coordinated tracker/session update.

This is not yet a registered runtime mod. The timing of world-change events,
audio buffering, reconnect and backend-switch ordering must be verified in
an isolated game instance before relying on automatic mute. The SVC plugin
entrypoint documented upstream is voicechat, not voicechat_plugin:
https://dev.modrepo.de/minecraft/voicechat/api/getting_started

No network or game instance modifications.
