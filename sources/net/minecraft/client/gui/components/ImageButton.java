package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/ImageButton.class */
public class ImageButton extends Button {
    protected final WidgetSprites sprites;

    public ImageButton(final int x, final int y, final int width, final int height, final WidgetSprites sprites, final Button.OnPress onPress) {
        this(x, y, width, height, sprites, onPress, CommonComponents.EMPTY);
    }

    public ImageButton(final int width, final int height, final WidgetSprites sprites, final Button.OnPress onPress, final Component message) {
        this(0, 0, width, height, sprites, onPress, message);
    }

    public ImageButton(final int x, final int y, final int width, final int height, final WidgetSprites sprites, final Button.OnPress onPress, final Component message) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.sprites = sprites;
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    public void extractContents(final GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, this.sprites.get(isActive(), isHighlighted()), getX(), getY(), this.width, this.height);
    }
}
