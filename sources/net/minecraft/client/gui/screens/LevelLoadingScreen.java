package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Objects;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.progress.ChunkLoadStatusView;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/LevelLoadingScreen.class */
public class LevelLoadingScreen extends Screen {
    private static final long NARRATION_DELAY_MS = 2000;
    private static final int PROGRESS_BAR_WIDTH = 200;
    private LevelLoadTracker loadTracker;
    private float smoothedProgress;
    private long lastNarration;
    private Reason reason;
    private TextureAtlasSprite cachedNetherPortalSprite;
    private static final Component DOWNLOADING_TERRAIN_TEXT = Component.translatable("multiplayer.downloadingTerrain");
    private static final Component READY_TO_PLAY_TEXT = Component.translatable("narrator.ready_to_play");
    private static final Object2IntMap<ChunkStatus> COLORS = (Object2IntMap) Util.make(new Object2IntOpenHashMap(), map -> {
        map.defaultReturnValue(0);
        map.put(ChunkStatus.EMPTY, 5526612);
        map.put(ChunkStatus.STRUCTURE_STARTS, 10066329);
        map.put(ChunkStatus.STRUCTURE_REFERENCES, 6250897);
        map.put(ChunkStatus.NOISE_BIOMES, 8434258);
        map.put(ChunkStatus.BIOMES, 2254370);
        map.put(ChunkStatus.TERRAIN, 3159410);
        map.put(ChunkStatus.FEATURES, 2213376);
        map.put(ChunkStatus.INITIALIZE_LIGHT, 13421772);
        map.put(ChunkStatus.LIGHT, 16769184);
        map.put(ChunkStatus.SPAWN, 15884384);
        map.put(ChunkStatus.FULL, 16777215);
    });

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/LevelLoadingScreen$Reason.class */
    public enum Reason {
        NETHER_PORTAL,
        END_PORTAL,
        OTHER
    }

    public LevelLoadingScreen(final LevelLoadTracker loadTracker, final Reason reason) {
        super(GameNarrator.NO_TITLE);
        this.lastNarration = -1L;
        this.loadTracker = loadTracker;
        this.reason = reason;
    }

    public void update(final LevelLoadTracker loadTracker, final Reason reason) {
        this.loadTracker = loadTracker;
        this.reason = reason;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected boolean shouldNarrateNavigation() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void updateNarratedWidget(final NarrationElementOutput output) {
        if (this.loadTracker.hasProgress()) {
            output.add(NarratedElementType.TITLE, Component.translatable("loading.progress", Integer.valueOf(Mth.floor(this.loadTracker.serverProgress() * 100.0f))));
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        this.smoothedProgress += (this.loadTracker.serverProgress() - this.smoothedProgress) * 0.2f;
        if (this.loadTracker.isLevelReady()) {
            onClose();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        int textTop;
        super.extractRenderState(graphics);
        long current = Util.getMillis();
        if (current - this.lastNarration > NARRATION_DELAY_MS) {
            this.lastNarration = current;
            triggerImmediateNarration(true);
        }
        int xCenter = this.width / 2;
        int yCenter = this.height / 2;
        ChunkLoadStatusView statusView = this.loadTracker.statusView();
        if (statusView != null) {
            extractChunksForRendering(graphics, xCenter, yCenter, 2, 0, statusView, false);
            int radius = yCenter - (statusView.radius() * 2);
            Objects.requireNonNull(this.font);
            textTop = radius - (9 * 3);
        } else {
            textTop = yCenter - 50;
        }
        graphics.centeredText(this.font, DOWNLOADING_TERRAIN_TEXT, xCenter, textTop, -1);
        if (this.loadTracker.hasProgress()) {
            Objects.requireNonNull(this.font);
            drawProgressBar(graphics, xCenter - 100, textTop + 9 + 3, 200, 2, this.smoothedProgress);
        }
    }

    private void drawProgressBar(final GuiGraphicsExtractor graphics, final int left, final int top, final int width, final int height, final float progress) {
        graphics.fill(left, top, left + width, top + height, -16777216);
        graphics.fill(left, top, left + Math.round(progress * width), top + height, CommonColors.GREEN);
    }

    public static void extractChunksForRendering(final GuiGraphicsExtractor graphics, final int xCenter, final int yCenter, final int size, final int margin, final ChunkLoadStatusView statusView, final boolean showCenter) {
        int width = size + margin;
        int diameter = (statusView.radius() * 2) + 1;
        int totalWidth = (diameter * width) - margin;
        int xStart = xCenter - (totalWidth / 2);
        int yStart = yCenter - (totalWidth / 2);
        if (showCenter) {
            int centerWidth = (width / 2) + 1;
            graphics.fill(xCenter - centerWidth, yCenter - centerWidth, xCenter + centerWidth, yCenter + centerWidth, CommonColors.RED);
        }
        for (int x = 0; x < diameter; x++) {
            for (int z = 0; z < diameter; z++) {
                ChunkStatus status = statusView.get(x, z);
                int xCellStart = xStart + (x * width);
                int yCellStart = yStart + (z * width);
                graphics.fill(xCellStart, yCellStart, xCellStart + size, yCellStart + size, ARGB.opaque(COLORS.getInt(status)));
            }
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        switch (this.reason.ordinal()) {
            case 0:
                graphics.blitSprite(GuiPipeline.OPAQUE_TEXTURED_BACKGROUND, getNetherPortalSprite(), 0, 0, graphics.guiWidth(), graphics.guiHeight());
                return;
            case 1:
                TextureManager textureManager = Minecraft.getInstance().getTextureManager();
                TextureHandle skyTexture = textureManager.getTexture(AbstractEndPortalRenderer.END_SKY_LOCATION);
                TextureHandle portalTexture = textureManager.getTexture(AbstractEndPortalRenderer.END_PORTAL_LOCATION);
                TextureSetup textureSetup = TextureSetup.doubleTexture(skyTexture.textureView(), skyTexture.sampler(), portalTexture.textureView(), portalTexture.sampler());
                graphics.fill(GuiPipeline.END_PORTAL, textureSetup, 0, 0, this.width, this.height);
                return;
            case 2:
                extractPanorama(graphics);
                extractBlurredBackground(graphics);
                extractMenuBackground(graphics);
                return;
            default:
                return;
        }
    }

    private TextureAtlasSprite getNetherPortalSprite() {
        if (this.cachedNetherPortalSprite != null) {
            return this.cachedNetherPortalSprite;
        }
        this.cachedNetherPortalSprite = this.minecraft.getModelManager().getBlockStateModelSet().getParticleMaterial(Blocks.NETHER_PORTAL.defaultBlockState()).sprite();
        return this.cachedNetherPortalSprite;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.getNarrator().saySystemNow(READY_TO_PLAY_TEXT);
        super.onClose();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return false;
    }
}
