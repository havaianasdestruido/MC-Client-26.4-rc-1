package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/LootItemKilledByPlayerCondition.class */
public class LootItemKilledByPlayerCondition implements LootItemCondition.ContextUser {
    private static final LootItemKilledByPlayerCondition INSTANCE = new LootItemKilledByPlayerCondition();
    public static final MapCodec<LootItemKilledByPlayerCondition> MAP_CODEC = MapCodec.unit(INSTANCE);

    private LootItemKilledByPlayerCondition() {
    }

    @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition.ContextUser, net.minecraft.world.level.storage.loot.predicates.LootItemCondition
    public MapCodec<LootItemKilledByPlayerCondition> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition.ContextUser
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.LAST_DAMAGE_PLAYER);
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
    }

    @Override // java.util.function.Predicate
    public boolean test(final LootContext context) {
        return context.hasParameter(LootContextParams.LAST_DAMAGE_PLAYER);
    }

    public static LootItemCondition.Builder killedByPlayer() {
        return () -> {
            return INSTANCE;
        };
    }
}
