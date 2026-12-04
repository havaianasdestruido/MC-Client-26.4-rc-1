package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/ThrowablePotionItem.class */
public abstract class ThrowablePotionItem extends PotionItem implements ProjectileItem {
    public static final float PROJECTILE_SHOOT_POWER = 0.5f;

    protected abstract AbstractThrownPotion createPotion(ServerLevel level, LivingEntity owner, ItemStack itemStack);

    protected abstract AbstractThrownPotion createPotion(Level level, Position position, ItemStack itemStack);

    public ThrowablePotionItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.Item
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Projectile.spawnProjectileFromRotation(this::createPotion, serverLevel, itemStack, player, -20.0f, 0.5f, 1.0f);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        itemStack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override // net.minecraft.world.item.ProjectileItem
    public Projectile asProjectile(final Level level, final Position position, final ItemStack itemStack, final Direction direction) {
        return createPotion(level, position, itemStack);
    }
}
