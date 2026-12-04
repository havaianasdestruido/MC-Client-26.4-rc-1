package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.item.component.ResolvableProfile;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/PlayerFaceWidget.class */
public class PlayerFaceWidget extends AbstractWidget {
    private final ResolvableProfile skinProfile;
    private final int border;

    public PlayerFaceWidget(final int size, final int border, final ResolvableProfile skinProfile) {
        super(0, 0, size + (border * 2), size + (border * 2), CommonComponents.EMPTY);
        this.skinProfile = skinProfile;
        this.border = border;
        this.active = false;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), -16777216);
        PlayerFaceExtractor.extractRenderState(graphics, this.skinProfile, getX() + this.border, getY() + this.border, getWidth() - (this.border * 2));
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void playDownSound(final SoundManager soundManager) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
    }
}
