package net.minecraft.client.model.animal.equine;

import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.DonkeyRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/equine/BabyDonkeyModel.class */
public class BabyDonkeyModel extends DonkeyModel {
    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public BabyDonkeyModel(final net.minecraft.client.model.geom.ModelPart r10) {
        /*
            r9 = this;
            r0 = r10
            java.lang.String r1 = "body"
            net.minecraft.client.model.geom.ModelPart r0 = r0.getChild(r1)
            r11 = r0
            r0 = r11
            java.lang.String r1 = "right_hind_leg"
            net.minecraft.client.model.geom.ModelPart r0 = r0.getChild(r1)
            r12 = r0
            r0 = r11
            java.lang.String r1 = "left_hind_leg"
            net.minecraft.client.model.geom.ModelPart r0 = r0.getChild(r1)
            r13 = r0
            r0 = r11
            java.lang.String r1 = "right_front_leg"
            net.minecraft.client.model.geom.ModelPart r0 = r0.getChild(r1)
            r14 = r0
            r0 = r11
            java.lang.String r1 = "left_front_leg"
            net.minecraft.client.model.geom.ModelPart r0 = r0.getChild(r1)
            r15 = r0
            r0 = r11
            java.lang.String r1 = "head_parts"
            net.minecraft.client.model.geom.ModelPart r0 = r0.getChild(r1)
            r16 = r0
            r0 = r11
            java.lang.String r1 = "tail"
            net.minecraft.client.model.geom.ModelPart r0 = r0.getChild(r1)
            r17 = r0
            r0 = r9
            r1 = r10
            r2 = r16
            r3 = r12
            r4 = r14
            r5 = r13
            r6 = r15
            r7 = r17
            r0.<init>(r1, r2, r3, r4, r5, r6, r7)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.model.animal.equine.BabyDonkeyModel.<init>(net.minecraft.client.model.geom.ModelPart):void");
    }

    public static LayerDefinition createBabyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition body = partdefinition.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 13).addBox(-5.0f, -3.0f, -7.0f, 8.0f, 6.0f, 14.0f, new CubeDeformation(0.0f)), PartPose.offset(1.0f, 14.0f, 0.0f));
        PartDefinition tail = body.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create(), PartPose.offset(0.0f, -1.5f, 6.5f));
        tail.addOrReplaceChild("tail_r1", CubeListBuilder.create().texOffs(24, 33).addBox(-2.5f, -1.0f, -0.5f, 3.0f, 3.0f, 8.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.7418f, 0.0f, 0.0f));
        body.addOrReplaceChild(PartNames.LEFT_HIND_LEG, CubeListBuilder.create().texOffs(12, 44).addBox(-2.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f, new CubeDeformation(0.0f)), PartPose.offset(2.25f, 3.5f, 5.25f));
        body.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, CubeListBuilder.create().texOffs(0, 44).addBox(-2.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f, new CubeDeformation(0.0f)), PartPose.offset(-2.4f, 3.5f, 5.4f));
        body.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, CubeListBuilder.create().texOffs(12, 33).addBox(-2.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f, new CubeDeformation(0.0f)), PartPose.offset(2.4f, 3.5f, -5.3f));
        body.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, CubeListBuilder.create().texOffs(0, 33).addBox(-2.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f, new CubeDeformation(0.0f)), PartPose.offset(-2.4f, 3.5f, -5.4f));
        PartDefinition neck = body.addOrReplaceChild("head_parts", CubeListBuilder.create(), PartPose.offset(0.0f, -3.0f, -5.0f));
        neck.addOrReplaceChild("neck_r1", CubeListBuilder.create().texOffs(30, 9).addBox(-3.0f, -6.0f, -3.0f, 4.0f, 8.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.3927f, 0.0f, 0.0f));
        PartDefinition head = neck.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create(), PartPose.offset(0.0f, -5.0f, -3.0f));
        head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -3.6f, -8.4f, 6.0f, 4.0f, 9.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation(0.0f, -1.0f, 1.0f, 0.3927f, 0.0f, 0.0f));
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -6.5f, -0.3f, 2.0f, 7.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation(2.0f, -3.5f, -1.0f, 0.48f, 0.0f, 0.48f));
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create().texOffs(22, 0).mirror().addBox(-2.0f, -6.5f, -0.3f, 2.0f, 7.0f, 1.0f, new CubeDeformation(0.0f)).mirror(false), PartPose.offsetAndRotation(-2.0f, -3.5f, -1.0f, 0.48f, 0.0f, -0.48f));
        body.addOrReplaceChild(PartNames.RIGHT_CHEST, CubeListBuilder.create(), PartPose.offset(-1.0f, 10.0f, 0.0f));
        body.addOrReplaceChild(PartNames.LEFT_CHEST, CubeListBuilder.create(), PartPose.offset(-1.0f, 10.0f, 0.0f));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.model.animal.equine.DonkeyModel, net.minecraft.client.model.animal.equine.AbstractEquineModel, net.minecraft.client.model.Model
    public void setupAnim(final DonkeyRenderState state) {
        super.setupAnim(state);
        state.xRot = -30.0f;
        float headRotXRad = state.xRot * 0.017453292f;
        float eating = state.eatAnimation;
        float standing = state.standAnimation;
        float feedingAnim = state.feedingAnimation;
        float baseHeadAngle = (1.0f - Math.max(standing, eating)) * (0.5235988f + headRotXRad + (feedingAnim * Mth.sin(state.ageInTicks) * 0.05f));
        this.headParts.xRot = (standing * (0.2617994f + headRotXRad)) + (eating * (1.5707964f + (Mth.sin(state.ageInTicks) * 0.05f))) + baseHeadAngle;
    }

    @Override // net.minecraft.client.model.animal.equine.AbstractEquineModel
    protected void offsetLegPositionWhenStanding(final float standing) {
        this.leftHindLeg.y = Mth.lerp(standing, this.leftHindLeg.y, -0.3f);
        this.rightHindLeg.y = Mth.lerp(standing, this.leftHindLeg.y, -0.3f);
    }

    @Override // net.minecraft.client.model.animal.equine.AbstractEquineModel
    protected float getLegStandAngle() {
        return 1.0471976f;
    }

    @Override // net.minecraft.client.model.animal.equine.AbstractEquineModel
    protected float getLegStandingYOffset() {
        return 1.0f;
    }

    @Override // net.minecraft.client.model.animal.equine.AbstractEquineModel
    protected float getLegStandingZOffset() {
        return 0.5f;
    }

    @Override // net.minecraft.client.model.animal.equine.AbstractEquineModel
    protected float getLegStandingXRotOffset() {
        return 0.0f;
    }

    @Override // net.minecraft.client.model.animal.equine.AbstractEquineModel
    protected float getTailXRotOffset() {
        return -0.7853982f;
    }

    @Override // net.minecraft.client.model.animal.equine.AbstractEquineModel
    protected void animateHeadPartsPlacement(final float eating, final float standing) {
        this.headParts.y = Mth.lerp(eating, this.headParts.y, -1.2f);
        this.headParts.z = Mth.lerp(standing, this.headParts.z, -3.6f);
    }
}
