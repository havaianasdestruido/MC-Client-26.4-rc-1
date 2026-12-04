package net.minecraft.world.entity;

import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/entity/Crackiness.class */
public class Crackiness {
    public static final Crackiness GOLEM = new Crackiness(0.75f, 0.5f, 0.25f);
    public static final Crackiness WOLF_ARMOR = new Crackiness(0.95f, 0.69f, 0.32f);
    private final float fractionLow;
    private final float fractionMedium;
    private final float fractionHigh;

    /* loaded from: client (1).jar:net/minecraft/world/entity/Crackiness$Level.class */
    public enum Level {
        NONE,
        LOW,
        MEDIUM,
        HIGH
    }

    private Crackiness(final float fractionLow, final float fractionMedium, final float fractionHigh) {
        this.fractionLow = fractionLow;
        this.fractionMedium = fractionMedium;
        this.fractionHigh = fractionHigh;
    }

    public Level byFraction(final float fraction) {
        if (fraction < this.fractionHigh) {
            return Level.HIGH;
        }
        if (fraction < this.fractionMedium) {
            return Level.MEDIUM;
        }
        if (fraction < this.fractionLow) {
            return Level.LOW;
        }
        return Level.NONE;
    }

    public Level byDamage(final ItemStack item) {
        if (!item.isDamageableItem()) {
            return Level.NONE;
        }
        return byDamage(item.getDamageValue(), item.getMaxDamage());
    }

    public Level byDamage(final int damage, final int maxDamage) {
        return byFraction((maxDamage - damage) / maxDamage);
    }
}
