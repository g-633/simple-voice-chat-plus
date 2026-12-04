package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.core.DistanceGain;
import io.github.g633.voicechatplus.core.NativeDistanceCorrection;
import org.lwjgl.openal.AL;
import org.lwjgl.system.MemoryStack;

import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.AL11.AL_LINEAR_DISTANCE;
import static org.lwjgl.openal.EXTSourceDistanceModel.AL_SOURCE_DISTANCE_MODEL;

/** Reads the current SVC source on its own OpenAL context thread. No AL mutations. */
public final class OpenALDistanceAdapter {
    private OpenALDistanceAdapter() {}

    public static float adjust(DistanceGain.Mode mode, float gain, int source,
                               boolean positional, float expectedRange) {
        if (mode == null || mode == DistanceGain.Mode.NATIVE || !positional
                || !Float.isFinite(gain) || gain <= 0
                || !Float.isFinite(expectedRange) || expectedRange <= 0) return gain;
        var caps = AL.getCapabilities();
        if (!caps.OpenAL11 || !alIsSource(source)
                || alGetInteger(AL_DISTANCE_MODEL) != AL_LINEAR_DISTANCE
                || (caps.AL_EXT_source_distance_model && alIsEnabled(AL_SOURCE_DISTANCE_MODEL))
                || alGetSourcei(source, AL_SOURCE_RELATIVE) != AL_FALSE) return gain;
        float range = alGetSourcef(source, AL_MAX_DISTANCE);
        if (range != expectedRange) return gain;
        float reference = alGetSourcef(source, AL_REFERENCE_DISTANCE);
        float rolloff = alGetSourcef(source, AL_ROLLOFF_FACTOR);
        float minimum = alGetSourcef(source, AL_MIN_GAIN);
        if (reference != 0 || rolloff != 1 || minimum != 0) return gain;
        try (var stack = MemoryStack.stackPush()) {
            var a = stack.mallocFloat(3);
            var b = stack.mallocFloat(3);
            alGetSourcefv(source, AL_POSITION, a);
            alGetListenerfv(AL_POSITION, b);
            double x = (double)a.get(0) - b.get(0);
            double y = (double)a.get(1) - b.get(1);
            double z = (double)a.get(2) - b.get(2);
            return NativeDistanceCorrection.adjust(mode, gain, true, true, reference,
                    rolloff, range, minimum, Math.sqrt(x*x+y*y+z*z));
        }
    }
}
