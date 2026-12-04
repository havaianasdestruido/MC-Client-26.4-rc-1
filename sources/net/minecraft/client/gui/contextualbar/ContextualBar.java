package net.minecraft.client.gui.contextualbar;

import com.mojang.blaze3d.platform.Window;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/contextualbar/ContextualBar.class */
public interface ContextualBar extends Renderable {
    public static final int WIDTH = 182;
    public static final int HEIGHT = 5;
    public static final int MARGIN_BOTTOM = 24;
    public static final ContextualBar EMPTY = new ContextualBar() { // from class: net.minecraft.client.gui.contextualbar.ContextualBar.1
        @Override // net.minecraft.client.gui.contextualbar.ContextualBar
        public void extractBackground(final GuiGraphicsExtractor graphics) {
        }

        @Override // net.minecraft.client.gui.components.Renderable
        public void extractRenderState(final GuiGraphicsExtractor graphics) {
        }
    };

    void extractBackground(GuiGraphicsExtractor graphics);

    default int left(final Window window) {
        return (window.getGuiScaledWidth() - WIDTH) / 2;
    }

    default int top(final Window window) {
        return (window.getGuiScaledHeight() - 24) - 5;
    }

    static void extractExperienceLevel(final GuiGraphicsExtractor graphics, final Font font, final int experienceLevel) {
        Component str = Component.translatable("gui.experience.level", Integer.valueOf(experienceLevel));
        int x = (graphics.guiWidth() - font.width(str)) / 2;
        Objects.requireNonNull(font);
        int y = ((graphics.guiHeight() - 24) - 9) - 2;
        graphics.text(font, str, x + 1, y, -16777216, false);
        graphics.text(font, str, x - 1, y, -16777216, false);
        graphics.text(font, str, x, y + 1, -16777216, false);
        graphics.text(font, str, x, y - 1, -16777216, false);
        graphics.text(font, str, x, y, -8323296, false);
    }
}
