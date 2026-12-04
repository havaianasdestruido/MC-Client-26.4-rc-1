package net.minecraft.client.renderer.blockentity;

import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.blockentity.state.StandingSignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.PlainSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/StandingSignRenderer.class */
public class StandingSignRenderer extends AbstractSignRenderer<StandingSignRenderState> {
    private static final float RENDER_SCALE = 0.6666667f;
    private static final Vector3fc TEXT_OFFSET = new Vector3f(0.0f, 0.33333334f, 0.046666667f);
    public static final WallAndGroundTransformations<SignRenderState.SignTransformations> TRANSFORMATIONS = new WallAndGroundTransformations<>(StandingSignRenderer::createWallTransformation, StandingSignRenderer::createGroundTransformation, 16);

    public StandingSignRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public StandingSignRenderState createRenderState() {
        return new StandingSignRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.AbstractSignRenderer, net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void extractRenderState(final SignBlockEntity blockEntity, final StandingSignRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, (SignBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        BlockState blockState = blockEntity.getBlockState();
        state.attachmentType = PlainSignBlock.getAttachmentPoint(blockState);
        if (blockState.getBlock() instanceof WallSignBlock) {
            state.transformations = TRANSFORMATIONS.wallTransformation((Direction) blockState.getValue(WallSignBlock.FACING));
        } else {
            state.transformations = TRANSFORMATIONS.freeTransformations(((Integer) blockState.getValue(StandingSignBlock.ROTATION)).intValue());
        }
    }

    private static Transformation textTransformation(final PlainSignBlock.Attachment attachmentType, final float angle, final boolean isFrontText) {
        Matrix4f result = new Matrix4f().translate(0.5f, 0.5f, 0.5f).rotate(Axis.YP.rotationDegrees(-angle));
        if (attachmentType == PlainSignBlock.Attachment.WALL) {
            result.translate(0.0f, -0.3125f, -0.4375f);
        }
        if (!isFrontText) {
            result.rotate(Axis.YP.rotationDegrees(180.0f));
        }
        return new Transformation(result.translate(TEXT_OFFSET).scale(0.010416667f, -0.010416667f, 0.010416667f));
    }

    private static SignRenderState.SignTransformations createTransformations(final PlainSignBlock.Attachment attachmentType, final float angle) {
        return new SignRenderState.SignTransformations(textTransformation(attachmentType, angle, true), textTransformation(attachmentType, angle, false));
    }

    private static SignRenderState.SignTransformations createGroundTransformation(final int segment) {
        return createTransformations(PlainSignBlock.Attachment.GROUND, RotationSegment.convertToDegrees(segment));
    }

    private static SignRenderState.SignTransformations createWallTransformation(final Direction direction) {
        return createTransformations(PlainSignBlock.Attachment.WALL, direction.toYRot());
    }
}
