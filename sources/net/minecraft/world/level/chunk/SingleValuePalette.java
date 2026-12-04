package net.minecraft.world.level.chunk;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import org.apache.commons.lang3.Validate;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/SingleValuePalette.class */
public class SingleValuePalette<T> implements Palette<T> {
    private T value;

    public SingleValuePalette(final List<T> paletteEntries) {
        if (!paletteEntries.isEmpty()) {
            Validate.isTrue(paletteEntries.size() <= 1, "Can't initialize SingleValuePalette with %d values.", paletteEntries.size());
            this.value = (T) paletteEntries.getFirst();
        }
    }

    public static <A> Palette<A> create(final int bits, final List<A> paletteEntries) {
        return new SingleValuePalette(paletteEntries);
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int idFor(final T value, final PaletteResize<T> resizeHandler) {
        if (this.value == null || this.value == value) {
            this.value = value;
            return 0;
        }
        return resizeHandler.onResize(1, value);
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public boolean maybeHas(final Predicate<T> predicate) {
        if (this.value == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }
        return predicate.test(this.value);
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public T valueFor(final int index) {
        if (this.value == null || index != 0) {
            throw new IllegalStateException("Missing Palette entry for id " + index + ".");
        }
        return this.value;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public void read(final FriendlyByteBuf buffer, final IdMap<T> globalMap) {
        this.value = globalMap.byIdOrThrow(buffer.readVarInt());
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public void write(final FriendlyByteBuf buffer, final IdMap<T> globalMap) {
        if (this.value == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }
        buffer.writeVarInt(globalMap.getId(this.value));
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int getSerializedSize(final IdMap<T> globalMap) {
        if (this.value == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }
        return VarInt.getByteSize(globalMap.getId(this.value));
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int getSize() {
        return 1;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public Palette<T> copy() {
        if (this.value == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }
        return this;
    }
}
