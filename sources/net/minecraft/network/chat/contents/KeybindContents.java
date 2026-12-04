package net.minecraft.network.chat.contents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/* loaded from: client (1).jar:net/minecraft/network/chat/contents/KeybindContents.class */
public class KeybindContents implements ComponentContents {
    public static final MapCodec<KeybindContents> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.STRING.fieldOf("keybind").forGetter(o -> {
            return o.name;
        })).apply(i, KeybindContents::new);
    });
    private final String name;
    private Supplier<Component> nameResolver;

    public KeybindContents(final String name) {
        this.name = name;
    }

    private Component getNestedComponent() {
        if (this.nameResolver == null) {
            this.nameResolver = KeybindResolver.keyResolver.apply(this.name);
        }
        return this.nameResolver.get();
    }

    @Override // net.minecraft.network.chat.ComponentContents
    public <T> Optional<T> visitUnbounded(final FormattedText.ContentConsumer<T> output) {
        return getNestedComponent().visitUnbounded(output);
    }

    @Override // net.minecraft.network.chat.ComponentContents
    public <T> Optional<T> visitUnbounded(final FormattedText.StyledContentConsumer<T> output, final Style currentStyle) {
        return getNestedComponent().visitUnbounded(output, currentStyle);
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof KeybindContents) {
            KeybindContents that = (KeybindContents) o;
            if (this.name.equals(that.name)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    public String toString() {
        return "keybind{" + this.name + "}";
    }

    public String getName() {
        return this.name;
    }

    @Override // net.minecraft.network.chat.ComponentContents
    public MapCodec<KeybindContents> codec() {
        return MAP_CODEC;
    }
}
