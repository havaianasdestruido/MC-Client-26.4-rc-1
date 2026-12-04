package net.minecraft.client.renderer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.item.BundleSelectedItemSpecialRenderer;
import net.minecraft.client.renderer.item.CompositeModel;
import net.minecraft.client.renderer.item.ConditionalItemModel;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.EmptyModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/ItemModels.class */
public class ItemModels {
    public static final Codec<ItemModel.Unbaked> CODEC = BuiltInClientRegistries.ITEM_MODEL_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, c -> {
        return c;
    });

    public static void bootstrap(final WritableRegistry<MapCodec<? extends ItemModel.Unbaked>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<EmptyModel.Unbaked>>) registry, "empty", EmptyModel.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CuboidItemModelWrapper.Unbaked>>) registry, "model", CuboidItemModelWrapper.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RangeSelectItemModel.Unbaked>>) registry, "range_dispatch", RangeSelectItemModel.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpecialModelWrapper.Unbaked>>) registry, "special", SpecialModelWrapper.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CompositeModel.Unbaked>>) registry, "composite", CompositeModel.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BundleSelectedItemSpecialRenderer.Unbaked>>) registry, "bundle/selected_item", BundleSelectedItemSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SelectItemModel.Unbaked>>) registry, "select", SelectItemModel.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ConditionalItemModel.Unbaked>>) registry, "condition", ConditionalItemModel.Unbaked.MAP_CODEC);
    }
}
