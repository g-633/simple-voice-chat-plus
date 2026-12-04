# Experimental SPR curve selector QA

Use the isolated GUI probe setup from ../client, with this replacement
client probe. Install only in a fresh test instance with SPR present.
Seed config/voicechatplus/distance with the v1 header and COMFORT mode.
The probe verifies safe migration, both settings entrypoints, live
policy application, experimental opt-in and restoration of Native.
Expected marker: VOICEPLUS_OPTIN=PASS checks=37.
No actual audio connection or physical input is used by this probe.
