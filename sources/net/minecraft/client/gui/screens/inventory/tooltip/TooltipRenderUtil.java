package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/tooltip/TooltipRenderUtil.class */
public class TooltipRenderUtil {
    private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("tooltip/background");
    private static final Identifier FRAME_SPRITE = Identifier.withDefaultNamespace("tooltip/frame");
    public static final int MOUSE_OFFSET = 12;
    private static final int PADDING = 3;
    public static final int PADDING_LEFT = 3;
    public static final int PADDING_RIGHT = 3;
    public static final int PADDING_TOP = 3;
    public static final int PADDING_BOTTOM = 3;
    private static final int MARGIN = 9;

    public static void extractTooltipBackground(final GuiGraphicsExtractor graphics, final int x, final int y, final int w, final int h, final Identifier style) {
        int x0 = (x - 3) - 9;
        int y0 = (y - 3) - 9;
        int paddedWidth = w + 3 + 3 + 18;
        int paddedHeight = h + 3 + 3 + 18;
        graphics.blitSprite(GuiPipeline.TEXTURED, getBackgroundSprite(style), x0, y0, paddedWidth, paddedHeight);
        graphics.blitSprite(GuiPipeline.TEXTURED, getFrameSprite(style), x0, y0, paddedWidth, paddedHeight);
    }

    private static Identifier getBackgroundSprite(final Identifier style) {
        if (style == null) {
            return BACKGROUND_SPRITE;
        }
        return style.withPath(path -> {
            return "tooltip/" + path + "_background";
        });
    }

    private static Identifier getFrameSprite(final Identifier style) {
        if (style == null) {
            return FRAME_SPRITE;
        }
        return style.withPath(path -> {
            return "tooltip/" + path + "_frame";
        });
    }
}
