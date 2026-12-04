package net.minecraft.data.loot.packs;

import java.util.Objects;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/* loaded from: client (1).jar:net/minecraft/data/loot/packs/VanillaShearingLoot.class */
public class VanillaShearingLoot implements LootTableSubProvider {
    private final LootTableSubProvider.Context output;
    private final HolderGetter<LootTable> lootTables;

    public VanillaShearingLoot(final LootTableSubProvider.Context output) {
        this.output = output;
        this.lootTables = output.lookup(Registries.LOOT_TABLE);
    }

    @Override // net.minecraft.data.loot.LootTableSubProvider
    public void run() {
        this.output.accept(BuiltInLootTables.BOGGED_SHEAR, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(2)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(Items.BROWN_MUSHROOM).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(Items.RED_MUSHROOM).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1))))));
        ColorCollection.zipApply(BuiltInLootTables.SHEAR_DYED_SHEEP, Blocks.WOOL, dyedSheep, wool -> {
            this.output.accept(dyedSheep, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.between(1, 3)).add(LootItem.lootTableItem(wool))));
        });
        LootTableSubProvider.Context context = this.output;
        ResourceKey<LootTable> resourceKey = BuiltInLootTables.SHEAR_SHEEP;
        LootTable.Builder lootTable = LootTable.lootTable();
        ColorCollection<ResourceKey<LootTable>> colorCollection = BuiltInLootTables.SHEAR_DYED_SHEEP;
        HolderGetter<LootTable> holderGetter = this.lootTables;
        Objects.requireNonNull(holderGetter);
        context.accept(resourceKey, lootTable.withPool(EntityLootSubProvider.createSheepDispatchPool(colorCollection.map(this::getOrThrow))));
        Holder.Reference<LootTable> shearRedMooshroom = this.output.accept(BuiltInLootTables.SHEAR_RED_MOOSHROOM, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(5)).add(LootItem.lootTableItem(Items.RED_MUSHROOM))));
        Holder.Reference<LootTable> sheadBrownMooshroom = this.output.accept(BuiltInLootTables.SHEAR_BROWN_MOOSHROOM, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(5)).add(LootItem.lootTableItem(Items.BROWN_MUSHROOM))));
        this.output.accept(BuiltInLootTables.SHEAR_MOOSHROOM, LootTable.lootTable().withPool(LootPool.lootPool().add(AlternativesEntry.alternatives((LootPoolEntryContainer.Builder) NestedLootTable.lootTableReference(shearRedMooshroom).when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().components(DataComponentExactPredicate.expect(DataComponents.MOOSHROOM_VARIANT, MushroomCow.Variant.RED)))), (LootPoolEntryContainer.Builder) NestedLootTable.lootTableReference(sheadBrownMooshroom).when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().components(DataComponentExactPredicate.expect(DataComponents.MOOSHROOM_VARIANT, MushroomCow.Variant.BROWN))))))));
        this.output.accept(BuiltInLootTables.SHEAR_SNOW_GOLEM, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(Items.CARVED_PUMPKIN))));
    }
}
