package net.minecraft.client.model.animal.parrot;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.parrot.Parrot;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/parrot/ParrotModel.class */
public class ParrotModel extends EntityModel<ParrotRenderState> {
    private static final String FEATHER = "feather";
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart head;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    /* loaded from: client (1).jar:net/minecraft/client/model/animal/parrot/ParrotModel$Pose.class */
    public enum Pose {
        FLYING,
        STANDING,
        SITTING,
        PARTY,
        ON_SHOULDER
    }

    public ParrotModel(final ModelPart root) {
        super(root);
        this.body = root.getChild(PartNames.BODY);
        this.tail = root.getChild(PartNames.TAIL);
        this.leftWing = root.getChild(PartNames.LEFT_WING);
        this.rightWing = root.getChild(PartNames.RIGHT_WING);
        this.head = root.getChild(PartNames.HEAD);
        this.leftLeg = root.getChild(PartNames.LEFT_LEG);
        this.rightLeg = root.getChild(PartNames.RIGHT_LEG);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(2, 8).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 6.0f, 3.0f), PartPose.offsetAndRotation(0.0f, 16.5f, -3.0f, 0.4937f, 0.0f, 0.0f));
        root.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create().texOffs(22, 1).addBox(-1.5f, -1.0f, -1.0f, 3.0f, 4.0f, 1.0f), PartPose.offsetAndRotation(0.0f, 21.07f, 1.16f, 1.015f, 0.0f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_WING, CubeListBuilder.create().texOffs(19, 8).addBox(-0.5f, 0.0f, -1.5f, 1.0f, 5.0f, 3.0f), PartPose.offsetAndRotation(1.5f, 16.94f, -2.76f, -0.6981f, -3.1415927f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_WING, CubeListBuilder.create().texOffs(19, 8).addBox(-0.5f, 0.0f, -1.5f, 1.0f, 5.0f, 3.0f), PartPose.offsetAndRotation(-1.5f, 16.94f, -2.76f, -0.6981f, -3.1415927f, 0.0f));
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(2, 2).addBox(-1.0f, -1.5f, -1.0f, 2.0f, 3.0f, 2.0f), PartPose.offset(0.0f, 15.69f, -2.76f));
        head.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(10, 0).addBox(-1.0f, -0.5f, -2.0f, 2.0f, 1.0f, 4.0f), PartPose.offset(0.0f, -2.0f, -1.0f));
        head.addOrReplaceChild("beak1", CubeListBuilder.create().texOffs(11, 7).addBox(-0.5f, -1.0f, -0.5f, 1.0f, 2.0f, 1.0f), PartPose.offset(0.0f, -0.5f, -1.5f));
        head.addOrReplaceChild("beak2", CubeListBuilder.create().texOffs(16, 7).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f), PartPose.offset(0.0f, -1.75f, -2.45f));
        head.addOrReplaceChild(FEATHER, CubeListBuilder.create().texOffs(2, 18).addBox(0.0f, -4.0f, -2.0f, 0.0f, 5.0f, 4.0f), PartPose.offsetAndRotation(0.0f, -2.15f, 0.15f, -0.2214f, 0.0f, 0.0f));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(14, 18).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f);
        root.addOrReplaceChild(PartNames.LEFT_LEG, leg, PartPose.offsetAndRotation(1.0f, 22.0f, -1.05f, -0.0299f, 0.0f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_LEG, leg, PartPose.offsetAndRotation(-1.0f, 22.0f, -1.05f, -0.0299f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 32, 32);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // net.minecraft.client.model.Model
    public void setupAnim(final ParrotRenderState state) {
        super.setupAnim((ParrotModel) state);
        prepare(state.pose);
        this.head.xRot = state.xRot * 0.017453292f;
        this.head.yRot = state.yRot * 0.017453292f;
        switch (state.pose.ordinal()) {
            case 1:
                this.leftLeg.xRot += Mth.cos(state.walkAnimationPos * 0.6662f) * 1.4f * state.walkAnimationSpeed;
                this.rightLeg.xRot += Mth.cos((state.walkAnimationPos * 0.6662f) + 3.1415927f) * 1.4f * state.walkAnimationSpeed;
                break;
            case 2:
                return;
            case 3:
                float xPos = Mth.cos(state.ageInTicks);
                float yPos = Mth.sin(state.ageInTicks);
                this.head.x += xPos;
                this.head.y += yPos;
                this.head.xRot = 0.0f;
                this.head.yRot = 0.0f;
                this.head.zRot = Mth.sin(state.ageInTicks) * 0.4f;
                this.body.x += xPos;
                this.body.y += yPos;
                this.leftWing.zRot = (-0.0873f) - state.flapAngle;
                this.leftWing.x += xPos;
                this.leftWing.y += yPos;
                this.rightWing.zRot = 0.0873f + state.flapAngle;
                this.rightWing.x += xPos;
                this.rightWing.y += yPos;
                this.tail.x += xPos;
                this.tail.y += yPos;
                return;
        }
        float bobbingBody = state.flapAngle * 0.3f;
        this.head.y += bobbingBody;
        this.tail.xRot += Mth.cos(state.walkAnimationPos * 0.6662f) * 0.3f * state.walkAnimationSpeed;
        this.tail.y += bobbingBody;
        this.body.y += bobbingBody;
        this.leftWing.zRot = (-0.0873f) - state.flapAngle;
        this.leftWing.y += bobbingBody;
        this.rightWing.zRot = 0.0873f + state.flapAngle;
        this.rightWing.y += bobbingBody;
        this.leftLeg.y += bobbingBody;
        this.rightLeg.y += bobbingBody;
    }

    private void prepare(final Pose pose) {
        switch (pose.ordinal()) {
            case 0:
                this.leftLeg.xRot += 0.6981317f;
                this.rightLeg.xRot += 0.6981317f;
                return;
            case 1:
            case 4:
            default:
                return;
            case 2:
                this.head.y += 1.9f;
                this.tail.xRot += 0.5235988f;
                this.tail.y += 1.9f;
                this.body.y += 1.9f;
                this.leftWing.zRot = -0.0873f;
                this.leftWing.y += 1.9f;
                this.rightWing.zRot = 0.0873f;
                this.rightWing.y += 1.9f;
                this.leftLeg.y += 1.9f;
                this.rightLeg.y += 1.9f;
                this.leftLeg.xRot += 1.5707964f;
                this.rightLeg.xRot += 1.5707964f;
                return;
            case 3:
                this.leftLeg.zRot = -0.34906584f;
                this.rightLeg.zRot = 0.34906584f;
                return;
        }
    }

    public static Pose getPose(final Parrot entity) {
        if (entity.isPartyParrot()) {
            return Pose.PARTY;
        }
        if (entity.isInSittingPose()) {
            return Pose.SITTING;
        }
        if (entity.isFlying()) {
            return Pose.FLYING;
        }
        return Pose.STANDING;
    }
}
