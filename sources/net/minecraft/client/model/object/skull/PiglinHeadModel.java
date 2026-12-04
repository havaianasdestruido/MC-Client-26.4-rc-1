package net.minecraft.client.model.object.skull;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.monster.piglin.PiglinModel;
import net.minecraft.client.model.object.skull.SkullModelBase;

/* loaded from: client (1).jar:net/minecraft/client/model/object/skull/PiglinHeadModel.class */
public class PiglinHeadModel extends SkullModelBase {
    private final ModelPart head;
    private final ModelPart leftEar;
    private final ModelPart rightEar;

    public PiglinHeadModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
        this.leftEar = this.head.getChild(PartNames.LEFT_EAR);
        this.rightEar = this.head.getChild(PartNames.RIGHT_EAR);
    }

    public static MeshDefinition createHeadModel() {
        MeshDefinition mesh = new MeshDefinition();
        PiglinModel.addHead(CubeDeformation.NONE, mesh);
        return mesh;
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final SkullModelBase.State state) {
        super.setupAnim((PiglinHeadModel) state);
        this.head.yRot = state.yRot * 0.017453292f;
        this.head.xRot = state.xRot * 0.017453292f;
        this.leftEar.zRot = ((float) (-(Math.cos(state.animationPos * 3.1415927f * 0.2f * 1.2f) + 2.5d))) * 0.2f;
        this.rightEar.zRot = ((float) (Math.cos(state.animationPos * 3.1415927f * 0.2f) + 2.5d)) * 0.2f;
    }
}
