package net.minecraft.network.chat.contents;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ExtraCodecs;

/* loaded from: client (1).jar:net/minecraft/network/chat/contents/TranslatableContents.class */
public class TranslatableContents implements ComponentContents {
    private final String key;
    private final String fallback;
    private final Object[] args;
    private Language decomposedWith;
    private List<FormattedText> decomposedParts = ImmutableList.of();
    public static final Object[] NO_ARGS = new Object[0];
    private static final Codec<Object> PRIMITIVE_ARG_CODEC = ExtraCodecs.JAVA.validate(TranslatableContents::filterAllowedArguments);
    private static final Codec<Object> ARG_CODEC = Codec.either(PRIMITIVE_ARG_CODEC, ComponentSerialization.CODEC).xmap(e -> {
        return e.map(o -> {
            return o;
        }, component -> {
            return Objects.requireNonNullElse(component.tryCollapseToString(), component);
        });
    }, o -> {
        if (o instanceof Component) {
            Component c = (Component) o;
            return Either.right(c);
        }
        return Either.left(o);
    });
    public static final MapCodec<TranslatableContents> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.STRING.fieldOf("translate").forGetter(o -> {
            return o.key;
        }), Codec.STRING.lenientOptionalFieldOf("fallback").forGetter(o2 -> {
            return Optional.ofNullable(o2.fallback);
        }), ARG_CODEC.listOf().optionalFieldOf("with").forGetter(o3 -> {
            return adjustArgs(o3.args);
        })).apply(i, TranslatableContents::create);
    });
    private static final FormattedText TEXT_PERCENT = FormattedText.of("%");
    private static final FormattedText TEXT_NULL = FormattedText.of("null");
    private static final Pattern FORMAT_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    private static DataResult<Object> filterAllowedArguments(final Object result) {
        if (!isAllowedPrimitiveArgument(result)) {
            return DataResult.error(() -> {
                return "This value needs to be parsed as component";
            });
        }
        return DataResult.success(result);
    }

    public static boolean isAllowedPrimitiveArgument(final Object object) {
        return (object instanceof Number) || (object instanceof Boolean) || (object instanceof String);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Optional<List<Object>> adjustArgs(final Object[] args) {
        return args.length == 0 ? Optional.empty() : Optional.of(Arrays.asList(args));
    }

    private static Object[] adjustArgs(final Optional<List<Object>> args) {
        return (Object[]) args.map(a -> {
            return a.isEmpty() ? NO_ARGS : a.toArray();
        }).orElse(NO_ARGS);
    }

    private static TranslatableContents create(final String key, final Optional<String> fallback, final Optional<List<Object>> args) {
        return new TranslatableContents(key, fallback.orElse(null), adjustArgs(args));
    }

    public TranslatableContents(final String key, final String fallback, final Object[] args) {
        this.key = key;
        this.fallback = fallback;
        this.args = args;
    }

    @Override // net.minecraft.network.chat.ComponentContents
    public MapCodec<TranslatableContents> codec() {
        return MAP_CODEC;
    }

    private void decompose() {
        Language currentLanguage = Language.getInstance();
        if (currentLanguage == this.decomposedWith) {
            return;
        }
        this.decomposedWith = currentLanguage;
        String format = this.fallback != null ? currentLanguage.getOrDefault(this.key, this.fallback) : currentLanguage.getOrDefault(this.key);
        try {
            ImmutableList.Builder<FormattedText> parts = ImmutableList.builder();
            Objects.requireNonNull(parts);
            decomposeTemplate(format, (v1) -> {
                r2.add(v1);
            });
            this.decomposedParts = parts.build();
        } catch (TranslatableFormatException e) {
            this.decomposedParts = ImmutableList.of(FormattedText.of(format));
        }
    }

    private void decomposeTemplate(final String template, final Consumer<FormattedText> decomposedParts) {
        int i;
        Matcher matcher = FORMAT_PATTERN.matcher(template);
        int replacementIndex = 0;
        int current = 0;
        while (matcher.find(current)) {
            try {
                int start = matcher.start();
                int end = matcher.end();
                if (start > current) {
                    String prefix = template.substring(current, start);
                    if (prefix.indexOf(37) != -1) {
                        throw new IllegalArgumentException();
                    }
                    decomposedParts.accept(FormattedText.of(prefix));
                }
                String formatType = matcher.group(2);
                String formatString = template.substring(start, end);
                if ("%".equals(formatType) && "%%".equals(formatString)) {
                    decomposedParts.accept(TEXT_PERCENT);
                } else if ("s".equals(formatType)) {
                    String possiblePositionIndex = matcher.group(1);
                    if (possiblePositionIndex != null) {
                        i = Integer.parseInt(possiblePositionIndex) - 1;
                    } else {
                        i = replacementIndex;
                        replacementIndex++;
                    }
                    int index = i;
                    decomposedParts.accept(getArgument(index));
                } else {
                    throw new TranslatableFormatException(this, "Unsupported format: '" + formatString + "'");
                }
                current = end;
            } catch (IllegalArgumentException e) {
                throw new TranslatableFormatException(this, e);
            }
        }
        if (current < template.length()) {
            String tail = template.substring(current);
            if (tail.indexOf(37) != -1) {
                throw new IllegalArgumentException();
            }
            decomposedParts.accept(FormattedText.of(tail));
        }
    }

    private FormattedText getArgument(final int index) {
        if (index < 0 || index >= this.args.length) {
            throw new TranslatableFormatException(this, index);
        }
        Object arg = this.args[index];
        if (!(arg instanceof Component)) {
            return arg == null ? TEXT_NULL : FormattedText.of(arg.toString());
        }
        Component componentArg = (Component) arg;
        return componentArg;
    }

    @Override // net.minecraft.network.chat.ComponentContents
    public <T> Optional<T> visitUnbounded(final FormattedText.StyledContentConsumer<T> output, final Style currentStyle) {
        decompose();
        for (FormattedText part : this.decomposedParts) {
            Optional<T> result = part.visitUnbounded(output, currentStyle);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    @Override // net.minecraft.network.chat.ComponentContents
    public <T> Optional<T> visitUnbounded(final FormattedText.ContentConsumer<T> output) {
        decompose();
        int decomposedPartsSize = this.decomposedParts.size();
        for (int i = 0; i < decomposedPartsSize; i++) {
            Optional<T> result = this.decomposedParts.get(i).visitUnbounded(output);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    @Override // net.minecraft.network.chat.ComponentContents
    public MutableComponent resolve(final ResolutionContext context, final int recursionDepth) throws CommandSyntaxException {
        Object[] argsCopy = new Object[this.args.length];
        for (int i = 0; i < argsCopy.length; i++) {
            Object param = this.args[i];
            if (param instanceof Component) {
                Component component = (Component) param;
                argsCopy[i] = ComponentUtils.resolve(context, component, recursionDepth);
            } else {
                argsCopy[i] = param;
            }
        }
        return MutableComponent.create(new TranslatableContents(this.key, this.fallback, argsCopy));
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof TranslatableContents) {
            TranslatableContents that = (TranslatableContents) o;
            if (Objects.equals(this.key, that.key) && Objects.equals(this.fallback, that.fallback) && Arrays.equals(this.args, that.args)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        int result = Objects.hashCode(this.key);
        return (31 * ((31 * result) + Objects.hashCode(this.fallback))) + Arrays.hashCode(this.args);
    }

    public String toString() {
        return "translation{key='" + this.key + "'" + (this.fallback != null ? ", fallback='" + this.fallback + "'" : LocalTime.ROOT_LOCALE) + ", args=" + Arrays.toString(this.args) + "}";
    }

    public String getKey() {
        return this.key;
    }

    public String getFallback() {
        return this.fallback;
    }

    public Object[] getArgs() {
        return this.args;
    }
}
