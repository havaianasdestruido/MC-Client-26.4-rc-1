package net.minecraft.client.model.monster.zombie;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/zombie/BabyDrownedModel.class */
public class BabyDrownedModel extends DrownedModel {
    private static final float CUSTOM_HEAD_LAYER_SCALE = 0.75f;

    public BabyDrownedModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer(final CubeDeformation g) {
        return BabyZombieModel.createBodyLayer(g);
    }

    @Override // net.minecraft.client.model.HeadedModel
    public float getCustomHeadLayerScale() {
        return CUSTOM_HEAD_LAYER_SCALE;
    }
}
