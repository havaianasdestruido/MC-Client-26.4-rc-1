package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityHorseSplitFix.class */
public class EntityHorseSplitFix extends EntityRenameFix {
    public EntityHorseSplitFix(final Schema outputSchema, final boolean changesType) {
        super("EntityHorseSplitFix", outputSchema, changesType);
    }

    @Override // net.minecraft.util.datafix.fixes.EntityRenameFix
    protected Pair<String, Typed<?>> fix(final String name, final Typed<?> entity) {
        String str;
        if (Objects.equals("EntityHorse", name)) {
            Dynamic<?> tag = (Dynamic) entity.get(DSL.remainderFinder());
            int type = tag.get("Type").asInt(0);
            switch (type) {
                case 1:
                    str = "Donkey";
                    break;
                case 2:
                    str = "Mule";
                    break;
                case 3:
                    str = "ZombieHorse";
                    break;
                case 4:
                    str = "SkeletonHorse";
                    break;
                default:
                    str = "Horse";
                    break;
            }
            String newName = str;
            Type<?> newType = (Type) getOutputSchema().findChoiceType(References.ENTITY).types().get(newName);
            return Pair.of(newName, ExtraDataFixUtils.writeAndReadTypedOrThrow(entity, newType, dynamic -> {
                return dynamic.remove("Type");
            }));
        }
        return Pair.of(name, entity);
    }
}
