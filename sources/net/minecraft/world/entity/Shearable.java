package net.minecraft.world.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/entity/Shearable.class */
public interface Shearable {
    void shear(ServerLevel level, SoundSource soundSource, ItemStack tool);

    boolean readyForShearing();
}
