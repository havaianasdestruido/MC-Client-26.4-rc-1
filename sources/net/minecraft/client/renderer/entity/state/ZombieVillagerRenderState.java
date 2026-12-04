package net.minecraft.client.renderer.entity.state;

import net.minecraft.world.entity.npc.villager.VillagerData;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/ZombieVillagerRenderState.class */
public class ZombieVillagerRenderState extends ZombieRenderState implements VillagerDataHolderRenderState {
    public VillagerData villagerData;

    @Override // net.minecraft.client.renderer.entity.state.VillagerDataHolderRenderState
    public VillagerData getVillagerData() {
        return this.villagerData;
    }
}
