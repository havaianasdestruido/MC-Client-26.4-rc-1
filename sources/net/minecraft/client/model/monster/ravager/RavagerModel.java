package net.minecraft.client.model.monster.ravager;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/ravager/RavagerModel.class */
public class RavagerModel extends EntityModel<RavagerRenderState> {
    private final ModelPart head;
    private final ModelPart mouth;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart neck;

    public RavagerModel(final ModelPart root) {
        super(root);
        this.neck = root.getChild(PartNames.NECK);
        this.head = this.neck.getChild(PartNames.HEAD);
        this.mouth = this.head.getChild(PartNames.MOUTH);
        this.rightHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.rightFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
        this.leftFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition neck = root.addOrReplaceChild(PartNames.NECK, CubeListBuilder.create().texOffs(68, 73).addBox(-5.0f, -1.0f, -18.0f, 10.0f, 10.0f, 18.0f), PartPose.offset(0.0f, -7.0f, 5.5f));
        PartDefinition head = neck.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-8.0f, -20.0f, -14.0f, 16.0f, 20.0f, 16.0f).texOffs(0, 0).addBox(-2.0f, -6.0f, -18.0f, 4.0f, 8.0f, 4.0f), PartPose.offset(0.0f, 16.0f, -17.0f));
        head.addOrReplaceChild(PartNames.RIGHT_HORN, CubeListBuilder.create().texOffs(74, 55).addBox(0.0f, -14.0f, -2.0f, 2.0f, 14.0f, 4.0f), PartPose.offsetAndRotation(-10.0f, -14.0f, -8.0f, 1.0995574f, 0.0f, 0.0f));
        head.addOrReplaceChild(PartNames.LEFT_HORN, CubeListBuilder.create().texOffs(74, 55).mirror().addBox(0.0f, -14.0f, -2.0f, 2.0f, 14.0f, 4.0f), PartPose.offsetAndRotation(8.0f, -14.0f, -8.0f, 1.0995574f, 0.0f, 0.0f));
        head.addOrReplaceChild(PartNames.MOUTH, CubeListBuilder.create().texOffs(0, 36).addBox(-8.0f, 0.0f, -16.0f, 16.0f, 3.0f, 16.0f), PartPose.offset(0.0f, -2.0f, 2.0f));
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 55).addBox(-7.0f, -10.0f, -7.0f, 14.0f, 16.0f, 20.0f).texOffs(0, 91).addBox(-6.0f, 6.0f, -7.0f, 12.0f, 13.0f, 18.0f), PartPose.offsetAndRotation(0.0f, 1.0f, 2.0f, 1.5707964f, 0.0f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, CubeListBuilder.create().texOffs(96, 0).addBox(-4.0f, 0.0f, -4.0f, 8.0f, 37.0f, 8.0f), PartPose.offset(-8.0f, -13.0f, 18.0f));
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-4.0f, 0.0f, -4.0f, 8.0f, 37.0f, 8.0f), PartPose.offset(8.0f, -13.0f, 18.0f));
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, CubeListBuilder.create().texOffs(64, 0).addBox(-4.0f, 0.0f, -4.0f, 8.0f, 37.0f, 8.0f), PartPose.offset(-8.0f, -13.0f, -5.0f));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, CubeListBuilder.create().texOffs(64, 0).mirror().addBox(-4.0f, 0.0f, -4.0f, 8.0f, 37.0f, 8.0f), PartPose.offset(8.0f, -13.0f, -5.0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final RavagerRenderState state) {
        super.setupAnim((RavagerModel) state);
        float stunnedTick = state.stunnedTicksRemaining;
        float attackTick = state.attackTicksRemaining;
        if (attackTick > 0.0f) {
            float headAnim = Mth.triangleWave(attackTick, 10.0f);
            float scaled = (1.0f + headAnim) * 0.5f;
            float headPos = scaled * scaled * scaled * 12.0f;
            float yOffset = headPos * Mth.sin(this.neck.xRot);
            this.neck.z = (-6.5f) + headPos;
            this.neck.y = (-7.0f) - yOffset;
            if (attackTick > 5.0f) {
                this.mouth.xRot = Mth.sin(((-4.0f) + attackTick) / 4.0f) * 3.1415927f * 0.4f;
            } else {
                this.mouth.xRot = 0.15707964f * Mth.sin((3.1415927f * attackTick) / 10.0f);
            }
        } else {
            float yOffset2 = (-1.0f) * Mth.sin(this.neck.xRot);
            this.neck.x = 0.0f;
            this.neck.y = (-7.0f) - yOffset2;
            this.neck.z = 5.5f;
            boolean isStunned = stunnedTick > 0.0f;
            this.neck.xRot = isStunned ? 0.21991149f : 0.0f;
            this.mouth.xRot = 3.1415927f * (isStunned ? 0.05f : 0.01f);
            if (isStunned) {
                double speed = stunnedTick / 40.0d;
                this.neck.x = ((float) Math.sin(speed * 10.0d)) * 3.0f;
            } else if (state.roarAnimation > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                float mouthAnim = Mth.sin(state.roarAnimation * 3.1415927f * 0.25f);
                this.mouth.xRot = 1.5707964f * mouthAnim;
            }
        }
        this.head.xRot = state.xRot * 0.017453292f;
        this.head.yRot = state.yRot * 0.017453292f;
        float animationPos = state.walkAnimationPos;
        float legRot = 0.4f * state.walkAnimationSpeed;
        this.rightHindLeg.xRot = Mth.cos(animationPos * 0.6662f) * legRot;
        this.leftHindLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * legRot;
        this.rightFrontLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * legRot;
        this.leftFrontLeg.xRot = Mth.cos(animationPos * 0.6662f) * legRot;
    }
}
