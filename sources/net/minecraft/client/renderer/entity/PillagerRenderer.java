package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.illager.Pillager;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/PillagerRenderer.class */
public class PillagerRenderer extends IllagerRenderer<Pillager, IllagerRenderState> {
    private static final Identifier PILLAGER = Identifier.withDefaultNamespace("textures/entity/illager/pillager.png");

    public PillagerRenderer(final EntityRendererProvider.Context context) {
        super(context, new IllagerModel(context.bakeLayer(ModelLayers.PILLAGER)), 0.5f);
        addLayer(new ItemInHandLayer(this));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final IllagerRenderState state) {
        return PILLAGER;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public IllagerRenderState createRenderState() {
        return new IllagerRenderState();
    }
}
