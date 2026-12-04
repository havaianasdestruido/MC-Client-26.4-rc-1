package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.storage.loot.LootTable;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/rule/blockentity/AppendLoot.class */
public class AppendLoot implements RuleBlockEntityModifier {
    public static final MapCodec<AppendLoot> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(LootTable.KEY_CODEC.fieldOf("loot_table").forGetter(c -> {
            return c.lootTable;
        })).apply(i, AppendLoot::new);
    });
    private final ResourceKey<LootTable> lootTable;

    public AppendLoot(final ResourceKey<LootTable> lootTable) {
        this.lootTable = lootTable;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier
    public CompoundTag apply(final RandomSource random, final CompoundTag existingTag) {
        CompoundTag result = existingTag == null ? new CompoundTag() : existingTag.copy();
        result.store(RandomizableContainer.LOOT_TABLE_TAG, (Codec<Codec<ResourceKey<LootTable>>>) LootTable.KEY_CODEC, (Codec<ResourceKey<LootTable>>) this.lootTable);
        result.putLong(RandomizableContainer.LOOT_TABLE_SEED_TAG, random.nextLong());
        return result;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier
    public RuleBlockEntityModifierType<?> getType() {
        return RuleBlockEntityModifierType.APPEND_LOOT;
    }
}
