package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.dragon.EnderDragonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/EnderDragonRenderer.class */
public class EnderDragonRenderer extends EntityRenderer<EnderDragon, EnderDragonRenderState> {
    public static final Identifier CRYSTAL_BEAM_LOCATION = Identifier.withDefaultNamespace("textures/entity/end_crystal/end_crystal_beam.png");
    private static final Identifier DRAGON_EXPLODING_LOCATION = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier DRAGON_TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
    private static final Identifier DRAGON_EYES_LOCATION = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon_eyes.png");
    private static final RenderType DYING_RENDER_TYPE = RenderTypes.entityCutoutDissolve(DRAGON_TEXTURE_LOCATION, DRAGON_EXPLODING_LOCATION);
    private static final RenderType EYES = RenderTypes.eyes(DRAGON_EYES_LOCATION);
    private static final RenderType BEAM = RenderTypes.endCrystalBeam(CRYSTAL_BEAM_LOCATION);
    private static final float HALF_SQRT_3 = (float) (Math.sqrt(3.0d) / 2.0d);
    private final EnderDragonModel model;

    public EnderDragonRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5f;
        this.model = new EnderDragonModel(context.bakeLayer(ModelLayers.ENDER_DRAGON));
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final EnderDragonRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        float yr = state.getHistoricalPos(7).yRot();
        float rot2 = (float) (state.getHistoricalPos(5).y() - state.getHistoricalPos(10).y());
        poseStack.rotateDegrees(Axis.YP, -yr);
        poseStack.rotateDegrees(Axis.XP, rot2 * 10.0f);
        poseStack.translate(0.0f, 0.0f, 1.0f);
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        poseStack.translate(0.0f, -1.501f, 0.0f);
        int overlayCoords = OverlayTexture.pack(0.0f, state.hasRedOverlay);
        if (state.deathTime > 0.0f) {
            int color = ARGB.white(1.0f - (state.deathTime / 200.0f));
            submitNodeCollector.submitModel((Model<? super EnderDragonModel>) this.model, (EnderDragonModel) state, poseStack, DYING_RENDER_TYPE, state.lightCoords, OverlayTexture.NO_OVERLAY, color, (UvMapping) null, state.outlineColor);
        } else {
            submitNodeCollector.submitModel((Model<? super EnderDragonModel>) this.model, (EnderDragonModel) state, poseStack, DRAGON_TEXTURE_LOCATION, state.lightCoords, overlayCoords, state.outlineColor);
        }
        submitNodeCollector.submitModel((Model<? super EnderDragonModel>) this.model, (EnderDragonModel) state, poseStack, EYES, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        if (state.deathTime > 0.0f) {
            float deathTime = state.deathTime / 200.0f;
            poseStack.pushPose();
            poseStack.translate(0.0f, -1.0f, -2.0f);
            submitRays(poseStack, deathTime, submitNodeCollector, RenderTypes.dragonRays());
            poseStack.popPose();
        }
        poseStack.popPose();
        if (state.beamOffset != null) {
            submitCrystalBeams((float) state.beamOffset.x, (float) state.beamOffset.y, (float) state.beamOffset.z, state.ageInTicks, poseStack, submitNodeCollector, state.lightCoords);
        }
        super.submit((EnderDragonRenderer) state, poseStack, submitNodeCollector, camera);
    }

