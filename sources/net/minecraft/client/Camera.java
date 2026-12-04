package net.minecraft.client;

import java.util.Arrays;
import java.util.List;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/Camera.class */
public class Camera implements TrackedWaypoint.Camera {
    public static final float PROJECTION_Z_NEAR = 0.05f;
    private static final float DEFAULT_CAMERA_DISTANCE = 4.0f;
    private static final Vector3fc FORWARDS = new Vector3f(0.0f, 0.0f, -1.0f);
    private static final Vector3fc UP = new Vector3f(0.0f, 1.0f, 0.0f);
    private static final Vector3fc LEFT = new Vector3f(-1.0f, 0.0f, 0.0f);
    public static final float BASE_HUD_FOV = 70.0f;
    private boolean initialized;
    private Level level;
    private Entity entity;
    private float xRot;
    private float yRot;
    private boolean detached;
    private float eyeHeight;
    private float eyeHeightOld;
    private Frustum capturedFrustum;
    private boolean captureFrustum;
    private static final int DIRTY_VIEW_ROT = 1;
    private static final int DIRTY_VIEW_ROT_PROJ = 2;
    private float fovModifier;
    private float oldFovModifier;
    private float fov;
    private float hudFov;
    private FogType fogType;
    private float depthFar;
    private boolean isPanoramicMode;
    private Vec3 position = Vec3.ZERO;
    private final BlockPos.MutableBlockPos blockPosition = new BlockPos.MutableBlockPos();
    private final Vector3f forwards = new Vector3f(FORWARDS);
    private final Vector3f panoramicForwards = new Vector3f(FORWARDS);
    private final Vector3f up = new Vector3f(UP);
    private final Vector3f left = new Vector3f(LEFT);
    private final Quaternionf rotation = new Quaternionf();
    private final Projection projection = new Projection();
    private Frustum cullFrustum = new Frustum(new Matrix4f(), new Matrix4f());
    private final Matrix4f cachedViewRotMatrix = new Matrix4f();
    private final Matrix4f cachedViewRotProjMatrix = new Matrix4f();
    private long lastProjectionVersion = -1;
    private int matrixPropertiesDirty = -1;
    private final EnvironmentAttributeProbe attributeProbe = new EnvironmentAttributeProbe();
    private final Minecraft minecraft = Minecraft.getInstance();

    public void tick() {
        if (this.level != null && this.entity != null) {
            this.eyeHeightOld = this.eyeHeight;
            this.eyeHeight += (this.entity.getEyeHeight() - this.eyeHeight) * 0.5f;
            this.attributeProbe.tick(this.level, this.position);
        }
        tickFov();
    }

    public void update(final DeltaTracker deltaTracker) {
        float renderDistance = this.minecraft.options.getEffectiveRenderDistance() * 16;
        this.depthFar = Math.max(renderDistance * 4.0f, this.minecraft.options.cloudRange().get().intValue() * 16);
        LocalPlayer player = this.minecraft.player;
        if (player == null || this.level == null) {
            return;
        }
        if (this.entity == null) {
            setEntity(player);
        }
        float partialTicks = getCameraEntityPartialTicks(deltaTracker);
        this.fov = calculateFov(partialTicks);
        float windowWidth = this.minecraft.getWindow().getWidth();
        float windowHeight = this.minecraft.getWindow().getHeight();
        setupPerspective(0.05f, this.depthFar, this.fov, windowWidth, windowHeight);
        alignWithEntity(partialTicks);
        this.hudFov = calculateHudFov(partialTicks);
        prepareCullFrustum();
        this.fogType = calculateFogType();
        this.initialized = true;
    }

    public float getCameraEntityPartialTicks(final DeltaTracker deltaTracker) {
        if (this.level.tickRateManager().isEntityFrozen(this.entity)) {
            return 1.0f;
        }
        return deltaTracker.getGameTimeDeltaPartialTick(true);
    }

