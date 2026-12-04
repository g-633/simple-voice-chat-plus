# Experimental client settings and volume UI

User-selected UX: both Mod Menu and the main SVC screen open the same
profile editor; the volume-scroll modifier is rebindable, and feedback
appears near the crosshair rather than in the actionbar.

The editor uses native Minecraft 26.3 widgets. Mod Menu 21.0.1 is an
optional runtime integration, not a hard dependency. Inherit removes the
selected rule, empty dimension edits the server default. Unrelated rules
are preserved, and malformed or externally changed configuration is not
silently overwritten. Saves require restarting Minecraft in this build.
Dimension identifiers do not distinguish proxy backends sharing a dimension.

The SVC entry uses Fabric ScreenEvents.AFTER_INIT and Screens.getWidgets
rather than another Mixin. The separate button is placed below or above
the pinned SVC main panel only if space is available and no existing visible
widget overlaps. The standard Minecraft Controls screen contains a new
hold-to-adjust mapping; default left/right Shift uses physical keyboard
state to avoid the default sneak mapping collision. Mouse bindings use
the native key mapping state; unbound disables the gesture.

Fabric HUD API places the feedback after the crosshair, first-person only,
for 1.5 seconds, showing player name, absolute percentage and a 0–400%
bar. It is not shown while menus are open. No original SVC control is
removed, and no global audio properties are changed.

The local developer builder pins the installed Mod Menu 21.0.1 dependency
and does not bundle it. Full Gradle build remains unverified. Distance
mode is still native only; the full-disable gate is experimental.

Evidence: 309 standalone checks, compilation using 111 target classpath
entries, identical repeat-build SHA256
e80500a599e0d0d7f9fcea435ff7c42b7f95349acd5850f61ef75c7a87fa3b05,
24 matching RU/EN keys, entrypoint and archive checks. Actual screen opening,
key rebinding, rendering, scroll behavior and audio remain to be tested
in game for this artifact. Prior startup evidence covers its original SHA
only. No changes to the working PepeLite instance.

## Context-first redesign (feat/context-provider)

See docs/backend-context.md and the dated context UI verification.
The initial technical screen described above is retained as Advanced.
The primary screen presents current server, heuristic group, dimension,
automatic policy and scope; a paged Profiles and worlds screen allows
fixed-target editing of configured groups and saved rules. Both
original menu entrypoints lead to the primary screen. The default
scope is a recognized group, otherwise the server. No profile format
migration is required. The initial alpha integration branch remains
unchanged pending review.
