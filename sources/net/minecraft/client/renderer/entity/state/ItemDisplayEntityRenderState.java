package net.minecraft.client.renderer.entity.state;

import net.minecraft.client.renderer.item.ItemStackRenderState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/ItemDisplayEntityRenderState.class */
public class ItemDisplayEntityRenderState extends DisplayEntityRenderState {
    public final ItemStackRenderState item = new ItemStackRenderState();

    @Override // net.minecraft.client.renderer.entity.state.DisplayEntityRenderState
    public boolean hasSubState() {
        return !this.item.isEmpty();
    }
}
