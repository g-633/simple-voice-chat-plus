package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.core.BackendContextClassifier;
import io.github.g633.voicechatplus.core.BackendEvidence;
import io.github.g633.voicechatplus.core.BackendRegistry;
import io.github.g633.voicechatplus.core.BackendDiagnostics;
import io.github.g633.voicechatplus.RuntimeState;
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
    private static Map<String, Set<String>> groups = Map.of();
    private static String packetHeader, packetFooter;
    private static BackendContextClassifier.Observation latest;

    private BackendEvidenceAdapter() {}

    public static void register() {
        var path = FabricLoader.getInstance().getConfigDir().resolve("voicechatplus").resolve("backends");
        try {
            var known = BackendRegistry.load(path);
            classifier = new BackendContextClassifier(known);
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
        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> boundary());
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> boundary());
        ClientTickEvents.END_CLIENT_TICK.register(BackendEvidenceAdapter::sample);
    }

    /** Called after vanilla's main-thread dispatch check. */
    public static void boundary() {
        if (!Minecraft.getInstance().isSameThread()) return;
        EVIDENCE.invalidate();
        classifier.invalidate();
        packetHeader = packetFooter = null;
        latest = null;
        restrictBoundary();
    }

    private static void restrictBoundary() {
        var tracker = RuntimeState.instance().tracker();
        if (tracker.hasGroupRules()) tracker.boundaryCurrent();
    }

    public static void tab(ClientPacketListener source, Component header, Component footer) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread() || client.getConnection() != source) return;
        String h = hash(header), f = hash(footer);
        if (!java.util.Objects.equals(packetHeader,h) || !java.util.Objects.equals(packetFooter,f)) {
            classifier.invalidate();
            latest = null;
            restrictBoundary();
        }
        packetHeader = h;
        packetFooter = f;
        EVIDENCE.tab(source, client.level, client.player, h, f);
    }

    public static BackendContextClassifier.Observation latest() {
        if (!Minecraft.getInstance().isSameThread())
            throw new IllegalStateException("Client-thread observation required");
        return latest;
    }

    public static BackendContextClassifier.Result result() {
        if (!Minecraft.getInstance().isSameThread())
            throw new IllegalStateException("Client-thread observation required");
        return classifier.result();
    }

    /** Registry choices for explicit saved-profile editing, not active identity. */
    public static Map<String, Set<String>> configuredGroups() { return groups; }

    /** Do not offer a stale group while the settings screen is open. */
    public static String currentGroup(Minecraft client) {
        if (!client.isSameThread()) throw new IllegalStateException("Client thread required");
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

    private static void sample(Minecraft client) {
        tick = Math.incrementExact(tick);
        var listener = client.getConnection();
        var level = client.level;
        var player = client.player;
        long before = EVIDENCE.epoch();
        EVIDENCE.context(listener, level, player);
        if (before != EVIDENCE.epoch()) {
            classifier.invalidate();
            restrictBoundary();
        }
        latest = null;
        var tracker = RuntimeState.instance().tracker();
        if (listener == null || level == null || player == null || client.gameMode == null) {
            classifier.invalidate();
            if (tracker.hasGroupRules()) tracker.context(listener, null, null);
            return;
        }
        String endpoint = FabricContextAdapter.serverKey(listener);
        String brand = listener.serverBrand();
        String dimension = level.dimension().identifier().toString();
        if (endpoint == null || !endpoints.contains(endpoint) || brand == null || brand.isBlank()) {
            classifier.invalidate();
            if (tracker.hasGroupRules()) tracker.context(listener, dimension, null);
            return;
        }
        var tab = (TabEvidenceAccess) client.gui.hud.getTabList();
        String header = hash(tab.voicechatplus$header());
        String footer = hash(tab.voicechatplus$footer());
        var a = player.getAbilities();
        var signature = new BackendContextClassifier.Signature(endpoint,
                BackendContextClassifier.digest(dimension),
                BackendContextClassifier.digest(brand), header, footer,
                client.gameMode.getPlayerMode().getName(), a.invulnerable, a.mayfly,
                a.instabuild, a.mayBuild);
        latest = new BackendContextClassifier.Observation(EVIDENCE.epoch(), tick, signature,
                EVIDENCE.fresh(listener, level, player, header, footer), false);
        var classified = classifier.observe(latest);
        tracker.context(listener, dimension, classified.group());
        if (diagnostics != null) {
            String report = diagnostics.report(latest, classified, diagnosticRegistry);
            if (report != null) System.getLogger("voicechatplus").log(System.Logger.Level.INFO,
                    "VOICEPLUS_CONTEXT_DIAGNOSTIC " + report);
        }
    }
}
