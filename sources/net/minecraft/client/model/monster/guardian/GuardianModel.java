package net.minecraft.client.model.monster.guardian;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/guardian/GuardianModel.class */
public class GuardianModel extends EntityModel<GuardianRenderState> {
    public static final MeshTransformer ELDER_GUARDIAN_SCALE = MeshTransformer.scaling(2.35f);
    private static final float[] SPIKE_X_ROT = {1.75f, 0.25f, 0.0f, 0.0f, 0.5f, 0.5f, 0.5f, 0.5f, 1.25f, 0.75f, 0.0f, 0.0f};
    private static final float[] SPIKE_Y_ROT = {0.0f, 0.0f, 0.0f, 0.0f, 0.25f, 1.75f, 1.25f, 0.75f, 0.0f, 0.0f, 0.0f, 0.0f};
    private static final float[] SPIKE_Z_ROT = {0.0f, 0.0f, 0.25f, 1.75f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.75f, 1.25f};
    private static final float[] SPIKE_X = {0.0f, 0.0f, 8.0f, -8.0f, -8.0f, 8.0f, 8.0f, -8.0f, 0.0f, 0.0f, 8.0f, -8.0f};
    private static final float[] SPIKE_Y = {-8.0f, -8.0f, -8.0f, -8.0f, 0.0f, 0.0f, 0.0f, 0.0f, 8.0f, 8.0f, 8.0f, 8.0f};
    private static final float[] SPIKE_Z = {8.0f, -8.0f, 0.0f, 0.0f, -8.0f, -8.0f, 8.0f, 8.0f, 8.0f, -8.0f, 0.0f, 0.0f};
    private static final String EYE = "eye";
    private static final String TAIL_0 = "tail0";
    private static final String TAIL_1 = "tail1";
    private static final String TAIL_2 = "tail2";
    private final ModelPart head;
    private final ModelPart eye;
    private final ModelPart[] spikeParts;
    private final ModelPart[] tailParts;

    public GuardianModel(final ModelPart root) {
        super(root);
        this.spikeParts = new ModelPart[12];
        this.head = root.getChild(PartNames.HEAD);
        for (int i = 0; i < this.spikeParts.length; i++) {
            this.spikeParts[i] = this.head.getChild(createSpikeName(i));
        }
        this.eye = this.head.getChild(EYE);
        this.tailParts = new ModelPart[3];
        this.tailParts[0] = this.head.getChild(TAIL_0);
        this.tailParts[1] = this.tailParts[0].getChild(TAIL_1);
        this.tailParts[2] = this.tailParts[1].getChild(TAIL_2);
    }

