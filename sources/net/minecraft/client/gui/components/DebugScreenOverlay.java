package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.DataFixUtils;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugCustomRenderer;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debugchart.BandwidthDebugChart;
import net.minecraft.client.gui.components.debugchart.FpsDebugChart;
import net.minecraft.client.gui.components.debugchart.PingDebugChart;
import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.client.gui.components.debugchart.TpsDebugChart;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.profiling.jfr.event.ClientFpsEvent;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/DebugScreenOverlay.class */
public class DebugScreenOverlay implements Renderable {
    private final Minecraft minecraft;
    private final Font font;
    private ChunkPos lastPos;
    private LevelChunk clientChunk;
    private CompletableFuture<LevelChunk> serverChunk;
    private boolean renderProfilerChart;
    private boolean renderFpsCharts;
    private boolean renderNetworkCharts;
    private final FpsDebugChart fpsChart;
    private final TpsDebugChart tpsChart;
    private final PingDebugChart pingChart;
    private final BandwidthDebugChart bandwidthChart;
    private final ProfilerPieChart profilerPieChart;
    private long lastDebugEntriesVersion;
    private final LocalSampleLogger frameTimeLogger = new LocalSampleLogger(1);
    private final LocalSampleLogger tickTimeLogger = new LocalSampleLogger(TpsDebugDimensions.values().length);
    private final LocalSampleLogger pingLogger = new LocalSampleLogger(1);
    private final LocalSampleLogger bandwidthLogger = new LocalSampleLogger(1);
    private final Map<RemoteDebugSampleType, LocalSampleLogger> remoteSupportingLoggers = Map.of(RemoteDebugSampleType.TICK_TIME, this.tickTimeLogger);
    private final DebugColumn leftColumn = new DebugColumn(DebugColumn.Side.LEFT);
    private final DebugColumn rightColumn = new DebugColumn(DebugColumn.Side.RIGHT);

    public DebugScreenOverlay(final Minecraft minecraft) {
        this.minecraft = minecraft;
        this.font = minecraft.font;
        this.fpsChart = new FpsDebugChart(this.font, this.frameTimeLogger);
        this.tpsChart = new TpsDebugChart(this.font, this.tickTimeLogger, () -> {
            return Float.valueOf(minecraft.level == null ? 0.0f : minecraft.level.tickRateManager().millisecondsPerTick());
        });
        this.pingChart = new PingDebugChart(this.font, this.pingLogger);
        this.bandwidthChart = new BandwidthDebugChart(this.font, this.bandwidthLogger);
        this.profilerPieChart = new ProfilerPieChart(this.font);
    }

