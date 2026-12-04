package net.minecraft.client.model.object.skull;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/* loaded from: client (1).jar:net/minecraft/client/model/object/skull/SkullModelBase.class */
public abstract class SkullModelBase extends Model<State> {

    /* loaded from: client (1).jar:net/minecraft/client/model/object/skull/SkullModelBase$State.class */
    public static class State {
        public float animationPos;
        public float yRot;
        public float xRot;
    }

    public SkullModelBase(final ModelPart root) {
        super(root, RenderTypes::entityTranslucent);
    }
}
