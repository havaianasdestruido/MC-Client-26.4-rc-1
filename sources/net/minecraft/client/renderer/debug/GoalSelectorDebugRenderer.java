package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debug.DebugGoalInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/GoalSelectorDebugRenderer.class */
public class GoalSelectorDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final int MAX_RENDER_DIST = 160;
    private final Minecraft minecraft;

    public GoalSelectorDebugRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        Camera camera = this.minecraft.gameRenderer.mainCamera();
        BlockPos playerPos = BlockPos.containing(camera.position().x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, camera.position().z);
        debugValues.forEachEntity(DebugSubscriptions.GOAL_SELECTORS, entity, goalInfo -> {
            if (playerPos.closerThan(entity.blockPosition(), 160.0d)) {
                for (int i = 0; i < goalInfo.goals().size(); i++) {
                    DebugGoalInfo.DebugGoal goal = goalInfo.goals().get(i);
                    double x = entity.getBlockX() + 0.5d;
                    double y = entity.getY() + 2.0d + (i * 0.25d);
                    double z = entity.getBlockZ() + 0.5d;
                    int color = goal.isRunning() ? CommonColors.GREEN : -3355444;
                    Gizmos.billboardText(goal.name(), new Vec3(x, y, z), TextGizmo.Style.forColorAndCentered(color));
                }
            }
        });
    }
}
