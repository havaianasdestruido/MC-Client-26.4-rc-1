package net.minecraft.world.level.chunk;

import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/GlobalPalette.class */
public class GlobalPalette<T> implements Palette<T> {
    private final IdMap<T> registry;

    public GlobalPalette(final IdMap<T> registry) {
        this.registry = registry;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int idFor(final T value, final PaletteResize<T> resizeHandler) {
        int id = this.registry.getId(value);
        if (id == -1) {
            return 0;
        }
        return id;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public boolean maybeHas(final Predicate<T> predicate) {
        return true;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public T valueFor(final int index) {
        T value = this.registry.byId(index);
        if (value == null) {
            throw new MissingPaletteEntryException(index);
        }
        return value;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public void read(final FriendlyByteBuf buffer, final IdMap<T> globalMap) {
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public void write(final FriendlyByteBuf buffer, final IdMap<T> globalMap) {
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int getSerializedSize(final IdMap<T> globalMap) {
        return 0;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int getSize() {
        return this.registry.size();
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public Palette<T> copy() {
        return this;
    }
}
