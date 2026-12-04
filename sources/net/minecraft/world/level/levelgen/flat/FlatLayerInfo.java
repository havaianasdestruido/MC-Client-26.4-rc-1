package net.minecraft.world.level.levelgen.flat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/flat/FlatLayerInfo.class */
public class FlatLayerInfo {
    public static final Codec<FlatLayerInfo> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(Codec.intRange(0, DimensionType.Y_SIZE).fieldOf(Display.TAG_HEIGHT).forGetter((v0) -> {
            return v0.getHeight();
        }), BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("block").forGetter(l -> {
            return l.block;
        })).apply(i, (v1, v2) -> {
            return new FlatLayerInfo(v1, v2);
        });
    });
    private final Holder<Block> block;
    private final int height;

    public FlatLayerInfo(final int height, final Block block) {
        this(height, block.builtInRegistryHolder());
    }

    public FlatLayerInfo(final int height, final Holder<Block> block) {
        this.height = height;
        this.block = block;
    }

    public int getHeight() {
        return this.height;
    }

    public BlockState getBlockState() {
        return this.block.value().defaultBlockState();
    }

    public FlatLayerInfo heightLimited(final int maxHeight) {
        if (this.height > maxHeight) {
            return new FlatLayerInfo(maxHeight, this.block);
        }
        return this;
    }

    public String toString() {
        return (this.height != 1 ? this.height + "*" : LocalTime.ROOT_LOCALE) + this.block.getRegisteredName();
    }
}
