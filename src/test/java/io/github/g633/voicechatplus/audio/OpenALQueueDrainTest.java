package io.github.g633.voicechatplus.audio;

import io.github.g633.voicechatplus.integration.OpenALQueueDrain;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC;
import java.nio.ByteBuffer;
import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.ALC10.*;
import static org.lwjgl.openal.SOFTLoopback.*;

public final class OpenALQueueDrainTest {
    private static int checks;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Queue drain check " + (checks + 1));
        checks++;
    }
    private static double rms(long device) {
        float[] out = new float[4096];
        alcRenderSamplesSOFT(device, out, out.length);
        alcRenderSamplesSOFT(device, out, out.length);
        double sum = 0;
        for (float v : out) sum += v*v;
        return Math.sqrt(sum/out.length);
    }
    public static void main(String[] args) {
        ALC.createCapabilities(0);
        long device = alcLoopbackOpenDeviceSOFT((ByteBuffer)null);
        check(device != 0);
        long context = 0;
        try {
            var caps = ALC.createCapabilities(device);
            context = alcCreateContext(device, new int[]{ALC_FORMAT_CHANNELS_SOFT, ALC_MONO_SOFT,
                    ALC_FORMAT_TYPE_SOFT, ALC_FLOAT_SOFT, ALC_FREQUENCY, 48000, 0});
            check(context != 0 && alcMakeContextCurrent(context));
            AL.createCapabilities(caps);
            int source = alGenSources(), other = alGenSources();
            int[] buffers = new int[2];
            alGenBuffers(buffers);
            try {
                short[] pcm = new short[48000];
                for (int i=0; i<pcm.length; i++) pcm[i]=(short)(1000*Math.sin(2*Math.PI*750*i/48000));
                for (int b : buffers) alBufferData(b, AL_FORMAT_MONO16, pcm, 48000);
                alSourcei(source, AL_SOURCE_RELATIVE, AL_TRUE);
                alSourcei(other, AL_SOURCE_RELATIVE, AL_TRUE);
                alSourceQueueBuffers(source, buffers);
                alSourcePlay(source);
                check(rms(device) > .005);
                check(OpenALQueueDrain.drain(source));
                check(alGetError() == AL_NO_ERROR);
                check(alGetSourcei(source, AL_BUFFERS_QUEUED) == 0);
                check(rms(device) < .000001);
                check(OpenALQueueDrain.drain(source));
                alSourceQueueBuffers(source, buffers);
                alSourcePlay(source);
                check(rms(device) > .005);
                check(OpenALQueueDrain.drain(source));
                alSourceQueueBuffers(other, buffers[0]);
                alSourcePlay(other);
                check(rms(device) > .005);
                check(OpenALQueueDrain.drain(source));
                check(alGetSourcei(other, AL_BUFFERS_QUEUED) == 1);
                check(rms(device) > .005);
                check(OpenALQueueDrain.drain(other));
                check(rms(device) < .000001);
                alSourceQueueBuffers(source, buffers);
                check(OpenALQueueDrain.drain(source));
                check(alGetError() == AL_NO_ERROR);
                check(alGetSourcei(source, AL_BUFFERS_QUEUED) == 0);
                check(alIsBuffer(buffers[0]) && alIsBuffer(buffers[1]));
                System.out.println("OPENAL_QUEUE_DRAIN_TESTS=PASS checks=" + checks);
            } finally {
                alDeleteSources(source);
                alDeleteSources(other);
                alDeleteBuffers(buffers);
            }
        } finally {
            if (context != 0) { alcMakeContextCurrent(0); alcDestroyContext(context); }
            alcCloseDevice(device);
        }
    }
}
