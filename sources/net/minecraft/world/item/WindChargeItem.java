package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/item/WindChargeItem.class */
public class WindChargeItem extends Item implements ProjectileItem {
    public static final float PROJECTILE_SHOOT_POWER = 1.5f;

    public WindChargeItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.Item
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Projectile.spawnProjectileFromRotation(source, l, itemStack -> {
                return new WindCharge(player, level, player.position().x(), player.getEyePosition().y(), player.position().z());
            }, serverLevel, stack, player, 0.0f, 1.5f, 1.0f);
        }
        level.playSound((Entity) null, player.getX(), player.getY(), player.getZ(), SoundEvents.WIND_CHARGE_THROW, SoundSource.NEUTRAL, 0.5f, 0.4f / ((level.getRandom().nextFloat() * 0.4f) + 0.8f));
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override // net.minecraft.world.item.ProjectileItem
    public Projectile asProjectile(final Level level, final Position position, final ItemStack itemStack, final Direction direction) {
        RandomSource random = level.getRandom();
        double dirX = random.triangle(direction.getStepX(), 0.11485000000000001d);
        double dirY = random.triangle(direction.getStepY(), 0.11485000000000001d);
        double dirZ = random.triangle(direction.getStepZ(), 0.11485000000000001d);
        Vec3 dir = new Vec3(dirX, dirY, dirZ);
        WindCharge windCharge = new WindCharge(level, position.x(), position.y(), position.z(), dir);
        windCharge.setDeltaMovement(dir);
        return windCharge;
    }

    @Override // net.minecraft.world.item.ProjectileItem
    public void shoot(final Projectile projectile, final double xd, final double yd, final double zd, final float pow, final float uncertainty) {
    }
}
