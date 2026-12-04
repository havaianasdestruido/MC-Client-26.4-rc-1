package net.minecraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import net.minecraft.client.KeyMapping;

/* loaded from: client (1).jar:net/minecraft/client/ToggleKeyMapping.class */
public class ToggleKeyMapping extends KeyMapping {
    private final BooleanSupplier needsToggle;
    private boolean releasedByScreenWhenDown;
    private final boolean shouldRestore;

    public ToggleKeyMapping(final String name, final int value, final KeyMapping.Category category, final BooleanSupplier needsToggle, final boolean shouldRestore) {
        this(name, InputConstants.Type.KEYBOARD, value, category, needsToggle, shouldRestore);
    }

    public ToggleKeyMapping(final String name, final InputConstants.Type type, final int value, final KeyMapping.Category category, final BooleanSupplier needsToggle, final boolean shouldRestore) {
        super(name, type, value, category);
        this.needsToggle = needsToggle;
        this.shouldRestore = shouldRestore;
    }

    @Override // net.minecraft.client.KeyMapping
    protected boolean shouldSetOnIngameFocus() {
        return super.shouldSetOnIngameFocus() && !this.needsToggle.getAsBoolean();
    }

    @Override // net.minecraft.client.KeyMapping
    public void setDown(final boolean down) {
        if (this.needsToggle.getAsBoolean()) {
            if (down) {
                super.setDown(!isDown());
                return;
            }
            return;
        }
        super.setDown(down);
    }

    @Override // net.minecraft.client.KeyMapping
    protected void release() {
        if ((this.needsToggle.getAsBoolean() && isDown()) || this.releasedByScreenWhenDown) {
            this.releasedByScreenWhenDown = true;
        }
        reset();
    }

    public boolean shouldRestoreStateOnScreenClosed() {
        boolean shouldRestore = this.shouldRestore && this.needsToggle.getAsBoolean() && this.key.getType() == InputConstants.Type.KEYBOARD && this.releasedByScreenWhenDown;
        this.releasedByScreenWhenDown = false;
        return shouldRestore;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void reset() {
        super.setDown(false);
    }
}
