package io.github.g633.voicechatplus.integration;

import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.ClientSoundEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import io.github.g633.voicechatplus.core.ProfileSession;

import java.util.Objects;

/**
 * Experimental public-API audio boundary; policy snapshot is read once per event.
 * Native user settings are left untouched; native SVC enforces its own mute.
 */
public final class SvcAudioGate {
    private final ProfileSession session;

    public SvcAudioGate(ProfileSession session) {
        this.session = Objects.requireNonNull(session);
    }

    public void register(EventRegistration events) {
        // Cancel before ordinary listeners can create local sidetone/echo.
        events.registerEvent(ClientSoundEvent.class, this::outgoing, Integer.MAX_VALUE);
        events.registerEvent(ClientReceiveSoundEvent.EntitySound.class, this::incoming);
        events.registerEvent(ClientReceiveSoundEvent.LocationalSound.class, this::incoming);
        events.registerEvent(ClientReceiveSoundEvent.StaticSound.class, this::incoming);
    }

    void outgoing(ClientSoundEvent event) {
        if (!session.state().passOutgoing()) {
            event.cancel();
        }
    }

    void incoming(ClientReceiveSoundEvent event) {
        if (!session.state().passIncoming()) {
            short[] audio = event.getRawAudio();
            if (audio != null && audio.length != 0) {
                event.setRawAudio(new short[audio.length]);
            }
        }
    }
}
