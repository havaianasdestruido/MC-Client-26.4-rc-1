package net.minecraft.client.model.monster.dragon;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.boss.enderdragon.DragonFlightHistory;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/dragon/EnderDragonModel.class */
public class EnderDragonModel extends EntityModel<EnderDragonRenderState> {
    private static final int NECK_PART_COUNT = 5;
    private static final int TAIL_PART_COUNT = 12;
    private final ModelPart head;
    private final ModelPart[] neckParts;
    private final ModelPart[] tailParts;
    private final ModelPart jaw;
    private final ModelPart body;
    private final ModelPart leftWing;
    private final ModelPart leftWingTip;
    private final ModelPart leftFrontLeg;
    private final ModelPart leftFrontLegTip;
    private final ModelPart leftFrontFoot;
    private final ModelPart leftRearLeg;
    private final ModelPart leftRearLegTip;
    private final ModelPart leftRearFoot;
    private final ModelPart rightWing;
    private final ModelPart rightWingTip;
    private final ModelPart rightFrontLeg;
    private final ModelPart rightFrontLegTip;
    private final ModelPart rightFrontFoot;
    private final ModelPart rightRearLeg;
    private final ModelPart rightRearLegTip;
    private final ModelPart rightRearFoot;

    private static String neckName(final int index) {
        return "neck" + index;
    }

    private static String tailName(final int index) {
        return "tail" + index;
    }

