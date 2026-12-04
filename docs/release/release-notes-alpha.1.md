# 0.1.0-alpha.1 — DRAFT, not released

Initial client-only Fabric alpha for Minecraft 26.3 and SVC 2.6.27+26.3.

## Added
- Server/dimension voice profiles and live policy saves.
- Rebindable target-player volume scroll, native UUID volume and HUD.
- Five distance modes, bounded native gain correction.
- SVC and Mod Menu settings entrypoints, RU/EN translations.
- Safe SPR fallback and explicit experimental curve cooperation.

## Known limitations
- Same-dimension proxy backends cannot be distinguished.
- Audio policy is not a security/privacy boundary; audible tails possible.
- Internal SVC hooks are version-sensitive; no other versions claimed.
- SPR custom curves experimental; cross-platform coverage limited.

CI run 47235917135; source 4df34bb6; binary SHA256
10555ecdaad754566567b71399bdfc25a7159ceff2af4a109dac6409bfdaf835.
501 CI checks, 1885 local standalone checks at code checkpoint,
37 GUI checks on exact CI binary. Final physical/connected acceptance
and upstream license clarification not completed.

Publication: attach exact approved binary and SHA256, source JAR and
complete immutable source tag; mark alpha; client-side addon.
Required dependencies SVC and Fabric API, optional Mod Menu.
No third-party binaries. Link to issues, disclose limitations.
No automatic publication.
