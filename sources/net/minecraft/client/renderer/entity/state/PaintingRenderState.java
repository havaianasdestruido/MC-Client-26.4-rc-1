package net.minecraft.client.renderer.entity.state;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/PaintingRenderState.class */
public class PaintingRenderState extends EntityRenderState {
    public PaintingVariant variant;
    public Direction direction = Direction.NORTH;
    public int[] lightCoordsPerBlock = new int[0];
}