    private static String createSpikeName(final int i) {
        return "spike" + i;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-6.0f, 10.0f, -8.0f, 12.0f, 12.0f, 16.0f).texOffs(0, 28).addBox(-8.0f, 10.0f, -6.0f, 2.0f, 12.0f, 12.0f).texOffs(0, 28).addBox(6.0f, 10.0f, -6.0f, 2.0f, 12.0f, 12.0f, true).texOffs(16, 40).addBox(-6.0f, 8.0f, -6.0f, 12.0f, 2.0f, 12.0f).texOffs(16, 40).addBox(-6.0f, 22.0f, -6.0f, 12.0f, 2.0f, 12.0f), PartPose.ZERO);
        CubeListBuilder spike = CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, -4.5f, -1.0f, 2.0f, 9.0f, 2.0f);
        for (int i = 0; i < 12; i++) {
            float x = getSpikeX(i, 0.0f, 0.0f);
            float y = getSpikeY(i, 0.0f, 0.0f);
            float z = getSpikeZ(i, 0.0f, 0.0f);
            float xRot = 3.1415927f * SPIKE_X_ROT[i];
            float yRot = 3.1415927f * SPIKE_Y_ROT[i];
            float zRot = 3.1415927f * SPIKE_Z_ROT[i];
            head.addOrReplaceChild(createSpikeName(i), spike, PartPose.offsetAndRotation(x, y, z, xRot, yRot, zRot));
        }
        head.addOrReplaceChild(EYE, CubeListBuilder.create().texOffs(8, 0).addBox(-1.0f, 15.0f, 0.0f, 2.0f, 2.0f, 1.0f), PartPose.offset(0.0f, 0.0f, -8.25f));
        PartDefinition tailPart0 = head.addOrReplaceChild(TAIL_0, CubeListBuilder.create().texOffs(40, 0).addBox(-2.0f, 14.0f, 7.0f, 4.0f, 4.0f, 8.0f), PartPose.ZERO);
        PartDefinition tailPart1 = tailPart0.addOrReplaceChild(TAIL_1, CubeListBuilder.create().texOffs(0, 54).addBox(0.0f, 14.0f, 0.0f, 3.0f, 3.0f, 7.0f), PartPose.offset(-1.5f, 0.5f, 14.0f));
        tailPart1.addOrReplaceChild(TAIL_2, CubeListBuilder.create().texOffs(41, 32).addBox(0.0f, 14.0f, 0.0f, 2.0f, 2.0f, 6.0f).texOffs(25, 19).addBox(1.0f, 10.5f, 3.0f, 1.0f, 9.0f, 9.0f), PartPose.offset(0.5f, 0.5f, 6.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createElderGuardianLayer() {
        return createBodyLayer().apply(ELDER_GUARDIAN_SCALE);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final GuardianRenderState state) {
        super.setupAnim((GuardianModel) state);
        this.head.yRot = state.yRot * 0.017453292f;
        this.head.xRot = state.xRot * 0.017453292f;
        float withdrawal = (1.0f - state.spikesAnimation) * 0.55f;
        setupSpikes(state.ageInTicks, withdrawal);
        if (state.lookAtPosition != null && state.lookDirection != null) {
            double dy = state.lookAtPosition.y - state.eyePosition.y;
            if (dy > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                this.eye.y = 0.0f;
            } else {
                this.eye.y = 1.0f;
            }
            Vec3 viewVector = state.lookDirection;
            Vec3 viewVector2 = new Vec3(viewVector.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, viewVector.z);
            Vec3 delta = new Vec3(state.eyePosition.x - state.lookAtPosition.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, state.eyePosition.z - state.lookAtPosition.z).normalize().yRot(1.5707964f);
            double dot = viewVector2.dot(delta);
            this.eye.x = Mth.sqrt((float) Math.abs(dot)) * 2.0f * ((float) Math.signum(dot));
        }
        this.eye.visible = true;
        float swim = state.tailAnimation;
        this.tailParts[0].yRot = Mth.sin(swim) * 3.1415927f * 0.05f;
        this.tailParts[1].yRot = Mth.sin(swim) * 3.1415927f * 0.1f;
        this.tailParts[2].yRot = Mth.sin(swim) * 3.1415927f * 0.15f;
    }

    private void setupSpikes(final float ageInTicks, final float withdrawal) {
        for (int i = 0; i < 12; i++) {
            this.spikeParts[i].x = getSpikeX(i, ageInTicks, withdrawal);
            this.spikeParts[i].y = getSpikeY(i, ageInTicks, withdrawal);
            this.spikeParts[i].z = getSpikeZ(i, ageInTicks, withdrawal);
        }
    }

    private static float getSpikeOffset(final int spike, final float ageInTicks, final float withdrawal) {
        return (1.0f + (Mth.cos((ageInTicks * 1.5f) + spike) * 0.01f)) - withdrawal;
    }

    private static float getSpikeX(final int spike, final float ageInTicks, final float withdrawal) {
        return SPIKE_X[spike] * getSpikeOffset(spike, ageInTicks, withdrawal);
    }

    private static float getSpikeY(final int spike, final float ageInTicks, final float withdrawal) {
        return 16.0f + (SPIKE_Y[spike] * getSpikeOffset(spike, ageInTicks, withdrawal));
    }

    private static float getSpikeZ(final int spike, final float ageInTicks, final float withdrawal) {
        return SPIKE_Z[spike] * getSpikeOffset(spike, ageInTicks, withdrawal);
    }
}