    public EnderDragonModel(final ModelPart root) {
        super(root);
        this.neckParts = new ModelPart[5];
        this.tailParts = new ModelPart[12];
        this.head = root.getChild(PartNames.HEAD);
        this.jaw = this.head.getChild(PartNames.JAW);
        for (int i = 0; i < this.neckParts.length; i++) {
            this.neckParts[i] = root.getChild(neckName(i));
        }
        for (int i2 = 0; i2 < this.tailParts.length; i2++) {
            this.tailParts[i2] = root.getChild(tailName(i2));
        }
        this.body = root.getChild(PartNames.BODY);
        this.leftWing = this.body.getChild(PartNames.LEFT_WING);
        this.leftWingTip = this.leftWing.getChild(PartNames.LEFT_WING_TIP);
        this.leftFrontLeg = this.body.getChild(PartNames.LEFT_FRONT_LEG);
        this.leftFrontLegTip = this.leftFrontLeg.getChild(PartNames.LEFT_FRONT_LEG_TIP);
        this.leftFrontFoot = this.leftFrontLegTip.getChild(PartNames.LEFT_FRONT_FOOT);
        this.leftRearLeg = this.body.getChild(PartNames.LEFT_HIND_LEG);
        this.leftRearLegTip = this.leftRearLeg.getChild(PartNames.LEFT_HIND_LEG_TIP);
        this.leftRearFoot = this.leftRearLegTip.getChild(PartNames.LEFT_HIND_FOOT);
        this.rightWing = this.body.getChild(PartNames.RIGHT_WING);
        this.rightWingTip = this.rightWing.getChild(PartNames.RIGHT_WING_TIP);
        this.rightFrontLeg = this.body.getChild(PartNames.RIGHT_FRONT_LEG);
        this.rightFrontLegTip = this.rightFrontLeg.getChild(PartNames.RIGHT_FRONT_LEG_TIP);
        this.rightFrontFoot = this.rightFrontLegTip.getChild(PartNames.RIGHT_FRONT_FOOT);
        this.rightRearLeg = this.body.getChild(PartNames.RIGHT_HIND_LEG);
        this.rightRearLegTip = this.rightRearLeg.getChild(PartNames.RIGHT_HIND_LEG_TIP);
        this.rightRearFoot = this.rightRearLegTip.getChild(PartNames.RIGHT_HIND_FOOT);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().addBox("upperlip", -6.0f, -1.0f, -24.0f, 12, 5, 16, 176, 44).addBox("upperhead", -8.0f, -8.0f, -10.0f, 16, 16, 16, InputConstants.KEY_F21, 30).mirror().addBox("scale", -5.0f, -12.0f, -4.0f, 2, 4, 6, 0, 0).addBox("nostril", -5.0f, -3.0f, -22.0f, 2, 2, 4, InputConstants.KEY_F21, 0).mirror().addBox("scale", 3.0f, -12.0f, -4.0f, 2, 4, 6, 0, 0).addBox("nostril", 3.0f, -3.0f, -22.0f, 2, 2, 4, InputConstants.KEY_F21, 0), PartPose.offset(0.0f, 20.0f, -62.0f));
        head.addOrReplaceChild(PartNames.JAW, CubeListBuilder.create().addBox(PartNames.JAW, -6.0f, 0.0f, -16.0f, 12, 4, 16, 176, 65), PartPose.offset(0.0f, 4.0f, -8.0f));
        CubeListBuilder spineCubes = CubeListBuilder.create().addBox("box", -5.0f, -5.0f, -5.0f, 10, 10, 10, 192, 104).addBox("scale", -1.0f, -9.0f, -3.0f, 2, 4, 6, 48, 0);
        for (int i = 0; i < 5; i++) {
            root.addOrReplaceChild(neckName(i), spineCubes, PartPose.offset(0.0f, 20.0f, (-12.0f) - (i * 10.0f)));
        }
        for (int i2 = 0; i2 < 12; i2++) {
            root.addOrReplaceChild(tailName(i2), spineCubes, PartPose.offset(0.0f, 10.0f, 60.0f + (i2 * 10.0f)));
        }
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().addBox(PartNames.BODY, -12.0f, -16.0f, -16.0f, 24, 24, 64, 0, 0).addBox("scale", -1.0f, -22.0f, -10.0f, 2, 6, 12, InputConstants.KEY_NUMPADCOMMA, 53).addBox("scale", -1.0f, -22.0f, 10.0f, 2, 6, 12, InputConstants.KEY_NUMPADCOMMA, 53).addBox("scale", -1.0f, -22.0f, 30.0f, 2, 6, 12, InputConstants.KEY_NUMPADCOMMA, 53), PartPose.offset(0.0f, 20.0f, 8.0f));
        PartDefinition leftWing = body.addOrReplaceChild(PartNames.LEFT_WING, CubeListBuilder.create().mirror().addBox(PartNames.BONE, 0.0f, -4.0f, -4.0f, 56, 8, 8, InputConstants.KEY_F21, 88).addBox("skin", 0.0f, 0.0f, 2.0f, 56, 0, 56, -56, 88), PartPose.offset(12.0f, -15.0f, -6.0f));
        leftWing.addOrReplaceChild(PartNames.LEFT_WING_TIP, CubeListBuilder.create().mirror().addBox(PartNames.BONE, 0.0f, -2.0f, -2.0f, 56, 4, 4, InputConstants.KEY_F21, 136).addBox("skin", 0.0f, 0.0f, 2.0f, 56, 0, 56, -56, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ), PartPose.offset(56.0f, 0.0f, 0.0f));
        PartDefinition leftFrontLeg = body.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, CubeListBuilder.create().addBox("main", -4.0f, -4.0f, -4.0f, 8, 24, 8, InputConstants.KEY_F21, 104), PartPose.offsetAndRotation(12.0f, 0.0f, -6.0f, 1.3f, 0.0f, 0.0f));
        PartDefinition leftFrontLegTip = leftFrontLeg.addOrReplaceChild(PartNames.LEFT_FRONT_LEG_TIP, CubeListBuilder.create().addBox("main", -3.0f, -1.0f, -3.0f, 6, 24, 6, InputConstants.KEY_LALT, 138), PartPose.offsetAndRotation(0.0f, 20.0f, -1.0f, -0.5f, 0.0f, 0.0f));
        leftFrontLegTip.addOrReplaceChild(PartNames.LEFT_FRONT_FOOT, CubeListBuilder.create().addBox("main", -4.0f, 0.0f, -12.0f, 8, 4, 16, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, 104), PartPose.offsetAndRotation(0.0f, 23.0f, 0.0f, 0.75f, 0.0f, 0.0f));
        PartDefinition leftRearLeg = body.addOrReplaceChild(PartNames.LEFT_HIND_LEG, CubeListBuilder.create().addBox("main", -8.0f, -4.0f, -8.0f, 16, 32, 16, 0, 0), PartPose.offsetAndRotation(16.0f, -4.0f, 34.0f, 1.0f, 0.0f, 0.0f));
        PartDefinition leftRearLegTip = leftRearLeg.addOrReplaceChild(PartNames.LEFT_HIND_LEG_TIP, CubeListBuilder.create().addBox("main", -6.0f, -2.0f, 0.0f, 12, 32, 12, 196, 0), PartPose.offsetAndRotation(0.0f, 32.0f, -4.0f, 0.5f, 0.0f, 0.0f));
        leftRearLegTip.addOrReplaceChild(PartNames.LEFT_HIND_FOOT, CubeListBuilder.create().addBox("main", -9.0f, 0.0f, -20.0f, 18, 6, 24, InputConstants.KEY_F21, 0), PartPose.offsetAndRotation(0.0f, 31.0f, 4.0f, 0.75f, 0.0f, 0.0f));
        PartDefinition rightWing = body.addOrReplaceChild(PartNames.RIGHT_WING, CubeListBuilder.create().addBox(PartNames.BONE, -56.0f, -4.0f, -4.0f, 56, 8, 8, InputConstants.KEY_F21, 88).addBox("skin", -56.0f, 0.0f, 2.0f, 56, 0, 56, -56, 88), PartPose.offset(-12.0f, -15.0f, -6.0f));
        rightWing.addOrReplaceChild(PartNames.RIGHT_WING_TIP, CubeListBuilder.create().addBox(PartNames.BONE, -56.0f, -2.0f, -2.0f, 56, 4, 4, InputConstants.KEY_F21, 136).addBox("skin", -56.0f, 0.0f, 2.0f, 56, 0, 56, -56, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ), PartPose.offset(-56.0f, 0.0f, 0.0f));
        PartDefinition rightFrontLeg = body.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, CubeListBuilder.create().addBox("main", -4.0f, -4.0f, -4.0f, 8, 24, 8, InputConstants.KEY_F21, 104), PartPose.offsetAndRotation(-12.0f, 0.0f, -6.0f, 1.3f, 0.0f, 0.0f));
        PartDefinition rightFrontLegTip = rightFrontLeg.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG_TIP, CubeListBuilder.create().addBox("main", -3.0f, -1.0f, -3.0f, 6, 24, 6, InputConstants.KEY_LALT, 138), PartPose.offsetAndRotation(0.0f, 20.0f, -1.0f, -0.5f, 0.0f, 0.0f));
        rightFrontLegTip.addOrReplaceChild(PartNames.RIGHT_FRONT_FOOT, CubeListBuilder.create().addBox("main", -4.0f, 0.0f, -12.0f, 8, 4, 16, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, 104), PartPose.offsetAndRotation(0.0f, 23.0f, 0.0f, 0.75f, 0.0f, 0.0f));
        PartDefinition rightRearLeg = body.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, CubeListBuilder.create().addBox("main", -8.0f, -4.0f, -8.0f, 16, 32, 16, 0, 0), PartPose.offsetAndRotation(-16.0f, -4.0f, 34.0f, 1.0f, 0.0f, 0.0f));
        PartDefinition rightRearLegTip = rightRearLeg.addOrReplaceChild(PartNames.RIGHT_HIND_LEG_TIP, CubeListBuilder.create().addBox("main", -6.0f, -2.0f, 0.0f, 12, 32, 12, 196, 0), PartPose.offsetAndRotation(0.0f, 32.0f, -4.0f, 0.5f, 0.0f, 0.0f));
        rightRearLegTip.addOrReplaceChild(PartNames.RIGHT_HIND_FOOT, CubeListBuilder.create().addBox("main", -9.0f, 0.0f, -20.0f, 18, 6, 24, InputConstants.KEY_F21, 0), PartPose.offsetAndRotation(0.0f, 31.0f, 4.0f, 0.75f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final EnderDragonRenderState state) {
        super.setupAnim((EnderDragonModel) state);
        float flapTime = state.flapTime * 6.2831855f;
        this.jaw.xRot = (Mth.sin(flapTime) + 1.0f) * 0.2f;
        float bounce = Mth.sin(flapTime - 1.0f) + 1.0f;
        float bounce2 = ((bounce * bounce) + (bounce * 2.0f)) * 0.05f;
        this.root.y = (bounce2 - 2.0f) * 16.0f;
        this.root.z = -48.0f;
        this.root.xRot = bounce2 * 2.0f * 0.017453292f;
        float xx = this.neckParts[0].x;
        float yy = this.neckParts[0].y;
        float zz = this.neckParts[0].z;
        DragonFlightHistory.Sample start = state.getHistoricalPos(6);
        float rot2 = Mth.wrapDegrees(state.getHistoricalPos(5).yRot() - state.getHistoricalPos(10).yRot());
        float rot = Mth.wrapDegrees(state.getHistoricalPos(5).yRot() + (rot2 / 2.0f));
        for (int i = 0; i < 5; i++) {
            ModelPart neck = this.neckParts[i];
            DragonFlightHistory.Sample point = state.getHistoricalPos(5 - i);
            float neckXRot = Mth.cos((i * 0.45f) + flapTime) * 0.15f;
            neck.yRot = Mth.wrapDegrees(point.yRot() - start.yRot()) * 0.017453292f * 1.5f;
            neck.xRot = neckXRot + (state.getHeadPartYOffset(i, start, point) * 0.017453292f * 1.5f * 5.0f);
            neck.zRot = (-Mth.wrapDegrees(point.yRot() - rot)) * 0.017453292f * 1.5f;
            neck.y = yy;
            neck.z = zz;
            neck.x = xx;
            xx -= (Mth.sin(neck.yRot) * Mth.cos(neck.xRot)) * 10.0f;
            yy += Mth.sin(neck.xRot) * 10.0f;
            zz -= (Mth.cos(neck.yRot) * Mth.cos(neck.xRot)) * 10.0f;
        }
        this.head.y = yy;
        this.head.z = zz;
        this.head.x = xx;
        DragonFlightHistory.Sample current = state.getHistoricalPos(0);
        this.head.yRot = Mth.wrapDegrees(current.yRot() - start.yRot()) * 0.017453292f;
        this.head.xRot = Mth.wrapDegrees(state.getHeadPartYOffset(6, start, current)) * 0.017453292f * 1.5f * 5.0f;
        this.head.zRot = (-Mth.wrapDegrees(current.yRot() - rot)) * 0.017453292f;
        this.body.zRot = (-rot2) * 1.5f * 0.017453292f;
        this.leftWing.xRot = 0.125f - (Mth.cos(flapTime) * 0.2f);
        this.leftWing.yRot = -0.25f;
        this.leftWing.zRot = (-(Mth.sin(flapTime) + 0.125f)) * 0.8f;
        this.leftWingTip.zRot = (Mth.sin(flapTime + 2.0f) + 0.5f) * 0.75f;
        this.rightWing.xRot = this.leftWing.xRot;
        this.rightWing.yRot = -this.leftWing.yRot;
        this.rightWing.zRot = -this.leftWing.zRot;
        this.rightWingTip.zRot = -this.leftWingTip.zRot;
        poseLimbs(bounce2, this.leftFrontLeg, this.leftFrontLegTip, this.leftFrontFoot, this.leftRearLeg, this.leftRearLegTip, this.leftRearFoot);
        poseLimbs(bounce2, this.rightFrontLeg, this.rightFrontLegTip, this.rightFrontFoot, this.rightRearLeg, this.rightRearLegTip, this.rightRearFoot);
        float tailXRot = 0.0f;
        float yy2 = this.tailParts[0].y;
        float zz2 = this.tailParts[0].z;
        float xx2 = this.tailParts[0].x;
        DragonFlightHistory.Sample start2 = state.getHistoricalPos(11);
        for (int i2 = 0; i2 < 12; i2++) {
            DragonFlightHistory.Sample point2 = state.getHistoricalPos(12 + i2);
            tailXRot += Mth.sin((i2 * 0.45f) + flapTime) * 0.05f;
            ModelPart tail = this.tailParts[i2];
            tail.yRot = ((Mth.wrapDegrees(point2.yRot() - start2.yRot()) * 1.5f) + 180.0f) * 0.017453292f;
            tail.xRot = tailXRot + (((float) (point2.y() - start2.y())) * 0.017453292f * 1.5f * 5.0f);
            tail.zRot = Mth.wrapDegrees(point2.yRot() - rot) * 0.017453292f * 1.5f;
            tail.y = yy2;
            tail.z = zz2;
            tail.x = xx2;
            yy2 += Mth.sin(tail.xRot) * 10.0f;
            zz2 -= (Mth.cos(tail.yRot) * Mth.cos(tail.xRot)) * 10.0f;
            xx2 -= (Mth.sin(tail.yRot) * Mth.cos(tail.xRot)) * 10.0f;
        }
    }

    private void poseLimbs(final float bounce, final ModelPart frontLeg, final ModelPart frontLegTip, final ModelPart frontFoot, final ModelPart rearLeg, final ModelPart rearLegTip, final ModelPart rearFoot) {
        rearLeg.xRot = 1.0f + (bounce * 0.1f);
        rearLegTip.xRot = 0.5f + (bounce * 0.1f);
        rearFoot.xRot = 0.75f + (bounce * 0.1f);
        frontLeg.xRot = 1.3f + (bounce * 0.1f);
        frontLegTip.xRot = (-0.5f) - (bounce * 0.1f);
        frontFoot.xRot = 0.75f + (bounce * 0.1f);
    }
}
