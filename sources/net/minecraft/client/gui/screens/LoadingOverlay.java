package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.VanillaTextureProvider2d;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/LoadingOverlay.class */
public class LoadingOverlay extends Overlay {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Identifier MOJANG_STUDIOS_LOGO_LOCATION = Identifier.withDefaultNamespace("textures/gui/title/mojangstudios.png");
    private static final int LOGO_BACKGROUND_COLOR = ARGB.color(255, 239, 50, 61);
    private static final int LOGO_BACKGROUND_COLOR_DARK = ARGB.color(255, 0, 0, 0);
    private static final IntSupplier BRAND_BACKGROUND = () -> {
        return Minecraft.getInstance().options.darkMojangStudiosBackground().get().booleanValue() ? LOGO_BACKGROUND_COLOR_DARK : LOGO_BACKGROUND_COLOR;
    };
    private static final int LOGO_SCALE = 240;
    private static final float LOGO_QUARTER_FLOAT = 60.0f;
    private static final int LOGO_QUARTER = 60;
    private static final int LOGO_HALF = 120;
    private static final float LOGO_OVERLAP = 0.0625f;
    private static final float PROGRESS_RETENTION_PER_TICK = 0.85f;
    public static final long FADE_OUT_TIME = 1000;
    public static final long FADE_IN_TIME = 500;
    private final Minecraft minecraft;
    private final ReloadInstance reload;
    private final Consumer<Optional<Throwable>> onFinish;
    private final boolean fadeIn;
    private float currentProgress;
    private long fadeOutStart = -1;
    private long fadeInStart = -1;

    public LoadingOverlay(final Minecraft minecraft, final ReloadInstance reload, final Consumer<Optional<Throwable>> onFinish, final boolean fadeIn) {
        this.minecraft = minecraft;
        this.reload = reload;
        this.onFinish = onFinish;
        this.fadeIn = fadeIn;
    }

    public static void registerTextures(final TextureManager textureManager) {
        textureManager.registerProvider(MOJANG_STUDIOS_LOGO_LOCATION, new VanillaTextureProvider2d());
    }

    private static int replaceAlpha(final int color, final int alpha) {
        return (color & 16777215) | (alpha << 24);
    }

    @Override // net.minecraft.client.gui.screens.Overlay, net.minecraft.client.gui.components.Updatable
    public void update(final DeltaTracker deltaTracker) {
        if (this.fadeIn && this.fadeInStart == -1) {
            this.fadeInStart = Util.getMillis();
        }
        float progressDelta = 1.0f - ((float) Math.pow(0.8500000238418579d, deltaTracker.getRealtimeDeltaTicks()));
        this.currentProgress = Math.clamp(Mth.lerp(progressDelta, this.currentProgress, this.reload.getActualProgress()), 0.0f, 1.0f);
        if (fadeOutAnim() >= 2.0f) {
            this.minecraft.gui.setOverlay(null);
        }
    }

    private float fadeOutAnim() {
        if (this.fadeOutStart > -1) {
            return ((float) (Util.getMillis() - this.fadeOutStart)) / 1000.0f;
        }
        return -1.0f;
    }

