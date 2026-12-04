package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.spider.Spider;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/SpiderRenderer.class */
public class SpiderRenderer<T extends Spider> extends MobRenderer<T, LivingEntityRenderState, SpiderModel> {
    private static final Identifier SPIDER_LOCATION = Identifier.withDefaultNamespace("textures/entity/spider/spider.png");

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((SpiderRenderer<T>) ((Spider) entity), state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((SpiderRenderer<T>) ((Spider) entity), (LivingEntityRenderState) state, partialTicks);
    }

    public SpiderRenderer(final EntityRendererProvider.Context context) {
        this(context, ModelLayers.SPIDER);
    }

    public SpiderRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation model) {
        super(context, new SpiderModel(context.bakeLayer(model)), 0.8f);
        addLayer(new SpiderEyesLayer(this));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    protected float getFlipDegrees() {
        return 180.0f;
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final LivingEntityRenderState state) {
        return SPIDER_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    public void extractRenderState(final T entity, final LivingEntityRenderState state, final float partialTicks) {
        super.extractRenderState((SpiderRenderer<T>) entity, (T) state, partialTicks);
    }
}
