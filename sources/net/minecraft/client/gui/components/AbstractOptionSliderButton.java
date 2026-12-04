package net.minecraft.client.gui.components;

import net.minecraft.client.Options;
import net.minecraft.network.chat.CommonComponents;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractOptionSliderButton.class */
public abstract class AbstractOptionSliderButton extends AbstractSliderButton {
    protected final Options options;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractOptionSliderButton(final Options options, final int x, final int y, final int width, final int height, final double initialValue) {
        super(x, y, width, height, CommonComponents.EMPTY, initialValue);
        this.options = options;
    }
}
