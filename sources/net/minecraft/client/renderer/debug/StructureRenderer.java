package net.minecraft.client.renderer.debug;

import java.util.Iterator;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugStructureInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/StructureRenderer.class */
public class StructureRenderer implements DebugRenderer.SimpleDebugRenderer {
    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        debugValues.forEachChunk(DebugSubscriptions.STRUCTURES, chunkPos, structures -> {
            Iterator i$ = structures.iterator();
            while (i$.hasNext()) {
                DebugStructureInfo structure = (DebugStructureInfo) i$.next();
                Gizmos.cuboid(AABB.of(structure.boundingBox()), GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 1.0f, 1.0f, 1.0f)));
                for (DebugStructureInfo.Piece piece : structure.pieces()) {
                    if (piece.isStart()) {
                        Gizmos.cuboid(AABB.of(piece.boundingBox()), GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 0.0f, 1.0f, 0.0f)));
                    } else {
                        Gizmos.cuboid(AABB.of(piece.boundingBox()), GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 0.0f, 0.0f, 1.0f)));
                    }
                }
            }
        });
    }
}
