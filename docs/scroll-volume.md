# Player volume scroll prototype

Target Minecraft 26.3 / SVC 2.6.27+26.3. The native SVC slider was inspected:
it uses a linear multiplier 0..4, default 1, and stores by player UUID.
Use its existing config and save API; no duplicate amplification layer.
The original UI displays relative amplification, while our prototype
displays absolute volume (100% = default).

MouseHandler.onScroll(JDD)V is the candidate Mixin target. Require a grabbed
mouse, no screen or overlay, non-spectator local player, physical left or right
Shift, vertical-only finite scroll, and a living other Player in the current
vanilla entity hit result. No custom raycast or extended reach. Each scroll unit
adjusts by five percentage points, fractional deltas are proportional, and a
single event is capped at ten steps. At a limit, consume the gesture without
changing the hotbar. Unknown/invalid native configuration is left unchanged.

Temporary feedback uses the existing HUD overlay message, not the final custom
crosshair HUD. Mixin is deliberately NOT registered yet. Scroll and target
timing, native volume fallback behavior, persistence, conflicting mods,
high-resolution scroll and UI feedback need in-game verification.
Native SVC config uses its existing save semantics; no durability guarantee.
No launcher config or game instance changed.
