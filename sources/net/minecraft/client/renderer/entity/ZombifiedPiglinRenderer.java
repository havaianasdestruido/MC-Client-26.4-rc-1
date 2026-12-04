package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.monster.piglin.AdultZombifiedPiglinModel;
import net.minecraft.client.model.monster.piglin.BabyZombifiedPiglinModel;
import net.minecraft.client.model.monster.piglin.ZombifiedPiglinModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.ZombifiedPiglinRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ZombifiedPiglinRenderer.class */
public class ZombifiedPiglinRenderer extends HumanoidMobRenderer<ZombifiedPiglin, ZombifiedPiglinRenderState, ZombifiedPiglinModel> {
    private static final Identifier ZOMBIFIED_PIGLIN_LOCATION = Identifier.withDefaultNamespace("textures/entity/piglin/zombified_piglin.png");
    private static final Identifier BABY_ZOMBIFIED_PIGLIN_LOCATION = Identifier.withDefaultNamespace("textures/entity/piglin/zombified_piglin_baby.png");

    public ZombifiedPiglinRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation body, final ModelLayerLocation babyBody, final ArmorModelSet<ModelLayerLocation> armorSet, final ArmorModelSet<ModelLayerLocation> babyArmorSet) {
        super(context, new AdultZombifiedPiglinModel(context.bakeLayer(body)), new BabyZombifiedPiglinModel(context.bakeLayer(babyBody)), 0.5f, PiglinRenderer.PIGLIN_CUSTOM_HEAD_TRANSFORMS);
        addLayer(new HumanoidArmorLayer(this, ArmorModelSet.bake(armorSet, context.getModelSet(), AdultZombifiedPiglinModel::new), ArmorModelSet.bake(babyArmorSet, context.getModelSet(), BabyZombifiedPiglinModel::new), context.getEquipmentRenderer()));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final ZombifiedPiglinRenderState state) {
        return state.isBaby ? BABY_ZOMBIFIED_PIGLIN_LOCATION : ZOMBIFIED_PIGLIN_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ZombifiedPiglinRenderState createRenderState() {
        return new ZombifiedPiglinRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final ZombifiedPiglin entity, final ZombifiedPiglinRenderState state, final float partialTicks) {
        super.extractRenderState((ZombifiedPiglinRenderer) entity, (ZombifiedPiglin) state, partialTicks);
        state.isAggressive = entity.isAggressive();
    }
}
