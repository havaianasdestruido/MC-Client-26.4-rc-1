package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.util.SpecialDates;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/ChestRenderer.class */
public class ChestRenderer<T extends BlockEntity & LidBlockEntity> implements BlockEntityRenderer<T, ChestRenderState> {
    public static final MultiblockChestResources<ModelLayerLocation> LAYERS = new MultiblockChestResources<>(ModelLayers.CHEST, ModelLayers.DOUBLE_CHEST_LEFT, ModelLayers.DOUBLE_CHEST_RIGHT);
    private static final Map<Direction, Transformation> TRANSFORMATIONS = Util.makeEnumMap(Direction.class, ChestRenderer::createModelTransformation);
    private final SpriteGetter sprites;
    private final MultiblockChestResources<ChestModel> models;
    private final boolean xmasTextures = xmasTextures();

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final BlockEntity blockEntity, final ChestRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        extractRenderState2((ChestRenderer<T>) blockEntity, state, partialTicks, cameraPosition, breakProgress);
    }

    public ChestRenderer(final BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        this.models = LAYERS.map(layer -> {
            return new ChestModel(context.bakeLayer(layer));
        });
    }

    public static boolean xmasTextures() {
        return SpecialDates.isExtendedChristmas();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public ChestRenderState createRenderState() {
        return new ChestRenderState();
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x00c2  */
    /* JADX WARN: Removed duplicated region for block: B:20:? A[RETURN, SYNTHETIC] */
    /* renamed from: extractRenderState  reason: avoid collision after fix types in other method */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void extractRenderState2(final T r8, final net.minecraft.client.renderer.blockentity.state.ChestRenderState r9, final float r10, final net.minecraft.world.phys.Vec3 r11, final net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay r12) {
        /*
            r7 = this;
            r0 = r7
            r1 = r8
            r2 = r9
            r3 = r10
            r4 = r11
            r5 = r12
            super.extractRenderState(r1, r2, r3, r4, r5)
            r0 = r8
            net.minecraft.world.level.Level r0 = r0.getLevel()
            if (r0 == 0) goto L16
            r0 = 1
            goto L17
        L16:
            r0 = 0
        L17:
            r13 = r0
            r0 = r13
            if (r0 == 0) goto L25
            r0 = r8
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState()
            goto L37
        L25:
            net.minecraft.world.level.block.Block r0 = net.minecraft.world.level.block.Blocks.CHEST
            net.minecraft.world.level.block.state.BlockState r0 = r0.defaultBlockState()
            net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> r1 = net.minecraft.world.level.block.ChestBlock.FACING
            net.minecraft.core.Direction r2 = net.minecraft.core.Direction.SOUTH
            java.lang.Object r0 = r0.setValue(r1, r2)
            net.minecraft.world.level.block.state.BlockState r0 = (net.minecraft.world.level.block.state.BlockState) r0
        L37:
            r14 = r0
            r0 = r9
            r1 = r14
            net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.ChestType> r2 = net.minecraft.world.level.block.ChestBlock.TYPE
            net.minecraft.world.level.block.state.properties.ChestType r3 = net.minecraft.world.level.block.state.properties.ChestType.SINGLE
            java.lang.Comparable r1 = r1.getValueOrElse(r2, r3)
            net.minecraft.world.level.block.state.properties.ChestType r1 = (net.minecraft.world.level.block.state.properties.ChestType) r1
            r0.type = r1
            r0 = r9
            r1 = r14
            net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> r2 = net.minecraft.world.level.block.ChestBlock.FACING
            java.lang.Comparable r1 = r1.getValue(r2)
            net.minecraft.core.Direction r1 = (net.minecraft.core.Direction) r1
            r0.facing = r1
            r0 = r9
            r1 = r8
            r2 = r7
            boolean r2 = r2.xmasTextures
            net.minecraft.client.renderer.blockentity.state.ChestRenderState$ChestMaterialType r1 = getChestMaterial(r1, r2)
            r0.material = r1
            r0 = r13
            if (r0 == 0) goto L96
            r0 = r14
            net.minecraft.world.level.block.Block r0 = r0.getBlock()
            r17 = r0
            r0 = r17
            boolean r0 = r0 instanceof net.minecraft.world.level.block.ChestBlock
            if (r0 == 0) goto L96
            r0 = r17
            net.minecraft.world.level.block.ChestBlock r0 = (net.minecraft.world.level.block.ChestBlock) r0
            r16 = r0
            r0 = r16
            r1 = r14
            r2 = r8
            net.minecraft.world.level.Level r2 = r2.getLevel()
            r3 = r8
            net.minecraft.core.BlockPos r3 = r3.getBlockPos()
            r4 = 1
            net.minecraft.world.level.block.DoubleBlockCombiner$NeighborCombineResult r0 = r0.combine(r1, r2, r3, r4)
            r15 = r0
            goto L9d
        L96:
            void r0 = (v0) -> { // net.minecraft.world.level.block.DoubleBlockCombiner.NeighborCombineResult.apply(net.minecraft.world.level.block.DoubleBlockCombiner$Combiner):java.lang.Object
                return v0.acceptNone();
            }
            r15 = r0
        L9d:
            r0 = r9
            r1 = r15
            r2 = r8
            net.minecraft.world.level.block.entity.LidBlockEntity r2 = (net.minecraft.world.level.block.entity.LidBlockEntity) r2
            net.minecraft.world.level.block.DoubleBlockCombiner$Combiner r2 = net.minecraft.world.level.block.ChestBlock.opennessCombiner(r2)
            java.lang.Object r1 = r1.apply(r2)
            it.unimi.dsi.fastutil.floats.Float2FloatFunction r1 = (it.unimi.dsi.fastutil.floats.Float2FloatFunction) r1
            r2 = r10
            float r1 = r1.get(r2)
            r0.open = r1
            r0 = r9
            net.minecraft.world.level.block.state.properties.ChestType r0 = r0.type
            net.minecraft.world.level.block.state.properties.ChestType r1 = net.minecraft.world.level.block.state.properties.ChestType.SINGLE
            if (r0 == r1) goto Le0
            r0 = r9
            r1 = r15
            net.minecraft.client.renderer.blockentity.BrightnessCombiner r2 = new net.minecraft.client.renderer.blockentity.BrightnessCombiner
            r3 = r2
            r3.<init>()
            java.lang.Object r1 = r1.apply(r2)
            it.unimi.dsi.fastutil.ints.Int2IntFunction r1 = (it.unimi.dsi.fastutil.ints.Int2IntFunction) r1
            r2 = r9
            int r2 = r2.lightCoords
            int r1 = r1.applyAsInt(r2)
            r0.lightCoords = r1
        Le0:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.blockentity.ChestRenderer.extractRenderState2(net.minecraft.world.level.block.entity.BlockEntity, net.minecraft.client.renderer.blockentity.state.ChestRenderState, float, net.minecraft.world.phys.Vec3, net.minecraft.client.renderer.feature.ModelFeatureRenderer$CrumblingOverlay):void");
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final ChestRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(modelTransformation(state.facing));
        float open = 1.0f - state.open;
        float open2 = 1.0f - ((open * open) * open);
        SpriteId spriteId = Sheets.chooseSprite(state.material, state.type);
        ChestModel model = this.models.select(state.type);
        submitNodeCollector.submitModel((Model<ChestModel>) model, (ChestModel) Float.valueOf(open2), poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, spriteId, this.sprites, 0);
        if (state.breakProgress != null) {
            submitNodeCollector.order(1).submitCrumblingOverlay(model, Float.valueOf(open2), poseStack, spriteId.renderType(model.renderType()), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }
        poseStack.popPose();
    }

    private static ChestRenderState.ChestMaterialType getChestMaterial(final BlockEntity entity, final boolean xmasTextures) {
        Block block = entity.getBlockState().getBlock();
        if (block instanceof CopperChestBlock) {
            CopperChestBlock copperChestBlock = (CopperChestBlock) block;
            switch (copperChestBlock.getState()) {
                case UNAFFECTED:
                    return ChestRenderState.ChestMaterialType.COPPER_UNAFFECTED;
                case EXPOSED:
                    return ChestRenderState.ChestMaterialType.COPPER_EXPOSED;
                case WEATHERED:
                    return ChestRenderState.ChestMaterialType.COPPER_WEATHERED;
                case OXIDIZED:
                    return ChestRenderState.ChestMaterialType.COPPER_OXIDIZED;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        } else if (entity instanceof EnderChestBlockEntity) {
            return ChestRenderState.ChestMaterialType.ENDER_CHEST;
        } else {
            if (xmasTextures) {
                return ChestRenderState.ChestMaterialType.CHRISTMAS;
            }
            if (entity instanceof TrappedChestBlockEntity) {
                return ChestRenderState.ChestMaterialType.TRAPPED;
            }
            return ChestRenderState.ChestMaterialType.REGULAR;
        }
    }

    public static Transformation modelTransformation(final Direction facing) {
        return TRANSFORMATIONS.get(facing);
    }

    private static Transformation createModelTransformation(final Direction facing) {
        return new Transformation(new Matrix4f().rotationAround(Axis.YP.rotationDegrees(-facing.toYRot()), 0.5f, 0.0f, 0.5f));
    }
}
