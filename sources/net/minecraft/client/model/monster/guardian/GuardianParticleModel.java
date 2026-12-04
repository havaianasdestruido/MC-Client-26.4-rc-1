package net.minecraft.client.model.monster.guardian;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/guardian/GuardianParticleModel.class */
public class GuardianParticleModel extends Model<Unit> {
    public GuardianParticleModel(final ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }
}
