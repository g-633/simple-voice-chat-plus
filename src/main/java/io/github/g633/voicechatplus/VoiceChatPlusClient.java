package io.github.g633.voicechatplus;

import net.fabricmc.api.ClientModInitializer;

/** Bootstrap only: intentionally does not alter microphone or audio state. */
public final class VoiceChatPlusClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.getLogger("voicechatplus").log(System.Logger.Level.INFO,
                "Simple Voice Chat Plus development bootstrap");
    }
}
