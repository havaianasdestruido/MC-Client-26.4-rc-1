package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/numeric/RangeSelectItemModelProperties.class */
public class RangeSelectItemModelProperties {
    public static final MapCodec<RangeSelectItemModelProperty> MAP_CODEC = BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE.byNameCodec().dispatchMap("property", (v0) -> {
        return v0.type();
    }, c -> {
        return c;
    });

    public static void bootstrap(final WritableRegistry<MapCodec<? extends RangeSelectItemModelProperty>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<CustomModelDataProperty>>) registry, "custom_model_data", CustomModelDataProperty.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BundleFullness>>) registry, "bundle/fullness", BundleFullness.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Damage>>) registry, "damage", Damage.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Cooldown>>) registry, "cooldown", Cooldown.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Time>>) registry, "time", Time.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CompassAngle>>) registry, "compass", CompassAngle.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CrossbowPull>>) registry, "crossbow/pull", CrossbowPull.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<UseCycle>>) registry, "use_cycle", UseCycle.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<UseDuration>>) registry, "use_duration", UseDuration.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Count>>) registry, ItemInstance.FIELD_COUNT, Count.MAP_CODEC);
    }
}
