package net.minecraft.world.damagesource;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/damagesource/CombatRules.class */
public class CombatRules {
    public static final float MAX_ARMOR = 20.0f;
    public static final float ARMOR_PROTECTION_DIVIDER = 25.0f;
    public static final float BASE_ARMOR_TOUGHNESS = 2.0f;
    public static final float MIN_ARMOR_RATIO = 0.2f;
    private static final int NUM_ARMOR_ITEMS = 4;

    public static float getDamageAfterAbsorb(final LivingEntity victim, final float damage, final DamageSource source, final float totalArmor, final float armorToughness) {
        float modifiedArmorFraction;
        float toughness = 2.0f + (armorToughness / 4.0f);
        float realArmor = Math.clamp(totalArmor - (damage / toughness), totalArmor * 0.2f, 20.0f);
        float armorFraction = realArmor / 25.0f;
        ItemStack weaponItem = source.getWeaponItem();
        if (weaponItem != null) {
            Level level = victim.level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                modifiedArmorFraction = Math.clamp(EnchantmentHelper.modifyArmorEffectiveness(level2, weaponItem, victim, source, armorFraction), 0.0f, 1.0f);
                float damageMultiplier = 1.0f - modifiedArmorFraction;
                return damage * damageMultiplier;
            }
        }
        modifiedArmorFraction = armorFraction;
        float damageMultiplier2 = 1.0f - modifiedArmorFraction;
        return damage * damageMultiplier2;
    }

    public static float getDamageAfterMagicAbsorb(final float damage, final float totalMagicArmor) {
        float realArmor = Math.clamp(totalMagicArmor, 0.0f, 20.0f);
        return damage * (1.0f - (realArmor / 25.0f));
    }
}
