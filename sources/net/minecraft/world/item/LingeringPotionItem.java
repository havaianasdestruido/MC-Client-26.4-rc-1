package net.minecraft.world.item;

import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/LingeringPotionItem.class */
public class LingeringPotionItem extends ThrowablePotionItem {
    public LingeringPotionItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.ThrowablePotionItem, net.minecraft.world.item.Item
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        level.playSound((Entity) null, player.getX(), player.getY(), player.getZ(), SoundEvents.LINGERING_POTION_THROW, SoundSource.NEUTRAL, 0.5f, 0.4f / ((level.getRandom().nextFloat() * 0.4f) + 0.8f));
        return super.use(level, player, hand);
    }

    @Override // net.minecraft.world.item.ThrowablePotionItem
    protected AbstractThrownPotion createPotion(final ServerLevel level, final LivingEntity owner, final ItemStack itemStack) {
        return new ThrownLingeringPotion(level, owner, itemStack);
    }

    @Override // net.minecraft.world.item.ThrowablePotionItem
    protected AbstractThrownPotion createPotion(final Level level, final Position position, final ItemStack itemStack) {
        return new ThrownLingeringPotion(level, position.x(), position.y(), position.z(), itemStack);
    }
}
