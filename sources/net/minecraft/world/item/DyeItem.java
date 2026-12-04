package net.minecraft.world.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;

/* loaded from: client (1).jar:net/minecraft/world/item/DyeItem.class */
public class DyeItem extends Item implements SignApplicator {
    public DyeItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.SignApplicator
    public boolean tryApplyToSign(final Level level, final SignBlockEntity sign, final SignTextSlot slot, final ItemStack item, final Player player) {
        DyeColor dye = (DyeColor) item.get(DataComponents.DYE);
        if (dye != null && sign.updateText(text -> {
            return text.withColor(dye);
        }, slot)) {
            level.playSound((Entity) null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS);
            return true;
        }
        return false;
    }
}
