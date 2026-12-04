package io.github.g633.voicechatplus.gui;

import io.github.g633.voicechatplus.RuntimeState;
import io.github.g633.voicechatplus.core.*;
import io.github.g633.voicechatplus.integration.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.util.*;
import static io.github.g633.voicechatplus.gui.ProfileLabels.*;

public final class ProfileScreen extends Screen {
    record Target(String server, String key) {}
    private record Context(Object connection, Object level, Object player,
                           String server, String name, String dimension, String group, BackendEvidenceAdapter.Provider provider) {}
    private final Screen parent;
    private final Target fixed;
    private final ProfileStore store = new ProfileStore(FabricLoader.getInstance()
            .getConfigDir().resolve("voicechatplus").resolve("profiles"));
    private VoiceProfiles saved = new VoiceProfiles(Map.of());
    private boolean readable = true;
    private Context context;
    private Target target;
    private VoicePolicy draft = VoicePolicy.INHERIT;
    private Button scopeButton, save;
    private CycleButton<VoicePolicy> policy;
    private Component status = tr("quick_hint");
    private int left, top, formWidth;

    public ProfileScreen(Screen parent) { this(parent, null); }
    ProfileScreen(Screen parent, Target fixed) {
        super(tr("title"));
        this.parent = parent;
        this.fixed = fixed;
        reload();
    }

    private void reload() {
        try {
            saved = store.load();
            readable = true;
        } catch (IOException | RuntimeException e) {
            readable = false;
            status = tr("read_error");
        }
    }

    private Context readContext() {
        var connection = minecraft.getConnection();
        var level = minecraft.level;
        var player = minecraft.player;
        String server = FabricContextAdapter.serverKey(connection);
        var data = connection == null ? null : connection.getServerData();
        String name = server == null ? "" : data == null || data.name == null || data.name.isBlank()
                ? host(server) : data.name;
        String dimension = level == null || player == null ? null : level.dimension().identifier().toString();
        String group = BackendEvidenceAdapter.currentGroup(minecraft);
        return new Context(connection,level,player,server,name,dimension,group,BackendEvidenceAdapter.provider(minecraft));
    }

    private List<Target> choices() {
        if (fixed != null) return List.of(fixed);
        if (context.server() == null) return List.of();
        var options = new ArrayList<Target>();
        options.add(new Target(context.server(),null));
        if (context.dimension() != null)
            options.add(new Target(context.server(),"dimension:"+context.dimension()));
        if (context.group() != null) {
            String parent = VoiceProfiles.parentGroup(context.group());
            if (parent != null) options.add(new Target(context.server(),parent));
            options.add(new Target(context.server(),context.group()));
        }
        return options;
    }

    private void select(Target next) {
        target = next;
        draft = next == null ? VoicePolicy.INHERIT : ProfileEditor.get(saved,next.server(),next.key());
        if (policy != null) policy.setValue(draft);
        refreshButtons();
    }

    private void refreshButtons() {
        if (scopeButton == null || policy == null || save == null) return;
        scopeButton.setMessage(tr("scope_label",target==null?tr("unavailable"):scope(target.key())));
        scopeButton.active = fixed == null && choices().size()>1;
        save.active = readable && target != null;
        policy.active = save.active;
    }

