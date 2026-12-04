package voiceplus.qa;

import io.github.g633.voicechatplus.core.*;
import io.github.g633.voicechatplus.gui.*;
import io.github.g633.voicechatplus.integration.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import de.maxhenkel.voicechat.gui.VoiceChatScreen;
import java.util.*;

public final class Probe implements ClientModInitializer {
    int stage,delay,checks;
    Screen parent;
    final String server="example.invalid:25565";
    final String prefix="voicechatplus.settings.";
    void check(boolean yes,String label) {
        if(!yes) throw new AssertionError(label);
        checks++;
        System.out.println("CONTEXT_UI_CHECK="+label);
    }
    List<Button> buttons(Screen screen) {
        return screen.children().stream().filter(Button.class::isInstance).map(Button.class::cast).toList();
    }
    Button button(Screen screen,String key) {
        String label=Component.translatable(prefix+key).getString();
        return buttons(screen).stream().filter(b->b.getMessage().getString().equals(label))
                .findFirst().orElseThrow(()->new AssertionError("Missing "+key));
    }
    void press(Button b) {
        check(b.active,"active "+b.getMessage().getString());
        b.onPress(new KeyEvent(0,0,0));
    }
    Button hub(Screen screen) {
        String label=Component.translatable(prefix+"group.hub").getString();
        return buttons(screen).stream().filter(b->b.getMessage().getString().contains(" · "+label+" · "))
            .findFirst().orElseThrow(()->new AssertionError("Missing hub row"));
    }
    void mode(Screen screen,VoicePolicy value) {
        var c=screen.children().stream().filter(CycleButton.class::isInstance).map(CycleButton.class::cast).findFirst().orElseThrow();
        c.setValue(value);
        press(button(screen,"save"));
    }
    void bounds(Screen screen) {
        for(var child:screen.children()) if(child instanceof AbstractWidget w) {
            check(w.getX()>=0 && w.getY()>=0 && w.getX()+w.getWidth()<=screen.width &&
                    w.getY()+w.getHeight()<=screen.height,"widget in bounds");
        }
    }
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(stage<0 || !client.isGameLoadFinished() || client.gui.overlay()!=null || ++delay<5) return;
            delay=0;
            try { run(client); } catch(Throwable t) {
                stage=-1;
                System.out.println("CONTEXT_UI=FAIL");
                t.printStackTrace();
            }
        });
    }
    void run(Minecraft client) throws Exception {
        var screen=client.gui.screen();
        var store=new ProfileStore(FabricLoader.getInstance().getConfigDir().resolve("voicechatplus").resolve("profiles"));
        switch(stage++) {
            case 0 -> {
                parent=screen;
                check(parent!=null,"startup");
                check(BackendEvidenceAdapter.configuredGroups().get(server).size()==5,"five registry groups");
                client.gui.setScreen(new VoiceChatPlusModMenu().getModConfigScreenFactory().create(parent));
            }
            case 1 -> {
                check(screen instanceof ProfileScreen,"quick settings");
                check(screen.children().stream().noneMatch(EditBox.class::isInstance),"no technical input fields");
                check(!button(screen,"save").active,"no current server save disabled");
                bounds(screen);
                press(button(screen,"saved_profiles"));
            }
            case 2 -> {
                check(screen.getClass().getSimpleName().equals("SavedProfilesScreen"),"saved/world list");
                bounds(screen);
                press(hub(screen));
            }
            case 3 -> {
                check(screen instanceof ProfileScreen,"fixed group editor");
                mode(screen,VoicePolicy.MIC_MUTED);
                check(ProfileEditor.get(store.load(),server,"group:hub")==VoicePolicy.MIC_MUTED,"group mute persisted");
                press(button(screen,"done"));
            }
            case 4 -> {
                check(hub(screen).getMessage().getString().contains(Component.translatable(prefix+"policy.mic_muted").getString()),"saved mode visible");
                press(hub(screen));
            }
            case 5 -> {
                mode(screen,VoicePolicy.INHERIT);
                check(store.load().servers().isEmpty(),"group rule removed");
                press(button(screen,"done"));
            }
            case 6 -> { press(button(screen,"done")); }
            case 7 -> { press(button(screen,"advanced")); }
            case 8 -> {
                check(screen instanceof AdvancedProfileScreen,"advanced editor");
                check(screen.children().stream().filter(EditBox.class::isInstance).count()==2,"technical fields retained");
                press(button(screen,"done"));
            }
            case 9 -> { press(button(screen,"distance_open")); }
            case 10 -> {
                check(screen instanceof DistanceScreen,"distance entry");
                check(DistanceRuntime.physicsPresent(),"SPR loaded");
                check(SoftwareDistanceAdapter.getMode()==DistanceGain.Mode.NATIVE,"safe fallback");
                screen.onClose();
            }
            case 11 -> { press(button(screen,"done")); }
            case 12 -> {
                check(screen==parent,"parent restored");
                client.gui.setScreen(new VoiceChatScreen());
            }
            case 13 -> { press(button(screen,"open")); }
            case 14 -> {
                check(screen instanceof ProfileScreen,"SVC menu entry");
                press(button(screen,"done"));
            }
            case 15 -> {
                check(client.gui.screen() instanceof VoiceChatScreen,"SVC menu restored");
                System.out.println("CONTEXT_UI=PASS checks="+checks);
                stage=-1;
            }
        }
    }
}
