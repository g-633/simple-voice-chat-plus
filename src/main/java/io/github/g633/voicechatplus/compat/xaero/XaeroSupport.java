package io.github.g633.voicechatplus.compat.xaero;

import net.fabricmc.loader.api.FabricLoader;

/** Narrow compatibility contract: no Xaero class is loaded by this check. */
public final class XaeroSupport {
    private XaeroSupport() {}
    public static boolean supported() {
        return FabricLoader.getInstance().getModContainer("xaeroworldmap")
                .map(m -> m.getMetadata().getVersion().getFriendlyString().equals("1.47.2"))
                .orElse(false);
    }
}
