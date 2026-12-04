package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LightningBoltRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LightningBolt;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/LightningBoltRenderer.class */
public class LightningBoltRenderer extends EntityRenderer<LightningBolt, LightningBoltRenderState> {
    private static final float BOLT_RED = 0.45f;
    private static final float BOLT_GREEN = 0.45f;
    private static final float BOLT_BLUE = 0.5f;
    private static final int SEGMENT_COUNT = 8;
    private static final int LAYER_COUNT = 4;
    private static final int BRANCH_COUNT = 3;
    private static final int BRANCH_SEGMENT_COUNT = 3;

    public LightningBoltRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final LightningBoltRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        float[] xOffsets = new float[8];
        float[] zOffsets = new float[8];
        float xOffset = 0.0f;
        float zOffset = 0.0f;
        RandomSource random = RandomSource.createThreadLocalInstance(state.seed);
        for (int heightSegmentIndex = 7; heightSegmentIndex >= 0; heightSegmentIndex--) {
            xOffsets[heightSegmentIndex] = xOffset;
            zOffsets[heightSegmentIndex] = zOffset;
            xOffset += random.nextInt(11) - 5;
            zOffset += random.nextInt(11) - 5;
        }
        float finalXOff = xOffset;
        float finalZOff = zOffset;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lightning(), pose, buffer -> {
            Matrix4f pose = pose.pose();
            for (int layer = 0; layer < 4; layer++) {
                RandomSource random2 = RandomSource.createThreadLocalInstance(state.seed);
                int branchNumber = 0;
                while (branchNumber < 3) {
                    boolean isTrunkBranch = branchNumber == 0;
                    int branchStartSegment = 7 - branchNumber;
                    int branchEndSegment = isTrunkBranch ? 0 : (branchStartSegment - 3) + 1;
                    float segmentStartX = xOffsets[branchStartSegment] - finalXOff;
                    float segmentStartZ = zOffsets[branchStartSegment] - finalZOff;
                    for (int currentSegment = branchStartSegment; currentSegment >= branchEndSegment; currentSegment--) {
                        float segmentEndX = segmentStartX;
                        float segmentEndZ = segmentStartZ;
                        if (isTrunkBranch) {
                            segmentStartX += random2.nextInt(11) - 5;
                            segmentStartZ += random2.nextInt(11) - 5;
                        } else {
                            segmentStartX += random2.nextInt(31) - 15;
                            segmentStartZ += random2.nextInt(31) - 15;
                        }
                        float topRadius = 0.1f + (layer * 0.2f);
                        float bottomRadius = topRadius;
                        if (isTrunkBranch) {
                            topRadius *= (currentSegment * 0.1f) + 1.0f;
                            bottomRadius *= ((currentSegment - 1) * 0.1f) + 1.0f;
                        }
                        quad(pose, buffer, segmentStartX, segmentStartZ, segmentEndX, segmentEndZ, currentSegment, topRadius, bottomRadius, false, false, true, false);
                        quad(pose, buffer, segmentStartX, segmentStartZ, segmentEndX, segmentEndZ, currentSegment, topRadius, bottomRadius, true, false, true, true);
                        quad(pose, buffer, segmentStartX, segmentStartZ, segmentEndX, segmentEndZ, currentSegment, topRadius, bottomRadius, true, true, false, true);
                        quad(pose, buffer, segmentStartX, segmentStartZ, segmentEndX, segmentEndZ, currentSegment, topRadius, bottomRadius, false, true, false, false);
                    }
                    branchNumber++;
                }
            }
        });
    }

    private static void quad(final Matrix4fc pose, final VertexConsumer buffer, final float segmentStartX, final float segmentStartZ, final float segmentEndX, final float segmentEndZ, final int currentSegment, final float topRadius, final float bottomRadius, final boolean rightXPositive, final boolean rightZPositive, final boolean leftXPositive, final boolean leftZPositive) {
        buffer.addVertex(pose, segmentStartX + (rightXPositive ? bottomRadius : -bottomRadius), currentSegment * 16, segmentStartZ + (rightZPositive ? bottomRadius : -bottomRadius)).setColor(0.45f, 0.45f, 0.5f, 0.3f);
        buffer.addVertex(pose, segmentEndX + (rightXPositive ? topRadius : -topRadius), (currentSegment + 1) * 16, segmentEndZ + (rightZPositive ? topRadius : -topRadius)).setColor(0.45f, 0.45f, 0.5f, 0.3f);
        buffer.addVertex(pose, segmentEndX + (leftXPositive ? topRadius : -topRadius), (currentSegment + 1) * 16, segmentEndZ + (leftZPositive ? topRadius : -topRadius)).setColor(0.45f, 0.45f, 0.5f, 0.3f);
        buffer.addVertex(pose, segmentStartX + (leftXPositive ? bottomRadius : -bottomRadius), currentSegment * 16, segmentStartZ + (leftZPositive ? bottomRadius : -bottomRadius)).setColor(0.45f, 0.45f, 0.5f, 0.3f);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public LightningBoltRenderState createRenderState() {
        return new LightningBoltRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final LightningBolt entity, final LightningBoltRenderState state, final float partialTicks) {
        super.extractRenderState((LightningBoltRenderer) entity, (LightningBolt) state, partialTicks);
        state.seed = entity.seed;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public boolean affectedByCulling(final LightningBolt entity) {
        return false;
    }
}
