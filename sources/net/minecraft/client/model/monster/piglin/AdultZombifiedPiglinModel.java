package net.minecraft.client.model.monster.piglin;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/piglin/AdultZombifiedPiglinModel.class */
public class AdultZombifiedPiglinModel extends ZombifiedPiglinModel {
    public AdultZombifiedPiglinModel(final ModelPart root) {
        super(root);
    }

    @Override // net.minecraft.client.model.monster.piglin.AbstractPiglinModel
    protected float getDefaultEarAngleInDegrees() {
        return 30.0f;
    }

    public static LayerDefinition createBodyLayer() {
        return AdultPiglinModel.createBodyLayer();
    }
}
