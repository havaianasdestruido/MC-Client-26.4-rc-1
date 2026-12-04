package net.minecraft.client.renderer.debug;

import java.util.Iterator;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/RaidDebugRenderer.class */
public class RaidDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final int MAX_RENDER_DIST = 160;
    private static final float TEXT_SCALE = 0.64f;
    private final Minecraft minecraft;

    public RaidDebugRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        BlockPos playerPos = getCamera().blockPosition();
        debugValues.forEachChunk(DebugSubscriptions.RAIDS, chunkPos, raidCenters -> {
            Iterator i$ = raidCenters.iterator();
            while (i$.hasNext()) {
                BlockPos raidCenter = (BlockPos) i$.next();
                if (playerPos.closerThan(raidCenter, 160.0d)) {
                    highlightRaidCenter(raidCenter);
                }
            }
        });
    }

    private static void highlightRaidCenter(final BlockPos raidCenter) {
        Gizmos.cuboid(raidCenter, GizmoStyle.fill(ARGB.colorFromFloat(0.15f, 1.0f, 0.0f, 0.0f)));
        renderTextOverBlock("Raid center", raidCenter, CommonColors.RED);
    }

    private static void renderTextOverBlock(final String text, final BlockPos pos, final int color) {
        Gizmos.billboardText(text, Vec3.atLowerCornerWithOffset(pos, 0.5d, 1.3d, 0.5d), TextGizmo.Style.forColor(color).withScale(TEXT_SCALE)).setAlwaysOnTop();
    }

    private Camera getCamera() {
        return this.minecraft.gameRenderer.mainCamera();
    }
}
