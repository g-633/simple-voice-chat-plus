package io.github.g633.voicechatplus.core;

import static io.github.g633.voicechatplus.core.BackendContextClassifier.*;

/** On an explicitly configured supported endpoint, never downgrade an ID policy to TAB. */
public final class ContextProviderChoice {
    private ContextProviderChoice() {}
    public static Result select(boolean expectId,Result id,Result tab) {
        return select(expectId,false,id,tab,tab);
    }

    public static Result select(boolean expectId,boolean expectSemantic,Result id,Result semantic,Result legacy) {
        return expectId ? id : expectSemantic ? semantic : legacy;
    }

    /** A coarse TAB group can corroborate its child but never identify that child. */
    public static boolean contradictory(String mappedIdGroup,String freshTabGroup) {
        if (mappedIdGroup == null || freshTabGroup == null) return false;
        return !mappedIdGroup.equals(freshTabGroup) &&
                !freshTabGroup.equals(VoiceProfiles.parentGroup(mappedIdGroup)) &&
                !mappedIdGroup.equals(VoiceProfiles.parentGroup(freshTabGroup));
    }
}
