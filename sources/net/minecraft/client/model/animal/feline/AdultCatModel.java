package net.minecraft.client.model.animal.feline;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.renderer.entity.state.CatRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/feline/AdultCatModel.class */
public class AdultCatModel extends AdultFelineModel<CatRenderState> {
    public static final MeshTransformer CAT_TRANSFORMER = MeshTransformer.scaling(0.8f);
    public static final CubeDeformation COLLAR_DEFORMATION = new CubeDeformation(0.01f);

    public AdultCatModel(final ModelPart root) {
        super(root);
    }
}
