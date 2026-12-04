package net.minecraft.network.chat;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jetbrains.annotations.CheckReturnValue;

/* loaded from: client (1).jar:net/minecraft/network/chat/ComponentUtils.class */
public class ComponentUtils {
    public static final String DEFAULT_SEPARATOR_TEXT = ", ";
    public static final Component DEFAULT_SEPARATOR = Component.literal(DEFAULT_SEPARATOR_TEXT).withStyle(ChatFormatting.GRAY);
    public static final Component DEFAULT_NO_STYLE_SEPARATOR = Component.literal(DEFAULT_SEPARATOR_TEXT);

    @CheckReturnValue
    public static MutableComponent mergeStyles(final MutableComponent component, final Style style) {
        if (style.isEmpty()) {
            return component;
        }
        Style inner = component.getStyle();
        if (inner.isEmpty()) {
            return component.setStyle(style);
        }
        if (inner.equals(style)) {
            return component;
        }
        return component.setStyle(inner.applyTo(style));
    }

    @CheckReturnValue
    public static Component mergeStyles(final Component component, final Style style) {
        if (style.isEmpty()) {
            return component;
        }
        Style inner = component.getStyle();
        if (inner.isEmpty()) {
            return component.copy().setStyle(style);
        }
        if (inner.equals(style)) {
            return component;
        }
        return component.copy().setStyle(inner.applyTo(style));
    }

    public static Optional<MutableComponent> resolve(final ResolutionContext context, final Optional<Component> component, final int recursionDepth) throws CommandSyntaxException {
        return component.isPresent() ? Optional.of(resolve(context, component.get(), recursionDepth)) : Optional.empty();
    }

    public static MutableComponent resolve(final ResolutionContext context, final Component component) throws CommandSyntaxException {
        return resolve(context, component, 0);
    }

    public static MutableComponent resolve(final ResolutionContext context, final Component component, final int recursionDepth) throws CommandSyntaxException {
        if (recursionDepth > context.depthLimit()) {
            switch (context.depthLimitBehavior()) {
                case DISCARD_REMAINING:
                    return CommonComponents.ELLIPSIS.copy();
                case STOP_PROCESSING_AND_COPY_REMAINING:
                    return component.copy();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }
        MutableComponent result = component.getContents().resolve(context, recursionDepth + 1);
        for (Component sibling : component.getSiblings()) {
            result.append(resolve(context, sibling, recursionDepth + 1));
        }
        return result.withStyle(resolveStyle(context, component.getStyle(), recursionDepth));
    }

    private static Style resolveStyle(final ResolutionContext context, final Style style, final int recursionDepth) throws CommandSyntaxException {
        HoverEvent hoverEvent = style.getHoverEvent();
        if (hoverEvent instanceof HoverEvent.ShowText) {
            try {
                Component text = ((HoverEvent.ShowText) hoverEvent).value();
                HoverEvent resolved = new HoverEvent.ShowText(resolve(context, text, recursionDepth + 1));
                return style.withHoverEvent(resolved);
            } catch (Throwable th) {
                throw new MatchException(th.toString(), th);
            }
        }
        return style;
    }

    public static Component formatList(final Collection<String> values) {
        return formatAndSortList(values, v -> {
            return Component.literal(v).withStyle(ChatFormatting.GREEN);
        });
    }

    public static <T extends Comparable<T>> Component formatAndSortList(final Collection<T> values, final Function<T, Component> formatter) {
        if (values.isEmpty()) {
            return CommonComponents.EMPTY;
        }
        if (values.size() == 1) {
            return formatter.apply(values.iterator().next());
        }
        List<T> sorted = new ArrayList<>(values);
        sorted.sort((v0, v1) -> {
            return v0.compareTo(v1);
        });
        return formatList(sorted, formatter);
    }

    public static <T> Component formatList(final Collection<? extends T> values, final Function<T, Component> formatter) {
        return formatList(values, DEFAULT_SEPARATOR, formatter);
    }

    public static <T> MutableComponent formatList(final Collection<? extends T> values, final Optional<? extends Component> separator, final Function<T, Component> formatter) {
        return formatList(values, (Component) DataFixUtils.orElse(separator, DEFAULT_SEPARATOR), formatter);
    }

    public static Component formatList(final Collection<? extends Component> values, final Component separator) {
        return formatList(values, separator, Function.identity());
    }

    public static <T> MutableComponent formatList(final Collection<? extends T> values, final Component separator, final Function<T, Component> formatter) {
        if (values.isEmpty()) {
            return Component.empty();
        }
        if (values.size() == 1) {
            return formatter.apply(values.iterator().next()).copy();
        }
        MutableComponent result = Component.empty();
        boolean first = true;
        for (T value : values) {
            if (!first) {
                result.append(separator);
            }
            result.append(formatter.apply(value));
            first = false;
        }
        return result;
    }

    public static MutableComponent wrapInSquareBrackets(final Component inner) {
        return Component.translatable("chat.square_brackets", inner);
    }

    public static Component fromMessage(final Message message) {
        if (message instanceof Component) {
            Component component = (Component) message;
            return component;
        }
        return Component.literal(message.getString());
    }

    public static boolean isTranslationResolvable(final Component component) {
        if (component != null) {
            ComponentContents contents = component.getContents();
            if (contents instanceof TranslatableContents) {
                TranslatableContents translatable = (TranslatableContents) contents;
                String key = translatable.getKey();
                String fallback = translatable.getFallback();
                return fallback != null || Language.getInstance().has(key);
            }
            return true;
        }
        return true;
    }

    public static MutableComponent copyOnClickText(final String text) {
        return wrapInSquareBrackets(Component.literal(text).withStyle(s -> {
            return s.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.CopyToClipboard(text)).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.copy.click"))).withInsertion(text);
        }));
    }
}
