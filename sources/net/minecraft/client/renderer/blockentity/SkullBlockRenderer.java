package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.skull.DragonHeadModel;
import net.minecraft.client.model.object.skull.PiglinHeadModel;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.SkullBlockRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/SkullBlockRenderer.class */
public class SkullBlockRenderer implements BlockEntityRenderer<SkullBlockEntity, SkullBlockRenderState> {
    private final Function<SkullBlock.Type, SkullModelBase> modelByType;
    private final PlayerSkinRenderCache playerSkinRenderCache;
    public static final WallAndGroundTransformations<Transformation> TRANSFORMATIONS = new WallAndGroundTransformations<>(SkullBlockRenderer::createWallTransformation, SkullBlockRenderer::createGroundTransformation, 16);
    private static final Map<SkullBlock.Type, Identifier> SKIN_BY_TYPE = (Map) Util.make(new HashMap(), map -> {
        map.put(SkullBlock.Types.SKELETON, Identifier.withDefaultNamespace("textures/entity/skeleton/skeleton.png"));
        map.put(SkullBlock.Types.WITHER_SKELETON, Identifier.withDefaultNamespace("textures/entity/skeleton/wither_skeleton.png"));
        map.put(SkullBlock.Types.ZOMBIE, Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png"));
        map.put(SkullBlock.Types.CREEPER, Identifier.withDefaultNamespace("textures/entity/creeper/creeper.png"));
        map.put(SkullBlock.Types.DRAGON, Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png"));
        map.put(SkullBlock.Types.PIGLIN, Identifier.withDefaultNamespace("textures/entity/piglin/piglin.png"));
        map.put(SkullBlock.Types.PLAYER, DefaultPlayerSkin.getDefaultTexture());
    });

    public static SkullModelBase createModel(final EntityModelSet modelSet, final SkullBlock.Type type) {
        if (type instanceof SkullBlock.Types) {
            SkullBlock.Types vanillaType = (SkullBlock.Types) type;
            switch (vanillaType) {
                case SKELETON:
                    return new SkullModel(modelSet.bakeLayer(ModelLayers.SKELETON_SKULL));
                case WITHER_SKELETON:
                    return new SkullModel(modelSet.bakeLayer(ModelLayers.WITHER_SKELETON_SKULL));
                case PLAYER:
                    return new SkullModel(modelSet.bakeLayer(ModelLayers.PLAYER_HEAD));
                case ZOMBIE:
                    return new SkullModel(modelSet.bakeLayer(ModelLayers.ZOMBIE_HEAD));
                case CREEPER:
                    return new SkullModel(modelSet.bakeLayer(ModelLayers.CREEPER_HEAD));
                case DRAGON:
                    return new DragonHeadModel(modelSet.bakeLayer(ModelLayers.DRAGON_SKULL));
                case PIGLIN:
                    return new PiglinHeadModel(modelSet.bakeLayer(ModelLayers.PIGLIN_HEAD));
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }
        return null;
    }

    public SkullBlockRenderer(final BlockEntityRendererProvider.Context context) {
        EntityModelSet modelSet = context.entityModelSet();
        this.playerSkinRenderCache = context.playerSkinRenderCache();
        this.modelByType = Util.memoize(type -> {
            return createModel(modelSet, type);
        });
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public SkullBlockRenderState createRenderState() {
        return new SkullBlockRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void extractRenderState(final SkullBlockEntity blockEntity, final SkullBlockRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((SkullBlockRenderer) blockEntity, (SkullBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        state.animationProgress = blockEntity.getAnimation(partialTicks);
        BlockState blockState = blockEntity.getBlockState();
        if (blockState.getBlock() instanceof WallSkullBlock) {
            Direction facing = (Direction) blockState.getValue(WallSkullBlock.FACING);
            state.transformation = TRANSFORMATIONS.wallTransformation(facing);
        } else {
            state.transformation = TRANSFORMATIONS.freeTransformations(((Integer) blockState.getValue(SkullBlock.ROTATION)).intValue());
        }
        state.skullType = ((AbstractSkullBlock) blockState.getBlock()).getType();
        state.renderType = resolveSkullRenderType(state.skullType, blockEntity);
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final SkullBlockRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        SkullModelBase model = this.modelByType.apply(state.skullType);
        poseStack.pushPose();
        poseStack.mulPose(state.transformation);
        submitSkull(state.animationProgress, poseStack, submitNodeCollector, state.lightCoords, model, state.renderType, 0, state.breakProgress);
        poseStack.popPose();
    }

    public static void submitSkull(final float animationValue, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final SkullModelBase model, final RenderType renderType, final int outlineColor, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        SkullModelBase.State modelState = new SkullModelBase.State();
        modelState.animationPos = animationValue;
        submitNodeCollector.submitModel((Model<? super SkullModelBase>) model, (SkullModelBase) modelState, poseStack, renderType, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
        if (breakProgress != null) {
            submitNodeCollector.order(1).submitCrumblingOverlay(model, modelState, poseStack, renderType, lightCoords, OverlayTexture.NO_OVERLAY, -1, breakProgress);
        }
    }

    private RenderType resolveSkullRenderType(final SkullBlock.Type type, final SkullBlockEntity entity) {
        ResolvableProfile ownerProfile;
        if (type == SkullBlock.Types.PLAYER && (ownerProfile = entity.getOwnerProfile()) != null) {
            return this.playerSkinRenderCache.getOrDefault(ownerProfile).renderType();
        }
        return getSkullRenderType(type, null);
    }

    public static RenderType getSkullRenderType(final SkullBlock.Type type, final Identifier texture) {
        return RenderTypes.entityCutoutZOffset(texture != null ? texture : SKIN_BY_TYPE.get(type));
    }

    public static RenderType getPlayerSkinRenderType(final Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    public static RenderType getPlayerSkinRenderTypeCutout(final Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    private static Transformation createWallTransformation(final Direction wallDirection) {
        return new Transformation(new Vector3f(0.5f - (wallDirection.getStepX() * 0.25f), 0.25f, 0.5f - (wallDirection.getStepZ() * 0.25f)), Axis.YP.rotationDegrees(-wallDirection.getOpposite().toYRot()), new Vector3f(-1.0f, -1.0f, 1.0f), null);
    }

    private static Transformation createGroundTransformation(final int segment) {
        return new Transformation(new Matrix4f().translation(0.5f, 0.0f, 0.5f).rotate(Axis.YP.rotationDegrees(-RotationSegment.convertToDegrees(segment))).scale(-1.0f, -1.0f, 1.0f));
    }
}
