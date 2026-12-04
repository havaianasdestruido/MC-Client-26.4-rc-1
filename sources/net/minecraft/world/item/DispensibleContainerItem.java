package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/world/item/DispensibleContainerItem.class */
public interface DispensibleContainerItem {
    boolean emptyContents(final LivingEntity user, final Level level, final BlockPos pos, final BlockHitResult hitResult);

    default void checkExtraContent(final LivingEntity user, final Level level, final ItemStack itemStack, final BlockPos pos) {
    }
}
