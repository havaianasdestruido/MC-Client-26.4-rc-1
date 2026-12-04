package net.minecraft.client.renderer.entity.state;

import net.minecraft.client.renderer.block.BlockModelRenderState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/BlockDisplayEntityRenderState.class */
public class BlockDisplayEntityRenderState extends DisplayEntityRenderState {
    public final BlockModelRenderState blockModel = new BlockModelRenderState();

    @Override // net.minecraft.client.renderer.entity.state.DisplayEntityRenderState
    public boolean hasSubState() {
        return !this.blockModel.isEmpty();
    }
}
