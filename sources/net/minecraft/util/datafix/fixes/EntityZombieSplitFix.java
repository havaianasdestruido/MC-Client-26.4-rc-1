package net.minecraft.util.datafix.fixes;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.function.Supplier;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityZombieSplitFix.class */
public class EntityZombieSplitFix extends EntityRenameFix {
    private final Supplier<Type<?>> zombieVillagerType;

    public EntityZombieSplitFix(final Schema outputSchema) {
        super("EntityZombieSplitFix", outputSchema, true);
        this.zombieVillagerType = Suppliers.memoize(() -> {
            return getOutputSchema().getChoiceType(References.ENTITY, "ZombieVillager");
        });
    }

    @Override // net.minecraft.util.datafix.fixes.EntityRenameFix
    protected Pair<String, Typed<?>> fix(final String name, final Typed<?> entity) {
        String newName;
        Typed<?> newEntity;
        if (!name.equals("Zombie")) {
            return Pair.of(name, entity);
        }
        Dynamic<?> tag = (Dynamic) entity.getOptional(DSL.remainderFinder()).orElseThrow();
        int type = tag.get("ZombieType").asInt(0);
        switch (type) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
                newName = "ZombieVillager";
                newEntity = changeSchemaToZombieVillager(entity, type - 1);
                break;
            case 6:
                newName = "Husk";
                newEntity = entity;
                break;
            default:
                newName = "Zombie";
                newEntity = entity;
                break;
        }
        return Pair.of(newName, newEntity.update(DSL.remainderFinder(), e -> {
            return e.remove("ZombieType");
        }));
    }

    private Typed<?> changeSchemaToZombieVillager(final Typed<?> entity, final int profession) {
        return ExtraDataFixUtils.writeAndReadTypedOrThrow(entity, this.zombieVillagerType.get(), serializedEntity -> {
            return serializedEntity.set("Profession", serializedEntity.createInt(profession));
        });
    }
}
