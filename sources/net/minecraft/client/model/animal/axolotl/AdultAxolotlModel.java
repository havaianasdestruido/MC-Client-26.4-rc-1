package net.minecraft.client.model.animal.axolotl;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/axolotl/AdultAxolotlModel.class */
public class AdultAxolotlModel extends EntityModel<AxolotlRenderState> {
    private static final float SWIMMING_LEG_XROT = 1.8849558f;
    private final ModelPart tail;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart topGills;
    private final ModelPart leftGills;
    private final ModelPart rightGills;

    public AdultAxolotlModel(final ModelPart root) {
        super(root);
        this.body = root.getChild(PartNames.BODY);
        this.head = this.body.getChild(PartNames.HEAD);
        this.rightHindLeg = this.body.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftHindLeg = this.body.getChild(PartNames.LEFT_HIND_LEG);
        this.rightFrontLeg = this.body.getChild(PartNames.RIGHT_FRONT_LEG);
        this.leftFrontLeg = this.body.getChild(PartNames.LEFT_FRONT_LEG);
        this.tail = this.body.getChild(PartNames.TAIL);
        this.topGills = this.head.getChild(PartNames.TOP_GILLS);
        this.leftGills = this.head.getChild(PartNames.LEFT_GILLS);
        this.rightGills = this.head.getChild(PartNames.RIGHT_GILLS);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 11).addBox(-4.0f, -2.0f, -9.0f, 8.0f, 4.0f, 10.0f).texOffs(2, 17).addBox(0.0f, -3.0f, -8.0f, 0.0f, 5.0f, 9.0f), PartPose.offset(0.0f, 19.5f, 5.0f));
        CubeDeformation fudge = new CubeDeformation(0.001f);
        PartDefinition head = body.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 1).addBox(-4.0f, -3.0f, -5.0f, 8.0f, 5.0f, 5.0f, fudge), PartPose.offset(0.0f, 0.0f, -9.0f));
        CubeListBuilder topGills = CubeListBuilder.create().texOffs(3, 37).addBox(-4.0f, -3.0f, 0.0f, 8.0f, 3.0f, 0.0f, fudge);
        CubeListBuilder leftGills = CubeListBuilder.create().texOffs(0, 40).addBox(-3.0f, -5.0f, 0.0f, 3.0f, 7.0f, 0.0f, fudge);
        CubeListBuilder rightGills = CubeListBuilder.create().texOffs(11, 40).addBox(0.0f, -5.0f, 0.0f, 3.0f, 7.0f, 0.0f, fudge);
        head.addOrReplaceChild(PartNames.TOP_GILLS, topGills, PartPose.offset(0.0f, -3.0f, -1.0f));
        head.addOrReplaceChild(PartNames.LEFT_GILLS, leftGills, PartPose.offset(-4.0f, 0.0f, -1.0f));
        head.addOrReplaceChild(PartNames.RIGHT_GILLS, rightGills, PartPose.offset(4.0f, 0.0f, -1.0f));
        CubeListBuilder leftLeg = CubeListBuilder.create().texOffs(2, 13).addBox(-1.0f, 0.0f, 0.0f, 3.0f, 5.0f, 0.0f, fudge);
        CubeListBuilder rightLeg = CubeListBuilder.create().texOffs(2, 13).addBox(-2.0f, 0.0f, 0.0f, 3.0f, 5.0f, 0.0f, fudge);
        body.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, rightLeg, PartPose.offset(-3.5f, 1.0f, -1.0f));
        body.addOrReplaceChild(PartNames.LEFT_HIND_LEG, leftLeg, PartPose.offset(3.5f, 1.0f, -1.0f));
        body.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, rightLeg, PartPose.offset(-3.5f, 1.0f, -8.0f));
        body.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, leftLeg, PartPose.offset(3.5f, 1.0f, -8.0f));
        body.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create().texOffs(2, 19).addBox(0.0f, -3.0f, 0.0f, 0.0f, 5.0f, 12.0f), PartPose.offset(0.0f, 0.0f, 1.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final AxolotlRenderState state) {
        super.setupAnim((AdultAxolotlModel) state);
        float playingDeadFactor = state.playingDeadFactor;
        float inWaterFactor = state.inWaterFactor;
        float onGroundFactor = state.onGroundFactor;
        float movingFactor = state.movingFactor;
        float notMovingFactor = 1.0f - movingFactor;
        float mirroredLegsFactor = 1.0f - Math.min(onGroundFactor, movingFactor);
        this.body.yRot += state.yRot * 0.017453292f;
        setupSwimmingAnimation(state.ageInTicks, state.xRot, Math.min(movingFactor, inWaterFactor));
        setupWaterHoveringAnimation(state.ageInTicks, Math.min(notMovingFactor, inWaterFactor));
        setupGroundCrawlingAnimation(state.ageInTicks, Math.min(movingFactor, onGroundFactor));
        setupLayStillOnGroundAnimation(state.ageInTicks, Math.min(notMovingFactor, onGroundFactor));
        setupPlayDeadAnimation(playingDeadFactor);
        applyMirrorLegRotations(mirroredLegsFactor);
    }

    private void setupLayStillOnGroundAnimation(final float ageInTicks, final float factor) {
        if (factor <= 1.0E-5f) {
            return;
        }
        float animMoveSpeed = ageInTicks * 0.09f;
        float sineSway = Mth.sin(animMoveSpeed);
        float cosineSway = Mth.cos(animMoveSpeed);
        float movement = (sineSway * sineSway) - (2.0f * sineSway);
        float movement2 = (cosineSway * cosineSway) - (3.0f * sineSway);
        this.head.xRot += (-0.09f) * movement * factor;
        this.head.zRot += (-0.2f) * factor;
        this.tail.yRot += ((-0.1f) + (0.1f * movement)) * factor;
        float gillAngle = (0.6f + (0.05f * movement2)) * factor;
        this.topGills.xRot += gillAngle;
        this.leftGills.yRot -= gillAngle;
        this.rightGills.yRot += gillAngle;
        this.leftHindLeg.xRot += 1.1f * factor;
        this.leftHindLeg.yRot += 1.0f * factor;
        this.leftFrontLeg.xRot += 0.8f * factor;
        this.leftFrontLeg.yRot += 2.3f * factor;
        this.leftFrontLeg.zRot -= 0.5f * factor;
    }

    private void setupGroundCrawlingAnimation(final float ageInTicks, final float factor) {
        if (factor <= 1.0E-5f) {
            return;
        }
        float animMoveSpeed = ageInTicks * 0.11f;
        float cosineSway = Mth.cos(animMoveSpeed);
        float hindLegYRotSway = ((cosineSway * cosineSway) - (2.0f * cosineSway)) / 5.0f;
        float frontLegYRotSway = 0.7f * cosineSway;
        float headAndTailYRot = 0.09f * cosineSway * factor;
        this.head.yRot += headAndTailYRot;
        this.tail.yRot += headAndTailYRot;
        float gillAngle = (0.6f - (0.08f * ((cosineSway * cosineSway) + (2.0f * Mth.sin(animMoveSpeed))))) * factor;
        this.topGills.xRot += gillAngle;
        this.leftGills.yRot -= gillAngle;
        this.rightGills.yRot += gillAngle;
        float hindLegXRot = 0.9424779f * factor;
        float frontLegXRot = 1.0995574f * factor;
        this.leftHindLeg.xRot += hindLegXRot;
        this.leftHindLeg.yRot += (1.5f - hindLegYRotSway) * factor;
        this.leftHindLeg.zRot += (-0.1f) * factor;
        this.leftFrontLeg.xRot += frontLegXRot;
        this.leftFrontLeg.yRot += (1.5707964f - frontLegYRotSway) * factor;
        this.rightHindLeg.xRot += hindLegXRot;
        this.rightHindLeg.yRot += ((-1.0f) - hindLegYRotSway) * factor;
        this.rightFrontLeg.xRot += frontLegXRot;
        this.rightFrontLeg.yRot += ((-1.5707964f) - frontLegYRotSway) * factor;
    }

    private void setupWaterHoveringAnimation(final float ageInTicks, final float factor) {
        if (factor <= 1.0E-5f) {
            return;
        }
        float animMoveSpeed = ageInTicks * 0.075f;
        float cosineSway = Mth.cos(animMoveSpeed);
        float sineSway = Mth.sin(animMoveSpeed) * 0.15f;
        float bodyXRot = ((-0.15f) + (0.075f * cosineSway)) * factor;
        this.body.xRot += bodyXRot;
        this.body.y -= sineSway * factor;
        this.head.xRot -= bodyXRot;
        this.topGills.xRot += 0.2f * cosineSway * factor;
        float gillYRot = (((-0.3f) * cosineSway) - 0.19f) * factor;
        this.leftGills.yRot += gillYRot;
        this.rightGills.yRot -= gillYRot;
        this.leftHindLeg.xRot += (2.3561945f - (cosineSway * 0.11f)) * factor;
        this.leftHindLeg.yRot += 0.47123894f * factor;
        this.leftHindLeg.zRot += 1.7278761f * factor;
        this.leftFrontLeg.xRot += (0.7853982f - (cosineSway * 0.2f)) * factor;
        this.leftFrontLeg.yRot += 2.042035f * factor;
        this.tail.yRot += 0.5f * cosineSway * factor;
    }

    private void setupSwimmingAnimation(final float ageInTicks, final float xRot, final float factor) {
        if (factor <= 1.0E-5f) {
            return;
        }
        float animMoveSpeed = ageInTicks * 0.33f;
        float sineSway = Mth.sin(animMoveSpeed);
        float cosineSway = Mth.cos(animMoveSpeed);
        float bodySway = 0.13f * sineSway;
        this.body.xRot += ((xRot * 0.017453292f) + bodySway) * factor;
        this.head.xRot -= (bodySway * 1.8f) * factor;
        this.body.y -= (0.45f * cosineSway) * factor;
        this.topGills.xRot += (((-0.5f) * sineSway) - 0.8f) * factor;
        float gillYRot = ((0.3f * sineSway) + 0.9f) * factor;
        this.leftGills.yRot += gillYRot;
        this.rightGills.yRot -= gillYRot;
        this.tail.yRot += 0.3f * Mth.cos(animMoveSpeed * 0.9f) * factor;
        this.leftHindLeg.xRot += SWIMMING_LEG_XROT * factor;
        this.leftHindLeg.yRot += (-0.4f) * sineSway * factor;
        this.leftHindLeg.zRot += 1.5707964f * factor;
        this.leftFrontLeg.xRot += SWIMMING_LEG_XROT * factor;
        this.leftFrontLeg.yRot += (((-0.2f) * cosineSway) - 0.1f) * factor;
        this.leftFrontLeg.zRot += 1.5707964f * factor;
    }

    private void setupPlayDeadAnimation(final float factor) {
        if (factor <= 1.0E-5f) {
            return;
        }
        this.leftHindLeg.xRot += 1.4137167f * factor;
        this.leftHindLeg.yRot += 1.0995574f * factor;
        this.leftHindLeg.zRot += 0.7853982f * factor;
        this.leftFrontLeg.xRot += 0.7853982f * factor;
        this.leftFrontLeg.yRot += 2.042035f * factor;
        this.body.xRot += (-0.15f) * factor;
        this.body.zRot += 0.35f * factor;
    }

    private void applyMirrorLegRotations(final float factor) {
        if (factor <= 1.0E-5f) {
            return;
        }
        this.rightHindLeg.xRot += this.leftHindLeg.xRot * factor;
        this.rightHindLeg.yRot += (-this.leftHindLeg.yRot) * factor;
        this.rightHindLeg.zRot += (-this.leftHindLeg.zRot) * factor;
        this.rightFrontLeg.xRot += this.leftFrontLeg.xRot * factor;
        this.rightFrontLeg.yRot += (-this.leftFrontLeg.yRot) * factor;
        this.rightFrontLeg.zRot += (-this.leftFrontLeg.zRot) * factor;
    }
}
