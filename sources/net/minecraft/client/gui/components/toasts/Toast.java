package net.minecraft.client.gui.components.toasts;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/toasts/Toast.class */
public interface Toast {
    public static final Object NO_TOKEN = new Object();
    public static final int DEFAULT_WIDTH = 160;
    public static final int SLOT_HEIGHT = 32;

    Visibility getWantedVisibility();

    void update(final ToastManager manager, final long fullyVisibleForMs);

    void extractRenderState(final GuiGraphicsExtractor graphics, final Font font, final long fullyVisibleForMs);

    default Holder<SoundEvent> getSoundEvent() {
        return null;
    }

    default Object getToken() {
        return NO_TOKEN;
    }

    default float xPos(final int screenWidth, final float visiblePortion) {
        return screenWidth - (width() * visiblePortion);
    }

    default float yPos(final int firstSlotIndex) {
        return firstSlotIndex * height();
    }

    default int width() {
        return 160;
    }

    default int height() {
        return 32;
    }

    default int occcupiedSlotCount() {
        return Mth.positiveCeilDiv(height(), 32);
    }

    default void onFinishedRendering() {
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/toasts/Toast$Visibility.class */
    public enum Visibility {
        SHOW(SoundEvents.UI_TOAST_IN),
        HIDE(SoundEvents.UI_TOAST_OUT);
        
        private final Holder<SoundEvent> soundEvent;

        Visibility(final Holder soundEvent) {
            this.soundEvent = soundEvent;
        }

        public void playSound(final SoundManager manager) {
            manager.play(SimpleSoundInstance.forUI(this.soundEvent, 1.0f, 1.0f));
        }
    }
}
