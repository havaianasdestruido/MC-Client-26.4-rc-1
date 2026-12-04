package net.minecraft.world.item.crafting;

import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/RecipeSerializers.class */
public class RecipeSerializers {
    public static void bootstrap(final WritableRegistry<RecipeSerializer<?>> registry) {
        Registry.register((WritableRegistry<? super RecipeSerializer<ShapedRecipe>>) registry, "crafting_shaped", ShapedRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<ShapelessRecipe>>) registry, "crafting_shapeless", ShapelessRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<DyeRecipe>>) registry, "crafting_dye", DyeRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<ImbueRecipe>>) registry, "crafting_imbue", ImbueRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<TransmuteRecipe>>) registry, "crafting_transmute", TransmuteRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<DecoratedPotRecipe>>) registry, "crafting_decorated_pot", DecoratedPotRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<BookCloningRecipe>>) registry, "crafting_special_bookcloning", BookCloningRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<MapExtendingRecipe>>) registry, "crafting_special_mapextending", MapExtendingRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<FireworkRocketRecipe>>) registry, "crafting_special_firework_rocket", FireworkRocketRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<FireworkStarRecipe>>) registry, "crafting_special_firework_star", FireworkStarRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<FireworkStarFadeRecipe>>) registry, "crafting_special_firework_star_fade", FireworkStarFadeRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<BannerDuplicateRecipe>>) registry, "crafting_special_bannerduplicate", BannerDuplicateRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<ShieldDecorationRecipe>>) registry, "crafting_special_shielddecoration", ShieldDecorationRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<RepairItemRecipe>>) registry, "crafting_special_repairitem", RepairItemRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<SmeltingRecipe>>) registry, "smelting", SmeltingRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<BlastingRecipe>>) registry, "blasting", BlastingRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<SmokingRecipe>>) registry, "smoking", SmokingRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<CampfireCookingRecipe>>) registry, "campfire_cooking", CampfireCookingRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<StonecutterRecipe>>) registry, "stonecutting", StonecutterRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<SmithingTransformRecipe>>) registry, "smithing_transform", SmithingTransformRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<BrewingRecipe>>) registry, "brewing", BrewingRecipe.SERIALIZER);
        Registry.register((WritableRegistry<? super RecipeSerializer<SmithingTrimRecipe>>) registry, "smithing_trim", SmithingTrimRecipe.SERIALIZER);
    }
}
