package net.minecraft.client.renderer.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/WaterDebugRenderer.class */
public class WaterDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public WaterDebugRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        BlockPos pos = this.minecraft.player.blockPosition();
        LevelReader level = this.minecraft.player.level();
        for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))) {
            FluidState fluidState = level.getFluidState(blockPos);
            if (fluidState.is((TagKey) FluidTags.WATER)) {
                double height = blockPos.getY() + fluidState.getHeight(level, blockPos);
                Gizmos.cuboid(new AABB(blockPos.getX() + 0.01f, blockPos.getY() + 0.01f, blockPos.getZ() + 0.01f, blockPos.getX() + 0.99f, height, blockPos.getZ() + 0.99f), GizmoStyle.fill(ARGB.colorFromFloat(0.15f, 0.0f, 1.0f, 0.0f)));
            }
        }
        for (BlockPos blockPos2 : BlockPos.betweenClosed(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))) {
            FluidState fluidState2 = level.getFluidState(blockPos2);
            if (fluidState2.is((TagKey) FluidTags.WATER)) {
                Gizmos.billboardText(String.valueOf(fluidState2.getAmount()), Vec3.atLowerCornerWithOffset(blockPos2, 0.5d, fluidState2.getHeight(level, blockPos2), 0.5d), TextGizmo.Style.forColorAndCentered(-16777216));
            }
        }
    }
}
