# Integration audit — 2026-12-03

Decision: implement all three feature families independently; no Voice Physics, SVC Toolkit or Scroll dependency.

Installed SVC 2.6.27+26.3 SHA256: 9e1c93144a3f7498e546102f6786aea6e4992866c4c5d21bd2e0edb702399153.
Observed with javap (signatures only):
- VoicechatClient.PLAYER_VOLUME_CONFIG, VolumeConfigBase.getVolume(T), setVolume(T,double,String...), save().
- ClientManager.getPlayerStateManager(), ClientPlayerStateManager.isMuted/setMuted, isDisabled/setDisabled.
- API Event.isCancellable/cancel; MicrophoneMuteEvent and VoicechatDisableEvent expose isDisabled; their cancellation semantics still unverified.
- ClientReceiveSoundEvent exposes channel ID and PCM; OpenALSoundEvent exposes position, channel ID, source and category. Correct audio hook and attenuation semantics remain unverified.
- Native SVC settings are candidates for volume storage; do not directly clear native mute to restore policy.

Sources: https://docs.fabricmc.net/develop/loom/ and https://modrinth.com/plugin/simple-voice-chat/version/x9jLR94Q.
Build target: Loom 1.18.1 (cached stable version), Gradle 9.8.0 wrapper (existing local template with pinned checksum), JDK 25. No upstream JAR bundled.

Bootstrap does not implement gameplay features or modify the installed game instance.

## Local build result

- Gradle 9.8.0 and Loom 1.18.1 initialized.
- Pure Java test suite: PASS, 41 checks.
- Full Gradle build: FAIL before compilation, TLS handshake terminated by remote host resolving Fabric Loader 0.20.1 and Fabric API 0.166.2+26.3 at maven.fabricmc.net.
- Do not disable TLS verification. Diagnose network/proxy path before proceeding.
- No installable artifact or in-game smoke claim.
- Independent HTTPS curl probe timed out connecting to the Fabric Maven endpoint after 5 seconds; proxy environment variables were absent in the worker. Root network cause not yet determined.

## Canonical GitHub import

Core at 3b8c5b751f79c105cd3036b8121947b908f35cc5: local clean checkout, 41 checks PASS.
Confirmed exact SVC dependency coordinates on official Modrinth version page (x9jLR94Q).
Loom plugin ID net.fabricmc.fabric-loom is correct for unobfuscated Minecraft 26.1+ per official Fabric documentation.
Original code GPL-3.0-only with the repository's LINKING-EXCEPTION.md. Gradle wrapper components are Apache-2.0.
