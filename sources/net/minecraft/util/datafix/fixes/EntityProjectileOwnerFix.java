package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.Arrays;
import java.util.function.Function;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityProjectileOwnerFix.class */
public class EntityProjectileOwnerFix extends DataFix {
    public EntityProjectileOwnerFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Schema inputSchema = getInputSchema();
        return fixTypeEverywhereTyped("EntityProjectileOwner", inputSchema.getType(References.ENTITY), this::updateProjectiles);
    }

    private Typed<?> updateProjectiles(Typed<?> input) {
        return updateEntity(updateEntity(updateEntity(updateEntity(updateEntity(updateEntity(updateEntity(updateEntity(updateEntity(input, "minecraft:egg", this::updateOwnerThrowable), "minecraft:ender_pearl", this::updateOwnerThrowable), "minecraft:experience_bottle", this::updateOwnerThrowable), "minecraft:snowball", this::updateOwnerThrowable), "minecraft:potion", this::updateOwnerThrowable), "minecraft:llama_spit", this::updateOwnerLlamaSpit), "minecraft:arrow", this::updateOwnerArrow), "minecraft:spectral_arrow", this::updateOwnerArrow), "minecraft:trident", this::updateOwnerArrow);
    }

    private Dynamic<?> updateOwnerArrow(final Dynamic<?> tag) {
        long mostSignificantBits = tag.get("OwnerUUIDMost").asLong(0L);
        long leastSignificantBits = tag.get("OwnerUUIDLeast").asLong(0L);
        return setUUID(tag, mostSignificantBits, leastSignificantBits).remove("OwnerUUIDMost").remove("OwnerUUIDLeast");
    }

    private Dynamic<?> updateOwnerLlamaSpit(final Dynamic<?> tag) {
        OptionalDynamic<?> owner = tag.get("Owner");
        long mostSignificantBits = owner.get("OwnerUUIDMost").asLong(0L);
        long leastSignificantBits = owner.get("OwnerUUIDLeast").asLong(0L);
        return setUUID(tag, mostSignificantBits, leastSignificantBits).remove("Owner");
    }

    private Dynamic<?> updateOwnerThrowable(final Dynamic<?> tag) {
        OptionalDynamic<?> owner = tag.get("owner");
        long mostSignificantBits = owner.get("M").asLong(0L);
        long leastSignificantBits = owner.get("L").asLong(0L);
        return setUUID(tag, mostSignificantBits, leastSignificantBits).remove("owner");
    }

    private Dynamic<?> setUUID(final Dynamic<?> tag, final long mostSignificantBits, final long leastSignificantBits) {
        if (mostSignificantBits != 0 && leastSignificantBits != 0) {
            return tag.set("OwnerUUID", tag.createIntList(Arrays.stream(createUUIDArray(mostSignificantBits, leastSignificantBits))));
        }
        return tag;
    }

    private static int[] createUUIDArray(final long mostSignificantBits, final long leastSignificantBits) {
        return new int[]{(int) (mostSignificantBits >> 32), (int) mostSignificantBits, (int) (leastSignificantBits >> 32), (int) leastSignificantBits};
    }

    private Typed<?> updateEntity(final Typed<?> input, final String name, final Function<Dynamic<?>, Dynamic<?>> function) {
        Type<?> oldType = getInputSchema().getChoiceType(References.ENTITY, name);
        Type<?> newType = getOutputSchema().getChoiceType(References.ENTITY, name);
        return input.updateTyped(DSL.namedChoice(name, oldType), newType, entity -> {
            return entity.update(DSL.remainderFinder(), function);
        });
    }
}
