package net.minecraft.client.renderer.debug;

import java.util.Locale;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/PathfindingRenderer.class */
public class PathfindingRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final float MAX_RENDER_DIST = 80.0f;
    private static final int MAX_TARGETING_DIST = 8;
    private static final boolean SHOW_ONLY_SELECTED = false;
    private static final boolean SHOW_OPEN_CLOSED = true;
    private static final boolean SHOW_OPEN_CLOSED_COST_MALUS = false;
    private static final boolean SHOW_OPEN_CLOSED_NODE_TYPE_WITH_TEXT = false;
    private static final boolean SHOW_OPEN_CLOSED_NODE_TYPE_WITH_BOX = true;
    private static final boolean SHOW_STUCK_COUNTDOWN = true;
    private static final int TARGET_NODE_COLOR = -65536;
    private static final int PAST_NODE_COLOR = -8355712;
    private static final int NEXT_NODE_COLOR = -16776961;
    private static final boolean SHOW_GROUND_LABELS = true;
    private static final float TEXT_SCALE = 0.32f;

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        debugValues.forEachEntity(DebugSubscriptions.ENTITY_PATHS, entity, info -> {
            renderPath(camX, camY, camZ, info.path(), info.maxNodeDistance(), info.stuckCountdown());
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void renderPath(final double camX, final double camY, final double camZ, final Path path, final float maxNodeDistance, final int stuckCountdown) {
        renderPath(path, maxNodeDistance, stuckCountdown, true, true, camX, camY, camZ);
    }

    public static void renderPath(final Path path, final float maxNodeDistance, final int stuckCountdown, final boolean renderOpenAndClosedSets, final boolean renderGroundLabels, final double camX, final double camY, final double camZ) {
        Node n;
        renderPathLine(path, camX, camY, camZ);
        BlockPos pos = path.getTarget();
        int nextNodeIndex = path.getNextNodeIndex();
        if (distanceToCamera(pos, camX, camY, camZ) <= MAX_RENDER_DIST) {
            Gizmos.cuboid(new AABB(pos.getX() + 0.25f, pos.getY() + 0.25f, pos.getZ() + 0.25d, pos.getX() + 0.75f, pos.getY() + 0.75f, pos.getZ() + 0.75f), GizmoStyle.fill(ARGB.colorFromFloat(0.5f, 0.0f, 1.0f, 0.0f)));
            int i = 0;
            while (i < path.getNodeCount()) {
                if (distanceToCamera(path.getNode(i).asBlockPos(), camX, camY, camZ) <= MAX_RENDER_DIST) {
                    AABB aabb = new AABB((n.x + 0.5f) - maxNodeDistance, n.y + (0.01f * i), (n.z + 0.5f) - maxNodeDistance, n.x + 0.5f + maxNodeDistance, n.y + 0.25f + (0.01f * i), n.z + 0.5f + maxNodeDistance);
                    boolean isNextNode = i == nextNodeIndex;
                    int nodeColor = isNextNode ? -65536 : i < nextNodeIndex ? -8355712 : -16776961;
                    Gizmos.cuboid(aabb, GizmoStyle.fill(nodeColor));
                }
                i++;
            }
        }
        Path.DebugData debugData = path.debugData();
        if (renderOpenAndClosedSets && debugData != null) {
            for (Node node : debugData.closedSet()) {
                if (distanceToCamera(node.asBlockPos(), camX, camY, camZ) <= MAX_RENDER_DIST) {
                    Gizmos.cuboid(new AABB((node.x + 0.5f) - (maxNodeDistance / 2.0f), node.y + 0.01f, (node.z + 0.5f) - (maxNodeDistance / 2.0f), node.x + 0.5f + (maxNodeDistance / 2.0f), node.y + 0.1d, node.z + 0.5f + (maxNodeDistance / 2.0f)), GizmoStyle.fill(ARGB.colorFromFloat(0.5f, 1.0f, 0.8f, 0.8f)));
                }
            }
            for (Node node2 : debugData.openSet()) {
                if (distanceToCamera(node2.asBlockPos(), camX, camY, camZ) <= MAX_RENDER_DIST) {
                    Gizmos.cuboid(new AABB((node2.x + 0.5f) - (maxNodeDistance / 2.0f), node2.y + 0.01f, (node2.z + 0.5f) - (maxNodeDistance / 2.0f), node2.x + 0.5f + (maxNodeDistance / 2.0f), node2.y + 0.1d, node2.z + 0.5f + (maxNodeDistance / 2.0f)), GizmoStyle.fill(ARGB.colorFromFloat(0.5f, 0.8f, 1.0f, 1.0f)));
                }
            }
        }
        if (renderGroundLabels) {
            int i2 = 0;
            while (i2 < path.getNodeCount()) {
                Node n2 = path.getNode(i2);
                if (distanceToCamera(n2.asBlockPos(), camX, camY, camZ) <= MAX_RENDER_DIST) {
                    Gizmos.billboardText(String.valueOf(n2.type), new Vec3(n2.x + 0.5d, n2.y + 0.75d, n2.z + 0.5d), TextGizmo.Style.whiteAndCentered().withScale(0.32f)).setAlwaysOnTop();
                    boolean isNextNode2 = i2 == nextNodeIndex;
                    if (isNextNode2) {
                        Gizmos.billboardText(Integer.toString(stuckCountdown), new Vec3(n2.x + 0.5d, n2.y + 0.25d, n2.z + 0.5d), TextGizmo.Style.forColorAndCentered(CommonColors.YELLOW).withScale(0.32f)).setAlwaysOnTop();
                    } else {
                        Gizmos.billboardText(String.format(Locale.ROOT, "%.2f", Float.valueOf(n2.costMalus)), new Vec3(n2.x + 0.5d, n2.y + 0.25d, n2.z + 0.5d), TextGizmo.Style.whiteAndCentered().withScale(0.32f)).setAlwaysOnTop();
                    }
                }
                i2++;
            }
        }
    }

    public static void renderPathLine(final Path path, final double camX, final double camY, final double camZ) {
        Vec3 asVec3;
        if (path.getNodeCount() < 2) {
            return;
        }
        Vec3 last = path.getNode(0).asVec3();
        for (int i = 1; i < path.getNodeCount(); i++) {
            Node n = path.getNode(i);
            if (distanceToCamera(n.asBlockPos(), camX, camY, camZ) > MAX_RENDER_DIST) {
                asVec3 = n.asVec3();
            } else {
                float hue = (i / path.getNodeCount()) * 0.33f;
                int color = ARGB.opaque(Mth.hsvToRgb(hue, 0.9f, 0.9f));
                Gizmos.arrow(last.add(0.5d, 0.5d, 0.5d), n.asVec3().add(0.5d, 0.5d, 0.5d), color);
                asVec3 = n.asVec3();
            }
            last = asVec3;
        }
    }

    private static float distanceToCamera(final BlockPos n, final double camX, final double camY, final double camZ) {
        return (float) (Math.abs(n.getX() - camX) + Math.abs(n.getY() - camY) + Math.abs(n.getZ() - camZ));
    }
}
