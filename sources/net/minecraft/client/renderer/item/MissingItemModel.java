package net.minecraft.client.renderer.item;

import com.google.common.base.Suppliers;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/MissingItemModel.class */
public class MissingItemModel implements ItemModel {
    private final ItemQuads itemQuads;
    private final Supplier<Vector3fc[]> extents;
    private final ModelRenderProperties properties;
    private final Matrix4fc transform;

    public MissingItemModel(final List<BakedQuad> quads, final ModelRenderProperties properties) {
        this(ItemQuads.split(quads), Suppliers.memoize(() -> {
            return CuboidItemModelWrapper.computeExtents(quads);
        }), properties, new Matrix4f());
    }

    private MissingItemModel(final ItemQuads itemQuads, final Supplier<Vector3fc[]> extents, final ModelRenderProperties properties, final Matrix4fc transform) {
        this.itemQuads = itemQuads;
        this.extents = extents;
        this.properties = properties;
        this.transform = transform;
    }

    @Override // net.minecraft.client.renderer.item.ItemModel
    public void update(final ItemStackRenderState output, final ItemStack item, final ItemModelResolver resolver, final ItemDisplayContext displayContext, final ClientLevel level, final ItemOwner owner, final int seed) {
        output.appendModelIdentityElement(this);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        this.properties.applyToLayer(layer, displayContext);
        layer.setExtents(this.extents);
        layer.setLocalTransform(this.transform);
        layer.setQuads(this.itemQuads);
    }

    public MissingItemModel withTransform(final Matrix4fc transform) {
        if (transform.equals(this.transform)) {
            return this;
        }
        return new MissingItemModel(this.itemQuads, this.extents, this.properties, transform);
    }
}
