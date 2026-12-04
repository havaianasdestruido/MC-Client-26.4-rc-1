package net.minecraft.world.entity.variant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.variant.PriorityProvider;

/* loaded from: client (1).jar:net/minecraft/world/entity/variant/SpawnCondition.class */
public interface SpawnCondition extends PriorityProvider.SelectorCondition<SpawnContext> {
    public static final Codec<SpawnCondition> CODEC = BuiltInRegistries.SPAWN_CONDITION_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });

    MapCodec<? extends SpawnCondition> codec();
}
