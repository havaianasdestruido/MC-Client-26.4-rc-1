package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.SharedConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/EntityHitboxDebugRenderer.class */
public class EntityHitboxDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public EntityHitboxDebugRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        if (this.minecraft.level == null) {
            return;
        }
        long chunkFadeDuration = Util.toMillis(this.minecraft.options.chunkSectionFadeInTime().get().doubleValue());
        for (Entity entity : this.minecraft.level.entitiesForRendering()) {
            if (!entity.isInvisible()) {
                float entityPartialTicks = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(!this.minecraft.level.tickRateManager().isEntityFrozen(entity));
                if (this.minecraft.levelExtractor.isEntityVisible(entity, frustum, camX, camY, camZ, entityPartialTicks, chunkFadeDuration) && (entity != this.minecraft.getCameraEntity() || this.minecraft.options.getCameraType() != CameraType.FIRST_PERSON)) {
                    showHitboxes(entity, entityPartialTicks, false);
                    if (SharedConstants.DEBUG_SHOW_LOCAL_SERVER_ENTITY_HIT_BOXES) {
                        Entity serverEntity = getServerEntity(entity);
                        if (serverEntity != null) {
                            showHitboxes(entity, entityPartialTicks, true);
                        } else {
                            Gizmos.billboardText("Missing Server Entity", entity.getPosition(entityPartialTicks).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, entity.getBoundingBox().getYsize() + 1.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), TextGizmo.Style.forColorAndCentered(CommonColors.RED));
                        }
                    }
                }
            }
        }
    }

    private Entity getServerEntity(final Entity entity) {
        ServerLevel level;
        IntegratedServer server = this.minecraft.getSingleplayerServer();
        if (server != null && (level = server.getLevel(entity.level().dimension())) != null) {
            return level.getEntity(entity.getId());
        }
        return null;
    }

    private void showHitboxes(final Entity entity, final float partialTicks, final boolean isServerEntity) {
        EnderDragonPart[] subEntities;
        Vec3 latestPosition = entity.position();
        Vec3 currentPosition = entity.getPosition(partialTicks);
        Vec3 offset = currentPosition.subtract(latestPosition);
        int mainColor = isServerEntity ? CommonColors.GREEN : -1;
        Gizmos.cuboid(entity.getBoundingBox().move(offset), GizmoStyle.stroke(mainColor));
        Gizmos.point(currentPosition, mainColor, 2.0f);
        Entity vehicle = entity.getVehicle();
        if (vehicle != null) {
            float width = Math.min(vehicle.getBbWidth(), entity.getBbWidth()) / 2.0f;
            Vec3 position = vehicle.getPassengerRidingPosition(entity).add(offset);
            Gizmos.cuboid(new AABB(position.x - width, position.y, position.z - width, position.x + width, position.y + 0.0625d, position.z + width), GizmoStyle.stroke(CommonColors.YELLOW));
        }
        if (entity instanceof LivingEntity) {
            AABB bb = entity.getBoundingBox().move(offset);
            Gizmos.cuboid(new AABB(bb.minX, (bb.minY + entity.getEyeHeight()) - 0.009999999776482582d, bb.minZ, bb.maxX, bb.minY + entity.getEyeHeight() + 0.009999999776482582d, bb.maxZ), GizmoStyle.stroke(CommonColors.RED));
        }
        if (entity instanceof EnderDragon) {
            EnderDragon dragon = (EnderDragon) entity;
            for (EnderDragonPart subEntity : dragon.getSubEntities()) {
                Vec3 latestSubPosition = subEntity.position();
                Vec3 currentSubPosition = subEntity.getPosition(partialTicks);
                Vec3 subOffset = currentSubPosition.subtract(latestSubPosition);
                Gizmos.cuboid(subEntity.getBoundingBox().move(subOffset), GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 0.25f, 1.0f, 0.0f)));
            }
        }
        Vec3 eyePosition = currentPosition.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, entity.getEyeHeight(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        Vec3 viewVector = entity.getViewVector(partialTicks);
        Gizmos.arrow(eyePosition, eyePosition.add(viewVector.scale(2.0d)), CommonColors.BLUE);
        if (isServerEntity) {
            Vec3 deltaMovement = entity.getDeltaMovement();
            Gizmos.arrow(currentPosition, currentPosition.add(deltaMovement), CommonColors.YELLOW);
        }
    }
}
