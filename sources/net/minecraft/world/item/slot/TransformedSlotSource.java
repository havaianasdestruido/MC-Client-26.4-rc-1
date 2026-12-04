package net.minecraft.world.item.slot;

import com.mojang.datafixers.Products;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

/* loaded from: client (1).jar:net/minecraft/world/item/slot/TransformedSlotSource.class */
public abstract class TransformedSlotSource implements SlotSource {
    protected final Holder<SlotSource> slotSource;

    @Override // net.minecraft.world.item.slot.SlotSource
    public abstract MapCodec<? extends TransformedSlotSource> codec();

    protected abstract SlotCollection transform(SlotCollection slots);

    /* JADX INFO: Access modifiers changed from: protected */
    public TransformedSlotSource(final Holder<SlotSource> slotSource) {
        this.slotSource = slotSource;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends TransformedSlotSource> Products.P1<RecordCodecBuilder.Mu<T>, Holder<SlotSource>> commonFields(final RecordCodecBuilder.Instance<T> i) {
        return i.group(SlotSources.CODEC.fieldOf("slot_source").forGetter(t -> {
            return t.slotSource;
        }));
    }

    @Override // net.minecraft.world.item.slot.SlotSource
    public final SlotCollection provide(final LootContext context) {
        return transform(this.slotSource.value().provide(context));
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
        Validatable.validateHolder(context, "slot_source", this.slotSource);
    }
}