    private static void submitRays(final PoseStack poseStack, final float deathTime, final SubmitNodeCollector submitNodeCollector, final RenderType renderType) {
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, pose, buffer -> {
            float overDrive = Math.min(deathTime > 0.8f ? (deathTime - 0.8f) / 0.2f : 0.0f, 1.0f);
            int innerColor = ARGB.colorFromFloat(1.0f - overDrive, 1.0f, 1.0f, 1.0f);
            RandomSource random = RandomSource.createThreadLocalInstance(432L);
            Vector3f origin = new Vector3f();
            Vector3f outerLeft = new Vector3f();
            Vector3f outerRight = new Vector3f();
            Vector3f outerBottom = new Vector3f();
            Quaternionf rayRotation = new Quaternionf();
            int rayCount = Mth.floor(((deathTime + (deathTime * deathTime)) / 2.0f) * 60.0f);
            for (int i = 0; i < rayCount; i++) {
                rayRotation.rotationXYZ(random.nextFloat() * 6.2831855f, random.nextFloat() * 6.2831855f, random.nextFloat() * 6.2831855f).rotateXYZ(random.nextFloat() * 6.2831855f, random.nextFloat() * 6.2831855f, (random.nextFloat() * 6.2831855f) + (deathTime * 1.5707964f));
                pose.rotate(rayRotation);
                float length = (random.nextFloat() * 20.0f) + 5.0f + (overDrive * 10.0f);
                float width = (random.nextFloat() * 2.0f) + 1.0f + (overDrive * 2.0f);
                outerLeft.set((-HALF_SQRT_3) * width, length, (-0.5f) * width);
                outerRight.set(HALF_SQRT_3 * width, length, (-0.5f) * width);
                outerBottom.set(0.0f, length, width);
                buffer.addVertex(pose, origin).setColor(innerColor);
                buffer.addVertex(pose, outerLeft).setColor(16711935);
                buffer.addVertex(pose, outerRight).setColor(16711935);
                buffer.addVertex(pose, origin).setColor(innerColor);
                buffer.addVertex(pose, outerRight).setColor(16711935);
                buffer.addVertex(pose, outerBottom).setColor(16711935);
                buffer.addVertex(pose, origin).setColor(innerColor);
                buffer.addVertex(pose, outerBottom).setColor(16711935);
                buffer.addVertex(pose, outerLeft).setColor(16711935);
            }
        });
    }

    public static void submitCrystalBeams(final float deltaX, final float deltaY, final float deltaZ, final float timeInTicks, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        float horizontalLength = Mth.sqrt((deltaX * deltaX) + (deltaZ * deltaZ));
        float length = Mth.sqrt((deltaX * deltaX) + (deltaY * deltaY) + (deltaZ * deltaZ));
        poseStack.pushPose();
        poseStack.translate(0.0f, 2.0f, 0.0f);
        poseStack.rotate(Axis.YP, ((float) (-Math.atan2(deltaZ, deltaX))) - 1.5707964f);
        poseStack.rotate(Axis.XP, ((float) (-Math.atan2(horizontalLength, deltaY))) - 1.5707964f);
        float v0 = 0.0f - (timeInTicks * 0.01f);
        float v1 = (length / 32.0f) - (timeInTicks * 0.01f);
        submitNodeCollector.submitCustomGeometry(poseStack, BEAM, pose, buffer -> {
            float lastSin = 0.0f;
            float lastCos = 0.75f;
            float lastU = 0.0f;
            for (int i = 1; i <= 8; i++) {
                float sin = Mth.sin((i * 6.2831855f) / 8.0f) * 0.75f;
                float cos = Mth.cos((i * 6.2831855f) / 8.0f) * 0.75f;
                float u = i / 8.0f;
                buffer.addVertex(pose, lastSin * 0.2f, lastCos * 0.2f, 0.0f).setColor(-16777216).setUv(lastU, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0f, -1.0f, 0.0f);
                buffer.addVertex(pose, lastSin, lastCos, length).setColor(-1).setUv(lastU, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0f, -1.0f, 0.0f);
                buffer.addVertex(pose, sin, cos, length).setColor(-1).setUv(u, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0f, -1.0f, 0.0f);
                buffer.addVertex(pose, sin * 0.2f, cos * 0.2f, 0.0f).setColor(-16777216).setUv(u, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0f, -1.0f, 0.0f);
                lastSin = sin;
                lastCos = cos;
                lastU = u;
            }
        });
        poseStack.popPose();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public EnderDragonRenderState createRenderState() {
        return new EnderDragonRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final EnderDragon entity, final EnderDragonRenderState state, final float partialTicks) {
        super.extractRenderState((EnderDragonRenderer) entity, (EnderDragon) state, partialTicks);
        state.flapTime = Mth.lerp(partialTicks, entity.oFlapTime, entity.flapTime);
        state.deathTime = entity.dragonDeathTime > 0 ? entity.dragonDeathTime + partialTicks : 0.0f;
        state.hasRedOverlay = entity.hurtTime > 0;
        EndCrystal nearestCrystal = entity.nearestCrystal;
        if (nearestCrystal != null) {
            Vec3 crystalPosition = nearestCrystal.getPosition(partialTicks).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, EndCrystalRenderer.getY(nearestCrystal.time + partialTicks), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            state.beamOffset = crystalPosition.subtract(entity.getPosition(partialTicks));
        } else {
            state.beamOffset = null;
        }
        DragonPhaseInstance phase = entity.getPhaseManager().getCurrentPhase();
        state.isLandingOrTakingOff = phase == EnderDragonPhase.LANDING || phase == EnderDragonPhase.TAKEOFF;
        state.isSitting = phase.isSitting();
        BlockPos egg = entity.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EnderDragonFight.getPodiumLocation(entity.getFightOrigin()));
        state.distanceToEgg = egg.distToCenterSqr(entity.position());
        state.partialTicks = entity.isDeadOrDying() ? 0.0f : partialTicks;
        state.flightHistory.copyFrom(entity.flightHistory);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public boolean affectedByCulling(final EnderDragon entity) {
        return false;
    }
}
