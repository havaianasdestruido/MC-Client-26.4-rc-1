package net.minecraft.world.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;

/* loaded from: client (1).jar:net/minecraft/world/item/InkSacItem.class */
public class InkSacItem extends Item implements SignApplicator {
    public InkSacItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.SignApplicator
    public boolean tryApplyToSign(final Level level, final SignBlockEntity sign, final SignTextSlot slot, final ItemStack item, final Player player) {
        if (sign.updateText(text -> {
            return text.withGlowingText(false);
        }, slot)) {
            level.playSound((Entity) null, sign.getBlockPos(), SoundEvents.INK_SAC_USE, SoundSource.BLOCKS);
            return true;
        }
        return false;
    }
}
