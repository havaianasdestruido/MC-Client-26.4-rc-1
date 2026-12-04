package net.minecraft.data.recipes.packs;

import net.minecraft.data.recipes.BrewingProvider;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;

/* loaded from: client (1).jar:net/minecraft/data/recipes/packs/VanillaBrewingProvider.class */
public class VanillaBrewingProvider extends BrewingProvider {
    /* JADX INFO: Access modifiers changed from: protected */
    public VanillaBrewingProvider(final RecipeOutput recipeOutput) {
        super(recipeOutput);
    }

    @Override // net.minecraft.data.recipes.BrewingProvider
    protected void addContainers() {
        addContainer(Items.LINGERING_POTION);
        addContainer(Items.POTION);
        addContainer(Items.SPLASH_POTION);
    }

    @Override // net.minecraft.data.recipes.BrewingProvider
    protected void addContainerTransformations() {
        addContainerTransformation(Items.POTION, Items.GUNPOWDER, Items.SPLASH_POTION);
        addContainerTransformation(Items.SPLASH_POTION, Items.DRAGON_BREATH, Items.LINGERING_POTION);
    }

    @Override // net.minecraft.data.recipes.BrewingProvider
    protected void buildMixes() {
        buildMix(Potions.WATER, Items.GLOWSTONE_DUST, Potions.THICK);
        buildMix(Potions.WATER, Items.REDSTONE, Potions.MUNDANE);
        buildMix(Potions.WATER, Items.NETHER_WART, Potions.AWKWARD);
        buildStartMix(Items.BREEZE_ROD, Potions.WIND_CHARGED);
        buildStartMix(Items.SLIME_BLOCK, Potions.OOZING);
        buildStartMix(Items.STONE, Potions.INFESTED);
        buildStartMix(Items.COBWEB, Potions.WEAVING);
        buildStartMix(Items.ICE_BALL, Potions.FREEZING);
        buildMix(Potions.FREEZING, Items.REDSTONE, Potions.LONG_FREEZING);
        buildMix(Potions.AWKWARD, Items.GOLDEN_CARROT, Potions.NIGHT_VISION);
        buildMix(Potions.NIGHT_VISION, Items.REDSTONE, Potions.LONG_NIGHT_VISION);
        buildMix(Potions.NIGHT_VISION, Items.FERMENTED_SPIDER_EYE, Potions.INVISIBILITY);
        buildMix(Potions.LONG_NIGHT_VISION, Items.FERMENTED_SPIDER_EYE, Potions.LONG_INVISIBILITY);
        buildMix(Potions.INVISIBILITY, Items.REDSTONE, Potions.LONG_INVISIBILITY);
        buildStartMix(Items.MAGMA_CREAM, Potions.FIRE_RESISTANCE);
        buildMix(Potions.FIRE_RESISTANCE, Items.REDSTONE, Potions.LONG_FIRE_RESISTANCE);
        buildStartMix(Items.RABBIT_FOOT, Potions.LEAPING);
        buildMix(Potions.LEAPING, Items.REDSTONE, Potions.LONG_LEAPING);
        buildMix(Potions.LEAPING, Items.GLOWSTONE_DUST, Potions.STRONG_LEAPING);
        buildMix(Potions.LEAPING, Items.FERMENTED_SPIDER_EYE, Potions.SLOWNESS);
        buildMix(Potions.LONG_LEAPING, Items.FERMENTED_SPIDER_EYE, Potions.LONG_SLOWNESS);
        buildMix(Potions.SLOWNESS, Items.REDSTONE, Potions.LONG_SLOWNESS);
        buildMix(Potions.SLOWNESS, Items.GLOWSTONE_DUST, Potions.STRONG_SLOWNESS);
        buildMix(Potions.AWKWARD, Items.TURTLE_HELMET, Potions.TURTLE_MASTER);
        buildMix(Potions.TURTLE_MASTER, Items.REDSTONE, Potions.LONG_TURTLE_MASTER);
        buildMix(Potions.TURTLE_MASTER, Items.GLOWSTONE_DUST, Potions.STRONG_TURTLE_MASTER);
        buildMix(Potions.SWIFTNESS, Items.FERMENTED_SPIDER_EYE, Potions.SLOWNESS);
        buildMix(Potions.LONG_SWIFTNESS, Items.FERMENTED_SPIDER_EYE, Potions.LONG_SLOWNESS);
        buildStartMix(Items.SUGAR, Potions.SWIFTNESS);
        buildMix(Potions.SWIFTNESS, Items.REDSTONE, Potions.LONG_SWIFTNESS);
        buildMix(Potions.SWIFTNESS, Items.GLOWSTONE_DUST, Potions.STRONG_SWIFTNESS);
        buildMix(Potions.AWKWARD, Items.PUFFERFISH, Potions.WATER_BREATHING);
        buildMix(Potions.WATER_BREATHING, Items.REDSTONE, Potions.LONG_WATER_BREATHING);
        buildStartMix(Items.GLISTERING_MELON_SLICE, Potions.HEALING);
        buildMix(Potions.HEALING, Items.GLOWSTONE_DUST, Potions.STRONG_HEALING);
        buildMix(Potions.HEALING, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        buildMix(Potions.STRONG_HEALING, Items.FERMENTED_SPIDER_EYE, Potions.STRONG_HARMING);
        buildMix(Potions.HARMING, Items.GLOWSTONE_DUST, Potions.STRONG_HARMING);
        buildMix(Potions.POISON, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        buildMix(Potions.LONG_POISON, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        buildMix(Potions.STRONG_POISON, Items.FERMENTED_SPIDER_EYE, Potions.STRONG_HARMING);
        buildStartMix(Items.SPIDER_EYE, Potions.POISON);
        buildMix(Potions.POISON, Items.REDSTONE, Potions.LONG_POISON);
        buildMix(Potions.POISON, Items.GLOWSTONE_DUST, Potions.STRONG_POISON);
        buildStartMix(Items.GHAST_TEAR, Potions.REGENERATION);
        buildMix(Potions.REGENERATION, Items.REDSTONE, Potions.LONG_REGENERATION);
        buildMix(Potions.REGENERATION, Items.GLOWSTONE_DUST, Potions.STRONG_REGENERATION);
        buildStartMix(Items.BLAZE_POWDER, Potions.STRENGTH);
        buildMix(Potions.STRENGTH, Items.REDSTONE, Potions.LONG_STRENGTH);
        buildMix(Potions.STRENGTH, Items.GLOWSTONE_DUST, Potions.STRONG_STRENGTH);
        buildMix(Potions.WATER, Items.FERMENTED_SPIDER_EYE, Potions.WEAKNESS);
        buildMix(Potions.WEAKNESS, Items.REDSTONE, Potions.LONG_WEAKNESS);
        buildMix(Potions.AWKWARD, Items.PHANTOM_MEMBRANE, Potions.SLOW_FALLING);
        buildMix(Potions.SLOW_FALLING, Items.REDSTONE, Potions.LONG_SLOW_FALLING);
    }
}
