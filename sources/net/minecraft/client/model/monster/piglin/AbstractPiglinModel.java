package net.minecraft.client.model.monster.piglin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/piglin/AbstractPiglinModel.class */
public abstract class AbstractPiglinModel<S extends HumanoidRenderState> extends HumanoidModel<S> {
    protected static final float ADULT_EAR_ANGLE_IN_DEGREES = 30.0f;
    protected static final float BABY_EAR_ANGLE_IN_DEGREES = 5.0f;
    public final ModelPart rightEar;
    public final ModelPart leftEar;

    protected abstract float getDefaultEarAngleInDegrees();

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.model.HumanoidModel, net.minecraft.client.model.Model
    public /* bridge */ /* synthetic */ void setupAnim(final Object state) {
        setupAnim((AbstractPiglinModel<S>) ((HumanoidRenderState) state));
    }

    public AbstractPiglinModel(final ModelPart root) {
        super(root, RenderTypes::entityTranslucent);
        this.rightEar = this.head.getChild(PartNames.RIGHT_EAR);
        this.leftEar = this.head.getChild(PartNames.LEFT_EAR);
    }

    public static ArmorModelSet<MeshDefinition> createArmorMeshSet(final CubeDeformation innerDeformation, final CubeDeformation outerDeformation) {
        return PlayerModel.createArmorMeshSet(innerDeformation, outerDeformation).map(AbstractPiglinModel::removeEars);
    }

    private static MeshDefinition removeEars(final MeshDefinition mesh) {
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.getChild(PartNames.HEAD);
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create(), PartPose.ZERO);
        return mesh;
    }

    public static PartDefinition addHead(final CubeDeformation g, final MeshDefinition mesh) {
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -8.0f, -4.0f, 10.0f, 8.0f, 8.0f, g).texOffs(31, 1).addBox(-2.0f, -4.0f, -5.0f, 4.0f, 4.0f, 1.0f, g).texOffs(2, 4).addBox(2.0f, -2.0f, -5.0f, 1.0f, 2.0f, 1.0f, g).texOffs(2, 0).addBox(-3.0f, -2.0f, -5.0f, 1.0f, 2.0f, 1.0f, g), PartPose.ZERO);
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create().texOffs(51, 6).addBox(0.0f, 0.0f, -2.0f, 1.0f, 5.0f, 4.0f, g), PartPose.offsetAndRotation(4.5f, -6.0f, 0.0f, 0.0f, 0.0f, -0.5235988f));
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create().texOffs(39, 6).addBox(-1.0f, 0.0f, -2.0f, 1.0f, 5.0f, 4.0f, g), PartPose.offsetAndRotation(-4.5f, -6.0f, 0.0f, 0.0f, 0.0f, 0.5235988f));
        return head;
    }

    public static ArmorModelSet<MeshDefinition> createBabyArmorMeshSet(final CubeDeformation innerDeformation, final CubeDeformation outerDeformation, final PartPose armOffset) {
        return PlayerModel.createBabyArmorMeshSet(innerDeformation, outerDeformation, armOffset).map(AbstractPiglinModel::removeEars);
    }

    @Override // net.minecraft.client.model.HumanoidModel
    public void setupAnim(final S state) {
        super.setupAnim((AbstractPiglinModel<S>) state);
        float animationPos = state.walkAnimationPos;
        float animationSpeed = state.walkAnimationSpeed;
        float defaultAngle = getDefaultEarAngleInDegrees() * 0.017453292f;
        float frequency = (state.ageInTicks * 0.1f) + (animationPos * 0.5f);
        float amplitude = 0.08f + (animationSpeed * 0.4f);
        this.leftEar.zRot = (-defaultAngle) - (Mth.cos(frequency * 1.2f) * amplitude);
        this.rightEar.zRot = defaultAngle + (Mth.cos(frequency) * amplitude);
    }
}