    public void clearChunkCache() {
        this.serverChunk = null;
        this.clientChunk = null;
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        ChunkPos chunkPos;
        int newScale;
        int scaledScreenWidth;
        int scaledScreenHeight;
        DebugGroupContents contents;
        DebugGroupContents contents2;
        Options options = this.minecraft.options;
        if (!this.minecraft.isGameLoadFinished() || (this.minecraft.gui.hud.isHidden() && this.minecraft.gui.screen() == null)) {
            clearColumnCache();
            return;
        }
        Collection<ResourceKey<DebugScreenEntry>> visibleEntries = this.minecraft.debugEntries.getCurrentlyEnabled();
        if (visibleEntries.isEmpty()) {
            clearColumnCache();
            return;
        }
        if (this.lastDebugEntriesVersion != this.minecraft.debugEntries.getCurrentlyEnabledVersion()) {
            this.lastDebugEntriesVersion = this.minecraft.debugEntries.getCurrentlyEnabledVersion();
            clearColumnCache();
        }
        graphics.nextStratum();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("debug");
        if (this.minecraft.getCameraEntity() != null && this.minecraft.level != null) {
            BlockPos feetPos = this.minecraft.getCameraEntity().blockPosition();
            chunkPos = ChunkPos.containing(feetPos);
        } else {
            chunkPos = null;
        }
        if (!Objects.equals(this.lastPos, chunkPos)) {
            this.lastPos = chunkPos;
            clearChunkCache();
        }
        final DebugGroupContents leftPriority = new DebugGroupContents(DebugGroups.PRIORITY);
        final DebugGroupContents rightPriority = new DebugGroupContents(DebugGroups.PRIORITY);
        final Map<DebugGroup, DebugGroupContents> groups = new LinkedHashMap<>();
        DebugScreenDisplayer displayer = new DebugScreenDisplayer(this) { // from class: net.minecraft.client.gui.components.DebugScreenOverlay.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.client.gui.components.debug.DebugScreenDisplayer
            public void addPriorityLine(final String line) {
                if (leftPriority.lines().size() > rightPriority.lines().size()) {
                    rightPriority.lines().add(line);
                } else {
                    leftPriority.lines().add(line);
                }
            }

            @Override // net.minecraft.client.gui.components.debug.DebugScreenDisplayer
            public void addToGroup(final DebugGroup group, final Collection<String> lines) {
                ((DebugGroupContents) groups.computeIfAbsent(group, k -> {
                    return new DebugGroupContents(group);
                })).lines().addAll(lines);
            }

            @Override // net.minecraft.client.gui.components.debug.DebugScreenDisplayer
            public void addToGroup(final DebugGroup group, final String lines) {
                ((DebugGroupContents) groups.computeIfAbsent(group, k -> {
                    return new DebugGroupContents(group);
                })).lines().add(lines);
            }

            @Override // net.minecraft.client.gui.components.debug.DebugScreenDisplayer
            public void addFactToGroup(final DebugGroup group, final String name, final Consumer<DebugFact> builder) {
                DebugFact fact = new DebugFact();
                builder.accept(fact);
                ((DebugGroupContents) groups.computeIfAbsent(group, k -> {
                    return new DebugGroupContents(group);
                })).addFact(name, fact.result());
            }

            @Override // net.minecraft.client.gui.components.debug.DebugScreenDisplayer
            public void addToGroup(final DebugGroup group, final DebugCustomRenderer customRenderer) {
                ((DebugGroupContents) groups.computeIfAbsent(group, k -> {
                    return new DebugGroupContents(group);
                })).addCustomRenderer(customRenderer);
            }
        };
        Level level = getLevel();
        for (ResourceKey<DebugScreenEntry> id : visibleEntries) {
            DebugScreenEntry entry = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(id);
            if (entry != null) {
                entry.display(displayer, level, getClientChunk(), getServerChunk());
            }
        }
        DebugGroupContents miscContents = groups.get(DebugGroups.MISC);
        if (miscContents != null) {
            groups.remove(DebugGroups.MISC);
            groups.put(DebugGroups.MISC, miscContents);
        }
        if (this.minecraft.debugEntries.isOverlayVisible()) {
            boolean hasServer = this.minecraft.getSingleplayerServer() != null;
            KeyMapping keyDebugModifier = options.keyDebugModifier;
            displayer.addToGroup(DebugGroups.HELP, List.of("Debug charts: " + formatChart(keyDebugModifier, options.keyDebugPofilingChart, "Profiler", this.renderProfilerChart) + "; " + formatChart(keyDebugModifier, options.keyDebugFpsCharts, hasServer ? "fps + tps" : ClientFpsEvent.Fields.FPS, this.renderFpsCharts) + ";", formatChart(keyDebugModifier, options.keyDebugNetworkCharts, !this.minecraft.isLocalServer() ? "Bandwidth + Ping" : "Ping", this.renderNetworkCharts) + "; " + formatChart(keyDebugModifier, options.keyDebugLightmapTexture, "Lightmap", showLightmapTexture())));
            if (this.minecraft.canUseRestrictedDebugFeatures() && !this.minecraft.showOnlyReducedInfo()) {
                displayer.addToGroup(DebugGroups.HELP, formatKeybind(keyDebugModifier, options.keyDebugEnvironmentAttributeOptions) + " Environment attributes");
            }
            displayer.addToGroup(DebugGroups.HELP, "To edit: press " + formatKeybind(keyDebugModifier, options.keyDebugDebugOptions));
        }
        Window window = this.minecraft.getWindow();
        int standardGuiScale = window.getGuiScale();
        int newScale2 = this.minecraft.options.debugGuiScale().get().intValue();
        if (newScale2 == -1) {
            newScale = standardGuiScale;
        } else if (newScale2 == 0) {
            int maxGuiScale = this.minecraft.getWindow().calculateScale(0, this.minecraft.isEnforceUnicode());
            newScale = maxGuiScale / 2;
        } else {
            newScale = window.calculateScale(newScale2, this.minecraft.isEnforceUnicode());
        }
        graphics.pose().pushMatrix();
        if (newScale < standardGuiScale && newScale > 0) {
            graphics.pose().scale(newScale / standardGuiScale, newScale / standardGuiScale);
            scaledScreenWidth = window.getWidth() / newScale;
            scaledScreenHeight = window.getHeight() / newScale;
        } else {
            scaledScreenWidth = graphics.guiWidth();
            scaledScreenHeight = graphics.guiHeight();
        }
        this.leftColumn.newFrame();
        this.rightColumn.newFrame();
        if (!leftPriority.lines().isEmpty()) {
            this.leftColumn.add(leftPriority, graphics, this.font, scaledScreenWidth);
        }
        if (!rightPriority.lines().isEmpty()) {
            this.rightColumn.add(rightPriority, graphics, this.font, scaledScreenWidth);
        }
        groups.values().removeIf(contents3 -> {
            return contents3.lines().isEmpty() && contents3.facts().isEmpty() && contents3.customRenderers().isEmpty();
        });
        for (DebugGroup group : this.leftColumn.getPreviousGroups()) {
            if (!this.leftColumn.isFull(scaledScreenHeight) && (contents2 = groups.remove(group)) != null) {
                this.leftColumn.add(contents2, graphics, this.font, scaledScreenWidth);
            }
        }
        for (DebugGroup group2 : this.rightColumn.getPreviousGroups()) {
            if (!this.rightColumn.isFull(scaledScreenHeight) && (contents = groups.remove(group2)) != null) {
                this.rightColumn.add(contents, graphics, this.font, scaledScreenWidth);
            }
        }
        Iterator<DebugGroupContents> iterator = groups.values().iterator();
        while (iterator.hasNext()) {
            DebugGroupContents contents4 = iterator.next();
            Optional<DebugColumn.Side> preferredSide = contents4.group().preferredColumn();
            if (preferredSide.isPresent()) {
                if (preferredSide.get() == DebugColumn.Side.LEFT && !this.leftColumn.isFull(scaledScreenHeight)) {
                    this.leftColumn.add(contents4, graphics, this.font, scaledScreenWidth);
                    iterator.remove();
                } else if (preferredSide.get() == DebugColumn.Side.RIGHT && !this.rightColumn.isFull(scaledScreenHeight)) {
                    this.rightColumn.add(contents4, graphics, this.font, scaledScreenWidth);
                    iterator.remove();
                }
            }
        }
        for (DebugGroupContents contents5 : groups.values()) {
            if (this.leftColumn.getHeightSoFar() < this.rightColumn.getHeightSoFar() && !this.leftColumn.isFull(scaledScreenHeight)) {
                this.leftColumn.add(contents5, graphics, this.font, scaledScreenWidth);
            } else if (!this.rightColumn.isFull(scaledScreenHeight)) {
                this.rightColumn.add(contents5, graphics, this.font, scaledScreenWidth);
            }
        }
        graphics.nextStratum();
        this.profilerPieChart.setBottomOffset(10);
        if (showFpsCharts()) {
            int maxWidth = scaledScreenWidth / 2;
            this.fpsChart.extractRenderState(graphics, 0, this.fpsChart.getWidth(maxWidth), scaledScreenHeight);
            if (this.tickTimeLogger.size() > 0) {
                int width = this.tpsChart.getWidth(maxWidth);
                this.tpsChart.extractRenderState(graphics, scaledScreenWidth - width, width, scaledScreenHeight);
            }
            this.profilerPieChart.setBottomOffset(this.tpsChart.getFullHeight());
        }
        if (showNetworkCharts() && this.minecraft.getConnection() != null) {
            int maxWidth2 = scaledScreenWidth / 2;
            if (!this.minecraft.isLocalServer()) {
                this.bandwidthChart.extractRenderState(graphics, 0, this.bandwidthChart.getWidth(maxWidth2), scaledScreenHeight);
            }
            int width2 = this.pingChart.getWidth(maxWidth2);
            this.pingChart.extractRenderState(graphics, scaledScreenWidth - width2, width2, scaledScreenHeight);
            this.profilerPieChart.setBottomOffset(this.pingChart.getFullHeight());
        }
        Zone ignored = profiler.zone("profilerPie");
        try {
            this.profilerPieChart.extractRenderState(graphics, scaledScreenWidth, scaledScreenHeight);
            if (ignored != null) {
                ignored.close();
            }
            graphics.pose().popMatrix();
            profiler.pop();
        } catch (Throwable th) {
            if (ignored != null) {
                try {
                    ignored.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public void clearColumnCache() {
        this.leftColumn.clear();
        this.rightColumn.clear();
    }

    private static String formatChart(final KeyMapping keyDebugModifier, final KeyMapping keybind, final String name, final boolean status) {
        return formatKeybind(keyDebugModifier, keybind) + " " + name + " " + (status ? "visible" : "hidden");
    }

    private static String formatKeybind(final KeyMapping keyDebugModifier, final KeyMapping keybind) {
        return "[" + (keyDebugModifier.isUnbound() ? LocalTime.ROOT_LOCALE : keyDebugModifier.getTranslatedKeyMessage().getString() + "+") + keybind.getTranslatedKeyMessage().getString() + "]";
    }

    private ServerLevel getServerLevel() {
        IntegratedServer server;
        if (this.minecraft.level != null && (server = this.minecraft.getSingleplayerServer()) != null) {
            return server.getLevel(this.minecraft.level.dimension());
        }
        return null;
    }

    private Level getLevel() {
        if (this.minecraft.level == null) {
            return null;
        }
        return (Level) DataFixUtils.orElse(Optional.ofNullable(this.minecraft.getSingleplayerServer()).flatMap(s -> {
            return Optional.ofNullable(s.getLevel(this.minecraft.level.dimension()));
        }), this.minecraft.level);
    }

    private LevelChunk getServerChunk() {
        if (this.minecraft.level == null || this.lastPos == null) {
            return null;
        }
        if (this.serverChunk == null) {
            ServerLevel level = getServerLevel();
            if (level == null) {
                return null;
            }
            this.serverChunk = level.getChunkSource().getChunkFuture(this.lastPos.x(), this.lastPos.z(), ChunkStatus.FULL, false).thenApply(chunkResult -> {
                return (LevelChunk) chunkResult.orElse(null);
            });
        }
        return this.serverChunk.getNow(null);
    }

    private LevelChunk getClientChunk() {
        if (this.minecraft.level == null || this.lastPos == null) {
            return null;
        }
        if (this.clientChunk == null) {
            this.clientChunk = this.minecraft.level.getChunk(this.lastPos.x(), this.lastPos.z());
        }
        return this.clientChunk;
    }

    public boolean showDebugScreen() {
        DebugScreenEntryList entries = this.minecraft.debugEntries;
        return (entries.isOverlayVisible() || !entries.getCurrentlyEnabled().isEmpty()) && !(this.minecraft.gui.hud.isHidden() && this.minecraft.gui.screen() == null);
    }

    public boolean showProfilerChart() {
        return this.minecraft.debugEntries.isOverlayVisible() && this.renderProfilerChart;
    }

    public boolean showNetworkCharts() {
        return this.minecraft.debugEntries.isOverlayVisible() && this.renderNetworkCharts;
    }

    public boolean showFpsCharts() {
        return this.minecraft.debugEntries.isOverlayVisible() && this.renderFpsCharts;
    }

    public boolean showLightmapTexture() {
        return this.minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.LIGHTMAP_TEXTURE);
    }

    public void toggleNetworkCharts() {
        this.renderNetworkCharts = (this.minecraft.debugEntries.isOverlayVisible() && this.renderNetworkCharts) ? false : true;
        if (this.renderNetworkCharts) {
            this.minecraft.debugEntries.setOverlayVisible(true);
            this.renderFpsCharts = false;
        }
    }

    public void toggleFpsCharts() {
        this.renderFpsCharts = (this.minecraft.debugEntries.isOverlayVisible() && this.renderFpsCharts) ? false : true;
        if (this.renderFpsCharts) {
            this.minecraft.debugEntries.setOverlayVisible(true);
            this.renderNetworkCharts = false;
        }
    }

    public void toggleLightmapTexture() {
        DebugScreenEntryList entries = this.minecraft.debugEntries;
        boolean enable = !showLightmapTexture();
        entries.setStatus(DebugScreenEntries.LIGHTMAP_TEXTURE, enable ? DebugScreenEntryStatus.IN_OVERLAY : DebugScreenEntryStatus.NEVER);
        if (enable) {
            entries.setOverlayVisible(true);
        }
    }

    public void toggleProfilerChart() {
        this.renderProfilerChart = (this.minecraft.debugEntries.isOverlayVisible() && this.renderProfilerChart) ? false : true;
        if (this.renderProfilerChart) {
            this.minecraft.debugEntries.setOverlayVisible(true);
        }
    }

    public void logFrameDuration(final long frameDuration) {
        this.frameTimeLogger.logSample(frameDuration);
    }

    public LocalSampleLogger getTickTimeLogger() {
        return this.tickTimeLogger;
    }

    public LocalSampleLogger getPingLogger() {
        return this.pingLogger;
    }

    public LocalSampleLogger getBandwidthLogger() {
        return this.bandwidthLogger;
    }

    public ProfilerPieChart getProfilerPieChart() {
        return this.profilerPieChart;
    }

    public void logRemoteSample(final long[] sample, final RemoteDebugSampleType type) {
        LocalSampleLogger logger = this.remoteSupportingLoggers.get(type);
        if (logger != null) {
            logger.logFullSample(sample);
        }
    }

    public void reset() {
        this.tickTimeLogger.reset();
        this.pingLogger.reset();
        this.bandwidthLogger.reset();
    }
}
