package net.minecraft.client.model.animal.equine;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/equine/AbstractEquineModel.class */
public abstract class AbstractEquineModel<T extends EquineRenderState> extends EntityModel<T> {
    private static final float DEG_125 = 2.1816616f;
    private static final float DEG_60 = 1.0471976f;
    private static final float DEG_45 = 0.7853982f;
    private static final float DEG_30 = 0.5235988f;
    private static final float DEG_15 = 0.2617994f;
    protected static final String HEAD_PARTS = "head_parts";
    protected final ModelPart body;
    protected final ModelPart headParts;
    protected final ModelPart rightHindLeg;
    protected final ModelPart leftHindLeg;
    protected final ModelPart rightFrontLeg;
    protected final ModelPart leftFrontLeg;
    private final ModelPart tail;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.model.Model
    public /* bridge */ /* synthetic */ void setupAnim(final Object state) {
        setupAnim((AbstractEquineModel<T>) ((EquineRenderState) state));
    }

    public AbstractEquineModel(final ModelPart root) {
        super(root);
        this.body = root.getChild(PartNames.BODY);
        this.headParts = root.getChild(HEAD_PARTS);
        this.rightHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.rightFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
        this.leftFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
        this.tail = this.body.getChild(PartNames.TAIL);
    }

    public AbstractEquineModel(final ModelPart root, final ModelPart headParts, final ModelPart rightHindLeg, final ModelPart rightFrontLeg, final ModelPart leftHindLeg, final ModelPart leftFrontLeg, final ModelPart tail) {
        super(root);
        this.body = root.getChild(PartNames.BODY);
        this.headParts = headParts;
        this.rightHindLeg = rightHindLeg;
        this.leftHindLeg = leftHindLeg;
        this.rightFrontLeg = rightFrontLeg;
        this.leftFrontLeg = leftFrontLeg;
        this.tail = tail;
    }

