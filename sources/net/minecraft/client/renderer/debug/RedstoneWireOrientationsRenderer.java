package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/RedstoneWireOrientationsRenderer.class */
public class RedstoneWireOrientationsRenderer implements DebugRenderer.SimpleDebugRenderer {
    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        debugValues.forEachBlock(DebugSubscriptions.REDSTONE_WIRE_ORIENTATIONS, wirePos, orientation -> {
            Vec3 center = Vec3.atBottomCenterOf(wirePos).subtract(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            Gizmos.arrow(center, center.add(orientation.getFront().getUnitVec3().scale(0.5d)), CommonColors.BLUE);
            Gizmos.arrow(center, center.add(orientation.getUp().getUnitVec3().scale(0.4d)), CommonColors.RED);
            Gizmos.arrow(center, center.add(orientation.getSide().getUnitVec3().scale(0.3d)), CommonColors.YELLOW);
        });
    }
}
