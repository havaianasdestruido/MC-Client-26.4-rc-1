package net.minecraft.network.chat;

import com.mojang.brigadier.Message;
import com.mojang.datafixers.util.Either;
import java.net.URI;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.ObjectContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.data.DataSource;
import net.minecraft.network.chat.contents.objects.ObjectInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CompilableString;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.ChunkPos;

/* loaded from: client (1).jar:net/minecraft/network/chat/Component.class */
public interface Component extends Message, FormattedText {
    public static final int STRING_SIZE_LIMIT = 1048576;

    Style getStyle();

    ComponentContents getContents();

    List<Component> getSiblings();

    FormattedCharSequence getVisualOrderText();

    default String getString() {
        return super.getString(STRING_SIZE_LIMIT);
    }

    default String tryCollapseToString() {
        ComponentContents contents = getContents();
        if (contents instanceof PlainTextContents) {
            PlainTextContents text = (PlainTextContents) contents;
            if (getSiblings().isEmpty() && getStyle().isEmpty()) {
                return text.text();
            }
            return null;
        }
        return null;
    }

    default MutableComponent plainCopy() {
        return MutableComponent.create(getContents());
    }

    default MutableComponent copy() {
        return new MutableComponent(getContents(), new ArrayList(getSiblings()), getStyle());
    }

    @Override // net.minecraft.network.chat.FormattedText
    default <T> Optional<T> visitUnbounded(final FormattedText.StyledContentConsumer<T> output, final Style parentStyle) {
        Style selfStyle = getStyle().applyTo(parentStyle);
        Optional<T> selfResult = getContents().visitUnbounded(output, selfStyle);
        if (selfResult.isPresent()) {
            return selfResult;
        }
        for (Component sibling : getSiblings()) {
            Optional<T> result = sibling.visitUnbounded(output, selfStyle);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    @Override // net.minecraft.network.chat.FormattedText
    default <T> Optional<T> visitUnbounded(final FormattedText.ContentConsumer<T> output) {
        Optional<T> selfResult = getContents().visitUnbounded(output);
        if (selfResult.isPresent()) {
            return selfResult;
        }
        for (Component sibling : getSiblings()) {
            Optional<T> result = sibling.visitUnbounded(output);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    static Component nullToEmpty(final String text) {
        return text != null ? literal(text) : CommonComponents.EMPTY;
    }

    static MutableComponent literal(final String text) {
        return MutableComponent.create(PlainTextContents.create(text));
    }

    static MutableComponent translatable(final String key) {
        return MutableComponent.create(new TranslatableContents(key, null, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatable(final String key, final Object... args) {
        return MutableComponent.create(new TranslatableContents(key, null, args));
    }

    static MutableComponent translatableEscape(final String key, final Object... args) {
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (!TranslatableContents.isAllowedPrimitiveArgument(arg) && !(arg instanceof Component)) {
                args[i] = String.valueOf(arg);
            }
        }
        return translatable(key, args);
    }

    static MutableComponent translatableWithFallback(final String key, final String fallback) {
        return MutableComponent.create(new TranslatableContents(key, fallback, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatableWithFallback(final String key, final String fallback, final Object... args) {
        return MutableComponent.create(new TranslatableContents(key, fallback, args));
    }

    static MutableComponent empty() {
        return MutableComponent.create(PlainTextContents.EMPTY);
    }

    static MutableComponent keybind(final String name) {
        return MutableComponent.create(new KeybindContents(name));
    }

    static MutableComponent nbt(final CompilableString<NbtPathArgument.NbtPath> nbtPath, final boolean interpreting, final boolean plain, final Optional<Component> separator, final DataSource dataSource) {
        return MutableComponent.create(new NbtContents(nbtPath, interpreting, plain, separator, dataSource));
    }

    static MutableComponent score(final CompilableString<EntitySelector> pattern, final String objective) {
        return MutableComponent.create(new ScoreContents(Either.left(pattern), objective));
    }

    static MutableComponent score(final String name, final String objective) {
        return MutableComponent.create(new ScoreContents(Either.right(name), objective));
    }

    static MutableComponent selector(final CompilableString<EntitySelector> pattern, final Optional<Component> separator) {
        return MutableComponent.create(new SelectorContents(pattern, separator));
    }

    static MutableComponent object(final ObjectInfo info) {
        return MutableComponent.create(new ObjectContents(info, Optional.empty()));
    }

    static MutableComponent object(final ObjectInfo info, final Component fallback) {
        return MutableComponent.create(new ObjectContents(info, Optional.of(fallback)));
    }

    static Component translationArg(final Date date) {
        return literal(date.toString());
    }

    static Component translationArg(final Message message) {
        if (message instanceof Component) {
            Component component = (Component) message;
            return component;
        }
        return literal(message.getString());
    }

    static Component translationArg(final UUID uuid) {
        return literal(uuid.toString());
    }

    static Component translationArg(final Identifier id) {
        return literal(id.toString());
    }

    static Component translationArg(final ChunkPos chunkPos) {
        return literal(chunkPos.toString());
    }

    static Component translationArg(final URI uri) {
        return literal(uri.toString());
    }
}