    public static MeshDefinition createBodyMesh(final CubeDeformation g) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 32).addBox(-5.0f, -8.0f, -17.0f, 10.0f, 10.0f, 22.0f, new CubeDeformation(0.05f)), PartPose.offset(0.0f, 11.0f, 5.0f));
        PartDefinition headParts = root.addOrReplaceChild(HEAD_PARTS, CubeListBuilder.create().texOffs(0, 35).addBox(-2.05f, -6.0f, -2.0f, 4.0f, 12.0f, 7.0f), PartPose.offsetAndRotation(0.0f, 4.0f, -12.0f, 0.5235988f, 0.0f, 0.0f));
        PartDefinition head = headParts.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 13).addBox(-3.0f, -11.0f, -2.0f, 6.0f, 5.0f, 7.0f, g), PartPose.ZERO);
        headParts.addOrReplaceChild(PartNames.MANE, CubeListBuilder.create().texOffs(56, 36).addBox(-1.0f, -11.0f, 5.01f, 2.0f, 16.0f, 2.0f, g), PartPose.ZERO);
        headParts.addOrReplaceChild(PartNames.UPPER_MOUTH, CubeListBuilder.create().texOffs(0, 25).addBox(-2.0f, -11.0f, -7.0f, 4.0f, 5.0f, 5.0f, g), PartPose.ZERO);
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0f, -1.01f, -1.0f, 4.0f, 11.0f, 4.0f, g), PartPose.offset(4.0f, 14.0f, 7.0f));
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, CubeListBuilder.create().texOffs(48, 21).addBox(-1.0f, -1.01f, -1.0f, 4.0f, 11.0f, 4.0f, g), PartPose.offset(-4.0f, 14.0f, 7.0f));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0f, -1.01f, -1.9f, 4.0f, 11.0f, 4.0f, g), PartPose.offset(4.0f, 14.0f, -10.0f));
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, CubeListBuilder.create().texOffs(48, 21).addBox(-1.0f, -1.01f, -1.9f, 4.0f, 11.0f, 4.0f, g), PartPose.offset(-4.0f, 14.0f, -10.0f));
        body.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create().texOffs(42, 36).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 14.0f, 4.0f, g), PartPose.offsetAndRotation(0.0f, -5.0f, 2.0f, 0.5235988f, 0.0f, 0.0f));
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create().texOffs(19, 16).addBox(0.55f, -13.0f, 4.0f, 2.0f, 3.0f, 1.0f, new CubeDeformation(-0.001f)), PartPose.ZERO);
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create().texOffs(19, 16).addBox(-2.55f, -13.0f, 4.0f, 2.0f, 3.0f, 1.0f, new CubeDeformation(-0.001f)), PartPose.ZERO);
        return mesh;
    }

    public void setupAnim(final T state) {
        super.setupAnim((AbstractEquineModel<T>) state);
        float clampedYRot = Math.clamp(state.yRot, -20.0f, 20.0f);
        float headRotXRad = state.xRot * 0.017453292f;
        float animationSpeed = state.walkAnimationSpeed;
        float animationPos = state.walkAnimationPos;
        if (animationSpeed > 0.2f) {
            headRotXRad += Mth.cos(animationPos * 0.8f) * 0.15f * animationSpeed;
        }
        float eating = state.eatAnimation;
        float standing = state.standAnimation;
        float iStanding = 1.0f - standing;
        float feedingAnim = state.feedingAnimation;
        boolean animateTail = state.animateTail;
        this.headParts.xRot = 0.5235988f + headRotXRad;
        this.headParts.yRot = clampedYRot * 0.017453292f;
        float waterMultiplier = state.isInWater ? 0.2f : 1.0f;
        float legAnim1 = Mth.cos((waterMultiplier * animationPos * 0.6662f) + 3.1415927f);
        float legXRotAnim = legAnim1 * 0.8f * animationSpeed;
        float baseHeadAngle = (1.0f - Math.max(standing, eating)) * (0.5235988f + headRotXRad + (feedingAnim * Mth.sin(state.ageInTicks) * 0.05f));
        this.headParts.xRot = (standing * (DEG_15 + headRotXRad)) + (eating * (DEG_125 + (Mth.sin(state.ageInTicks) * 0.05f))) + baseHeadAngle;
        this.headParts.yRot = (standing * clampedYRot * 0.017453292f) + ((1.0f - Math.max(standing, eating)) * this.headParts.yRot);
        animateHeadPartsPlacement(eating, standing);
        this.body.xRot = (standing * (-0.7853982f)) + (iStanding * this.body.xRot);
        this.leftFrontLeg.y -= getLegStandingYOffset() * standing;
        this.leftFrontLeg.z += getLegStandingZOffset() * standing;
        this.rightFrontLeg.y = this.leftFrontLeg.y;
        this.rightFrontLeg.z = this.leftFrontLeg.z;
        float standAngle = getLegStandAngle() * standing;
        float bobValue = Mth.cos((state.ageInTicks * 0.6f) + 3.1415927f);
        float legStandingXRotOffset = getLegStandingXRotOffset();
        float rlegRot = ((legStandingXRotOffset + bobValue) * standing) + (legXRotAnim * iStanding);
        float llegRot = ((legStandingXRotOffset - bobValue) * standing) - (legXRotAnim * iStanding);
        this.leftHindLeg.xRot = standAngle - (((legAnim1 * 0.5f) * animationSpeed) * iStanding);
        this.rightHindLeg.xRot = standAngle + (legAnim1 * 0.5f * animationSpeed * iStanding);
        this.leftFrontLeg.xRot = rlegRot;
        this.rightFrontLeg.xRot = llegRot;
        offsetLegPositionWhenStanding(standing);
        float ageScale = state.ageScale;
        this.tail.xRot = getTailXRotOffset() + 0.5235988f + (animationSpeed * 0.75f);
        this.tail.y += animationSpeed * ageScale;
        this.tail.z += animationSpeed * 2.0f * ageScale;
        if (animateTail) {
            this.tail.yRot = Mth.cos(state.ageInTicks * 0.7f);
        } else {
            this.tail.yRot = 0.0f;
        }
    }

    protected void offsetLegPositionWhenStanding(final float standing) {
    }

    protected float getLegStandAngle() {
        return DEG_15;
    }

    protected float getLegStandingYOffset() {
        return 12.0f;
    }

    protected float getLegStandingZOffset() {
        return 4.0f;
    }

    protected float getLegStandingXRotOffset() {
        return -1.0471976f;
    }

    protected float getTailXRotOffset() {
        return 0.0f;
    }

    protected void animateHeadPartsPlacement(final float eating, final float standing) {
        this.headParts.y += Mth.lerp(eating, Mth.lerp(standing, 0.0f, -8.0f), 7.0f);
        this.headParts.z = Mth.lerp(standing, this.headParts.z, -4.0f);
    }
}
