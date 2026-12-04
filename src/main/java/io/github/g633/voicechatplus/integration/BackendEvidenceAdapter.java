package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.core.BackendContextClassifier;
import io.github.g633.voicechatplus.core.BackendEvidence;
import io.github.g633.voicechatplus.core.BackendRegistry;
import io.github.g633.voicechatplus.core.BackendDiagnostics;
import io.github.g633.voicechatplus.RuntimeState;
import io.github.g633.voicechatplus.core.WorldIdContext;
import io.github.g633.voicechatplus.core.SemanticTab;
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
    private static final BackendEvidence SEMANTIC = new BackendEvidence();
    private static BackendContextClassifier semanticClassifier = new BackendContextClassifier(Map.of());
    private static Map<BackendContextClassifier.Signature,String> semanticRegistry = Map.of();
    private static Set<String> semanticEndpoints = Set.of();
    private static BackendContextClassifier.Observation semanticLatest;
    private static String packetLabelDigest, reportedLabel;
    private static boolean semanticConflict, labelDiagnostics;
    private static int labelReports;
    public enum Provider { WORLD_ID, SEMANTIC_TAB, LEGACY_TAB }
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
        labelDiagnostics = java.nio.file.Files.isRegularFile(path.resolveSibling("tab-label-diagnostics"),
                java.nio.file.LinkOption.NOFOLLOW_LINKS);
        try {
            semanticRegistry = BackendRegistry.loadSemantic(path.resolveSibling("tab-worlds"));
            semanticClassifier = new BackendContextClassifier(semanticRegistry);
            semanticEndpoints = semanticRegistry.keySet().stream()
                    .map(BackendContextClassifier.Signature::endpoint).collect(Collectors.toUnmodifiableSet());
            var merged = new HashMap<String,Set<String>>();
            groups.forEach((key,value) -> merged.put(key,new HashSet<>(value)));
            semanticRegistry.forEach((key,value) -> merged.computeIfAbsent(key.endpoint(),k -> new HashSet<>()).add(value));
            merged.replaceAll((key,value) -> Set.copyOf(value));
            groups = Map.copyOf(merged);
            endpoints = groups.keySet();
        } catch (IOException | RuntimeException e) {
            System.getLogger("voicechatplus").log(System.Logger.Level.WARNING,
                    "Local semantic TAB registry rejected; structural detection unavailable");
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
        resetTabEvidence();
        ids.invalidate();
        reportedIdState = null;
        restrictBoundary();
    }

    private static void clearTabState() {
        classifier.invalidate();
        semanticClassifier.invalidate();
        packetHeader = packetFooter = packetLabelDigest = null;
        latest = semanticLatest = null;
        semanticConflict = false;
        reportedLabel = null;
    }

    private static void resetTabEvidence() {
        EVIDENCE.invalidate();
        SEMANTIC.invalidate();
        clearTabState();
    }

    private static boolean reconcileTabContext(Minecraft client) {
        long before = EVIDENCE.epoch(), beforeSemantic = SEMANTIC.epoch();
        EVIDENCE.context(client.getConnection(),client.level,client.player);
        SEMANTIC.context(client.getConnection(),client.level,client.player);
        boolean changed = before != EVIDENCE.epoch() || beforeSemantic != SEMANTIC.epoch();
        if (changed) clearTabState();
        return changed;
    }

    public static Provider provider(Minecraft client) {
        var listener = client.getConnection();
        if (expectsWorldId(listener)) return Provider.WORLD_ID;
        String endpoint = FabricContextAdapter.serverKey(listener);
        return endpoint != null && semanticEndpoints.contains(endpoint)
                ? Provider.SEMANTIC_TAB : Provider.LEGACY_TAB;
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
            resetTabEvidence();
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
        boolean contextChanged = reconcileTabContext(client);
        boolean idChanged = ids.context(source,client.level,client.player,FabricContextAdapter.serverKey(source));
        if (contextChanged || idChanged) restrictBoundary();
        var provider = provider(client);
        String h = hash(header), f = hash(footer);
        if (!Objects.equals(packetHeader,h) || !Objects.equals(packetFooter,f)) {
            classifier.invalidate();
            latest = null;
            if (provider == Provider.LEGACY_TAB) restrictBoundary();
        }
        String label = SemanticTab.label(header == null ? null : header.getString());
        String labelDigest = label == null ? null : BackendContextClassifier.digest(label);
        if (!Objects.equals(packetLabelDigest,labelDigest)) {
            semanticClassifier.invalidate();
            semanticLatest = null;
            semanticConflict = false;
            if (provider == Provider.SEMANTIC_TAB) restrictBoundary();
        }
        packetLabelDigest = labelDigest;
        packetHeader = h;
        packetFooter = f;
        EVIDENCE.tab(source, client.level, client.player, h, f);
        SEMANTIC.tab(source,client.level,client.player,
                labelDigest == null ? SemanticTab.NO_FOOTER : labelDigest,SemanticTab.NO_FOOTER);
        String endpoint = FabricContextAdapter.serverKey(source);
        if (labelDiagnostics && label != null && client.level != null && client.player != null &&
                endpoint != null && (endpoints.contains(endpoint) || idEndpoints.contains(endpoint))) {
            if (labelReports < 128 && !Objects.equals(reportedLabel,label)) {
                reportedLabel = label;
                labelReports++;
                System.getLogger("voicechatplus").log(System.Logger.Level.INFO,
                        "VOICEPLUS_TAB_WORLD_LABEL epoch="+SEMANTIC.epoch()+" label="+label);
            }
        }
        String legacy = freshTabGroup(client), structural = freshSemanticGroup(client);
        if (ContextProviderChoice.contradictory(structural,legacy)) {
            semanticConflict = true;
            semanticClassifier.invalidate();
            if (provider == Provider.SEMANTIC_TAB) restrictBoundary();
        }
        if (provider == Provider.WORLD_ID && (ContextProviderChoice.contradictory(ids.mappedGroup(),legacy)
                || ContextProviderChoice.contradictory(ids.mappedGroup(),structural))) {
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
        return switch (provider(Minecraft.getInstance())) {
            case WORLD_ID -> ids.result();
            case SEMANTIC_TAB -> semanticClassifier.result();
            case LEGACY_TAB -> classifier.result();
        };
    }

    /** Registry choices for explicit saved-profile editing, not active identity. */
    public static Map<String, Set<String>> configuredGroups() { return groups; }

    /** Do not offer a stale group while the settings screen is open. */
    public static String currentGroup(Minecraft client) {
        if (!client.isSameThread()) throw new IllegalStateException("Client thread required");
        var source = provider(client);
        var sig = signature(client);
        if (source == Provider.WORLD_ID) {
            if (bridgeRejected || client.gameMode == null || ids.contradicted() ||
                    ContextProviderChoice.contradictory(ids.mappedGroup(),freshTabGroup(client)) ||
                    ContextProviderChoice.contradictory(ids.mappedGroup(),freshSemanticGroup(client))) return null;
            return ids.currentGroup(client.getConnection(),client.level,client.player,
                    FabricContextAdapter.serverKey(client.getConnection()));
        }
        boolean semantic = source == Provider.SEMANTIC_TAB;
        var group = semantic ? semanticClassifier.result().group() : classifier.result().group();
        var observed = semantic ? semanticLatest : latest;
        var evidence = semantic ? SEMANTIC : EVIDENCE;
        var current = semantic ? semanticSignature(client,sig) : sig;
        if (semantic && (semanticConflict ||
                ContextProviderChoice.contradictory(freshSemanticGroup(client),freshTabGroup(client)))) return null;
        if (group == null || observed == null || observed.epoch() != evidence.epoch() ||
                current == null || !current.equals(observed.signature()) ||
                !evidence.fresh(client.getConnection(),client.level,client.player,
                        current.headerHash(),current.footerHash())) return null;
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

    private static BackendContextClassifier.Signature semanticSignature(Minecraft client,BackendContextClassifier.Signature base) {
        if (base == null) return null;
        var header = ((TabEvidenceAccess)client.gui.hud.getTabList()).voicechatplus$header();
        return SemanticTab.signature(base,SemanticTab.labelDigest(header == null ? null : header.getString()));
    }

    private static String freshSemanticGroup(Minecraft client) {
        var sig = semanticSignature(client,signature(client));
        if (sig == null || !SEMANTIC.fresh(client.getConnection(),client.level,client.player,
                sig.headerHash(),sig.footerHash())) return null;
        return semanticRegistry.get(sig);
    }

    private static void sample(Minecraft client) {
        tick = Math.incrementExact(tick);
        var listener = client.getConnection();
        var level = client.level;
        var player = client.player;
        String endpoint = FabricContextAdapter.serverKey(listener);
        boolean tabBoundary = reconcileTabContext(client);
        boolean idBoundary = ids.context(listener,level,player,endpoint);
        if (tabBoundary || idBoundary) restrictBoundary();
        latest = semanticLatest = null;
        var tracker = RuntimeState.instance().tracker();
        if (listener == null || level == null || player == null || client.gameMode == null) {
            classifier.invalidate();
            semanticClassifier.invalidate();
            ids.suspend();
            if (tracker.hasGroupRules()) tracker.context(listener,null,null);
            return;
        }
        String dimension = level.dimension().identifier().toString();
        var sig = signature(client);
        if (sig != null) latest = new BackendContextClassifier.Observation(EVIDENCE.epoch(),tick,sig,
                EVIDENCE.fresh(listener,level,player,sig.headerHash(),sig.footerHash()),false);
        var tab = classifier.observe(latest);
        var semanticSig = semanticSignature(client,sig);
        boolean semanticFresh = semanticSig != null && SEMANTIC.fresh(listener,level,player,
                semanticSig.headerHash(),semanticSig.footerHash());
        String legacy = latest != null && latest.freshTab() ? tabRegistry.get(sig) : null;
        String structural = semanticFresh ? semanticRegistry.get(semanticSig) : null;
        if (ContextProviderChoice.contradictory(structural,legacy)) semanticConflict = true;
        if (semanticSig != null) semanticLatest = new BackendContextClassifier.Observation(
                SEMANTIC.epoch(),tick,semanticSig,semanticFresh,semanticConflict);
        var sem = semanticClassifier.observe(semanticLatest);
        var source = provider(client);
        boolean expectId = source == Provider.WORLD_ID;
        boolean conflict = expectId && (ContextProviderChoice.contradictory(ids.mappedGroup(),legacy) ||
                ContextProviderChoice.contradictory(ids.mappedGroup(),structural));
        var id = ids.observe(listener,level,player,endpoint,tick,bridgeRejected || conflict);
        var selected = ContextProviderChoice.select(expectId,source==Provider.SEMANTIC_TAB,id,sem,tab);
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
