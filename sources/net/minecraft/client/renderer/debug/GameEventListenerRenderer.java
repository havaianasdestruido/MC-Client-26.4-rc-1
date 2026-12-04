package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/GameEventListenerRenderer.class */
public class GameEventListenerRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final float BOX_HEIGHT = 1.0f;

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/renderer/debug/GameEventListenerRenderer$ListenerVisitor.class */
    public interface ListenerVisitor {
        void accept(Vec3 origin, int radius);
    }

    private void forEachListener(final DebugValueAccess debugValues, final ListenerVisitor visitor) {
        debugValues.forEachBlock(DebugSubscriptions.GAME_EVENT_LISTENERS, blockPos, listener -> {
            visitor.accept(Vec3.atCenterOf(blockPos), listener.listenerRadius());
        });
        debugValues.forEachEntity(DebugSubscriptions.GAME_EVENT_LISTENERS, entity, listener2 -> {
            visitor.accept(entity.position(), listener2.listenerRadius());
        });
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        forEachListener(debugValues, origin, radius -> {
            double size = radius * 2.0d;
            Gizmos.cuboid(AABB.ofSize(origin, size, size, size), GizmoStyle.fill(ARGB.colorFromFloat(0.35f, 1.0f, 1.0f, 0.0f)));
        });
        forEachListener(debugValues, origin2, radius2 -> {
            Gizmos.cuboid(AABB.ofSize(origin2, 0.5d, 1.0d, 0.5d).move(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), GizmoStyle.fill(ARGB.colorFromFloat(0.35f, 1.0f, 1.0f, 0.0f)));
        });
        forEachListener(debugValues, origin3, radius3 -> {
            Gizmos.billboardText("Listener Origin", origin3.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.8d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), TextGizmo.Style.whiteAndCentered().withScale(0.4f));
            Gizmos.billboardText(BlockPos.containing(origin3).toString(), origin3.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), TextGizmo.Style.forColorAndCentered(-6959665).withScale(0.4f));
        });
        debugValues.forEachEvent(DebugSubscriptions.GAME_EVENTS, event, remainingTicks, totalLifetime -> {
            Vec3 origin4 = event.pos();
            AABB box = AABB.ofSize(origin4.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), 0.4d, 0.9d, 0.4d);
            Gizmos.cuboid(box, GizmoStyle.fill(ARGB.colorFromFloat(0.2f, 1.0f, 1.0f, 1.0f)));
            Gizmos.billboardText(event.event().getRegisteredName(), origin4.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.85d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), TextGizmo.Style.forColorAndCentered(-7564911).withScale(0.12f));
        });
    }
}
