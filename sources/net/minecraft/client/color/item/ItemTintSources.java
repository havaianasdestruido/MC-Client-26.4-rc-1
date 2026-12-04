package net.minecraft.client.color.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/client/color/item/ItemTintSources.class */
public class ItemTintSources {
    public static final Codec<ItemTintSource> CODEC = BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, c -> {
        return c;
    });

    public static void bootstrap(final WritableRegistry<MapCodec<? extends ItemTintSource>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<CustomModelDataSource>>) registry, "custom_model_data", CustomModelDataSource.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Constant>>) registry, "constant", Constant.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Dye>>) registry, "dye", Dye.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<GrassColorSource>>) registry, "grass", GrassColorSource.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Firework>>) registry, "firework", Firework.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Potion>>) registry, "potion", Potion.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TeamColor>>) registry, "team", TeamColor.MAP_CODEC);
    }
}
