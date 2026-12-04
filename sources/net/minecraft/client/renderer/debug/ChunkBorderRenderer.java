package net.minecraft.client.renderer.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/ChunkBorderRenderer.class */
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final float THICK_WIDTH = 4.0f;
    private static final float THIN_WIDTH = 1.0f;
    private final Minecraft minecraft;
    private static final int CELL_BORDER = ARGB.color(255, 0, 155, 155);
    private static final int YELLOW = ARGB.color(255, 255, 255, 0);
    private static final int MAJOR_LINES = ARGB.colorFromFloat(1.0f, 0.25f, 0.25f, 1.0f);

    public ChunkBorderRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        Entity cameraEntity = this.minecraft.getCameraEntity();
        float ymin = this.minecraft.level.getMinY();
        float ymax = this.minecraft.level.getMaxY() + 1;
        SectionPos cameraPos = SectionPos.of(cameraEntity.blockPosition());
        double xstart = cameraPos.minBlockX();
        double zstart = cameraPos.minBlockZ();
        for (int x = -16; x <= 32; x += 16) {
            for (int z = -16; z <= 32; z += 16) {
                Gizmos.line(new Vec3(xstart + x, ymin, zstart + z), new Vec3(xstart + x, ymax, zstart + z), ARGB.colorFromFloat(0.5f, 1.0f, 0.0f, 0.0f), 4.0f);
            }
        }
        for (int x2 = 2; x2 < 16; x2 += 2) {
            int color = x2 % 4 == 0 ? CELL_BORDER : YELLOW;
            Gizmos.line(new Vec3(xstart + x2, ymin, zstart), new Vec3(xstart + x2, ymax, zstart), color, 1.0f);
            Gizmos.line(new Vec3(xstart + x2, ymin, zstart + 16.0d), new Vec3(xstart + x2, ymax, zstart + 16.0d), color, 1.0f);
        }
        for (int z2 = 2; z2 < 16; z2 += 2) {
            int color2 = z2 % 4 == 0 ? CELL_BORDER : YELLOW;
            Gizmos.line(new Vec3(xstart, ymin, zstart + z2), new Vec3(xstart, ymax, zstart + z2), color2, 1.0f);
            Gizmos.line(new Vec3(xstart + 16.0d, ymin, zstart + z2), new Vec3(xstart + 16.0d, ymax, zstart + z2), color2, 1.0f);
        }
        for (int y = this.minecraft.level.getMinY(); y <= this.minecraft.level.getMaxY() + 1; y += 2) {
            float yline = y;
            int color3 = y % 8 == 0 ? CELL_BORDER : YELLOW;
            Gizmos.line(new Vec3(xstart, yline, zstart), new Vec3(xstart, yline, zstart + 16.0d), color3, 1.0f);
            Gizmos.line(new Vec3(xstart, yline, zstart + 16.0d), new Vec3(xstart + 16.0d, yline, zstart + 16.0d), color3, 1.0f);
            Gizmos.line(new Vec3(xstart + 16.0d, yline, zstart + 16.0d), new Vec3(xstart + 16.0d, yline, zstart), color3, 1.0f);
            Gizmos.line(new Vec3(xstart + 16.0d, yline, zstart), new Vec3(xstart, yline, zstart), color3, 1.0f);
        }
        for (int x3 = 0; x3 <= 16; x3 += 16) {
            for (int z3 = 0; z3 <= 16; z3 += 16) {
                Gizmos.line(new Vec3(xstart + x3, ymin, zstart + z3), new Vec3(xstart + x3, ymax, zstart + z3), MAJOR_LINES, 4.0f);
            }
        }
        Gizmos.cuboid(new AABB(cameraPos.minBlockX(), cameraPos.minBlockY(), cameraPos.minBlockZ(), cameraPos.maxBlockX() + 1, cameraPos.maxBlockY() + 1, cameraPos.maxBlockZ() + 1), GizmoStyle.stroke(MAJOR_LINES, 1.0f)).setAlwaysOnTop();
        for (int y2 = this.minecraft.level.getMinY(); y2 <= this.minecraft.level.getMaxY() + 1; y2 += 16) {
            Gizmos.line(new Vec3(xstart, y2, zstart), new Vec3(xstart, y2, zstart + 16.0d), MAJOR_LINES, 4.0f);
            Gizmos.line(new Vec3(xstart, y2, zstart + 16.0d), new Vec3(xstart + 16.0d, y2, zstart + 16.0d), MAJOR_LINES, 4.0f);
            Gizmos.line(new Vec3(xstart + 16.0d, y2, zstart + 16.0d), new Vec3(xstart + 16.0d, y2, zstart), MAJOR_LINES, 4.0f);
            Gizmos.line(new Vec3(xstart + 16.0d, y2, zstart), new Vec3(xstart, y2, zstart), MAJOR_LINES, 4.0f);
        }
    }
}
