package io.github.g633.voicechatplus.integration;

import static org.lwjgl.openal.AL10.*;

/** Runs in the owning source's context. Buffer IDs remain owned by SVC. */
public final class OpenALQueueDrain {
    private OpenALQueueDrain() {}

    public static boolean drain(int source) {
        if (!alIsSource(source)) return false;
        alSourceStop(source);
        alSourcei(source, AL_BUFFER, 0);
        return alGetSourcei(source, AL_BUFFERS_QUEUED) == 0;
    }
}
