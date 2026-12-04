package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/SingleEntryContainerBase.class */
public abstract class SingleEntryContainerBase extends UniformContainerBase {
    private final LootPoolEntry entry;

    @Override // net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public abstract MapCodec<? extends SingleEntryContainerBase> codec();

    protected abstract void createItemStack(Consumer<ItemStack> output, LootContext context);

    /* JADX INFO: Access modifiers changed from: protected */
    public SingleEntryContainerBase(final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(weight, quality, condition, modifier);
        this.entry = new UniformContainerBase.EntryBase(this) { // from class: net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase.1
            final /* synthetic */ SingleEntryContainerBase this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntry
            public void createItemStack(final Consumer<ItemStack> output, final LootContext context) {
                this.this$0.createItemStack(output, context);
            }
        };
    }

    @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public final boolean expandRaw(final LootContext context, final Consumer<LootPoolEntry> output) {
        output.accept(this.entry);
        return true;
    }
}
