package voiceplus.qa;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import de.maxhenkel.voicechat.gui.VoiceChatScreen;
import io.github.g633.voicechatplus.*;
import io.github.g633.voicechatplus.core.*;
import io.github.g633.voicechatplus.gui.*;
import io.github.g633.voicechatplus.integration.*;
import java.util.*;

public final class Probe implements ClientModInitializer {
    int stage, delay, checks;
    Screen parent;
    Object token = new Object();
    final String server = "example.invalid:25565";
    void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        checks++;
        System.out.println("VOICEPLUS_OPTIN_CHECK=" + label);
    }
    Button button(Screen screen, String key) {
        String label = Component.translatable(key).getString();
        return screen.children().stream().filter(Button.class::isInstance)
            .map(Button.class::cast).filter(b -> b.getMessage().getString().equals(label))
            .findFirst().orElseThrow(() -> new AssertionError("Missing button " + key));
    }
    void press(Screen screen, String key) {
        var b = button(screen, key);
        check(b.active, "active " + key);
        b.onPress(new KeyEvent(0,0,0));
    }
    void profile(Screen screen, VoicePolicy value) {
        var cycle = screen.children().stream().filter(CycleButton.class::isInstance)
            .map(CycleButton.class::cast).findFirst().orElseThrow();
        cycle.setValue(value);
        press(screen, "voicechatplus.settings.save");
    }
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (stage < 0 || !client.isGameLoadFinished() || client.gui.overlay()!=null) return;
            if (++delay < 5) return;
            delay=0;
            try {
                run(client);
            } catch (Throwable t) {
                stage=-1;
                System.out.println("VOICEPLUS_OPTIN=FAIL");
                t.printStackTrace();

            }
        });
    }
    void run(Minecraft client) throws Exception {
        var screen=client.gui.screen();
        var runtime=RuntimeState.instance();
        var dir=FabricLoader.getInstance().getConfigDir().resolve("voicechatplus");
        switch(stage++) {
            case 0 -> {
                parent=screen;
                check(screen != null, "startup screen ready: " + screen.getClass().getName());
                var factory=new VoiceChatPlusModMenu().getModConfigScreenFactory();
                client.gui.setScreen(factory.create(parent));
            }
            case 1 -> {
                check(screen instanceof ProfileScreen, "mod menu factory");
                press(screen,"voicechatplus.settings.advanced");
                screen=client.gui.screen();
                check(screen instanceof AdvancedProfileScreen,"advanced editor");
                var fields=screen.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).toList();
                check(fields.size()==2, "profile fields");
                check(!button(screen,"voicechatplus.settings.save").active, "invalid address disabled");
                fields.get(0).setValue(server);
                fields.get(1).setValue("minecraft:overworld");
                runtime.tracker().join(token,server);
                runtime.tracker().dimension(token,"minecraft:overworld");
                profile(screen,VoicePolicy.MIC_MUTED);
                check(!runtime.session().state().passOutgoing() && runtime.session().state().passIncoming(),"live mic mute");
                check(new ProfileStore(dir.resolve("profiles")).load().resolve(server,"dimension:minecraft:overworld")==VoicePolicy.MIC_MUTED,"profile persisted");
            }
            case 2 -> {
                profile(screen,VoicePolicy.DISABLED);
                check(!runtime.session().state().passIncoming(),"live voice disabled");
                profile(screen,VoicePolicy.INHERIT);
                check(runtime.session().state().passIncoming() && runtime.session().state().passOutgoing(),"live restore");
                runtime.tracker().disconnect(token);
                press(screen,"voicechatplus.settings.done");
                screen=client.gui.screen();
                check(screen instanceof ProfileScreen,"return to quick settings");
                press(screen,"voicechatplus.settings.distance_open");
            }
            case 3 -> {
                check(screen instanceof DistanceScreen,"distance screen");
                var cycle=screen.children().stream().filter(CycleButton.class::isInstance).map(CycleButton.class::cast).findFirst().orElseThrow();
                cycle.setValue(DistanceGain.Mode.COMFORT);
                press(screen,"voicechatplus.distance.save");
                check(DistanceRuntime.requested()==DistanceGain.Mode.COMFORT,"requested Comfort");
                check(DistanceRuntime.physicsPresent(),"SPR detected");
                check(SoftwareDistanceAdapter.getMode()==DistanceGain.Mode.NATIVE,"effective Native");
                check(new DistanceSettings(dir.resolve("distance")).load()==DistanceGain.Mode.COMFORT,"distance persisted");
                var toggles=screen.children().stream().filter(CycleButton.class::isInstance)
                    .map(CycleButton.class::cast).toList();
                check(toggles.size()==2,"experimental selector present");
                var toggle=toggles.get(1);
                check(toggle.active && Boolean.FALSE.equals(toggle.getValue()),"safe fallback default");
                toggle.setValue(true);
                press(screen,"voicechatplus.distance.save");
                check(DistanceRuntime.experimentalPhysics(),"opt-in selected");
                check(SoftwareDistanceAdapter.getMode()==DistanceGain.Mode.COMFORT,"Comfort active with opt-in");
                check(new DistanceSettings(dir.resolve("distance")).loadSelection().experimentalPhysics(),"opt-in persisted");
                toggle.setValue(false);
                press(screen,"voicechatplus.distance.save");
                check(!DistanceRuntime.experimentalPhysics(),"opt-in removed");
                check(SoftwareDistanceAdapter.getMode()==DistanceGain.Mode.NATIVE,"safe fallback restored");
                check(!new DistanceSettings(dir.resolve("distance")).loadSelection().experimentalPhysics(),"fallback persisted");
                press(screen,"voicechatplus.distance.done");
            }
            case 4 -> {
                check(screen instanceof ProfileScreen,"return to profiles");
                press(screen,"voicechatplus.settings.done");
            }
            case 5 -> {
                check(screen==parent,"return to parent");
                client.gui.setScreen(new VoiceChatScreen());
            }
            case 6 -> {
                check(screen instanceof VoiceChatScreen,"SVC screen");
                press(screen,"voicechatplus.settings.open");
            }
            case 7 -> {
                check(screen instanceof ProfileScreen,"SVC settings entry");
                press(screen,"voicechatplus.settings.done");
            }
            case 8 -> {
                check(screen instanceof VoiceChatScreen,"return to SVC");
                System.out.println("VOICEPLUS_OPTIN=PASS checks="+checks);
                stage=-1;

            }
        }
    }
}
