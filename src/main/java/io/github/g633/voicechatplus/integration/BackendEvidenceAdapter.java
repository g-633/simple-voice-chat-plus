package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.core.BackendContextClassifier;
import io.github.g633.voicechatplus.core.BackendEvidence;
import io.github.g633.voicechatplus.core.BackendRegistry;
import io.github.g633.voicechatplus.core.BackendDiagnostics;
import io.github.g633.voicechatplus.RuntimeState;
import io.github.g633.voicechatplus.core.WorldIdContext;
import io.github.g633.voicechatplus.core.WorldIdRegistry;
import io.github.g633.voicechatplus.core.ContextProviderChoice;
import io.github.g633.voicechatplus.compat.xaero.XaeroSupport;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.g633.voicechatplus.mixin.TabEvidenceAccess;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;

/**
 * Passive context sampling. Client-thread confined, no network sends,
 * no raw TAB persistence. Classification feeds the existing profile session.
 */
public final class BackendEvidenceAdapter {
    private static final BackendEvidence EVIDENCE = new BackendEvidence();
    private static long tick;
    private static BackendDiagnostics diagnostics;
    private static Map<BackendContextClassifier.Signature,String> diagnosticRegistry = Map.of();
    private static BackendContextClassifier classifier = new BackendContextClassifier(Map.of());
    private static Set<String> endpoints = Set.of();
    private static Set<String> idEndpoints = Set.of();
    private static Map<BackendContextClassifier.Signature,String> tabRegistry = Map.of();
    private static WorldIdContext ids = new WorldIdContext(Map.of());
    private static boolean xaeroSupported, bridgeRejected;
    private static String reportedIdState;
    private static int idReports;
    private static Map<String, Set<String>> groups = Map.of();
    private static String packetHeader, packetFooter;
    private static BackendContextClassifier.Observation latest;

    private BackendEvidenceAdapter() {}

