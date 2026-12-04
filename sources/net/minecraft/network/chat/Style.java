package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/* loaded from: client (1).jar:net/minecraft/network/chat/Style.class */
public final class Style {
    public static final Style EMPTY = new Style(null, null, null, null, null, null, null, null, null, null, null);
    public static final int NO_SHADOW = 0;
    private final TextColor color;
    private final Integer shadowColor;
    private final Boolean bold;
    private final Boolean italic;
    private final Boolean underlined;
    private final Boolean strikethrough;
    private final Boolean obfuscated;
    private final ClickEvent clickEvent;
    private final HoverEvent hoverEvent;
    private final String insertion;
    private final FontDescription font;

    /* loaded from: client (1).jar:net/minecraft/network/chat/Style$Serializer.class */
    public static class Serializer {
        public static final MapCodec<Style> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
            return i.group(TextColor.CODEC.optionalFieldOf("color").forGetter(o -> {
                return Optional.ofNullable(o.color);
            }), ExtraCodecs.ARGB_COLOR_CODEC.optionalFieldOf("shadow_color").forGetter(o2 -> {
                return Optional.ofNullable(o2.shadowColor);
            }), Codec.BOOL.optionalFieldOf("bold").forGetter(o3 -> {
                return Optional.ofNullable(o3.bold);
            }), Codec.BOOL.optionalFieldOf("italic").forGetter(o4 -> {
                return Optional.ofNullable(o4.italic);
            }), Codec.BOOL.optionalFieldOf("underlined").forGetter(o5 -> {
                return Optional.ofNullable(o5.underlined);
            }), Codec.BOOL.optionalFieldOf("strikethrough").forGetter(o6 -> {
                return Optional.ofNullable(o6.strikethrough);
            }), Codec.BOOL.optionalFieldOf("obfuscated").forGetter(o7 -> {
                return Optional.ofNullable(o7.obfuscated);
            }), ClickEvent.CODEC.optionalFieldOf("click_event").forGetter(o8 -> {
                return Optional.ofNullable(o8.clickEvent);
            }), HoverEvent.CODEC.optionalFieldOf("hover_event").forGetter(o9 -> {
                return Optional.ofNullable(o9.hoverEvent);
            }), Codec.STRING.optionalFieldOf("insertion").forGetter(o10 -> {
                return Optional.ofNullable(o10.insertion);
            }), FontDescription.CODEC.optionalFieldOf("font").forGetter(o11 -> {
                return Optional.ofNullable(o11.font);
            })).apply(i, Style::create);
        });
        public static final Codec<Style> CODEC = MAP_CODEC.codec();
        public static final StreamCodec<RegistryFriendlyByteBuf, Style> TRUSTED_STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistriesTrusted(CODEC);
    }

    private static Style create(final Optional<TextColor> color, final Optional<Integer> shadowColor, final Optional<Boolean> bold, final Optional<Boolean> italic, final Optional<Boolean> underlined, final Optional<Boolean> strikethrough, final Optional<Boolean> obfuscated, final Optional<ClickEvent> clickEvent, final Optional<HoverEvent> hoverEvent, final Optional<String> insertion, final Optional<FontDescription> font) {
        Style result = new Style(color.orElse(null), shadowColor.orElse(null), bold.orElse(null), italic.orElse(null), underlined.orElse(null), strikethrough.orElse(null), obfuscated.orElse(null), clickEvent.orElse(null), hoverEvent.orElse(null), insertion.orElse(null), font.orElse(null));
        if (result.equals(EMPTY)) {
            return EMPTY;
        }
        return result;
    }

    private Style(final TextColor color, final Integer shadowColor, final Boolean bold, final Boolean italic, final Boolean underlined, final Boolean strikethrough, final Boolean obfuscated, final ClickEvent clickEvent, final HoverEvent hoverEvent, final String insertion, final FontDescription font) {
        this.color = color;
        this.shadowColor = shadowColor;
        this.bold = bold;
        this.italic = italic;
        this.underlined = underlined;
        this.strikethrough = strikethrough;
        this.obfuscated = obfuscated;
        this.clickEvent = clickEvent;
        this.hoverEvent = hoverEvent;
        this.insertion = insertion;
        this.font = font;
    }

    public TextColor getColor() {
        return this.color;
    }

    public Integer getShadowColor() {
        return this.shadowColor;
    }

    public boolean isBold() {
        return this.bold == Boolean.TRUE;
    }

    public boolean isItalic() {
        return this.italic == Boolean.TRUE;
    }

    public boolean isStrikethrough() {
        return this.strikethrough == Boolean.TRUE;
    }

    public boolean isUnderlined() {
        return this.underlined == Boolean.TRUE;
    }

    public boolean isObfuscated() {
        return this.obfuscated == Boolean.TRUE;
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public ClickEvent getClickEvent() {
        return this.clickEvent;
    }

    public HoverEvent getHoverEvent() {
        return this.hoverEvent;
    }

    public String getInsertion() {
        return this.insertion;
    }

    public FontDescription getFont() {
        return this.font != null ? this.font : FontDescription.DEFAULT;
    }

    private static <T> Style checkEmptyAfterChange(final Style newStyle, final T previous, final T next) {
        if (previous != null && next == null && newStyle.equals(EMPTY)) {
            return EMPTY;
        }
        return newStyle;
    }

    public Style withColor(final TextColor color) {
        if (Objects.equals(this.color, color)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.color, color);
    }

    public Style withColor(final ChatFormatting color) {
        return withColor(color != null ? TextColor.fromLegacyFormat(color) : null);
    }

    public Style withColor(final int color) {
        return withColor(TextColor.fromRgb(color));
    }

    public Style withShadowColor(final int shadowColor) {
        if (Objects.equals(this.shadowColor, Integer.valueOf(shadowColor))) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, Integer.valueOf(shadowColor), this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.shadowColor, Integer.valueOf(shadowColor));
    }

    public Style withoutShadow() {
        return withShadowColor(0);
    }

    public Style withBold(final Boolean bold) {
        if (Objects.equals(this.bold, bold)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.bold, bold);
    }

    public Style withItalic(final Boolean italic) {
        if (Objects.equals(this.italic, italic)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.italic, italic);
    }

    public Style withUnderlined(final Boolean underlined) {
        if (Objects.equals(this.underlined, underlined)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.underlined, underlined);
    }

    public Style withStrikethrough(final Boolean strikethrough) {
        if (Objects.equals(this.strikethrough, strikethrough)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.strikethrough, strikethrough);
    }

    public Style withObfuscated(final Boolean obfuscated) {
        if (Objects.equals(this.obfuscated, obfuscated)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.obfuscated, obfuscated);
    }

    public Style withClickEvent(final ClickEvent clickEvent) {
        if (Objects.equals(this.clickEvent, clickEvent)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, clickEvent, this.hoverEvent, this.insertion, this.font), this.clickEvent, clickEvent);
    }

    public Style withHoverEvent(final HoverEvent hoverEvent) {
        if (Objects.equals(this.hoverEvent, hoverEvent)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, hoverEvent, this.insertion, this.font), this.hoverEvent, hoverEvent);
    }

    public Style withInsertion(final String insertion) {
        if (Objects.equals(this.insertion, insertion)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, insertion, this.font), this.insertion, insertion);
    }

    public Style withFont(final FontDescription font) {
        if (Objects.equals(this.font, font)) {
            return this;
        }
        return checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, font), this.font, font);
    }

    public Style applyFormat(final ChatFormatting format) {
        TextColor color = this.color;
        Boolean bold = this.bold;
        Boolean italic = this.italic;
        Boolean strikethrough = this.strikethrough;
        Boolean underlined = this.underlined;
        Boolean obfuscated = this.obfuscated;
        switch (format) {
            case OBFUSCATED:
                obfuscated = true;
                break;
            case BOLD:
                bold = true;
                break;
            case STRIKETHROUGH:
                strikethrough = true;
                break;
            case UNDERLINE:
                underlined = true;
                break;
            case ITALIC:
                italic = true;
                break;
            case RESET:
                return EMPTY;
            default:
                color = TextColor.fromLegacyFormat(format);
                break;
        }
        return new Style(color, this.shadowColor, bold, italic, underlined, strikethrough, obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }

    public Style applyLegacyFormat(final ChatFormatting format) {
        TextColor color = this.color;
        Boolean bold = this.bold;
        Boolean italic = this.italic;
        Boolean strikethrough = this.strikethrough;
        Boolean underlined = this.underlined;
        Boolean obfuscated = this.obfuscated;
        switch (format) {
            case OBFUSCATED:
                obfuscated = true;
                break;
            case BOLD:
                bold = true;
                break;
            case STRIKETHROUGH:
                strikethrough = true;
                break;
            case UNDERLINE:
                underlined = true;
                break;
            case ITALIC:
                italic = true;
                break;
            case RESET:
                return EMPTY;
            default:
                obfuscated = false;
                bold = false;
                strikethrough = false;
                underlined = false;
                italic = false;
                color = TextColor.fromLegacyFormat(format);
                break;
        }
        return new Style(color, this.shadowColor, bold, italic, underlined, strikethrough, obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }

    public Style applyFormats(final ChatFormatting... formats) {
        TextColor color = this.color;
        Boolean bold = this.bold;
        Boolean italic = this.italic;
        Boolean strikethrough = this.strikethrough;
        Boolean underlined = this.underlined;
        Boolean obfuscated = this.obfuscated;
        for (ChatFormatting format : formats) {
            switch (format) {
                case OBFUSCATED:
                    obfuscated = true;
                    break;
                case BOLD:
                    bold = true;
                    break;
                case STRIKETHROUGH:
                    strikethrough = true;
                    break;
                case UNDERLINE:
                    underlined = true;
                    break;
                case ITALIC:
                    italic = true;
                    break;
                case RESET:
                    return EMPTY;
                default:
                    color = TextColor.fromLegacyFormat(format);
                    break;
            }
        }
        return new Style(color, this.shadowColor, bold, italic, underlined, strikethrough, obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }

    public Style applyTo(final Style other) {
        if (this == EMPTY) {
            return other;
        }
        if (other == EMPTY) {
            return this;
        }
        return new Style(this.color != null ? this.color : other.color, this.shadowColor != null ? this.shadowColor : other.shadowColor, this.bold != null ? this.bold : other.bold, this.italic != null ? this.italic : other.italic, this.underlined != null ? this.underlined : other.underlined, this.strikethrough != null ? this.strikethrough : other.strikethrough, this.obfuscated != null ? this.obfuscated : other.obfuscated, this.clickEvent != null ? this.clickEvent : other.clickEvent, this.hoverEvent != null ? this.hoverEvent : other.hoverEvent, this.insertion != null ? this.insertion : other.insertion, this.font != null ? this.font : other.font);
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [net.minecraft.network.chat.Style$1Collector] */
    public String toString() {
        final StringBuilder result = new StringBuilder("{");
        ?? r0 = new Object(this) { // from class: net.minecraft.network.chat.Style.1Collector
            private boolean isNotFirst;

            {
                Objects.requireNonNull(this);
            }

            private void prependSeparator() {
                if (this.isNotFirst) {
                    result.append(',');
                }
                this.isNotFirst = true;
            }

            private void addFlagString(final String name, final Boolean value) {
                if (value != null) {
                    prependSeparator();
                    if (!value.booleanValue()) {
                        result.append('!');
                    }
                    result.append(name);
                }
            }

            private void addValueString(final String name, final Object value) {
                if (value != null) {
                    prependSeparator();
                    result.append(name);
                    result.append('=');
                    result.append(value);
                }
            }
        };
        r0.addValueString("color", this.color);
        r0.addValueString("shadowColor", this.shadowColor);
        r0.addFlagString("bold", this.bold);
        r0.addFlagString("italic", this.italic);
        r0.addFlagString("underlined", this.underlined);
        r0.addFlagString("strikethrough", this.strikethrough);
        r0.addFlagString("obfuscated", this.obfuscated);
        r0.addValueString("clickEvent", this.clickEvent);
        r0.addValueString("hoverEvent", this.hoverEvent);
        r0.addValueString("insertion", this.insertion);
        r0.addValueString("font", this.font);
        result.append("}");
        return result.toString();
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof Style) {
            Style style = (Style) o;
            return this.bold == style.bold && Objects.equals(getColor(), style.getColor()) && Objects.equals(getShadowColor(), style.getShadowColor()) && this.italic == style.italic && this.obfuscated == style.obfuscated && this.strikethrough == style.strikethrough && this.underlined == style.underlined && Objects.equals(this.clickEvent, style.clickEvent) && Objects.equals(this.hoverEvent, style.hoverEvent) && Objects.equals(this.insertion, style.insertion) && Objects.equals(this.font, style.font);
        }
        return false;
    }

    public int hashCode() {
        return Objects.hash(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion);
    }
}
