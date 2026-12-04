package net.minecraft.client.model;

import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/model/EntityModel.class */
public abstract class EntityModel<T extends EntityRenderState> extends Model<T> {
    public static final float MODEL_Y_OFFSET = -1.501f;

    /* JADX INFO: Access modifiers changed from: protected */
    public EntityModel(final ModelPart root) {
        this(root, RenderTypes::entityCutout);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public EntityModel(final ModelPart root, final Function<Identifier, RenderType> renderType) {
        super(root, renderType);
    }
}
