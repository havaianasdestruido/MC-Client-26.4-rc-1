package net.minecraft.client.gui.components;

import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.joml.Matrix3x2f;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/SplashRenderer.class */
public class SplashRenderer {
    public static final SplashRenderer CHRISTMAS = new SplashRenderer(SplashManager.CHRISTMAS);
    public static final SplashRenderer NEW_YEAR = new SplashRenderer(SplashManager.NEW_YEAR);
    public static final SplashRenderer HALLOWEEN = new SplashRenderer(SplashManager.HALLOWEEN);
    private static final int WIDTH_OFFSET = 123;
    private static final int HEIGH_OFFSET = 69;
    private static final float TEXT_ANGLE = -0.34906584f;
    private final Component splash;

    public SplashRenderer(final Component splash) {
        this.splash = splash;
    }

    public void extractRenderState(final GuiGraphicsExtractor graphics, final int screenWidth, final Font font, final float alpha) {
        int textWidth = font.width(this.splash);
        ActiveTextCollector textRenderer = graphics.textRenderer();
        float textPhase = 1.8f - Mth.abs(Mth.sin((((float) (Util.getMillis() % 1000)) / 1000.0f) * 6.2831855f) * 0.1f);
        float textScale = (textPhase * 100.0f) / (textWidth + 32);
        Matrix3x2f transform = new Matrix3x2f(textRenderer.defaultParameters().pose()).translate((screenWidth / 2.0f) + 123.0f, 69.0f).rotate((float) TEXT_ANGLE).scale(textScale);
        ActiveTextCollector.Parameters renderParameters = textRenderer.defaultParameters().withOpacity(alpha).withPose(transform);
        textRenderer.accept(TextAlignment.LEFT, (-textWidth) / 2, -8, renderParameters, this.splash);
    }
}
