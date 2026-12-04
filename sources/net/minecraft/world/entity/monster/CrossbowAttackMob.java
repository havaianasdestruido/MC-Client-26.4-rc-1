package net.minecraft.world.entity.monster;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/CrossbowAttackMob.class */
public interface CrossbowAttackMob extends RangedAttackMob {
    void setChargingCrossbow(final boolean isCharging);

    LivingEntity getTarget();

    void onCrossbowAttackPerformed();

    default void performCrossbowAttack(final LivingEntity body, final float crossbowPower) {
        InteractionHand hand = ProjectileUtil.getWeaponHoldingHand(body, Items.CROSSBOW);
        ItemStack usedItem = body.getItemInHand(hand);
        Item item = usedItem.getItem();
        if (item instanceof CrossbowItem) {
            CrossbowItem crossbow = (CrossbowItem) item;
            crossbow.performShooting(body.level(), body, hand, usedItem, crossbowPower, rangedAttackUncertainty(body.level()), getTarget());
        }
        onCrossbowAttackPerformed();
    }
}
