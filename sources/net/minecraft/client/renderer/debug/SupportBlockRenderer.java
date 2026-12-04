package net.minecraft.client.renderer.debug;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collections;
import java.util.List;
import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/SupportBlockRenderer.class */
public class SupportBlockRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private double lastUpdateTime = Double.NEGATIVE_INFINITY;
    private List<Entity> surroundEntities = Collections.emptyList();

    public SupportBlockRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        double time = Util.getNanos();
        if (time - this.lastUpdateTime > 1.0E8d) {
            this.lastUpdateTime = time;
            Entity cameraEntity = this.minecraft.getCameraEntity();
            this.surroundEntities = ImmutableList.copyOf(cameraEntity.level().getEntities(cameraEntity, cameraEntity.getBoundingBox().inflate(16.0d)));
        }
        Player player = this.minecraft.player;
        if (player != null && player.mainSupportingBlockPos.isPresent()) {
            drawHighlights(player, () -> {
                return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            }, CommonColors.RED);
        }
        for (Entity entity : this.surroundEntities) {
            if (entity != player && !entity.isInvisible()) {
                drawHighlights(entity, () -> {
                    return getBias(entity);
                }, CommonColors.GREEN);
            }
        }
    }

    private void drawHighlights(final Entity entity, final DoubleSupplier biasGetter, final int color) {
        entity.mainSupportingBlockPos.ifPresent(bp -> {
            double bias = biasGetter.getAsDouble();
            BlockPos supportingBlock = entity.getOnPos();
            highlightPosition(supportingBlock, 0.02d + bias, color);
            BlockPos effect = entity.getOnPosLegacy();
            if (!effect.equals(supportingBlock)) {
                highlightPosition(effect, 0.04d + bias, -16711681);
            }
        });
    }

    private double getBias(final Entity entity) {
        return (0.02d * (String.valueOf(entity.getId() + 0.132453657d).hashCode() % 1000)) / 1000.0d;
    }

    private void highlightPosition(final BlockPos pos, final double offset, final int color) {
        double fromX = pos.getX() - (2.0d * offset);
        double fromY = pos.getY() - (2.0d * offset);
        double fromZ = pos.getZ() - (2.0d * offset);
        double toX = fromX + 1.0d + (4.0d * offset);
        double toY = fromY + 1.0d + (4.0d * offset);
        double toZ = fromZ + 1.0d + (4.0d * offset);
        Gizmos.cuboid(new AABB(fromX, fromY, fromZ, toX, toY, toZ), GizmoStyle.stroke(ARGB.color(0.4f, color)));
        VoxelShape shape = this.minecraft.level.getBlockState(pos).getCollisionShape(this.minecraft.level, pos, CollisionContext.empty()).move(pos);
        GizmoStyle style = GizmoStyle.stroke(color);
        for (AABB aabb : shape.toAabbs()) {
            Gizmos.cuboid(aabb, style);
        }
    }
}
