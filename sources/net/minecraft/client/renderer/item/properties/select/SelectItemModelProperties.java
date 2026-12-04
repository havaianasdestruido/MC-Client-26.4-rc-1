package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.Codec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/select/SelectItemModelProperties.class */
public class SelectItemModelProperties {
    public static final Codec<SelectItemModelProperty.Type<?, ?>> CODEC = BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE.byNameCodec();

    public static void bootstrap(final WritableRegistry<SelectItemModelProperty.Type<?, ?>> registry) {
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<CustomModelDataProperty, String>>) registry, "custom_model_data", CustomModelDataProperty.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<MainHand, HumanoidArm>>) registry, "main_hand", MainHand.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<Charge, CrossbowItem.ChargeType>>) registry, "charge_type", Charge.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<TrimMaterialProperty, ResourceKey<TrimMaterial>>>) registry, "trim_material", TrimMaterialProperty.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<ItemBlockState, String>>) registry, Display.BlockDisplay.TAG_BLOCK_STATE, ItemBlockState.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<DisplayContext, ItemDisplayContext>>) registry, "display_context", DisplayContext.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<LocalTime, String>>) registry, "local_time", LocalTime.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<ContextEntityType, ResourceKey<EntityType<?>>>>) registry, "context_entity_type", ContextEntityType.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type<ContextDimension, ResourceKey<Level>>>) registry, "context_dimension", ContextDimension.TYPE);
        Registry.register((WritableRegistry<? super SelectItemModelProperty.Type>) registry, "component", ComponentContents.castType());
    }
}