    public static void register() {
        var path = FabricLoader.getInstance().getConfigDir().resolve("voicechatplus").resolve("backends");
        try {
            var known = BackendRegistry.load(path);
            classifier = new BackendContextClassifier(known);
            tabRegistry = known;
            if (java.nio.file.Files.isRegularFile(path.resolveSibling("backend-diagnostics"),
                    java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                diagnostics = new BackendDiagnostics();
                diagnosticRegistry = known;
            }
            groups = known.entrySet().stream().collect(Collectors.groupingBy(
                    e -> e.getKey().endpoint(),
                    Collectors.mapping(Map.Entry::getValue, Collectors.toUnmodifiableSet())));
            groups = Map.copyOf(groups);
            endpoints = groups.keySet();
        } catch (IOException | RuntimeException e) {
            System.getLogger("voicechatplus").log(System.Logger.Level.WARNING,
                    "Local backend registry rejected; group detection remains unavailable");
        }
        xaeroSupported = XaeroSupport.supported();
        try {
            var known = WorldIdRegistry.load(path.resolveSibling("world-ids"));
            ids = new WorldIdContext(known);
            idEndpoints = known.keySet().stream().map(WorldIdRegistry.Key::endpoint)
                    .collect(Collectors.toUnmodifiableSet());
            var merged = new HashMap<String,Set<String>>();
            groups.forEach((key,value) -> merged.put(key,new HashSet<>(value)));
            known.forEach((key,value) -> merged.computeIfAbsent(key.endpoint(),k -> new HashSet<>()).add(value));
            merged.replaceAll((key,value) -> Set.copyOf(value));
            groups = Map.copyOf(merged);
        } catch (IOException | RuntimeException e) {
            System.getLogger("voicechatplus").log(System.Logger.Level.WARNING,
                    "Local World ID registry rejected; ID provider unavailable");
        }
        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> boundary());
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> boundary());
        ClientTickEvents.END_CLIENT_TICK.register(BackendEvidenceAdapter::sample);
    }

    /** Called after vanilla's main-thread dispatch check. */
    public static void boundary() {
        if (!Minecraft.getInstance().isSameThread()) return;
        EVIDENCE.invalidate();
        ids.invalidate();
        reportedIdState = null;
        classifier.invalidate();
        packetHeader = packetFooter = null;
        latest = null;
        restrictBoundary();
    }

    private static void restrictBoundary() {
        var tracker = RuntimeState.instance().tracker();
        if (tracker.hasGroupRules()) tracker.boundaryCurrent();
    }

    public static boolean expectsWorldId(ClientPacketListener listener) {
        String endpoint = FabricContextAdapter.serverKey(listener);
        return xaeroSupported && endpoint != null && idEndpoints.contains(endpoint);
    }

    /** Called only on the current client thread by the supported Xaero bridge. */
    public static void worldId(ClientPacketListener source,int id) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread() || client.getConnection()!=source ||
                !expectsWorldId(source) || bridgeRejected || client.level==null || client.player==null) return;
        if (ids.receive(source,client.level,client.player,FabricContextAdapter.serverKey(source),id)) {
            // TAB may still describe the previous backend even with reused client objects.
            EVIDENCE.invalidate();
            classifier.invalidate();
            packetHeader = packetFooter = null;
            latest = null;
            restrictBoundary();
        }
    }

    public static void worldIdUnavailable(ClientPacketListener source) {
        if (!Minecraft.getInstance().isSameThread() || Minecraft.getInstance().getConnection()!=source) return;
        bridgeRejected = true;
        ids.invalidate();
        restrictBoundary();
    }

    public static void tab(ClientPacketListener source, Component header, Component footer) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread() || client.getConnection() != source) return;
        String h = hash(header), f = hash(footer);
        if (!java.util.Objects.equals(packetHeader,h) || !java.util.Objects.equals(packetFooter,f)) {
            classifier.invalidate();
            latest = null;
            if (!expectsWorldId(source)) restrictBoundary();
        }
        packetHeader = h;
        packetFooter = f;
        EVIDENCE.tab(source, client.level, client.player, h, f);
        if (expectsWorldId(source) && ContextProviderChoice.contradictory(ids.mappedGroup(),freshTabGroup(client))) {
            ids.contradict();
            restrictBoundary();
        }
    }

    public static BackendContextClassifier.Observation latest() {
        if (!Minecraft.getInstance().isSameThread())
            throw new IllegalStateException("Client-thread observation required");
        return latest;
    }

    public static BackendContextClassifier.Result result() {
        if (!Minecraft.getInstance().isSameThread())
            throw new IllegalStateException("Client-thread observation required");
        return ContextProviderChoice.select(expectsWorldId(Minecraft.getInstance().getConnection()),
                ids.result(),classifier.result());
    }

    /** Registry choices for explicit saved-profile editing, not active identity. */
    public static Map<String, Set<String>> configuredGroups() { return groups; }

    /** Do not offer a stale group while the settings screen is open. */
    public static String currentGroup(Minecraft client) {
        if (!client.isSameThread()) throw new IllegalStateException("Client thread required");
        if (expectsWorldId(client.getConnection())) {
            if (bridgeRejected || client.gameMode == null ||
                    ContextProviderChoice.contradictory(ids.mappedGroup(),freshTabGroup(client))) return null;
            return ids.currentGroup(client.getConnection(),client.level,client.player,
                    FabricContextAdapter.serverKey(client.getConnection()));
        }
        var group = classifier.result().group();
        var observed = latest;
        if (group == null || observed == null || observed.epoch() != EVIDENCE.epoch()) return null;
        var listener = client.getConnection();
        var level = client.level;
        var player = client.player;
        if (listener == null || level == null || player == null || client.gameMode == null) return null;
        var signature = observed.signature();
        var tab = (TabEvidenceAccess) client.gui.hud.getTabList();
        String h = hash(tab.voicechatplus$header()), f = hash(tab.voicechatplus$footer());
        var a = player.getAbilities();
        String brand = listener.serverBrand();
        if (brand == null || !java.util.Objects.equals(signature.endpoint(), FabricContextAdapter.serverKey(listener))
                || !signature.dimensionHash().equals(BackendContextClassifier.digest(level.dimension().identifier().toString()))
                || !signature.brandHash().equals(BackendContextClassifier.digest(brand))
                || !signature.gameMode().equals(client.gameMode.getPlayerMode().getName())
                || signature.invulnerable()!=a.invulnerable || signature.mayFly()!=a.mayfly
                || signature.instantBuild()!=a.instabuild || signature.mayBuild()!=a.mayBuild
                || !signature.headerHash().equals(h) || !signature.footerHash().equals(f)
                || !EVIDENCE.fresh(listener,level,player,h,f)) return null;
        return group;
    }

    private static String hash(Component value) {
        return BackendContextClassifier.tabDigest(value == null ? null : value.getString());
    }

    private static BackendContextClassifier.Signature signature(Minecraft client) {
        var listener = client.getConnection();
        var level = client.level;
        var player = client.player;
        if (listener == null || level == null || player == null || client.gameMode == null) return null;
        String endpoint = FabricContextAdapter.serverKey(listener);
        String brand = listener.serverBrand();
        if (endpoint == null || !endpoints.contains(endpoint) || brand == null || brand.isBlank()) return null;
        var tab = (TabEvidenceAccess) client.gui.hud.getTabList();
        var a = player.getAbilities();
        return new BackendContextClassifier.Signature(endpoint,
                BackendContextClassifier.digest(level.dimension().identifier().toString()),
                BackendContextClassifier.digest(brand),
                hash(tab.voicechatplus$header()),hash(tab.voicechatplus$footer()),
                client.gameMode.getPlayerMode().getName(),a.invulnerable,a.mayfly,a.instabuild,a.mayBuild);
    }

    private static String freshTabGroup(Minecraft client) {
        var signature = signature(client);
        if (signature == null || !EVIDENCE.fresh(client.getConnection(),client.level,client.player,
                signature.headerHash(),signature.footerHash())) return null;
        return tabRegistry.get(signature);
    }

    private static void sample(Minecraft client) {
        tick = Math.incrementExact(tick);
        var listener = client.getConnection();
        var level = client.level;
        var player = client.player;
        String endpoint = FabricContextAdapter.serverKey(listener);
        long before = EVIDENCE.epoch();
        EVIDENCE.context(listener,level,player);
        boolean idBoundary = ids.context(listener,level,player,endpoint);
        if (before != EVIDENCE.epoch() || idBoundary) {
            classifier.invalidate();
            restrictBoundary();
        }
        latest = null;
        var tracker = RuntimeState.instance().tracker();
        if (listener == null || level == null || player == null || client.gameMode == null) {
            classifier.invalidate();
            ids.suspend();
            if (tracker.hasGroupRules()) tracker.context(listener,null,null);
            return;
        }
        String dimension = level.dimension().identifier().toString();
        var sig = signature(client);
        if (sig != null) latest = new BackendContextClassifier.Observation(EVIDENCE.epoch(),tick,sig,
                EVIDENCE.fresh(listener,level,player,sig.headerHash(),sig.footerHash()),false);
        var tab = classifier.observe(latest);
        boolean expectId = expectsWorldId(listener);
        boolean conflict = expectId && ContextProviderChoice.contradictory(ids.mappedGroup(),
                latest!=null && latest.freshTab() ? tabRegistry.get(sig) : null);
        var id = ids.observe(listener,level,player,endpoint,tick,bridgeRejected || conflict);
        var selected = ContextProviderChoice.select(expectId,id,tab);
        tracker.context(listener,dimension,selected.group());
        if (diagnostics != null) {
            if (expectId) {
                String state = "phase="+id.phase()+" group="+id.group()+" evidence="+ids.hasEvidence()+" conflict="+ids.contradicted();
                if (idReports < 128 && !Objects.equals(reportedIdState,state)) {
                    reportedIdState = state;
                    idReports++;
                    System.getLogger("voicechatplus").log(System.Logger.Level.INFO,"VOICEPLUS_WORLD_ID_CONTEXT "+state);
                }
            } else {
                String report = diagnostics.report(latest,tab,diagnosticRegistry);
                if (report != null) System.getLogger("voicechatplus").log(System.Logger.Level.INFO,
                        "VOICEPLUS_CONTEXT_DIAGNOSTIC " + report);
            }
        }
    }
}