    public void extractRenderState(final CameraRenderState cameraState, final DeltaTracker deltaTracker) {
        cameraState.cameraEntityPartialTicks = getCameraEntityPartialTicks(deltaTracker);
        cameraState.initialized = isInitialized();
        cameraState.isPanoramicMode = this.isPanoramicMode;
        cameraState.isFrustumCaptured = this.capturedFrustum != null;
        cameraState.isFirstPerson = this.minecraft.options.getCameraType().isFirstPerson();
        cameraState.smartCull = this.minecraft.smartCull;
        if (this.minecraft.player.isSpectator() && this.level.getBlockState(this.blockPosition).isSolidRender()) {
            cameraState.smartCull = false;
        }
        cameraState.pos = position();
        cameraState.xRot = this.xRot;
        cameraState.yRot = this.yRot;
        cameraState.blockPos = blockPosition();
        cameraState.orientation.set(rotation());
        cameraState.cullFrustum.set(this.cullFrustum);
        cameraState.depthFar = this.depthFar;
        this.projection.getMatrix(cameraState.projectionMatrix);
        getViewRotationMatrix(cameraState.viewRotationMatrix);
        Entity entity = this.entity;
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            cameraState.entityRenderState.isLiving = true;
            cameraState.entityRenderState.isSleeping = livingEntity.isSleeping();
            cameraState.entityRenderState.doesMobEffectBlockSky = livingEntity.hasEffect(MobEffects.BLINDNESS) || livingEntity.hasEffect(MobEffects.DARKNESS);
            cameraState.entityRenderState.isDeadOrDying = livingEntity.isDeadOrDying();
            cameraState.entityRenderState.hurtDir = livingEntity.getHurtDir();
            cameraState.entityRenderState.hurtTime = livingEntity.hurtTime - cameraState.cameraEntityPartialTicks;
            cameraState.entityRenderState.deathTime = livingEntity.deathTime + cameraState.cameraEntityPartialTicks;
            cameraState.entityRenderState.hurtDuration = livingEntity.hurtDuration;
        } else {
            cameraState.entityRenderState.isLiving = false;
            cameraState.entityRenderState.isSleeping = false;
            cameraState.entityRenderState.doesMobEffectBlockSky = false;
        }
        Entity entity2 = this.entity;
        if (entity2 instanceof AbstractClientPlayer) {
            AbstractClientPlayer player = (AbstractClientPlayer) entity2;
            cameraState.entityRenderState.isPlayer = true;
            ClientAvatarState avatarState = player.avatarState();
            cameraState.entityRenderState.backwardsInterpolatedWalkDistance = avatarState.getBackwardsInterpolatedWalkDistance(cameraState.cameraEntityPartialTicks);
            cameraState.entityRenderState.bob = avatarState.getInterpolatedBob(cameraState.cameraEntityPartialTicks);
        } else {
            cameraState.entityRenderState.isPlayer = false;
        }
        cameraState.hudFov = this.hudFov;
    }

    private void tickFov() {
        float targetFovModifier;
        Entity cameraEntity = this.minecraft.getCameraEntity();
        if (cameraEntity instanceof AbstractClientPlayer) {
            AbstractClientPlayer player = (AbstractClientPlayer) cameraEntity;
            Options options = this.minecraft.options;
            boolean firstPerson = options.getCameraType().isFirstPerson();
            float effectScale = options.fovEffectScale().get().floatValue();
            targetFovModifier = player.getFieldOfViewModifier(firstPerson, effectScale);
        } else {
            targetFovModifier = 1.0f;
        }
        this.oldFovModifier = this.fovModifier;
        this.fovModifier += (targetFovModifier - this.fovModifier) * 0.5f;
        this.fovModifier = Math.clamp(this.fovModifier, 0.1f, 1.5f);
    }

    public Frustum getCullFrustum() {
        return this.cullFrustum;
    }

    private void prepareCullFrustum() {
        if (this.capturedFrustum != null && !this.captureFrustum) {
            this.cullFrustum = this.capturedFrustum;
        } else {
            this.cullFrustum = createCullFrustum();
        }
        if (this.captureFrustum) {
            this.capturedFrustum = this.cullFrustum;
            this.captureFrustum = false;
        }
    }

    private Frustum createCullFrustum() {
        Matrix4f viewRotationMatrix = getViewRotationMatrix(this.cachedViewRotMatrix);
        float fovForCulling = Math.max(this.fov, this.minecraft.options.fov().get().intValue());
        Matrix4f projectionMatrixForCulling = new Matrix4f().perspective(fovForCulling * 0.017453292f, this.minecraft.getWindow().getWidth() / this.minecraft.getWindow().getHeight(), 0.05f, this.depthFar, false);
        Frustum cullFrustum = new Frustum(viewRotationMatrix, projectionMatrixForCulling);
        cullFrustum.prepare(this.position.x(), this.position.y(), this.position.z());
        return cullFrustum;
    }

    public Frustum getCapturedFrustum() {
        return this.capturedFrustum;
    }

    public void captureFrustum() {
        this.captureFrustum = true;
    }

    public void killFrustum() {
        this.capturedFrustum = null;
    }

    private float calculateFov(final float partialTicks) {
        if (this.isPanoramicMode) {
            return 90.0f;
        }
        float fov = this.minecraft.options.fov().get().intValue() * Mth.lerp(partialTicks, this.oldFovModifier, this.fovModifier);
        return modifyFovBasedOnDeathOrFluid(partialTicks, fov);
    }

    private float calculateHudFov(final float partialTicks) {
        return modifyFovBasedOnDeathOrFluid(partialTicks, 70.0f);
    }

    private float modifyFovBasedOnDeathOrFluid(final float partialTicks, float fov) {
        float effectScale = this.minecraft.options.fovEffectScale().get().floatValue();
        Entity entity = this.entity;
        if (entity instanceof LivingEntity) {
            LivingEntity cameraEntity = (LivingEntity) entity;
            if (cameraEntity.isDeadOrDying()) {
                float duration = Math.min(cameraEntity.deathTime + partialTicks, 20.0f);
                float deathZoom = ((1.0f - (500.0f / (duration + 500.0f))) * 2.0f) + 1.0f;
                fov /= Mth.lerp(effectScale, 1.0f, deathZoom);
            }
        }
        FogType state = getFogType();
        if (state == FogType.LAVA || state == FogType.WATER) {
            fov *= Mth.lerp(effectScale, 1.0f, 0.85714287f);
        }
        return fov;
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x0106  */
    /* JADX WARN: Removed duplicated region for block: B:15:0x010a  */
    /* JADX WARN: Removed duplicated region for block: B:18:0x0115  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x01b3  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void alignWithEntity(final float r13) {
        /*
            Method dump skipped, instructions count: 500
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.Camera.alignWithEntity(float):void");
    }

    private float getMaxZoom(float cameraDist) {
        float collisionFov = Math.max(this.fov, this.minecraft.options.fov().get().intValue());
        float jitterScale = Math.max(0.1f, (float) getNearPlane(collisionFov).getTopLeft().length());
        for (int i = 0; i < 8; i++) {
            float offsetX = ((i & 1) * 2) - 1;
            float offsetY = (((i >> 1) & 1) * 2) - 1;
            float offsetZ = (((i >> 2) & 1) * 2) - 1;
            Vec3 from = this.position.add(offsetX * jitterScale, offsetY * jitterScale, offsetZ * jitterScale);
            Vec3 to = from.add(new Vec3((Vector3fc) this.forwards).scale(-cameraDist));
            HitResult hitResult = this.level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, this.entity));
            if (hitResult.getType() != HitResult.Type.MISS) {
                float distSq = (float) hitResult.getLocation().distanceToSqr(from);
                if (distSq < Mth.square(cameraDist)) {
                    cameraDist = Mth.sqrt(distSq);
                }
            }
        }
        return cameraDist;
    }

    public boolean isPanoramicMode() {
        return this.isPanoramicMode;
    }

    public float getFov() {
        return this.fov;
    }

    public FogType getFogType() {
        return this.fogType;
    }

    private void setupPerspective(final float zNear, final float zFar, final float fov, final float width, final float height) {
        this.projection.setupPerspective(zNear, zFar, fov, width, height);
    }

    private void setupOrtho(final float zNear, final float zFar, final float width, final float height, final boolean invertY) {
        this.projection.setupOrtho(zNear, zFar, width, height, invertY);
    }

    protected void move(final float forwards, final float up, final float right) {
        Vector3f offset = new Vector3f(right, up, -forwards).rotate(this.rotation);
        setPosition(new Vec3(this.position.x + offset.x, this.position.y + offset.y, this.position.z + offset.z));
    }

    protected void setRotation(final float yRot, final float xRot) {
        this.xRot = xRot;
        this.yRot = yRot;
        this.rotation.rotationYXZ(3.1415927f - (yRot * 0.017453292f), (-xRot) * 0.017453292f, 0.0f);
        FORWARDS.rotate(this.rotation, this.forwards);
        UP.rotate(this.rotation, this.up);
        LEFT.rotate(this.rotation, this.left);
        this.matrixPropertiesDirty |= 3;
    }

    protected void setPosition(final double x, final double y, final double z) {
        setPosition(new Vec3(x, y, z));
    }

    protected void setPosition(final Vec3 position) {
        this.position = position;
        this.blockPosition.set(position.x, position.y, position.z);
    }

    @Override // net.minecraft.world.waypoints.TrackedWaypoint.Camera
    public Vec3 position() {
        return this.position;
    }

    public BlockPos blockPosition() {
        return this.blockPosition;
    }

    public float xRot() {
        return this.xRot;
    }

    public float yRot() {
        return this.yRot;
    }

    @Override // net.minecraft.world.waypoints.TrackedWaypoint.Camera
    public float yaw() {
        return Mth.wrapDegrees(yRot());
    }

    public Quaternionf rotation() {
        return this.rotation;
    }

    public Matrix4f getViewRotationMatrix(final Matrix4f dest) {
        if ((this.matrixPropertiesDirty & 1) != 0) {
            Quaternionf inverseRotation = rotation().conjugate(new Quaternionf());
            this.cachedViewRotMatrix.rotation(inverseRotation);
            this.matrixPropertiesDirty &= -2;
        }
        return dest.set(this.cachedViewRotMatrix);
    }

    public Matrix4f getViewRotationProjectionMatrix(final Matrix4f dest) {
        long projectionVersion = this.projection.getMatrixVersion();
        if ((this.matrixPropertiesDirty & 2) != 0 || this.lastProjectionVersion != this.projection.getMatrixVersion()) {
            getViewRotationMatrix(this.cachedViewRotMatrix);
            this.projection.getMatrix(this.cachedViewRotProjMatrix);
            this.cachedViewRotProjMatrix.mul(this.cachedViewRotMatrix);
            this.matrixPropertiesDirty &= -3;
            this.lastProjectionVersion = projectionVersion;
        }
        return dest.set(this.cachedViewRotProjMatrix);
    }

    public Entity entity() {
        return this.entity;
    }

    public void setEntity(final Entity entity) {
        this.entity = entity;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public boolean isDetached() {
        return this.detached;
    }

    public EnvironmentAttributeProbe attributeProbe() {
        return this.attributeProbe;
    }

    public NearPlane getNearPlane(final float fov) {
        double aspectRatio = this.projection.width() / this.projection.height();
        double planeHeight = Math.tan((fov * 0.017453292f) / 2.0d) * this.projection.zNear();
        double planeWidth = planeHeight * aspectRatio;
        Vec3 forwardsVec3 = new Vec3((Vector3fc) this.forwards).scale(this.projection.zNear());
        Vec3 leftVec3 = new Vec3((Vector3fc) this.left).scale(planeWidth);
        Vec3 upVec3 = new Vec3((Vector3fc) this.up).scale(planeHeight);
        return new NearPlane(forwardsVec3, leftVec3, upVec3);
    }

    private FogType calculateFogType() {
        FluidState cameraFluidState = this.level.getFluidState(this.blockPosition);
        if (cameraFluidState.getType().getUseCameraPositionForFogDetection() && this.position.y < this.blockPosition.getY() + cameraFluidState.getHeightForCamera(this.level, this.blockPosition)) {
            return cameraFluidState.getType().getFogType();
        }
        NearPlane plane = getNearPlane(this.minecraft.options.fov().get().intValue());
        List<Vec3> points = Arrays.asList(plane.forward, plane.getTopLeft(), plane.getTopRight(), plane.getBottomLeft(), plane.getBottomRight());
        for (Vec3 point : points) {
            Vec3 offsetPos = this.position.add(point);
            BlockPos checkPos = BlockPos.containing(offsetPos);
            FluidState fluidState = this.level.getFluidState(checkPos);
            if (!fluidState.isEmpty() && !fluidState.getType().getUseCameraPositionForFogDetection()) {
                if (offsetPos.y <= fluidState.getHeightForCamera(this.level, checkPos) + checkPos.getY()) {
                    return fluidState.getType().getFogType();
                }
            } else {
                BlockState state = this.level.getBlockState(checkPos);
                if (state.is((BlockState) Blocks.POWDER_SNOW)) {
                    return FogType.POWDER_SNOW;
                }
            }
        }
        return FogType.NONE;
    }

    public Vector3fc forwardVector() {
        return this.forwards;
    }

    public Vector3fc panoramicForwards() {
        return this.panoramicForwards;
    }

    public Vector3fc upVector() {
        return this.up;
    }

    public Vector3fc leftVector() {
        return this.left;
    }

    public void reset() {
        this.level = null;
        this.entity = null;
        this.attributeProbe.reset();
        this.initialized = false;
    }

    public void setLevel(final ClientLevel level) {
        this.level = level;
    }

    public void enablePanoramicMode() {
        this.isPanoramicMode = true;
        this.panoramicForwards.set(this.forwards);
    }

    public void disablePanoramicMode() {
        this.isPanoramicMode = false;
    }

    /* loaded from: client (1).jar:net/minecraft/client/Camera$NearPlane.class */
    public static class NearPlane {
        private final Vec3 forward;
        private final Vec3 left;
        private final Vec3 up;

        private NearPlane(final Vec3 forward, final Vec3 left, final Vec3 up) {
            this.forward = forward;
            this.left = left;
            this.up = up;
        }

        public Vec3 getTopLeft() {
            return this.forward.add(this.up).add(this.left);
        }

        public Vec3 getTopRight() {
            return this.forward.add(this.up).subtract(this.left);
        }

        public Vec3 getBottomLeft() {
            return this.forward.subtract(this.up).add(this.left);
        }

        public Vec3 getBottomRight() {
            return this.forward.subtract(this.up).subtract(this.left);
        }

        public Vec3 getPointOnPlane(final float x, final float y) {
            return this.forward.add(this.up.scale(y)).subtract(this.left.scale(x));
        }
    }
}
