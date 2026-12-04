package net.minecraft.client.renderer.block.model.properties.select;

import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/model/properties/select/SelectBlockModelProperty.class */
public interface SelectBlockModelProperty<T> {
    T get(BlockState blockState, BlockDisplayContext displayContext);
}
