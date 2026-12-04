package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/conditional/ConditionalItemModelProperties.class */
public class ConditionalItemModelProperties {
    public static final MapCodec<ConditionalItemModelProperty> MAP_CODEC = BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE.byNameCodec().dispatchMap("property", (v0) -> {
        return v0.type();
    }, c -> {
        return c;
    });

    public static void bootstrap(final WritableRegistry<MapCodec<? extends ConditionalItemModelProperty>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<CustomModelDataProperty>>) registry, "custom_model_data", CustomModelDataProperty.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<IsUsingItem>>) registry, "using_item", IsUsingItem.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Broken>>) registry, "broken", Broken.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Damaged>>) registry, "damaged", Damaged.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FishingRodCast>>) registry, "fishing_rod/cast", FishingRodCast.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<HasComponent>>) registry, "has_component", HasComponent.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BundleHasSelectedItem>>) registry, "bundle/has_selected_item", BundleHasSelectedItem.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<IsSelected>>) registry, "selected", IsSelected.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<IsCarried>>) registry, "carried", IsCarried.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ExtendedView>>) registry, "extended_view", ExtendedView.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<IsKeybindDown>>) registry, "keybind_down", IsKeybindDown.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<IsViewEntity>>) registry, "view_entity", IsViewEntity.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ComponentMatches>>) registry, "component", ComponentMatches.MAP_CODEC);
    }
}
