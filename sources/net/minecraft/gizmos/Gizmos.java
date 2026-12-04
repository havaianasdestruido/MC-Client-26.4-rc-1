package net.minecraft.gizmos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.CircleGizmo;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/gizmos/Gizmos.class */
public class Gizmos {
    private static final ThreadLocal<GizmoCollector> collector = new ThreadLocal<>();

    private Gizmos() {
    }

    public static TemporaryCollection withCollector(final GizmoCollector collector2) {
        TemporaryCollection result = new TemporaryCollection();
        collector.set(collector2);
        return result;
    }

    public static GizmoProperties addGizmo(final Gizmo gizmo) {
        GizmoCollector collector2 = collector.get();
        if (collector2 == null) {
            throw new IllegalStateException("Gizmos cannot be created here! No GizmoCollector has been registered.");
        }
        return collector2.add(gizmo);
    }

    public static GizmoProperties cuboid(final AABB aabb, final GizmoStyle style) {
        return cuboid(aabb, style, false);
    }

    public static GizmoProperties cuboid(final AABB aabb, final GizmoStyle style, final boolean coloredCorner) {
        return addGizmo(new CuboidGizmo(aabb, style, coloredCorner));
    }

    public static GizmoProperties cuboid(final BlockPos blockPos, final GizmoStyle style) {
        return cuboid(new AABB(blockPos), style);
    }

    public static GizmoProperties cuboid(final BlockPos blockPos, final float padding, final GizmoStyle style) {
        return cuboid(new AABB(blockPos).inflate(padding), style);
    }

    public static GizmoProperties circle(final Vec3 pos, final float radius, final GizmoStyle style) {
        return circle(pos, radius, CircleGizmo.Plane.XZ, style);
    }

    public static GizmoProperties circle(final Vec3 pos, final float radius, final CircleGizmo.Plane plane, final GizmoStyle style) {
        return addGizmo(new CircleGizmo(pos, radius, plane, style));
    }

    public static GizmoProperties line(final Vec3 start, final Vec3 end, final int argb) {
        return addGizmo(new LineGizmo(start, end, argb, 3.0f));
    }

    public static GizmoProperties line(final Vec3 start, final Vec3 end, final int argb, final float width) {
        return addGizmo(new LineGizmo(start, end, argb, width));
    }

    public static GizmoProperties arrow(final Vec3 start, final Vec3 end, final int argb) {
        return addGizmo(new ArrowGizmo(start, end, argb, 2.5f));
    }

    public static GizmoProperties arrow(final Vec3 start, final Vec3 end, final int argb, final float width) {
        return addGizmo(new ArrowGizmo(start, end, argb, width));
    }

    public static GizmoProperties rect(final Vec3 cuboidCornerA, final Vec3 cuboidCornerB, final Direction face, final GizmoStyle style) {
        return addGizmo(RectGizmo.fromCuboidFace(cuboidCornerA, cuboidCornerB, face, style));
    }

    public static GizmoProperties rect(final Vec3 cornerA, final Vec3 cornerB, final Vec3 cornerC, final Vec3 cornerD, final GizmoStyle style) {
        return addGizmo(new RectGizmo(cornerA, cornerB, cornerC, cornerD, style));
    }

    public static GizmoProperties point(final Vec3 position, final int argb, final float size) {
        return addGizmo(new PointGizmo(position, argb, size));
    }

    public static GizmoProperties billboardTextOverBlock(final String text, final BlockPos pos, final int row, final int color, final float scale) {
        GizmoProperties properties = billboardText(text, Vec3.atLowerCornerWithOffset(pos, 0.5d, 1.3d + (row * 0.2d), 0.5d), TextGizmo.Style.forColorAndCentered(color).withScale(scale));
        properties.setAlwaysOnTop();
        return properties;
    }

    public static GizmoProperties billboardTextOverMob(final Entity entity, final int row, final String text, final int color, final float scale) {
        double x = entity.getBlockX() + 0.5d;
        double y = entity.getY() + 2.4d + (row * 0.25d);
        double z = entity.getBlockZ() + 0.5d;
        GizmoProperties properties = billboardText(text, new Vec3(x, y, z), TextGizmo.Style.forColor(color).withScale(scale).withLeftAlignment(0.5f));
        properties.setAlwaysOnTop();
        return properties;
    }

    public static GizmoProperties billboardText(final String name, final Vec3 pos, final TextGizmo.Style style) {
        return addGizmo(new TextGizmo(pos, name, style));
    }

    /* loaded from: client (1).jar:net/minecraft/gizmos/Gizmos$TemporaryCollection.class */
    public static class TemporaryCollection implements AutoCloseable {
        private final GizmoCollector old = Gizmos.collector.get();
        private boolean closed;

        private TemporaryCollection() {
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            if (!this.closed) {
                this.closed = true;
                Gizmos.collector.set(this.old);
            }
        }
    }
}
