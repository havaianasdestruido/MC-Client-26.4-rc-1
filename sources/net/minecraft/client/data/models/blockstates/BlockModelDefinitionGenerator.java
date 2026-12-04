package net.minecraft.client.data.models.blockstates;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.world.level.block.Block;

/* loaded from: client (1).jar:net/minecraft/client/data/models/blockstates/BlockModelDefinitionGenerator.class */
public interface BlockModelDefinitionGenerator {
    Block block();

    BlockStateModelDispatcher create();
}
