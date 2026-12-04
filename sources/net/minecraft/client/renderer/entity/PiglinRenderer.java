package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.monster.piglin.AdultPiglinModel;
import net.minecraft.client.model.monster.piglin.BabyPiglinModel;
import net.minecraft.client.model.monster.piglin.PiglinModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.PiglinRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.item.CrossbowItem;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/PiglinRenderer.class */
public class PiglinRenderer extends HumanoidMobRenderer<AbstractPiglin, PiglinRenderState, PiglinModel> {
    private static final Identifier PIGLIN_LOCATION = Identifier.withDefaultNamespace("textures/entity/piglin/piglin.png");
    private static final Identifier PIGLIN_BABY_LOCATION = Identifier.withDefaultNamespace("textures/entity/piglin/piglin_baby.png");
    private static final Identifier PIGLIN_BRUTE_LOCATION = Identifier.withDefaultNamespace("textures/entity/piglin/piglin_brute.png");
    public static final CustomHeadLayer.Transforms PIGLIN_CUSTOM_HEAD_TRANSFORMS = new CustomHeadLayer.Transforms(0.0f, 0.0f, 1.0019531f);

    public PiglinRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation body, final ModelLayerLocation babyBody, final ArmorModelSet<ModelLayerLocation> armorSet, final ArmorModelSet<ModelLayerLocation> babyArmorSet) {
        super(context, new AdultPiglinModel(context.bakeLayer(body)), new BabyPiglinModel(context.bakeLayer(babyBody)), 0.5f, PIGLIN_CUSTOM_HEAD_TRANSFORMS);
        addLayer(new HumanoidArmorLayer(this, ArmorModelSet.bake(armorSet, context.getModelSet(), AdultPiglinModel::new), ArmorModelSet.bake(babyArmorSet, context.getModelSet(), BabyPiglinModel::new), context.getEquipmentRenderer()));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final PiglinRenderState state) {
        return state.isBrute ? PIGLIN_BRUTE_LOCATION : state.isBaby ? PIGLIN_BABY_LOCATION : PIGLIN_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public PiglinRenderState createRenderState() {
        return new PiglinRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final AbstractPiglin entity, final PiglinRenderState state, final float partialTicks) {
        super.extractRenderState((PiglinRenderer) entity, (AbstractPiglin) state, partialTicks);
        state.isBrute = entity.is((AbstractPiglin) EntityTypes.PIGLIN_BRUTE);
        state.armPose = entity.getArmPose();
        state.maxCrossbowChageDuration = CrossbowItem.getChargeDuration(entity.getUseItem(), entity);
        state.isConverting = entity.isConverting();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public boolean isShaking(final PiglinRenderState state) {
        return super.isShaking((PiglinRenderer) state) || state.isConverting;
    }
}
