package net.minecraft.client.model.animal.feline;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.renderer.entity.state.CatRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/feline/BabyCatModel.class */
public class BabyCatModel extends BabyFelineModel<CatRenderState> {
    public static final MeshTransformer COLLAR_TRANSFORMER = MeshTransformer.scaling(1.01f);

    public BabyCatModel(final ModelPart root) {
        super(root);
    }
}
