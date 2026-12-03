package io.github.g633.voicechatplus.integration;

import de.maxhenkel.voicechat.api.events.*;
import de.maxhenkel.voicechat.plugins.EventBuilder;
import de.maxhenkel.voicechat.plugins.impl.events.ClientSoundEventImpl;
import de.maxhenkel.voicechat.plugins.impl.events.ClientReceiveSoundEventImpl.*;
import io.github.g633.voicechatplus.core.*;

import java.util.*;
import java.util.function.Consumer;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class SvcAudioGateTest {
    private static int checks;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("SVC gate check " + (checks + 1));
        checks++;
    }

    private static final class Registry implements EventRegistration {
        private final Map<Class<?>, Consumer<?>> handlers = new HashMap<>();

        @Override public <T extends Event> void registerEvent(Class<T> type, Consumer<T> handler, int priority) {
            if (handlers.putIfAbsent(type, handler) != null) throw new AssertionError("Duplicate handler");
        }

        @SuppressWarnings("unchecked")
        <T extends Event> void emit(Class<T> type, T event) {
            ((Consumer<T>) Objects.requireNonNull(handlers.get(type))).accept(event);
        }
    }

    private static <T extends ClientReceiveSoundEvent> void received(
            Registry registry, Class<T> type, T event, short[] original, boolean allowed) {
        check(!event.isCancellable());
        registry.emit(type, event);
        short[] actual = event.getRawAudio();
        check(actual.length == original.length);
        check(original[0] == 1234);
        if (allowed) {
            check(actual == original);
        } else {
            check(actual != original);
            for (short sample : actual) if (sample != 0) throw new AssertionError("Audible sample");
            checks++;
        }
    }

    private static void verify(Registry registry, boolean send, boolean receive) {
        short[] pcm = new short[960];
        Arrays.fill(pcm, (short) 1234);
        UUID id = UUID.randomUUID();
        var out = new ClientSoundEventImpl(pcm, false);
        check(out.isCancellable());
        registry.emit(ClientSoundEvent.class, out);
        check(out.isCancelled() != send);
        check(out.getRawAudio() == pcm);
        received(registry, ClientReceiveSoundEvent.EntitySound.class,
            new EntitySoundImpl(id, id, pcm, false, 48), pcm, receive);
        received(registry, ClientReceiveSoundEvent.LocationalSound.class,
            new LocationalSoundImpl(id, pcm, null, 48), pcm, receive);
        received(registry, ClientReceiveSoundEvent.StaticSound.class,
            new StaticSoundImpl(id, pcm), pcm, receive);
        var empty = new StaticSoundImpl(id, new short[0]);
        registry.emit(ClientReceiveSoundEvent.StaticSound.class, empty);
        check(empty.getRawAudio().length == 0);
    }

    @SuppressWarnings("unchecked")
    private static void verifyPriority() {
        var empty = new VoiceProfiles(Map.of());
        var session = new ProfileSession(empty);
        var tracker = new ContextTracker(empty, session);
        var connection = new Object();
        tracker.join(connection, "test");
        tracker.dimension(connection, "minecraft:overworld");
        var builder = EventBuilder.create();
        var called = new java.util.concurrent.atomic.AtomicInteger();
        // Simulate ordinary SPR-like local playback listener registered first.
        builder.addEvent(ClientSoundEvent.class, e -> called.incrementAndGet(), 0);
        new SvcAudioGate(session).register(builder::addEvent);
        var listeners = builder.build().get(ClientSoundEvent.class);
        check(listeners.size() == 2);
        for (var policy : List.of(NORMAL, MIC_MUTED, DISABLED, NORMAL)) {
            tracker.applySaved(ProfileEditor.update(empty, "test", null, policy));
            int before = called.get();
            var event = new ClientSoundEventImpl(new short[960], false);
            for (var listener : listeners) {
                ((Consumer<ClientSoundEvent>) listener).accept(event);
                if (event.isCancelled()) break;
            }
            check(event.isCancelled() == (policy != NORMAL));
            check(called.get() == before + (policy == NORMAL ? 1 : 0));
        }
    }

    public static void main(String[] args) {
        var session = new ProfileSession(new VoiceProfiles(Map.of("test",
            new VoiceProfiles.ServerProfile(NORMAL, Map.of("hub", MIC_MUTED, "off", DISABLED)))));
        var registry = new Registry();
        new SvcAudioGate(session).register(registry);
        check(registry.handlers.size() == 4);
        verify(registry, false, false);
        long gen = session.connect("test");
        verify(registry, false, false);
        session.world(gen, "city");
        verify(registry, true, true);
        session.world(gen, "hub");
        verify(registry, false, true);
        session.world(gen, "off");
        verify(registry, false, false);
        session.disconnect(gen);
        verify(registry, false, false);
        var empty = new VoiceProfiles(Map.of());
        var live = new ProfileSession(empty);
        var tracker = new ContextTracker(empty, live);
        var liveRegistry = new Registry();
        new SvcAudioGate(live).register(liveRegistry);
        verify(liveRegistry, true, true);
        Object token = new Object();
        tracker.join(token, "example.invalid:25565");
        tracker.dimension(token, "minecraft:overworld");
        var rule = ProfileEditor.update(empty, "example.invalid:25565",
                "dimension:minecraft:overworld", MIC_MUTED);
        tracker.applySaved(rule);
        verify(liveRegistry, false, true);
        tracker.applySaved(ProfileEditor.update(rule, "example.invalid:25565",
                "dimension:minecraft:overworld", DISABLED));
        verify(liveRegistry, false, false);
        tracker.applySaved(empty);
        verify(liveRegistry, true, true);
        verifyPriority();
        System.out.println("SVC_GATE_TESTS=PASS checks=" + checks);
    }
}
