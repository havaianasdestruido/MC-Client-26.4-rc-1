package net.minecraft.network.chat;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.network.chat.FormattedText;

/* loaded from: client (1).jar:net/minecraft/network/chat/ComponentContents.class */
public interface ComponentContents {
    MapCodec<? extends ComponentContents> codec();

    default <T> Optional<T> visitUnbounded(final FormattedText.StyledContentConsumer<T> output, final Style currentStyle) {
        return Optional.empty();
    }

    default <T> Optional<T> visitUnbounded(final FormattedText.ContentConsumer<T> output) {
        return Optional.empty();
    }

    default MutableComponent resolve(final ResolutionContext context, final int recursionDepth) throws CommandSyntaxException {
        return MutableComponent.create(this);
    }
}
