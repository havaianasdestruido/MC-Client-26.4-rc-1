package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.slot.SlotSource;
import net.minecraft.world.item.slot.SlotSources;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/SlotLoot.class */
public class SlotLoot extends SingleEntryContainerBase {
    public static final MapCodec<SlotLoot> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(SlotSources.CODEC.fieldOf("slot_source").forGetter(t -> {
            return t.slotSource;
        })).and(uniformFields(i)).apply(i, (v1, v2, v3, v4, v5) -> {
            return new SlotLoot(v1, v2, v3, v4, v5);
        });
    });
    private final Holder<SlotSource> slotSource;

    private SlotLoot(final Holder<SlotSource> slotSource, final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(weight, quality, condition, modifier);
        this.slotSource = slotSource;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase, net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<SlotLoot> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase
    public void createItemStack(final Consumer<ItemStack> output, final LootContext context) {
        this.slotSource.value().provide(context).itemCopies().filter(stack -> {
            return !stack.isEmpty();
        }).forEach(output);
    }

    @Override // net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer, net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
        super.validate(context);
        Validatable.validateHolder(context, "slot_source", this.slotSource);
    }
}
