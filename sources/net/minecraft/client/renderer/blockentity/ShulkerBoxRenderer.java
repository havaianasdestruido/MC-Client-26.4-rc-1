package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.shulker.ShulkerModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/ShulkerBoxRenderer.class */
public class ShulkerBoxRenderer implements BlockEntityRenderer<ShulkerBoxBlockEntity, ShulkerBoxRenderState> {
    private static final Map<Direction, Transformation> TRANSFORMATIONS = Util.makeEnumMap(Direction.class, ShulkerBoxRenderer::createModelTransform);
    private final SpriteGetter sprites;
    private final ShulkerBoxModel model;

    public ShulkerBoxRenderer(final BlockEntityRendererProvider.Context context) {
        this(context.entityModelSet(), context.sprites());
    }

    public ShulkerBoxRenderer(final SpecialModelRenderer.BakingContext context) {
        this(context.entityModelSet(), context.sprites());
    }

    public ShulkerBoxRenderer(final EntityModelSet context, final SpriteGetter sprites) {
        this.sprites = sprites;
        this.model = new ShulkerBoxModel(context.bakeLayer(ModelLayers.SHULKER_BOX));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public ShulkerBoxRenderState createRenderState() {
        return new ShulkerBoxRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void extractRenderState(final ShulkerBoxBlockEntity blockEntity, final ShulkerBoxRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((ShulkerBoxRenderer) blockEntity, (ShulkerBoxBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        state.direction = (Direction) blockEntity.getBlockState().getValueOrElse(ShulkerBoxBlock.FACING, Direction.UP);
        state.color = blockEntity.getColor();
        state.progress = blockEntity.getProgress(partialTicks);
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final ShulkerBoxRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        SpriteId sprite;
        DyeColor color = state.color;
        if (color == null) {
            sprite = Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION;
        } else {
            sprite = Sheets.getShulkerBoxSprite(color);
        }
        submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.direction, state.progress, state.breakProgress, sprite, 0);
    }

    private void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final int overlayCoords, final Direction direction, final float progress, final ModelFeatureRenderer.CrumblingOverlay breakProgress, final SpriteId sprite, final int outlineColor) {
        poseStack.pushPose();
        poseStack.mulPose(modelTransform(direction));
        submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, progress, breakProgress, sprite, outlineColor);
        poseStack.popPose();
    }

    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final int overlayCoords, final float progress, final ModelFeatureRenderer.CrumblingOverlay breakProgress, final SpriteId sprite, final int outlineColor) {
        this.model.setupAnim(Float.valueOf(progress));
        submitNodeCollector.submitModel((Model<ShulkerBoxModel>) this.model, (ShulkerBoxModel) Float.valueOf(progress), poseStack, lightCoords, overlayCoords, -1, sprite, this.sprites, outlineColor);
        if (breakProgress != null) {
            submitNodeCollector.order(1).submitCrumblingOverlay(this.model, Float.valueOf(progress), poseStack, sprite.renderType(this.model.renderType()), lightCoords, overlayCoords, -1, breakProgress);
        }
    }

    private static Transformation createModelTransform(final Direction direction) {
        return new Transformation(new Matrix4f().translation(0.5f, 0.5f, 0.5f).scale(0.9995f, 0.9995f, 0.9995f).rotate(direction.getRotation()).scale(1.0f, -1.0f, -1.0f).translate(0.0f, -1.0f, 0.0f));
    }

    public static Transformation modelTransform(final Direction direction) {
        return TRANSFORMATIONS.get(direction);
    }

    public void getExtents(final float progress, final Consumer<Vector3fc> output) {
        PoseStack poseStack = new PoseStack();
        this.model.setupAnim(Float.valueOf(progress));
        this.model.root().getExtentsForGui(poseStack, output);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/ShulkerBoxRenderer$ShulkerBoxModel.class */
    public static class ShulkerBoxModel extends Model<Float> {
        private final ModelPart lid;

        public ShulkerBoxModel(final ModelPart root) {
            super(root, RenderTypes::entityCutout);
            this.lid = root.getChild(ShulkerModel.LID);
        }

        @Override // net.minecraft.client.model.Model
        public void setupAnim(final Float progress) {
            super.setupAnim((ShulkerBoxModel) progress);
            this.lid.setPos(0.0f, 24.0f - ((progress.floatValue() * 0.5f) * 16.0f), 0.0f);
            this.lid.yRot = 270.0f * progress.floatValue() * 0.017453292f;
        }
    }
}
