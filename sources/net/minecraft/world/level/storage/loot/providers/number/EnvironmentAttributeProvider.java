package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.level.storage.loot.LootContextUser;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/EnvironmentAttributeProvider.class */
public interface EnvironmentAttributeProvider extends LootContextUser {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/EnvironmentAttributeProvider$Factory.class */
    public interface Factory<Self extends EnvironmentAttributeProvider> {
        Self create(EnvironmentAttribute<?> attribute);
    }

    EnvironmentAttribute<?> attribute();

    static <Self extends EnvironmentAttributeProvider> MapCodec<Self> mapCodec(final Codec<EnvironmentAttribute<?>> attributeCodec, final Factory<Self> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            Products.P1 group = i.group(attributeCodec.fieldOf("attribute").forGetter((v0) -> {
                return v0.attribute();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }

    @Override // net.minecraft.world.level.storage.loot.LootContextUser
    default Set<ContextKey<?>> getRequiredParams() {
        return attribute().isPositional() ? Set.of(LootContextParams.ORIGIN) : Set.of();
    }
}
