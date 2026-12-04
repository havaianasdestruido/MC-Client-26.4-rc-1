package net.minecraft.client.renderer.blockentity;

import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.HangingSignRenderState;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.HangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/HangingSignRenderer.class */
public class HangingSignRenderer extends AbstractSignRenderer<HangingSignRenderState> {
    private static final float TEXT_RENDER_SCALE = 0.9f;
    private static final Vector3fc TEXT_OFFSET = new Vector3f(0.0f, -0.32f, 0.073f);
    public static final WallAndGroundTransformations<SignRenderState.SignTransformations> TRANSFORMATIONS = new WallAndGroundTransformations<>(HangingSignRenderer::createWallTransformation, HangingSignRenderer::createGroundTransformation, 16);

    public HangingSignRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public HangingSignRenderState createRenderState() {
        return new HangingSignRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.AbstractSignRenderer, net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void extractRenderState(final SignBlockEntity blockEntity, final HangingSignRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, (SignBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        BlockState blockState = blockEntity.getBlockState();
        state.attachmentType = HangingSignBlock.getAttachmentPoint(blockState);
        if (blockState.getBlock() instanceof WallHangingSignBlock) {
            state.transformations = TRANSFORMATIONS.wallTransformation((Direction) blockState.getValue(WallHangingSignBlock.FACING));
        } else {
            state.transformations = TRANSFORMATIONS.freeTransformations(((Integer) blockState.getValue(CeilingHangingSignBlock.ROTATION)).intValue());
        }
    }

    private static Transformation textTransformation(final float angle, final boolean isFrontText) {
        Matrix4f result = new Matrix4f().translation(0.5f, 0.9375f, 0.5f).rotate(Axis.YP.rotationDegrees(-angle)).translate(0.0f, -0.3125f, 0.0f);
        if (!isFrontText) {
            result.rotate(Axis.YP.rotationDegrees(180.0f));
        }
        result.translate(TEXT_OFFSET);
        result.scale(0.0140625f, -0.0140625f, 0.0140625f);
        return new Transformation(result);
    }

    private static SignRenderState.SignTransformations createTransformations(final float angle) {
        return new SignRenderState.SignTransformations(textTransformation(angle, true), textTransformation(angle, false));
    }

    private static SignRenderState.SignTransformations createGroundTransformation(final int segment) {
        return createTransformations(RotationSegment.convertToDegrees(segment));
    }

    private static SignRenderState.SignTransformations createWallTransformation(final Direction direction) {
        return createTransformations(direction.toYRot());
    }
}
