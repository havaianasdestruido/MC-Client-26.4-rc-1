package net.minecraft.client.model.monster.piglin;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/piglin/BabyZombifiedPiglinModel.class */
public class BabyZombifiedPiglinModel extends ZombifiedPiglinModel {
    private static final float CUSTOM_HEAD_LAYER_SCALE = 0.9f;

    public BabyZombifiedPiglinModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return BabyPiglinModel.createBodyLayer();
    }

    @Override // net.minecraft.client.model.monster.piglin.AbstractPiglinModel
    protected float getDefaultEarAngleInDegrees() {
        return 5.0f;
    }

    @Override // net.minecraft.client.model.HeadedModel
    public float getCustomHeadLayerScale() {
        return 0.9f;
    }
}
