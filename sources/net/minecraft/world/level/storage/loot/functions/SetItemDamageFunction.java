package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetItemDamageFunction.class */
public class SetItemDamageFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<SetItemDamageFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(ContextFloatProviders.CODEC.fieldOf("damage").forGetter(f -> {
            return f.damage;
        }), Codec.BOOL.optionalFieldOf("add", false).forGetter(f2 -> {
            return Boolean.valueOf(f2.add);
        }))).apply(i, (v1, v2, v3) -> {
            return new SetItemDamageFunction(v1, v2, v3);
        });
    });
    private final Holder<ContextFloatProvider> damage;
    private final boolean add;

    private SetItemDamageFunction(final Optional<Holder<LootItemCondition>> condition, final Holder<ContextFloatProvider> damage, final boolean add) {
        super(condition);
        this.damage = damage;
        this.add = add;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetItemDamageFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public void validateCustom(final ValidationContext context) {
        Validatable.validateHolder(context, "damage", this.damage);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        if (itemStack.isDamageableItem()) {
            int maxDamage = itemStack.getMaxDamage();
            float base = this.add ? 1.0f - (itemStack.getDamageValue() / maxDamage) : 0.0f;
            float pct = 1.0f - Math.clamp(this.damage.value().getFloat(context) + base, 0.0f, 1.0f);
            itemStack.setDamageValue(Mth.floor(pct * maxDamage));
        } else {
            LOGGER.warn("Couldn't set damage of loot item {}", itemStack);
        }
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> setDamage(final Holder<ContextFloatProvider> value) {
        return simpleBuilder(conditions -> {
            return new SetItemDamageFunction(conditions, value, false);
        });
    }

    public static LootItemConditionalFunction.Builder<?> setDamage(final Holder<ContextFloatProvider> value, final boolean add) {
        return simpleBuilder(conditions -> {
            return new SetItemDamageFunction(conditions, value, add);
        });
    }
}
