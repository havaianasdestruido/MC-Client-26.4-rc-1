package net.minecraft.world.entity.npc.villager;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;

/* loaded from: client (1).jar:net/minecraft/world/entity/npc/villager/VillagerDataHolder.class */
public interface VillagerDataHolder {
    VillagerData getVillagerData();

    void setVillagerData(VillagerData data);

    boolean getVillagerDataFinalized();

    void setVillagerDataFinalized(boolean villagerDataFinalized);

    default void finalizeVillagerType(final ServerLevelAccessor level, final BlockPos pos) {
        if (!getVillagerDataFinalized()) {
            setVillagerData(getVillagerData().withType(level.registryAccess(), VillagerType.byBiome(level.getBiome(pos))));
            setVillagerDataFinalized(true);
        }
    }
}
