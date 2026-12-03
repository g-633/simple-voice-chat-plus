package io.github.g633.voicechatplus.integration;

import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.ClientSoundEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import io.github.g633.voicechatplus.core.ProfileSession;

import java.util.Objects;

/**
 * Experimental public-API audio boundary. Not registered by the game yet.
 * Native user settings are left untouched; native SVC enforces its own mute.
 */
public final class SvcAudioGate {
    private final ProfileSession session;

    public SvcAudioGate(ProfileSession session) {
        this.session = Objects.requireNonNull(session);
    }

    public void register(EventRegistration events) {
        events.registerEvent(ClientSoundEvent.class, this::outgoing);
        events.registerEvent(ClientReceiveSoundEvent.EntitySound.class, this::incoming);
        events.registerEvent(ClientReceiveSoundEvent.LocationalSound.class, this::incoming);
        events.registerEvent(ClientReceiveSoundEvent.StaticSound.class, this::incoming);
    }

    void outgoing(ClientSoundEvent event) {
        if (!session.state().allowTransmit(false, false)) {
            event.cancel();
        }
    }

    void incoming(ClientReceiveSoundEvent event) {
        if (!session.state().allowReceive(false)) {
            short[] audio = event.getRawAudio();
            if (audio != null && audio.length != 0) {
                event.setRawAudio(new short[audio.length]);
            }
        }
    }
}
