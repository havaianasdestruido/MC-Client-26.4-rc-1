package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/ExplosionCondition.class */
public class ExplosionCondition implements LootItemCondition {
    private static final ExplosionCondition INSTANCE = new ExplosionCondition();
    public static final MapCodec<ExplosionCondition> MAP_CODEC = MapCodec.unit(INSTANCE);

    private ExplosionCondition() {
    }

    @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition
    public MapCodec<ExplosionCondition> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition
    public Boolean constantValue(final LootItemCondition.ConstantConditionEvaluationContext context) {
        if (!context.contextKeySet().allowed().contains(LootContextParams.EXPLOSION_RADIUS)) {
            return true;
        }
        return null;
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
    }

    @Override // java.util.function.Predicate
    public boolean test(final LootContext context) {
        Float explosionRadius = (Float) context.getOptional(LootContextParams.EXPLOSION_RADIUS);
        if (explosionRadius != null) {
            RandomSource random = context.getRandom();
            float probability = 1.0f / explosionRadius.floatValue();
            return random.nextFloat() <= probability;
        }
        return true;
    }

    public static LootItemCondition.Builder survivesExplosion() {
        return () -> {
            return INSTANCE;
        };
    }
}
