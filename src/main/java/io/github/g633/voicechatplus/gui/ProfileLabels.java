package io.github.g633.voicechatplus.gui;

import io.github.g633.voicechatplus.core.VoicePolicy;
import net.minecraft.network.chat.Component;
import java.util.Locale;

final class ProfileLabels {
    private ProfileLabels() {}

    static Component tr(String key, Object... args) {
        return Component.translatable("voicechatplus.settings." + key, args);
    }
    static Component mode(VoicePolicy policy) {
        return tr("policy." + policy.name().toLowerCase(Locale.ROOT));
    }
    static Component scope(String key) {
        if (key == null) return tr("scope.server");
        return switch (key) {
            case "dimension:minecraft:overworld" -> tr("scope.overworld");
            case "dimension:minecraft:the_nether" -> tr("scope.nether");
            case "dimension:minecraft:the_end" -> tr("scope.end");
            case "group:hub" -> tr("group.hub");
            case "group:mr-group" -> tr("group.mr");
            case "group:mp-group" -> tr("group.mp");
            case "group:tz" -> tr("group.tz");
            case "group:mf" -> tr("group.mf");
            default -> key.startsWith("group:") ? Component.literal(key.substring(6))
                    : key.startsWith("dimension:") ? Component.literal(key.substring(10))
                    : Component.literal(key);
        };
    }
    static String host(String endpoint) {
        return endpoint.endsWith(":25565") ? endpoint.substring(0,endpoint.length()-6) : endpoint;
    }
}
