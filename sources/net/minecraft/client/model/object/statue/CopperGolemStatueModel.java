package net.minecraft.client.model.object.statue;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;

/* loaded from: client (1).jar:net/minecraft/client/model/object/statue/CopperGolemStatueModel.class */
public class CopperGolemStatueModel extends Model<Unit> {
    public CopperGolemStatueModel(final ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final Unit ignored) {
        this.root.y = 0.0f;
        this.root.zRot = 3.1415927f;
    }
}
