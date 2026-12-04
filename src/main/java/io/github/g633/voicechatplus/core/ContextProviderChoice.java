package io.github.g633.voicechatplus.core;

import static io.github.g633.voicechatplus.core.BackendContextClassifier.*;

/** On an explicitly configured supported endpoint, never downgrade an ID policy to TAB. */
public final class ContextProviderChoice {
    private ContextProviderChoice() {}
    public static Result select(boolean expectId,Result id,Result tab) {
        return expectId ? id : tab;
    }

    /** A coarse TAB group can corroborate its child but never identify that child. */
    public static boolean contradictory(String mappedIdGroup,String freshTabGroup) {
        if (mappedIdGroup == null || freshTabGroup == null) return false;
        return !mappedIdGroup.equals(freshTabGroup) &&
                !freshTabGroup.equals(VoiceProfiles.parentGroup(mappedIdGroup));
    }
}
