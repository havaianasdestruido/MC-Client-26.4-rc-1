package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/numeric/CrossbowPull.class */
public class CrossbowPull implements RangeSelectItemModelProperty {
    public static final MapCodec<CrossbowPull> MAP_CODEC = MapCodec.unit(new CrossbowPull());

    @Override // net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty
    public float get(final ItemStack itemStack, final ClientLevel level, final ItemOwner owner, final int seed) {
        LivingEntity entity = owner == null ? null : owner.asLivingEntity();
        if (entity == null || CrossbowItem.isCharged(itemStack)) {
            return 0.0f;
        }
        int chargeDuration = CrossbowItem.getChargeDuration(itemStack, entity);
        return UseDuration.useDuration(itemStack, entity) / chargeDuration;
    }

    @Override // net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty
    public MapCodec<CrossbowPull> type() {
        return MAP_CODEC;
    }
}
