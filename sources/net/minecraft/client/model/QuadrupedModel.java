package net.minecraft.client.model;

import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/QuadrupedModel.class */
public class QuadrupedModel<T extends LivingEntityRenderState> extends EntityModel<T> {
    protected final ModelPart head;
    protected final ModelPart body;
    protected final ModelPart rightHindLeg;
    protected final ModelPart leftHindLeg;
    protected final ModelPart rightFrontLeg;
    protected final ModelPart leftFrontLeg;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.model.Model
    public /* bridge */ /* synthetic */ void setupAnim(final Object state) {
        setupAnim((QuadrupedModel<T>) ((LivingEntityRenderState) state));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public QuadrupedModel(final ModelPart root) {
        this(root, RenderTypes::entityCutout);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public QuadrupedModel(final ModelPart root, final Function<Identifier, RenderType> renderType) {
        super(root, renderType);
        this.head = root.getChild(PartNames.HEAD);
        this.body = root.getChild(PartNames.BODY);
        this.rightHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.rightFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
        this.leftFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
    }

    public static MeshDefinition createBodyMesh(final int legSize, final boolean mirrorLeftLeg, final boolean mirrorRightLeg, final CubeDeformation g) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -8.0f, 8.0f, 8.0f, 8.0f, g), PartPose.offset(0.0f, 18 - legSize, -6.0f));
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(28, 8).addBox(-5.0f, -10.0f, -7.0f, 10.0f, 16.0f, 8.0f, g), PartPose.offsetAndRotation(0.0f, 17 - legSize, 2.0f, 1.5707964f, 0.0f, 0.0f));
        createLegs(root, mirrorLeftLeg, mirrorRightLeg, legSize, g);
        return mesh;
    }

    public static void createLegs(final PartDefinition root, final boolean mirrorLeftLeg, final boolean mirrorRightLeg, final int legSize, final CubeDeformation g) {
        CubeListBuilder rightLeg = CubeListBuilder.create().mirror(mirrorRightLeg).texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, legSize, 4.0f, g);
        CubeListBuilder leftLeg = CubeListBuilder.create().mirror(mirrorLeftLeg).texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, legSize, 4.0f, g);
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, rightLeg, PartPose.offset(-3.0f, 24 - legSize, 7.0f));
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, leftLeg, PartPose.offset(3.0f, 24 - legSize, 7.0f));
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, rightLeg, PartPose.offset(-3.0f, 24 - legSize, -5.0f));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, leftLeg, PartPose.offset(3.0f, 24 - legSize, -5.0f));
    }

    public void setupAnim(final T state) {
        super.setupAnim((QuadrupedModel<T>) state);
        this.head.xRot = state.xRot * 0.017453292f;
        this.head.yRot = state.yRot * 0.017453292f;
        float animationPos = state.walkAnimationPos;
        float animationSpeed = state.walkAnimationSpeed;
        this.rightHindLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
        this.leftHindLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.rightFrontLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.leftFrontLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
    }
}
