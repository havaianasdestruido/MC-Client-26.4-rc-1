package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.spider.CaveSpider;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/CaveSpiderRenderer.class */
public class CaveSpiderRenderer extends SpiderRenderer<CaveSpider> {
    private static final Identifier CAVE_SPIDER_LOCATION = Identifier.withDefaultNamespace("textures/entity/spider/cave_spider.png");

    public CaveSpiderRenderer(final EntityRendererProvider.Context context) {
        super(context, ModelLayers.CAVE_SPIDER);
        this.shadowRadius = 0.56f;
    }

    @Override // net.minecraft.client.renderer.entity.SpiderRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final LivingEntityRenderState state) {
        return CAVE_SPIDER_LOCATION;
    }
}
