package voiceplus.qa.worldidui;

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
    private int stage,delay,checks;
    private Screen parent;
    private final String server="example.invalid:25565";
    private final String group="group:mp-group", child="group:mp-group/mp1", sibling="group:mp-group/mp2";
    private final String prefix="voicechatplus.settings.";
    private void check(boolean yes,String label) {
        if(!yes) throw new AssertionError(label);
        checks++;
        System.out.println("WORLD_ID_UI_CHECK="+label);
    }
    private String tr(String key) { return Component.translatable(prefix+key).getString(); }
    private List<Button> buttons(Screen screen) {
        return screen.children().stream().filter(Button.class::isInstance).map(Button.class::cast).toList();
    }
    private Button button(Screen screen,String key) {
        return buttons(screen).stream().filter(b->b.getMessage().getString().equals(tr(key)))
                .findFirst().orElseThrow(()->new AssertionError("Missing "+key));
    }
    private void press(Button b) {
        check(b.active,"active button "+b.getMessage().getString());
        b.onPress(new KeyEvent(0,0,0));
    }
    private Button row(Screen screen,String key) {
        for(int i=0;i<20 && button(screen,"previous").active;i++) press(button(screen,"previous"));
        for(int i=0;i<20;i++) {
            var item=buttons(screen).stream().filter(b->b.getMessage().getString().contains(" · "+tr(key)+" · ")).findFirst();
            if(item.isPresent()) return item.get();
            if(!button(screen,"next").active) break;
            press(button(screen,"next"));
        }
        throw new AssertionError("Missing row "+key);
    }
    private void mode(Screen screen,VoicePolicy value) {
        var c=screen.children().stream().filter(CycleButton.class::isInstance).map(CycleButton.class::cast).findFirst().orElseThrow();
        c.setValue(value);
        press(button(screen,"save"));
    }
    private void bounds(Screen screen) {
        for(var element:screen.children()) if(element instanceof AbstractWidget w) {
            check(w.getX()>=0 && w.getY()>=0 && w.getX()+w.getWidth()<=screen.width &&
                    w.getY()+w.getHeight()<=screen.height,"widget in bounds");
        }
    }
    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(stage<0 || !client.isGameLoadFinished() || client.gui.overlay()!=null || ++delay<5) return;
            delay=0;
            try { run(client); } catch(Throwable t) {
                stage=-1;
                System.out.println("WORLD_ID_UI=FAIL");
                t.printStackTrace();
            }
        });
    }
    private void run(Minecraft client) throws Exception {
        var screen=client.gui.screen();
        var store=new ProfileStore(FabricLoader.getInstance().getConfigDir().resolve("voicechatplus").resolve("profiles"));
        switch(stage++) {
            case 0 -> {
                parent=screen;
                check(parent!=null,"startup");
                var known=BackendEvidenceAdapter.configuredGroups().get(server);
                check(known!=null && known.size()==10 && known.contains("group:semantic-only"),"merged registry choices");
                check(BackendEvidenceAdapter.currentGroup(client)==null,"no active world");
                check(FabricLoader.getInstance().isModLoaded("xaeroworldmap")==Boolean.getBoolean("voiceplus.qa.xaero"),"optional Xaero state");
                String[] names=System.getProperty("voiceplus.qa.lang").equals("ru_ru")
                    ? new String[]{"МР1","МР2","МП1","МП2"} : new String[]{"MR1","MR2","MP1","MP2"};
                for(int i=0;i<4;i++) check(names[i].equals(tr(new String[]{"group.mr1","group.mr2","group.mp1","group.mp2"}[i])),"localized child label "+i);
                client.gui.setScreen(new VoiceChatPlusModMenu().getModConfigScreenFactory().create(parent));
            }
            case 1 -> {
                check(screen instanceof ProfileScreen,"quick settings");
                check(!button(screen,"save").active,"offline save disabled");
                bounds(screen);
                press(button(screen,"saved_profiles"));
            }
            case 2 -> {
                check(screen.getClass().getSimpleName().equals("SavedProfilesScreen"),"saved/world list");
                bounds(screen);
                for(String key:List.of("group.mr1","group.mr2","group.mp1","group.mp2","group.hub","group.tz","group.mf","group.mr","group.mp"))
                    check(row(screen,key)!=null,"selectable "+key);
                press(row(screen,"group.mp"));
            }
            case 3 -> {
                mode(screen,VoicePolicy.MIC_MUTED);
                check(ProfileEditor.get(store.load(),server,group)==VoicePolicy.MIC_MUTED,"parent persisted");
                press(button(screen,"done"));
            }
            case 4 -> { press(row(screen,"group.mp1")); }
            case 5 -> {
                mode(screen,VoicePolicy.NORMAL);
                var profiles=store.load();
                check(ProfileEditor.get(profiles,server,child)==VoicePolicy.NORMAL,"child persisted");
                check(profiles.resolveContext(server,"minecraft:overworld",child)==VoicePolicy.NORMAL,"individual override");
                check(profiles.resolveContext(server,"minecraft:overworld",sibling)==VoicePolicy.MIC_MUTED,"sibling inherits");
                check(profiles.resolveContext(server,"minecraft:overworld",group)==VoicePolicy.MIC_MUTED,"coarse conservative");
                bounds(screen);
                press(button(screen,"done"));
            }
            case 6 -> { press(row(screen,"group.mp1")); }
            case 7 -> {
                mode(screen,VoicePolicy.INHERIT);
                var profiles=store.load();
                check(ProfileEditor.get(profiles,server,child)==VoicePolicy.INHERIT,"child removed");
                check(profiles.resolveContext(server,"minecraft:overworld",child)==VoicePolicy.MIC_MUTED,"parent retained");
                press(button(screen,"done"));
            }
            case 8 -> { press(row(screen,"group.mp")); }
            case 9 -> {
                mode(screen,VoicePolicy.INHERIT);
                check(store.load().servers().isEmpty(),"parent removed");
                press(button(screen,"done"));
            }
            case 10 -> { press(button(screen,"done")); }
            case 11 -> { press(button(screen,"advanced")); }
            case 12 -> {
                check(screen instanceof AdvancedProfileScreen,"advanced editor");
                var fields=screen.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).toList();
                check(fields.size()==2,"two technical fields");
                fields.get(0).setValue(server);
                fields.get(1).setValue(child+"/extra");
                check(!button(screen,"save").active,"malformed child rejected");
                fields.get(1).setValue(child);
                check(button(screen,"save").active,"valid child accepted");
                mode(screen,VoicePolicy.DISABLED);
                check(ProfileEditor.get(store.load(),server,child)==VoicePolicy.DISABLED,"advanced child saved");
                mode(screen,VoicePolicy.INHERIT);
                check(store.load().servers().isEmpty(),"advanced child removed");
                bounds(screen);
                press(button(screen,"done"));
            }
            case 13 -> { press(button(screen,"done")); }
            case 14 -> {
                check(screen==parent,"parent restored");
                client.gui.setScreen(new VoiceChatScreen());
            }
            case 15 -> { press(button(screen,"open")); }
            case 16 -> {
                check(screen instanceof ProfileScreen,"SVC menu entry");
                press(button(screen,"done"));
            }
            case 17 -> {
                check(client.gui.screen() instanceof VoiceChatScreen,"SVC menu restored");
                System.out.println("WORLD_ID_UI=PASS checks="+checks);
                stage=-1;
            }
        }
    }
}
