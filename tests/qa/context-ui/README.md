# Context-first UI probe

QA-only Fabric client entrypoint; never distribute as part of the addon.
Use an isolated game directory with exact candidate, SVC, SPR,
AmbientSounds, CreativeCore, Cloth Config, Fabric API and Mod Menu.
Supply a synthetic local backends registry containing the five group
IDs for example.invalid:25565 and empty or absent profiles. Set
distance v1 COMFORT to exercise safe fallback. The probe opens both
settings entrypoints and checks navigation, offline rule save/removal,
visible saved mode and widget bounds. Run separately with en_us and
ru_ru. No network connection or microphone required. Expected marker:
CONTEXT_UI=PASS checks=48 at the tested 1280x720 window.
