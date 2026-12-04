package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/PotDecorationsBlockEntityUnflatteningFix.class */
public class PotDecorationsBlockEntityUnflatteningFix extends NamedEntityFix {
    public PotDecorationsBlockEntityUnflatteningFix(final Schema outputSchema) {
        super(outputSchema, true, "PotDecorationsBlockEntityUnflatteningFix", References.BLOCK_ENTITY, "minecraft:decorated_pot");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        Type<?> newType = (Type) getOutputSchema().findChoiceType(References.BLOCK_ENTITY).types().get("minecraft:decorated_pot");
        return ExtraDataFixUtils.writeAndReadTypedOrThrow(entity, newType, contents -> {
            Dynamic<?> original = contents.get(DecoratedPotBlockEntity.TAG_SHERDS).orElseEmptyList();
            return contents.set(DecoratedPotBlockEntity.TAG_SHERDS, PotDecorationsComponentUnflatteningFix.unpackList(original));
        });
    }
}
