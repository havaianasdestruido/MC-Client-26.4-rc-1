package net.minecraft.client.renderer.debug;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/VillageSectionsDebugRenderer.class */
public class VillageSectionsDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        debugValues.forEachBlock(DebugSubscriptions.VILLAGE_SECTIONS, pos, ignored -> {
            SectionPos villageSection = SectionPos.of(pos);
            Gizmos.cuboid(villageSection.center(), GizmoStyle.fill(ARGB.colorFromFloat(0.15f, 0.2f, 1.0f, 0.2f)));
        });
    }
}
