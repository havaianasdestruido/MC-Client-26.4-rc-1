package net.minecraft.client.gui.narration;

import java.util.Collection;
import java.util.List;
import net.minecraft.client.gui.components.TabOrderedElement;

/* loaded from: client (1).jar:net/minecraft/client/gui/narration/NarratableEntry.class */
public interface NarratableEntry extends NarrationSupplier, TabOrderedElement {
    NarrationPriority narrationPriority(NarrationTrigger narrationTrigger);

    default boolean isActive() {
        return true;
    }

    default Collection<? extends NarratableEntry> getNarratables() {
        return List.of(this);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/narration/NarratableEntry$NarrationPriority.class */
    public enum NarrationPriority {
        NONE,
        HOVERED,
        FOCUSED;

        public boolean isTerminal() {
            return this == FOCUSED;
        }

        public static NarrationPriority of(final boolean focused, final boolean hovered, final NarrationTrigger narrationTrigger) {
            if (narrationTrigger != NarrationTrigger.MOUSE || hovered) {
                return focused ? FOCUSED : hovered ? HOVERED : NONE;
            }
            return NONE;
        }
    }
}
