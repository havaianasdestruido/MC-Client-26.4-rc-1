package net.minecraft.client.renderer.blockentity.state;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/state/ShelfRenderState.class */
public class ShelfRenderState extends BlockEntityRenderState {
    public boolean alignToBottom;
    public final ItemStackRenderState[] items = new ItemStackRenderState[3];
    public Direction facing = Direction.NORTH;
}
