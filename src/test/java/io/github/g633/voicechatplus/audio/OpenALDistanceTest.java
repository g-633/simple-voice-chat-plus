package io.github.g633.voicechatplus.audio;

import io.github.g633.voicechatplus.core.DistanceGain;
import io.github.g633.voicechatplus.core.NativeDistanceCorrection;
import io.github.g633.voicechatplus.integration.OpenALDistanceAdapter;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC;
import java.nio.ByteBuffer;
import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.AL11.AL_LINEAR_DISTANCE;
import static org.lwjgl.openal.ALC10.*;
import static org.lwjgl.openal.SOFTLoopback.*;

/** Isolated synthetic OpenAL loopback; no device output, game or microphone. */
public final class OpenALDistanceTest {
    private static final int RATE = 48000;
    private static int checks;
    private static void near(double actual, double expected, double tolerance) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance)
            throw new AssertionError("Check " + (checks + 1) + ": actual=" + actual + " expected=" + expected);
        checks++;
    }

    private static void noError() {
        int error = alGetError();
        if (error != AL_NO_ERROR) throw new AssertionError("OpenAL error: " + error);
        checks++;
    }

    private static double render(long device, int buffer, float distance, float gain,
                                 float reference, float maximum) {
        return render(device, buffer, distance, gain, reference, maximum, DistanceGain.Mode.NATIVE);
    }

    private static double render(long device, int buffer, float distance, float gain,
                                 float reference, float maximum, DistanceGain.Mode mode) {
        int source = alGenSources();
        try {
            alSourcei(source, AL_BUFFER, buffer);
            alSourcei(source, AL_LOOPING, AL_TRUE);
            alSourcei(source, AL_SOURCE_RELATIVE, AL_FALSE);
            alSourcef(source, AL_REFERENCE_DISTANCE, reference);
            alSourcef(source, AL_MAX_DISTANCE, 48);
            alSourcef(source, AL_ROLLOFF_FACTOR, 1);
            alSourcef(source, AL_MIN_GAIN, 0);
            alSourcef(source, AL_MAX_GAIN, maximum);
            alSource3f(source, AL_POSITION, 0, 0, -distance);
            float actual = OpenALDistanceAdapter.adjust(mode, gain, source, true, 48);
            float expected = NativeDistanceCorrection.adjust(mode, gain, true, true,
                    reference, 1, 48, 0, distance);
            near(actual, expected, .000001);
            near(alGetSourcef(source, AL_REFERENCE_DISTANCE), reference, 0);
            near(alGetSourcef(source, AL_MAX_DISTANCE), 48, 0);
            near(alGetSourcef(source, AL_ROLLOFF_FACTOR), 1, 0);
            near(alGetSourcef(source, AL_MAX_GAIN), maximum, 0);
            alSourcef(source, AL_GAIN, actual);
            alSourcePlay(source);
            noError();
            float[] output = new float[8192];
            alcRenderSamplesSOFT(device, output, output.length);
            alcRenderSamplesSOFT(device, output, output.length);
            double sum = 0;
            for (float sample : output) sum += sample * sample;
            noError();
            return Math.sqrt(sum / output.length);
        } finally {
            alSourceStop(source);
            alDeleteSources(source);
        }
    }

    public static void main(String[] args) {
        ALC.createCapabilities(0);
        long device = alcLoopbackOpenDeviceSOFT((ByteBuffer) null);
        if (device == 0) throw new AssertionError("Loopback device unavailable");
        long context = 0;
        try {
            var caps = ALC.createCapabilities(device);
            context = alcCreateContext(device, new int[]{
                    ALC_FORMAT_CHANNELS_SOFT, ALC_MONO_SOFT,
                    ALC_FORMAT_TYPE_SOFT, ALC_FLOAT_SOFT,
                    ALC_FREQUENCY, RATE, 0});
            if (context == 0 || !alcMakeContextCurrent(context))
                throw new AssertionError("Loopback context unavailable");
            AL.createCapabilities(caps);
            alDistanceModel(AL_LINEAR_DISTANCE);
            alListener3f(AL_POSITION, 0, 0, 0);
            alListenerf(AL_GAIN, 1);
            int buffer = alGenBuffers();
            try {
                short[] pcm = new short[RATE];
                for (int i = 0; i < pcm.length; i++)
                    pcm[i] = (short)(1000 * Math.sin(2 * Math.PI * 750 * i / RATE));
                alBufferData(buffer, AL_FORMAT_MONO16, pcm, RATE);
                double baseline = render(device, buffer, 0, 1, 0, 1);
                if (baseline <= 0.001) throw new AssertionError("Silent reference signal");
                for (float d : new float[]{0, 12, 24, 36, 47, 48, 60}) {
                    double nativeFactor = Math.max(0, 1 - d / 48.0);
                    near(render(device, buffer, d, 1, 0, 1) / baseline, nativeFactor, .012);
                    for (var mode : DistanceGain.Mode.values()) {
                        double target = DistanceGain.target(mode, d, 48, nativeFactor);
                        for (float base : new float[]{0, .25f, 1, 4}) {
                            near(render(device, buffer, d, base, 0, 1, mode) / baseline,
                                    Math.min(1, base * target), .018);
                        }
                    }
                }
                var mode = DistanceGain.Mode.COMFORT;
                near(NativeDistanceCorrection.adjust(mode, 1, false, true, 0, 1, 48, 0, 24), 1, 0);
                near(NativeDistanceCorrection.adjust(mode, 1, true, false, 0, 1, 48, 0, 24), 1, 0);
                near(NativeDistanceCorrection.adjust(mode, 1, true, true, 1, 1, 48, 0, 24), 1, 0);
                near(NativeDistanceCorrection.adjust(mode, 1, true, true, 0, .5f, 48, 0, 24), 1, 0);
                near(NativeDistanceCorrection.adjust(mode, 1, true, true, 0, 1, 48, .1f, 24), 1, 0);
                near(render(device, buffer, 24, 1, 1, 1, mode),
                        render(device, buffer, 24, 1, 1, 1), .00001);
                near(render(device, buffer, 24, 4, 0, .5f, mode) / baseline, .5, .018);
                near(alGetInteger(AL_DISTANCE_MODEL), AL_LINEAR_DISTANCE, 0);
                System.out.println("OPENAL_LOOPBACK_TESTS=PASS checks=" + checks);
            } finally { alDeleteBuffers(buffer); }
        } finally {
            if (context != 0) {
                alcMakeContextCurrent(0);
                alcDestroyContext(context);
            }
            alcCloseDevice(device);
        }
    }
}
