package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/RealmsButton.class */
public class RealmsButton extends Button {
    private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/realms_button"), Identifier.withDefaultNamespace("widget/realms_button_disabled"), Identifier.withDefaultNamespace("widget/realms_button_highlighted"));

    public RealmsButton(final int x, final int y, final int width, final int height, final Component message, final Button.OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    protected void extractContents(final GuiGraphicsExtractor graphics) {
        Identifier sprite = SPRITES.get(this.active, isHighlighted());
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getX(), getY(), getWidth(), getHeight(), ARGB.white(this.alpha));
        extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }
}
