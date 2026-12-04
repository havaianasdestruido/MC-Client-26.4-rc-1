package net.minecraft.client.renderer.entity.state;

import net.minecraft.world.entity.npc.villager.VillagerData;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/VillagerRenderState.class */
public class VillagerRenderState extends HoldingEntityRenderState implements VillagerDataHolderRenderState {
    public boolean isUnhappy;
    public VillagerData villagerData;

    @Override // net.minecraft.client.renderer.entity.state.VillagerDataHolderRenderState
    public VillagerData getVillagerData() {
        return this.villagerData;
    }
}
