package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/EntityRenderer.class */
public abstract class EntityRenderer<T extends Entity, S extends EntityRenderState> {
    private static final float SHADOW_POWER_FALLOFF_Y = 0.5f;
    private static final float MAX_SHADOW_RADIUS = 32.0f;
    public static final float NAMETAG_SCALE = 0.025f;
    protected final EntityRenderDispatcher entityRenderDispatcher;
    private final Font font;
    protected float shadowRadius;
    protected float shadowStrength = 1.0f;

    public abstract S createRenderState();

    /* JADX INFO: Access modifiers changed from: protected */
    public EntityRenderer(final EntityRendererProvider.Context context) {
        this.entityRenderDispatcher = context.getEntityRenderDispatcher();
        this.font = context.getFont();
    }

    public final int getPackedLightCoords(final T entity, final float partialTickTime) {
        BlockPos blockPos = BlockPos.containing(entity.getLightProbePosition(partialTickTime));
        return LightCoordsUtil.pack(getBlockLightLevel(entity, blockPos), getSkyLightLevel(entity, blockPos));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getSkyLightLevel(final T entity, final BlockPos blockPos) {
        return entity.level().getBrightness(LightLayer.SKY, blockPos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getBlockLightLevel(final T entity, final BlockPos blockPos) {
        if (entity.isOnFire()) {
            return 15;
        }
        return entity.level().getBrightness(LightLayer.BLOCK, blockPos);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public boolean shouldRender(final T entity, final Frustum culler, final double camX, final double camY, final double camZ, final float partialTicks) {
        if (!entity.shouldRender(camX, camY, camZ)) {
            return false;
        }
        if (!affectedByCulling(entity)) {
            return true;
        }
        AABB boundingBox = getBoundingBoxForCulling(entity, partialTicks).inflate(0.5d);
        if (boundingBox.hasNaN() || boundingBox.getSize() == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            boundingBox = new AABB(entity.getX() - 2.0d, entity.getY() - 2.0d, entity.getZ() - 2.0d, entity.getX() + 2.0d, entity.getY() + 2.0d, entity.getZ() + 2.0d);
        }
        if (culler.isVisible(boundingBox)) {
            return true;
        }
        if (entity instanceof Leashable) {
            Leashable leashable = (Leashable) entity;
            Entity leashHolder = leashable.getLeashHolder();
            if (leashHolder != null) {
                AABB leasherBox = this.entityRenderDispatcher.getRenderer((EntityRenderDispatcher) leashHolder).getBoundingBoxForCulling(leashHolder, partialTicks);
                return culler.isVisible(leasherBox) || culler.isVisible(boundingBox.minmax(leasherBox));
            }
            return false;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AABB getBoundingBoxForCulling(final T entity, final float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks);
    }

    protected boolean affectedByCulling(final T entity) {
        return true;
    }

    public Vec3 getRenderOffset(final S state) {
        if (state.passengerOffset != null) {
            return state.passengerOffset;
        }
        return Vec3.ZERO;
    }

    public void submit(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        if (state.leashStates != null) {
            for (EntityRenderState.LeashState leashState : state.leashStates) {
                submitNodeCollector.submitLeash(poseStack, leashState);
            }
        }
        submitNameDisplay(state, poseStack, submitNodeCollector, camera);
    }

    protected boolean shouldShowName(final T entity, final double distanceToCameraSq) {
        return entity.shouldShowName() || (entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    public Font getFont() {
        return this.font;
    }

    protected void submitNameDisplay(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        submitNameDisplay(state, poseStack, submitNodeCollector, camera, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final <S extends EntityRenderState> void submitNameDisplay(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera, final int offset) {
        poseStack.pushPose();
        if (state.scoreText != null) {
            submitNodeCollector.submitNameTag(poseStack, state.nameTagAttachment, offset, state.scoreText, !state.isDiscrete, state.lightCoords, camera);
            Objects.requireNonNull(getFont());
            poseStack.translate(0.0f, 9.0f * 1.15f * 0.025f, 0.0f);
        }
        if (state.nameTag != null) {
            submitNodeCollector.submitNameTag(poseStack, state.nameTagAttachment, offset, state.nameTag, !state.isDiscrete, state.lightCoords, camera);
        }
        poseStack.popPose();
    }

    protected Component getNameTag(final T entity) {
        return entity.getDisplayName();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getShadowRadius(final S state) {
        return this.shadowRadius;
    }

    protected float getShadowStrength(final S state) {
        return this.shadowStrength;
    }

    public final S createRenderState(final T entity, final float partialTicks) {
        S state = createRenderState();
        extractRenderState(entity, state, partialTicks);
        finalizeRenderState(entity, state);
        return state;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:14:0x0111  */
    /* JADX WARN: Removed duplicated region for block: B:46:0x030c  */
    /* JADX WARN: Removed duplicated region for block: B:47:0x0316  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void extractRenderState(final T r12, final S r13, final float r14) {
        /*
            Method dump skipped, instructions count: 805
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.entity.EntityRenderer.extractRenderState(net.minecraft.world.entity.Entity, net.minecraft.client.renderer.entity.state.EntityRenderState, float):void");
    }

    protected void extractNameTags(final T entity, final S state, final float partialTicks) {
        extractNameTags(entity, state, partialTicks, 64.0d, 10.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void extractNameTags(final T entity, final S state, final float partialTicks, final double nameTagDistance, final double belowNameDistance) {
        if (this.entityRenderDispatcher.camera != null) {
            state.distanceToCameraSq = this.entityRenderDispatcher.distanceToSqr(entity);
            if (shouldShowName(entity, state.distanceToCameraSq)) {
                if (state.distanceToCameraSq < Mth.square(nameTagDistance)) {
                    state.nameTag = getNameTag(entity);
                    setNameTagAttachment(entity, state, partialTicks);
                } else {
                    state.nameTag = null;
                }
                if (state.distanceToCameraSq < Mth.square(belowNameDistance)) {
                    state.scoreText = entity.belowNameDisplay();
                    setNameTagAttachment(entity, state, partialTicks);
                    return;
                }
                state.scoreText = null;
            }
        }
    }

    private void setNameTagAttachment(final T entity, final S state, final float partialTicks) {
        if (state.nameTagAttachment == null) {
            state.nameTagAttachment = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTicks));
        }
    }

    protected void finalizeRenderState(final T entity, final S state) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = entity.level();
        extractShadow(state, minecraft, level);
    }

    public final void extractShadow(final S state, final Minecraft minecraft, final Level level) {
        state.shadowPieces.clear();
        if (minecraft.options.entityShadows().get().booleanValue() && !state.isInvisible) {
            float shadowRadius = Math.min(getShadowRadius(state), (float) MAX_SHADOW_RADIUS);
            state.shadowRadius = shadowRadius;
            if (shadowRadius > 0.0f) {
                double distSq = state.distanceToCameraSq;
                float pow = (float) ((1.0d - (distSq / 256.0d)) * getShadowStrength(state));
                if (pow > 0.0f) {
                    int x0 = Mth.floor(state.x - shadowRadius);
                    int x1 = Mth.floor(state.x + shadowRadius);
                    int z0 = Mth.floor(state.z - shadowRadius);
                    int z1 = Mth.floor(state.z + shadowRadius);
                    float depth = Math.min((pow / 0.5f) - 1.0f, shadowRadius);
                    int y0 = Mth.floor(state.y - depth);
                    int y1 = Mth.floor(state.y);
                    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
                    for (int z = z0; z <= z1; z++) {
                        for (int x = x0; x <= x1; x++) {
                            pos.set(x, 0, z);
                            ChunkAccess chunk = level.getChunk(pos);
                            for (int y = y0; y <= y1; y++) {
                                pos.setY(y);
                                extractShadowPiece(state, level, pow, pos, chunk);
                            }
                        }
                    }
                    return;
                }
                return;
            }
            return;
        }
        state.shadowRadius = 0.0f;
    }

    private void extractShadowPiece(final S state, final Level level, final float pow, final BlockPos.MutableBlockPos pos, final ChunkAccess chunk) {
        int brightness;
        float powerAtDepth = pow - (((float) (state.y - pos.getY())) * 0.5f);
        BlockPos belowPos = pos.below();
        BlockState belowState = chunk.getBlockState(belowPos);
        if (belowState.getRenderShape() == RenderShape.INVISIBLE || (brightness = level.getMaxLocalRawBrightness(pos)) <= 3 || !belowState.isCollisionShapeFullBlock(chunk, belowPos)) {
            return;
        }
        VoxelShape belowShape = belowState.getShape(chunk, belowPos);
        if (belowShape.isEmpty()) {
            return;
        }
        float alpha = Math.clamp(powerAtDepth * 0.5f * Lightmap.getBrightness(level.dimensionType(), brightness), 0.0f, 1.0f);
        float relativeX = (float) (pos.getX() - state.x);
        float relativeY = (float) (pos.getY() - state.y);
        float relativeZ = (float) (pos.getZ() - state.z);
        state.shadowPieces.add(new EntityRenderState.ShadowPiece(relativeX, relativeY, relativeZ, belowShape, alpha));
    }

    private static Entity getServerSideEntity(final Entity entity) {
        ServerLevel level;
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        if (server != null && (level = server.getLevel(entity.level().dimension())) != null) {
            return level.getEntity(entity.getId());
        }
        return null;
    }
}
