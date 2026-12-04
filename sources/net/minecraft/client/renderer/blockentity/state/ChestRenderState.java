package net.minecraft.client.renderer.blockentity.state;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.ChestType;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/state/ChestRenderState.class */
public class ChestRenderState extends BlockEntityRenderState {
    public float open;
    public ChestType type = ChestType.SINGLE;
    public Direction facing = Direction.SOUTH;
    public ChestMaterialType material = ChestMaterialType.REGULAR;

    /* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/state/ChestRenderState$ChestMaterialType.class */
    public enum ChestMaterialType {
        ENDER_CHEST,
        CHRISTMAS,
        TRAPPED,
        COPPER_UNAFFECTED,
        COPPER_EXPOSED,
        COPPER_WEATHERED,
        COPPER_OXIDIZED,
        REGULAR
    }
}
