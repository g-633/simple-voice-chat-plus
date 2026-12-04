package io.github.g633.voicechatplus.gui;

import io.github.g633.voicechatplus.core.*;
import io.github.g633.voicechatplus.integration.BackendEvidenceAdapter;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.util.*;
import static io.github.g633.voicechatplus.gui.ProfileLabels.*;

final class SavedProfilesScreen extends Screen {
    private final Screen parent;
    private int page, pages, left, top, formWidth;
    private Component status=tr("saved_hint");

    SavedProfilesScreen(Screen parent) {
        super(tr("saved_profiles"));
        this.parent=parent;
    }

    @Override protected void init() {
        formWidth=Math.min(328,width-12);
        left=(width-formWidth)/2;
        top=4;
        int rows=Math.max(1,(height-90)/24);
        List<ProfileScreen.Target> targets=new ArrayList<>();
        VoiceProfiles profiles;
        try {
            profiles=new ProfileStore(FabricLoader.getInstance().getConfigDir()
                    .resolve("voicechatplus").resolve("profiles")).load();
        } catch(IOException | RuntimeException e) {
            profiles=new VoiceProfiles(Map.of());
            status=tr("read_error");
        }
        final VoiceProfiles saved=profiles;
        var servers=new TreeSet<>(profiles.servers().keySet());
        var known=BackendEvidenceAdapter.configuredGroups();
        servers.addAll(known.keySet());
        for(String server:servers) {
            targets.add(new ProfileScreen.Target(server,null));
            var keys=new TreeSet<>(known.getOrDefault(server,Set.of()));
            var existing=profiles.servers().get(server);
            if(existing!=null) keys.addAll(existing.worlds().keySet());
            var parents=keys.stream().map(VoiceProfiles::parentGroup).filter(Objects::nonNull).toList();
            keys.addAll(parents);
            for(String key:keys) targets.add(new ProfileScreen.Target(server,key));
        }
        pages=Math.max(1,(targets.size()+rows-1)/rows);
        page=Math.min(page,pages-1);
        for(int i=page*rows;i<Math.min(targets.size(),(page+1)*rows);i++) {
            var target=targets.get(i);
            String label=host(target.server())+" · "+scope(target.key()).getString()+" · "+
                    mode(ProfileEditor.get(saved,target.server(),target.key())).getString();
            if(font.width(label)>formWidth-8) label=font.plainSubstrByWidth(label,formWidth-16)+"…";
            addRenderableWidget(Button.builder(Component.literal(label),b ->
                    minecraft.gui.setScreen(new ProfileScreen(this,target)))
                    .bounds(left,top+24+(i-page*rows)*24,formWidth,20).build());
        }
        if(targets.isEmpty() && status.equals(tr("saved_hint"))) status=tr("no_saved");
        int w=(formWidth-8)/3,y=height-26;
        var prev=addRenderableWidget(Button.builder(tr("previous"),b->{page--;rebuildWidgets();})
                .bounds(left,y,w,20).build());
        prev.active=page>0;
        var next=addRenderableWidget(Button.builder(tr("next"),b->{page++;rebuildWidgets();})
                .bounds(left+w+4,y,w,20).build());
        next.active=page+1<pages;
        addRenderableWidget(Button.builder(tr("done"),b->onClose())
                .bounds(left+2*(w+4),y,formWidth-2*(w+4),20).build());
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics,int x,int y,float delta) {
        super.extractRenderState(graphics,x,y,delta);
        graphics.centeredText(font,title,width/2,top+1,0xFFFFFFFF);
        graphics.centeredText(font,Component.literal((page+1)+" / "+pages),width/2,top+12,0xFFE0E0E0);
        String msg=status.getString();
        if(font.width(msg)>formWidth) msg=font.plainSubstrByWidth(msg,formWidth-8)+"…";
        graphics.text(font,Component.literal(msg),left,height-38,0xFFFFCC80);
    }
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
