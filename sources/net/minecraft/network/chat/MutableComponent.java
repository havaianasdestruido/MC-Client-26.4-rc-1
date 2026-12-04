package net.minecraft.network.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.util.FormattedCharSequence;

/* loaded from: client (1).jar:net/minecraft/network/chat/MutableComponent.class */
public final class MutableComponent implements Component {
    private final ComponentContents contents;
    private final List<Component> siblings;
    private Style style;
    private FormattedCharSequence visualOrderText = FormattedCharSequence.EMPTY;
    private Language decomposedWith;

    /* JADX INFO: Access modifiers changed from: package-private */
    public MutableComponent(final ComponentContents contents, final List<Component> siblings, final Style style) {
        this.contents = contents;
        this.siblings = siblings;
        this.style = style;
    }

    public static MutableComponent create(final ComponentContents contents) {
        return new MutableComponent(contents, new ArrayList(), Style.EMPTY);
    }

    @Override // net.minecraft.network.chat.Component
    public ComponentContents getContents() {
        return this.contents;
    }

    @Override // net.minecraft.network.chat.Component
    public List<Component> getSiblings() {
        return this.siblings;
    }

    public MutableComponent setStyle(final Style style) {
        this.style = style;
        return this;
    }

    @Override // net.minecraft.network.chat.Component
    public Style getStyle() {
        return this.style;
    }

    public MutableComponent append(final String text) {
        if (text.isEmpty()) {
            return this;
        }
        return append(Component.literal(text));
    }

    public MutableComponent append(final Component component) {
        this.siblings.add(component);
        return this;
    }

    public MutableComponent withStyle(final UnaryOperator<Style> updater) {
        setStyle((Style) updater.apply(getStyle()));
        return this;
    }

    public MutableComponent withStyle(final Style patch) {
        setStyle(patch.applyTo(getStyle()));
        return this;
    }

    public MutableComponent withStyle(final ChatFormatting... formats) {
        setStyle(getStyle().applyFormats(formats));
        return this;
    }

    public MutableComponent withStyle(final ChatFormatting format) {
        setStyle(getStyle().applyFormat(format));
        return this;
    }

    public MutableComponent withColor(final int color) {
        setStyle(getStyle().withColor(color));
        return this;
    }

    public MutableComponent withColor(final TextColor color) {
        setStyle(getStyle().withColor(color));
        return this;
    }

    public MutableComponent withoutShadow() {
        setStyle(getStyle().withoutShadow());
        return this;
    }

    @Override // net.minecraft.network.chat.Component
    public FormattedCharSequence getVisualOrderText() {
        Language currentLanguage = Language.getInstance();
        if (this.decomposedWith != currentLanguage) {
            this.visualOrderText = currentLanguage.getVisualOrder(this);
            this.decomposedWith = currentLanguage;
        }
        return this.visualOrderText;
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof MutableComponent) {
            MutableComponent that = (MutableComponent) o;
            if (this.contents.equals(that.contents) && this.style.equals(that.style) && this.siblings.equals(that.siblings)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        int result = (31 * 1) + this.contents.hashCode();
        return (31 * ((31 * result) + this.style.hashCode())) + this.siblings.hashCode();
    }

    public String toString() {
        StringBuilder result = new StringBuilder(this.contents.toString());
        boolean hasStyle = !this.style.isEmpty();
        boolean hasSiblings = !this.siblings.isEmpty();
        if (hasStyle || hasSiblings) {
            result.append('[');
            if (hasStyle) {
                result.append("style=");
                result.append(this.style);
            }
            if (hasStyle && hasSiblings) {
                result.append(ComponentUtils.DEFAULT_SEPARATOR_TEXT);
            }
            if (hasSiblings) {
                result.append("siblings=");
                result.append(this.siblings);
            }
            result.append(']');
        }
        return result.toString();
    }
}
