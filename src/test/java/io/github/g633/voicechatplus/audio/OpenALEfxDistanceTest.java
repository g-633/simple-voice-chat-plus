package io.github.g633.voicechatplus.audio;

import io.github.g633.voicechatplus.core.DistanceGain;
import io.github.g633.voicechatplus.integration.OpenALDistanceAdapter;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC;
import java.nio.ByteBuffer;
import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.AL11.*;
import static org.lwjgl.openal.ALC10.*;
import static org.lwjgl.openal.SOFTLoopback.*;
import static org.lwjgl.openal.EXTEfx.*;

/** Synthetic EFX test: fresh context per measurement, no hardware output. */
public final class OpenALEfxDistanceTest {
    private static int checks;
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        checks++;
    }
    private static void near(double actual, double expected, double tolerance, String label) {
        check(Double.isFinite(actual) && Math.abs(actual-expected)<=tolerance,
            label+" actual="+actual+" expected="+expected);
    }
    private static double rms(long device,int frames) {
        float[] out=new float[frames];
        alcRenderSamplesSOFT(device,out,frames);
        double energy=0;
        for(float value:out) energy+=value*value;
        return Math.sqrt(energy/frames);
    }
    private record Measurement(double signal,double tail) {}
    private static Measurement measure(DistanceGain.Mode mode, boolean wet) {
        long device=alcLoopbackOpenDeviceSOFT((ByteBuffer)null);
        check(device!=0,"loopback device");
        long context=0;
        try {
            var caps=ALC.createCapabilities(device);
            check(caps.ALC_EXT_EFX,"EFX supported");
            context=alcCreateContext(device,new int[]{
                ALC_FORMAT_CHANNELS_SOFT,ALC_MONO_SOFT,ALC_FORMAT_TYPE_SOFT,ALC_FLOAT_SOFT,
                ALC_FREQUENCY,48000,ALC_MAX_AUXILIARY_SENDS,1,0});
            check(context!=0&&alcMakeContextCurrent(context),"context");
            AL.createCapabilities(caps);
            alDistanceModel(AL_LINEAR_DISTANCE);
            alListener3f(AL_POSITION,0,0,0);
            int buffer=alGenBuffers(), source=alGenSources();
            int direct=alGenFilters(), send=alGenFilters(), effect=alGenEffects(), slot=alGenAuxiliaryEffectSlots();
            try {
                short[] pcm=new short[48000];
                for(int i=0;i<pcm.length;i++)
                    pcm[i]=(short)(1200*Math.sin(2*Math.PI*750*i/48000)+1200*Math.sin(2*Math.PI*6000*i/48000));
                alBufferData(buffer,AL_FORMAT_MONO16,pcm,48000);
                alSourcei(source,AL_BUFFER,buffer);
                alSourcei(source,AL_LOOPING,AL_TRUE);
                alSource3f(source,AL_POSITION,0,0,-24);
                alSourcef(source,AL_REFERENCE_DISTANCE,0);
                alSourcef(source,AL_MAX_DISTANCE,48);
                alSourcef(source,AL_ROLLOFF_FACTOR,1);
                alSourcef(source,AL_MIN_GAIN,0);
                alSourcef(source,AL_MAX_GAIN,1);
                alFilteri(direct,AL_FILTER_TYPE,AL_FILTER_LOWPASS);
                alFilterf(direct,AL_LOWPASS_GAIN,wet?0f:.4f);
                alFilterf(direct,AL_LOWPASS_GAINHF,.2f);
                alSourcei(source,AL_DIRECT_FILTER,direct);
                alFilteri(send,AL_FILTER_TYPE,AL_FILTER_LOWPASS);
                alFilterf(send,AL_LOWPASS_GAIN,.6f);
                alFilterf(send,AL_LOWPASS_GAINHF,.3f);
                alEffecti(effect,AL_EFFECT_TYPE,AL_EFFECT_REVERB);
                alEffectf(effect,AL_REVERB_DECAY_TIME,1.5f);
                alAuxiliaryEffectSloti(slot,AL_EFFECTSLOT_EFFECT,effect);
                if(wet) alSource3i(source,AL_AUXILIARY_SEND_FILTER,slot,0,send);
                check(alGetError()==AL_NO_ERROR,"EFX setup");
                float gain=OpenALDistanceAdapter.adjust(mode,.25f,source,true,48);
                near(alGetFilterf(direct,AL_LOWPASS_GAIN),wet?0:.4,.000001,"direct gain unchanged");
                near(alGetFilterf(direct,AL_LOWPASS_GAINHF),.2,.000001,"direct HF unchanged");
                near(alGetFilterf(send,AL_LOWPASS_GAIN),.6,.000001,"send gain unchanged");
                near(alGetFilterf(send,AL_LOWPASS_GAINHF),.3,.000001,"send HF unchanged");
                near(alGetEffectf(effect,AL_REVERB_DECAY_TIME),1.5,.000001,"decay unchanged");
                alSourcef(source,AL_GAIN,gain);
                alSourcePlay(source);
                rms(device,96000);
                double signal=rms(device,48000);
                alSourceStop(source);
                double tail=rms(device,4800);
                check(alGetError()==AL_NO_ERROR,"render no AL error");
                check(signal>1e-6,"nonzero signal");
                return new Measurement(signal,tail);
            } finally {
                alDeleteSources(source); alDeleteBuffers(buffer);
                alDeleteAuxiliaryEffectSlots(slot); alDeleteEffects(effect);
                alDeleteFilters(direct); alDeleteFilters(send);
            }
        } finally {
            if(context!=0){alcMakeContextCurrent(0);alcDestroyContext(context);}
            alcCloseDevice(device);
        }
    }
    public static void main(String[] args) {
        ALC.createCapabilities(0);
        for(boolean wet:new boolean[]{false,true}) {
            var nativeResult=measure(DistanceGain.Mode.NATIVE,wet);
            for(var mode:DistanceGain.Mode.values()){
                var result=measure(mode,wet);
                double expected=DistanceGain.target(mode,24,48,.5)/.5;
                near(result.signal()/nativeResult.signal(),expected,.035,"signal ratio "+mode+" wet="+wet);
                if(wet){
                    check(nativeResult.tail()>1e-6,"nonzero reverb tail");
                    near(result.tail()/nativeResult.tail(),expected,.06,"tail ratio "+mode);
                }
                System.out.printf("EFX mode=%s wet=%s signalRatio=%.5f tail=%.8f%n",mode,wet,result.signal()/nativeResult.signal(),result.tail());
            }
        }
        System.out.println("OPENAL_EFX_DISTANCE_TESTS=PASS checks="+checks);
    }
}