    private float fadeInAnim() {
        if (this.fadeInStart > -1) {
            return ((float) (Util.getMillis() - this.fadeInStart)) / 500.0f;
        }
        return -1.0f;
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        float logoAlpha;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float fadeOutAnim = fadeOutAnim();
        float fadeInAnim = fadeInAnim();
        if (fadeOutAnim >= 1.0f) {
            Screen screen = this.minecraft.gui.screen();
            if (screen != null) {
                graphics.extractWithoutMouse(() -> {
                    screen.extractRenderStateWithTooltipAndSubtitles(graphics);
                });
            } else {
                this.minecraft.gui.hud.extractDeferredSubtitles();
            }
            int alpha = Mth.ceil((1.0f - Math.clamp(fadeOutAnim - 1.0f, 0.0f, 1.0f)) * 255.0f);
            graphics.nextStratum();
            graphics.fill(0, 0, width, height, replaceAlpha(BRAND_BACKGROUND.getAsInt(), alpha));
            logoAlpha = 1.0f - Math.clamp(fadeOutAnim - 1.0f, 0.0f, 1.0f);
        } else if (this.fadeIn) {
            if (this.minecraft.gui.screen() != null && fadeInAnim < 1.0f) {
                this.minecraft.gui.screen().extractRenderStateWithTooltipAndSubtitles(graphics);
            } else {
                this.minecraft.gui.hud.extractDeferredSubtitles();
            }
            int alpha2 = Mth.ceil(Math.clamp(fadeInAnim, 0.15d, 1.0d) * 255.0d);
            graphics.nextStratum();
            graphics.fill(0, 0, width, height, replaceAlpha(BRAND_BACKGROUND.getAsInt(), alpha2));
            logoAlpha = Math.clamp(fadeInAnim, 0.0f, 1.0f);
        } else {
            ARGB.setVector4fFromARGB32(this.minecraft.gameRenderer.gameRenderState().guiRenderState.clearColorOverride, BRAND_BACKGROUND.getAsInt());
            logoAlpha = 1.0f;
        }
        int contentX = (int) (graphics.guiWidth() * 0.5d);
        int logoY = (int) (graphics.guiHeight() * 0.5d);
        double logoHeight = Math.min(graphics.guiWidth() * 0.75d, graphics.guiHeight()) * 0.25d;
        int logoHeightHalf = (int) (logoHeight * 0.5d);
        double contentWidth = logoHeight * 4.0d;
        int logoWidthHalf = (int) (contentWidth * 0.5d);
        int color = ARGB.white(logoAlpha);
        graphics.blit(GuiPipeline.MOJANG_LOGO, MOJANG_STUDIOS_LOGO_LOCATION, contentX - logoWidthHalf, logoY - logoHeightHalf, -0.0625f, 0.0f, logoWidthHalf, (int) logoHeight, 120, 60, 120, 120, color);
        graphics.blit(GuiPipeline.MOJANG_LOGO, MOJANG_STUDIOS_LOGO_LOCATION, contentX, logoY - logoHeightHalf, 0.0625f, LOGO_QUARTER_FLOAT, logoWidthHalf, (int) logoHeight, 120, 60, 120, 120, color);
        int barY = (int) (graphics.guiHeight() * 0.8325d);
        if (fadeOutAnim < 1.0f) {
            extractProgressBar(graphics, (width / 2) - logoWidthHalf, barY - 5, (width / 2) + logoWidthHalf, barY + 5, 1.0f - Math.clamp(fadeOutAnim, 0.0f, 1.0f));
        }
    }

    @Override // net.minecraft.client.gui.screens.Overlay
    public void tick() {
        if (this.fadeOutStart == -1 && this.reload.isDone() && isReadyToFadeOut()) {
            try {
                this.reload.checkExceptions();
                this.onFinish.accept(Optional.empty());
            } catch (Throwable t) {
                this.onFinish.accept(Optional.of(t));
            }
            this.fadeOutStart = Util.getMillis();
            if (this.minecraft.gui.screen() != null) {
                Window window = this.minecraft.getWindow();
                this.minecraft.gui.screen().init(window.getGuiScaledWidth(), window.getGuiScaledHeight());
            }
        }
    }

    private boolean isReadyToFadeOut() {
        return !this.fadeIn || (this.fadeInStart > -1 && Util.getMillis() - this.fadeInStart >= 1000);
    }

    private void extractProgressBar(final GuiGraphicsExtractor graphics, final int x0, final int y0, final int x1, final int y1, final float fade) {
        int width = Mth.ceil(((x1 - x0) - 2) * this.currentProgress);
        int alpha = Math.round(fade * 255.0f);
        int white = ARGB.color(alpha, 255, 255, 255);
        graphics.fill(x0 + 2, y0 + 2, x0 + width, y1 - 2, white);
        graphics.fill(x0 + 1, y0, x1 - 1, y0 + 1, white);
        graphics.fill(x0 + 1, y1, x1 - 1, y1 - 1, white);
        graphics.fill(x0, y0, x0 + 1, y1, white);
        graphics.fill(x1, y0, x1 - 1, y1, white);
    }
}
