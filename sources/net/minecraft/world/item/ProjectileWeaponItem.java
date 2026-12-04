package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/ProjectileWeaponItem.class */
public abstract class ProjectileWeaponItem extends Item {
    public static final Predicate<ItemStack> ARROW_ONLY = itemStack -> {
        return itemStack.is((TagKey) ItemTags.ARROWS);
    };
    public static final Predicate<ItemStack> ARROW_OR_FIREWORK = ARROW_ONLY.or(itemStack -> {
        return itemStack.is((ItemStack) Items.FIREWORK_ROCKET);
    });

    public abstract Predicate<ItemStack> getAllSupportedProjectiles();

    public abstract int getDefaultProjectileRange();

    protected abstract void shootProjectile(final LivingEntity shooter, final Projectile projectileEntity, final int index, final float power, final float uncertainty, final float angle, final LivingEntity targetOverrride);

    public ProjectileWeaponItem(final Item.Properties properties) {
        super(properties);
    }

    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return getAllSupportedProjectiles();
    }

    public static ItemStack getHeldProjectile(final LivingEntity entity, final Predicate<ItemStack> valid) {
        if (valid.test(entity.getItemInHand(InteractionHand.OFF_HAND))) {
            return entity.getItemInHand(InteractionHand.OFF_HAND);
        }
        if (valid.test(entity.getItemInHand(InteractionHand.MAIN_HAND))) {
            return entity.getItemInHand(InteractionHand.MAIN_HAND);
        }
        return ItemStack.EMPTY;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void shoot(final ServerLevel level, final LivingEntity shooter, final InteractionHand hand, final ItemStack weapon, final List<ItemStack> projectiles, final float power, final float uncertainty, final boolean isCrit, final LivingEntity targetOverride) {
        float maxAngle = EnchantmentHelper.processProjectileSpread(level, weapon, shooter, 0.0f);
        float angleStep = projectiles.size() == 1 ? 0.0f : (2.0f * maxAngle) / (projectiles.size() - 1);
        float angleOffset = (((projectiles.size() - 1) % 2) * angleStep) / 2.0f;
        float direction = 1.0f;
        for (int i = 0; i < projectiles.size(); i++) {
            ItemStack projectile = projectiles.get(i);
            if (!projectile.isEmpty()) {
                float angle = angleOffset + (direction * ((i + 1) / 2) * angleStep);
                direction = -direction;
                int index = i;
                Projectile.spawnProjectile(createProjectile(level, shooter, weapon, projectile, isCrit), level, projectile, projectileEntity -> {
                    shootProjectile(shooter, projectileEntity, index, power, uncertainty, angle, targetOverride);
                });
                weapon.hurtAndBreak(getDurabilityUse(projectile), shooter, hand.asEquipmentSlot());
                if (weapon.isEmpty()) {
                    return;
                }
            }
        }
    }

    protected int getDurabilityUse(final ItemStack projectile) {
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Projectile createProjectile(final Level level, final LivingEntity shooter, final ItemStack weapon, final ItemStack projectile, final boolean isCrit) {
        Item item = projectile.getItem();
        ArrowItem arrowItem = item instanceof ArrowItem ? (ArrowItem) item : (ArrowItem) Items.ARROW;
        AbstractArrow arrow = arrowItem.createArrow(level, projectile, shooter, weapon);
        if (isCrit) {
            arrow.setCritArrow(true);
        }
        return arrow;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static List<ItemStack> draw(final ItemStack weapon, final ItemStack projectile, final LivingEntity shooter) {
        int i;
        if (projectile.isEmpty()) {
            return List.of();
        }
        Level level = shooter.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            i = EnchantmentHelper.processProjectileCount(serverLevel, weapon, shooter, 1);
        } else {
            i = 1;
        }
        int numProjectiles = i;
        List<ItemStack> drawn = new ArrayList<>(numProjectiles);
        ItemStack projectileCopy = projectile.copy();
        int i2 = 0;
        while (i2 < numProjectiles) {
            ItemStack drawnStack = useAmmo(weapon, i2 == 0 ? projectile : projectileCopy, shooter, i2 > 0);
            if (!drawnStack.isEmpty()) {
                drawn.add(drawnStack);
            }
            i2++;
        }
        return drawn;
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x0037  */
    /* JADX WARN: Removed duplicated region for block: B:14:0x003b  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected static net.minecraft.world.item.ItemStack useAmmo(final net.minecraft.world.item.ItemStack r5, final net.minecraft.world.item.ItemStack r6, final net.minecraft.world.entity.LivingEntity r7, final boolean r8) {
        /*
            r0 = r8
            if (r0 != 0) goto L2b
            r0 = r7
            boolean r0 = r0.hasInfiniteMaterials()
            if (r0 != 0) goto L2b
            r0 = r7
            net.minecraft.world.level.Level r0 = r0.level()
            r11 = r0
            r0 = r11
            boolean r0 = r0 instanceof net.minecraft.server.level.ServerLevel
            if (r0 == 0) goto L2b
            r0 = r11
            net.minecraft.server.level.ServerLevel r0 = (net.minecraft.server.level.ServerLevel) r0
            r10 = r0
            r0 = r10
            r1 = r5
            r2 = r6
            r3 = 1
            int r0 = net.minecraft.world.item.enchantment.EnchantmentHelper.processAmmoUse(r0, r1, r2, r3)
            goto L2c
        L2b:
            r0 = 0
        L2c:
            r9 = r0
            r0 = r9
            r1 = r6
            int r1 = r1.getCount()
            if (r0 <= r1) goto L3b
            net.minecraft.world.item.ItemStack r0 = net.minecraft.world.item.ItemStack.EMPTY
            return r0
        L3b:
            r0 = r9
            if (r0 != 0) goto L56
            r0 = r6
            r1 = 1
            net.minecraft.world.item.ItemStack r0 = r0.copyWithCount(r1)
            r10 = r0
            r0 = r10
            net.minecraft.core.component.DataComponentType<net.minecraft.util.Unit> r1 = net.minecraft.core.component.DataComponents.INTANGIBLE_PROJECTILE
            net.minecraft.util.Unit r2 = net.minecraft.util.Unit.INSTANCE
            java.lang.Object r0 = r0.set(r1, r2)
            r0 = r10
            return r0
        L56:
            r0 = r6
            r1 = r9
            net.minecraft.world.item.ItemStack r0 = r0.split(r1)
            r10 = r0
            r0 = r6
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto L7b
            r0 = r7
            boolean r0 = r0 instanceof net.minecraft.world.entity.player.Player
            if (r0 == 0) goto L7b
            r0 = r7
            net.minecraft.world.entity.player.Player r0 = (net.minecraft.world.entity.player.Player) r0
            r11 = r0
            r0 = r11
            net.minecraft.world.entity.player.Inventory r0 = r0.getInventory()
            r1 = r6
            r0.removeItem(r1)
        L7b:
            r0 = r10
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.ProjectileWeaponItem.useAmmo(net.minecraft.world.item.ItemStack, net.minecraft.world.item.ItemStack, net.minecraft.world.entity.LivingEntity, boolean):net.minecraft.world.item.ItemStack");
    }
}
