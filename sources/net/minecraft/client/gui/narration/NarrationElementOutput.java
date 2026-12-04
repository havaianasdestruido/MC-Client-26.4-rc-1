package net.minecraft.client.gui.narration;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/narration/NarrationElementOutput.class */
public interface NarrationElementOutput {
    void add(final NarratedElementType type, final NarrationThunk<?> contents);

    NarrationElementOutput nest();

    NarrationTrigger narrationTrigger();

    default void add(final NarratedElementType type, final Component contents) {
        add(type, NarrationThunk.from(contents.getString()));
    }

    default void add(final NarratedElementType type, final String contents) {
        add(type, NarrationThunk.from(contents));
    }

    default void add(final NarratedElementType type, final Component... contents) {
        add(type, NarrationThunk.from((List<Component>) ImmutableList.copyOf(contents)));
    }
}
