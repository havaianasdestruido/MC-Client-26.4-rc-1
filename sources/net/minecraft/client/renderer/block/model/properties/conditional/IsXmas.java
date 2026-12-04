package net.minecraft.client.renderer.block.model.properties.conditional;

import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/model/properties/conditional/IsXmas.class */
public class IsXmas implements ConditionalBlockModelProperty {
    @Override // net.minecraft.client.renderer.block.model.properties.conditional.ConditionalBlockModelProperty
    public boolean get(final BlockState blockState) {
        return ChestRenderer.xmasTextures();
    }
}
