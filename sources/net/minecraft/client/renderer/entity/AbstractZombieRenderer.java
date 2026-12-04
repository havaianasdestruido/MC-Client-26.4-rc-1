package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.Zombie;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/AbstractZombieRenderer.class */
public abstract class AbstractZombieRenderer<T extends Zombie, S extends ZombieRenderState, M extends HumanoidModel<S>> extends HumanoidMobRenderer<T, S, M> {
    private static final Identifier ZOMBIE_LOCATION = Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png");
    private static final Identifier BABY_ZOMBIE_LOCATION = Identifier.withDefaultNamespace("textures/entity/zombie/zombie_baby.png");

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Mob entity, final HumanoidRenderState state, final float partialTicks) {
        extractRenderState((AbstractZombieRenderer<T, S, M>) ((Zombie) entity), (Zombie) ((ZombieRenderState) state), partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractZombieRenderer<T, S, M>) ((Zombie) entity), (Zombie) ((ZombieRenderState) state), partialTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ boolean isShaking(final LivingEntityRenderState state) {
        return isShaking((AbstractZombieRenderer<T, S, M>) ((ZombieRenderState) state));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ Identifier getTextureLocation(final LivingEntityRenderState state) {
        return getTextureLocation((AbstractZombieRenderer<T, S, M>) ((ZombieRenderState) state));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractZombieRenderer<T, S, M>) ((Zombie) entity), (Zombie) ((ZombieRenderState) state), partialTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractZombieRenderer(final EntityRendererProvider.Context context, final M model, final M babyModel, final ArmorModelSet<M> armorSet, final ArmorModelSet<M> babyArmorSet) {
        super(context, model, babyModel, 0.5f);
        addLayer(new HumanoidArmorLayer(this, armorSet, babyArmorSet, context.getEquipmentRenderer()));
    }

    public Identifier getTextureLocation(final S state) {
        return state.isBaby ? BABY_ZOMBIE_LOCATION : ZOMBIE_LOCATION;
    }

    public void extractRenderState(final T entity, final S state, final float partialTicks) {
        super.extractRenderState((AbstractZombieRenderer<T, S, M>) entity, (T) state, partialTicks);
        state.isAggressive = entity.isAggressive();
        state.isConverting = entity.isUnderWaterConverting() || entity.isFreezingConverting();
    }

    protected boolean isShaking(final S state) {
        return super.isShaking((AbstractZombieRenderer<T, S, M>) state) || state.isConverting;
    }
}