    @Override protected void init() {
        context = readContext();
        var previous = saved;
        reload();
        if (!saved.equals(previous)) {
            draft = target == null ? VoicePolicy.INHERIT : ProfileEditor.get(saved,target.server(),target.key());
            status = tr("changed");
        }
        var options = choices();
        if (target==null || !options.contains(target)) {
            target = options.isEmpty() ? null : (context.group()!=null && fixed==null ? options.getLast() : options.getFirst());
            draft = target == null ? VoicePolicy.INHERIT : ProfileEditor.get(saved,target.server(),target.key());
        }
        formWidth = Math.min(328, width-12);
        left = (width-formWidth)/2;
        top = Math.max(2,(height-204)/2);
        scopeButton=addRenderableWidget(Button.builder(tr("scope_label",tr("unavailable")),b -> {
            var list=choices();
            if (!list.isEmpty()) select(list.get((list.indexOf(target)+1)%list.size()));
        }).bounds(left,top+66,formWidth,20).build());
        policy=addRenderableWidget(CycleButton.builder(ProfileLabels::mode,draft)
                .withValues(VoicePolicy.values())
                .create(left,top+90,formWidth,20,tr("policy"),(b,v)->draft=v));
        int half=(formWidth-4)/2;
        save=addRenderableWidget(Button.builder(tr("save"),b->saveRule()).bounds(left,top+114,half,20).build());
        addRenderableWidget(Button.builder(tr("done"),b->onClose())
                .bounds(left+half+4,top+114,formWidth-half-4,20).build());
        addRenderableWidget(Button.builder(tr("saved_profiles"),b->minecraft.gui.setScreen(new SavedProfilesScreen(this)))
                .bounds(left,top+138,half,20).build());
        addRenderableWidget(Button.builder(tr("advanced"),b->minecraft.gui.setScreen(new AdvancedProfileScreen(this)))
                .bounds(left+half+4,top+138,formWidth-half-4,20).build());
        addRenderableWidget(Button.builder(tr("distance_open"),b->minecraft.gui.setScreen(new DistanceScreen(this)))
                .bounds(left,top+162,formWidth,20).build());
        refreshButtons();
    }

    @Override public void tick() {
        Context now=readContext();
        if (!Objects.equals(now,context)) {
            context=now;
            if (fixed==null) {
                status=tr("context_changed");
                var options=choices();
                select(options.isEmpty()?null:(context.group()!=null && fixed==null ? options.getLast() : options.getFirst()));
            }
            refreshButtons();
        }
    }

    private void saveRule() {
        if (!readable || target==null) return;
        if (fixed==null && !Objects.equals(context,readContext())) {
            tick();
            status=tr("context_changed");
            return;
        }
        try {
            var latest=store.load();
            if (!latest.equals(saved)) {
                saved=latest;
                select(target);
                status=tr("changed");
                return;
            }
            var next=ProfileEditor.update(saved,target.server(),target.key(),policy.getValue());
            if (!next.equals(saved)) store.save(next);
            RuntimeState.instance().tracker().applySaved(next);
            saved=next;
            status=tr("saved");
        } catch(IOException | RuntimeException e) {
            status=tr("write_error");
        }
    }

    private void line(GuiGraphicsExtractor graphics, Component value, int y, int color) {
        String text=value.getString();
        if (font.width(text)>formWidth) text=font.plainSubstrByWidth(text,Math.max(1,formWidth-font.width("…")))+"…";
        graphics.text(font,Component.literal(text),left,y,color);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics,int x,int y,float delta) {
        super.extractRenderState(graphics,x,y,delta);
        graphics.centeredText(font,title,width/2,top+1,0xFFFFFFFF);
        line(graphics,fixed!=null?tr("editing",host(fixed.server())):tr("connected_to",context.server()==null
                ?tr("unavailable"):context.name()),top+13,0xFFE0E0E0);
        line(graphics,fixed!=null?tr("scope_label",scope(fixed.key())):tr("world_label",context.group()==null?tr("world_unknown"):tr(switch (context.provider()) {
                    case WORLD_ID -> "world_id_group";
                    case SEMANTIC_TAB -> "semantic_group";
                    case LEGACY_TAB -> "heuristic_group";
                },scope(context.group()))),top+25,
                fixed==null && context.group()==null?0xFFFFCC80:0xFFE0E0E0);
        line(graphics,tr("dimension_label",context.dimension()==null?tr("unavailable"):scope("dimension:"+context.dimension())),top+37,0xFFE0E0E0);
        var state=RuntimeState.instance().session().state();
        line(graphics,tr("effective_policy",state.connected() && (fixed==null || fixed.server().equals(state.serverKey()))
                ?mode(state.policy()):tr("unavailable")),top+49,0xFFE0E0E0);
        if (top+184+10<=height) line(graphics,status,top+184,0xFFFFCC80);
    }

    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
