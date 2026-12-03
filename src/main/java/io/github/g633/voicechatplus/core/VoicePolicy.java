package io.github.g633.voicechatplus.core;

import java.util.Objects;

/** Automatic restrictions are independent of native user settings. */
public enum VoicePolicy {
    INHERIT, NORMAL, MIC_MUTED, DISABLED;

    public static VoicePolicy resolve(VoicePolicy server, VoicePolicy world) {
        Objects.requireNonNull(server);
        Objects.requireNonNull(world);
        if (world != INHERIT) return world;
        return server == INHERIT ? NORMAL : server;
    }

    public boolean allowTransmit(boolean userMuted, boolean userDisabled) {
        return !userMuted && !userDisabled && (this == NORMAL || this == INHERIT);
    }

    public boolean allowReceive(boolean userDisabled) {
        return !userDisabled && this != DISABLED;
    }
}
