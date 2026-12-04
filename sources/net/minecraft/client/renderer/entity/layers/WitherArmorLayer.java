package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.wither.WitherBossModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WitherRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/WitherArmorLayer.class */
public class WitherArmorLayer extends EnergySwirlLayer<WitherRenderState, WitherBossModel> {
    private static final Identifier WITHER_ARMOR_LOCATION = Identifier.withDefaultNamespace("textures/entity/wither/wither_armor.png");
    private final WitherBossModel model;

    public WitherArmorLayer(final RenderLayerParent<WitherRenderState, WitherBossModel> renderer, final EntityModelSet modelSet) {
        super(renderer);
        this.model = new WitherBossModel(modelSet.bakeLayer(ModelLayers.WITHER_ARMOR));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.layers.EnergySwirlLayer
    public boolean isPowered(final WitherRenderState state) {
        return state.isPowered;
    }

    @Override // net.minecraft.client.renderer.entity.layers.EnergySwirlLayer
    protected float xOffset(final float t) {
        return Mth.cos(t * 0.02f) * 3.0f;
    }

    @Override // net.minecraft.client.renderer.entity.layers.EnergySwirlLayer
    protected Identifier getTextureLocation() {
        return WITHER_ARMOR_LOCATION;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.layers.EnergySwirlLayer
    public WitherBossModel model() {
        return this.model;
    }
}
