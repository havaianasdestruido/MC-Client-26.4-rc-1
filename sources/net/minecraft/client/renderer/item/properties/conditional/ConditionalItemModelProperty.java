package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/conditional/ConditionalItemModelProperty.class */
public interface ConditionalItemModelProperty extends ItemModelPropertyTest {
    MapCodec<? extends ConditionalItemModelProperty> type();
}
