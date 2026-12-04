package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Objects;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.cart.MinecartModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/AbstractMinecartRenderer.class */
public abstract class AbstractMinecartRenderer<T extends AbstractMinecart, S extends MinecartRenderState> extends EntityRenderer<T, S> {
    private static final float DISPLAY_BLOCK_SCALE = 0.75f;
    protected final MinecartModel model;
    private final BlockModelResolver blockModelResolver;
    private static final Identifier MINECART_LOCATION = Identifier.withDefaultNamespace("textures/entity/minecart/minecart.png");
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractMinecartRenderer<T, S>) ((AbstractMinecart) entity), (AbstractMinecart) ((MinecartRenderState) state), partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void submit(final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        submit((AbstractMinecartRenderer<T, S>) ((MinecartRenderState) state), poseStack, submitNodeCollector, camera);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ Vec3 getRenderOffset(final EntityRenderState state) {
        return getRenderOffset((AbstractMinecartRenderer<T, S>) ((MinecartRenderState) state));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ AABB getBoundingBoxForCulling(final Entity entity, final float partialTicks) {
        return getBoundingBoxForCulling((AbstractMinecartRenderer<T, S>) ((AbstractMinecart) entity), partialTicks);
    }

    public AbstractMinecartRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation model) {
        super(context);
        this.shadowRadius = 0.7f;
        this.model = new MinecartModel(context.bakeLayer(model));
        this.blockModelResolver = context.getBlockModelResolver();
    }

    public void submit(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        super.submit((AbstractMinecartRenderer<T, S>) state, poseStack, submitNodeCollector, camera);
        poseStack.pushPose();
        long seed = state.offsetSeed;
        float offsetX = (((((float) ((seed >> 16) & 7)) + 0.5f) / 8.0f) - 0.5f) * 0.004f;
        float offsetY = (((((float) ((seed >> 20) & 7)) + 0.5f) / 8.0f) - 0.5f) * 0.004f;
        float offsetZ = (((((float) ((seed >> 24) & 7)) + 0.5f) / 8.0f) - 0.5f) * 0.004f;
        poseStack.translate(offsetX, offsetY, offsetZ);
        if (state.isNewRender) {
            newRender(state, poseStack);
        } else {
            oldRender(state, poseStack);
        }
        float hurt = state.hurtTime;
        if (hurt > 0.0f) {
            poseStack.rotateDegrees(Axis.XP, (((Mth.sin(hurt) * hurt) * state.damageTime) / 10.0f) * state.hurtDir);
        }
        BlockModelRenderState displayBlockModel = state.displayBlockModel;
        if (!displayBlockModel.isEmpty()) {
            poseStack.pushPose();
            poseStack.scale(DISPLAY_BLOCK_SCALE, DISPLAY_BLOCK_SCALE, DISPLAY_BLOCK_SCALE);
            poseStack.translate(-0.5f, (state.displayOffset - 8) / 16.0f, 0.5f);
            poseStack.rotateDegrees(Axis.YP, 90.0f);
            submitMinecartContents(state, displayBlockModel, poseStack, submitNodeCollector, state.lightCoords);
            poseStack.popPose();
        }
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        submitNodeCollector.submitModel((Model<? super MinecartModel>) this.model, (MinecartModel) state, poseStack, MINECART_LOCATION, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }

    private static <S extends MinecartRenderState> void newRender(final S state, final PoseStack poseStack) {
        poseStack.rotateDegrees(Axis.YP, state.yRot);
        poseStack.rotateDegrees(Axis.ZP, -state.xRot);
        poseStack.translate(0.0f, 0.375f, 0.0f);
    }

    private static <S extends MinecartRenderState> void oldRender(final S state, final PoseStack poseStack) {
        double entityX = state.x;
        double entityY = state.y;
        double entityZ = state.z;
        float xRot = state.xRot;
        float rotation = state.yRot;
        if (state.posOnRail != null && state.frontPos != null && state.backPos != null) {
            Vec3 frontPos = state.frontPos;
            Vec3 backPos = state.backPos;
            poseStack.translate(state.posOnRail.x - entityX, ((frontPos.y + backPos.y) / 2.0d) - entityY, state.posOnRail.z - entityZ);
            Vec3 direction = backPos.add(-frontPos.x, -frontPos.y, -frontPos.z);
            if (direction.length() != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                Vec3 direction2 = direction.normalize();
                rotation = (float) ((Math.atan2(direction2.z, direction2.x) * 180.0d) / 3.141592653589793d);
                xRot = (float) (Math.atan(direction2.y) * 73.0d);
            }
        }
        poseStack.translate(0.0f, 0.375f, 0.0f);
        poseStack.rotateDegrees(Axis.YP, 180.0f - rotation);
        poseStack.rotateDegrees(Axis.ZP, -xRot);
    }

    public void extractRenderState(final T entity, final S state, final float partialTicks) {
        super.extractRenderState((AbstractMinecartRenderer<T, S>) entity, (T) state, partialTicks);
        MinecartBehavior behavior = entity.getBehavior();
        if (behavior instanceof NewMinecartBehavior) {
            NewMinecartBehavior behavior2 = (NewMinecartBehavior) behavior;
            newExtractState(entity, behavior2, state, partialTicks);
            state.isNewRender = true;
        } else {
            MinecartBehavior behavior3 = entity.getBehavior();
            if (behavior3 instanceof OldMinecartBehavior) {
                OldMinecartBehavior behavior4 = (OldMinecartBehavior) behavior3;
                oldExtractState(entity, behavior4, state, partialTicks);
                state.isNewRender = false;
            }
        }
        long seed = entity.getId() * 493286711;
        state.offsetSeed = (seed * seed * 4392167121L) + (seed * 98761);
        state.hurtTime = entity.getHurtTime() - partialTicks;
        state.hurtDir = entity.getHurtDir();
        state.damageTime = Math.max(entity.getDamage() - partialTicks, 0.0f);
        state.displayOffset = entity.getDisplayOffset();
        this.blockModelResolver.update(state.displayBlockModel, entity.getDisplayBlockState(), BLOCK_DISPLAY_CONTEXT);
    }

    private static <T extends AbstractMinecart, S extends MinecartRenderState> void newExtractState(final T entity, final NewMinecartBehavior behavior, final S state, final float partialTicks) {
        if (behavior.cartHasPosRotLerp()) {
            state.renderPos = behavior.getCartLerpPosition(partialTicks);
            state.xRot = behavior.getCartLerpXRot(partialTicks);
            state.yRot = behavior.getCartLerpYRot(partialTicks);
            return;
        }
        state.renderPos = null;
        state.xRot = entity.getXRot();
        state.yRot = entity.getYRot();
    }

    private static <T extends AbstractMinecart, S extends MinecartRenderState> void oldExtractState(final T entity, final OldMinecartBehavior behavior, final S state, final float partialTicks) {
        state.xRot = entity.getXRot(partialTicks);
        state.yRot = entity.getYRot(partialTicks);
        double entityX = state.x;
        double entityY = state.y;
        double entityZ = state.z;
        Vec3 pos = behavior.getPos(entityX, entityY, entityZ);
        if (pos != null) {
            state.posOnRail = pos;
            Vec3 p0 = behavior.getPosOffs(entityX, entityY, entityZ, 0.30000001192092896d);
            Vec3 p1 = behavior.getPosOffs(entityX, entityY, entityZ, -0.30000001192092896d);
            state.frontPos = (Vec3) Objects.requireNonNullElse(p0, pos);
            state.backPos = (Vec3) Objects.requireNonNullElse(p1, pos);
            return;
        }
        state.posOnRail = null;
        state.frontPos = null;
        state.backPos = null;
    }

    protected void submitMinecartContents(final S state, final BlockModelRenderState blockModel, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        blockModel.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
    }

    protected AABB getBoundingBoxForCulling(final T entity, final float partialTicks) {
        AABB aabb = super.getBoundingBoxForCulling((AbstractMinecartRenderer<T, S>) entity, partialTicks);
        if (!entity.getDisplayBlockState().isAir()) {
            return aabb.expandTowards(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (entity.getDisplayOffset() * DISPLAY_BLOCK_SCALE) / 16.0f, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        return aabb;
    }

    public Vec3 getRenderOffset(final S state) {
        Vec3 offset = super.getRenderOffset((AbstractMinecartRenderer<T, S>) state);
        if (state.isNewRender && state.renderPos != null) {
            return offset.add(state.renderPos.x - state.x, state.renderPos.y - state.y, state.renderPos.z - state.z);
        }
        return offset;
    }
}
