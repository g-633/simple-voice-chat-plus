package io.github.g633.voicechatplus.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** Native Minecraft Controls binding; physical keyboard state avoids sneak-key conflicts. */
public final class VolumeControls {
    private static KeyMapping modifier;

    private VolumeControls() {}

    public static void register() {
        modifier = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.voicechatplus.volume_modifier", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_LSHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("voicechatplus", "controls"))));
    }

    public static boolean held() {
        var mapping = modifier;
        if (mapping == null || mapping.isUnbound()) return false;
        var key = KeyMappingHelper.getBoundKeyOf(mapping);
        if (key.getType() == InputConstants.Type.KEYBOARD) {
            if (InputConstants.isKeyDown(key.getValue())) return true;
            return mapping.isDefault() && InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
        }
        // Mouse bindings use the native key mapping state.
        return mapping.isDown();
    }
}
