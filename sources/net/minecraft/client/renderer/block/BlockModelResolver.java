package net.minecraft.client.renderer.block;

import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.resources.model.BlockStateDefinitions;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/BlockModelResolver.class */
public class BlockModelResolver {
    private static final long MODEL_SEED = 42;
    private final ModelManager modelManager;

    public BlockModelResolver(final ModelManager modelManager) {
        this.modelManager = modelManager;
    }

    public void update(final BlockModelRenderState renderState, final BlockState blockState, final BlockDisplayContext displayContext) {
        renderState.clear();
        this.modelManager.getBlockModelSet().get(blockState).update(renderState, blockState, displayContext, MODEL_SEED);
        renderState.blockLightCoords = blockState.emissiveRendering() ? LightCoordsUtil.FULL_BRIGHT : LightCoordsUtil.pack(blockState.getLightEmission(), 0);
    }

    public void updateForItemFrame(final BlockModelRenderState renderState, final boolean isGlowing, final boolean map) {
        BlockState fakeState = BlockStateDefinitions.getItemFrameFakeState(isGlowing, map);
        update(renderState, fakeState, ItemFrameRenderer.BLOCK_DISPLAY_CONTEXT);
    }
}
