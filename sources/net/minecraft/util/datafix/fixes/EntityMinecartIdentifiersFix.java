package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityMinecartIdentifiersFix.class */
public class EntityMinecartIdentifiersFix extends EntityRenameFix {
    public EntityMinecartIdentifiersFix(final Schema outputSchema) {
        super("EntityMinecartIdentifiersFix", outputSchema, true);
    }

    @Override // net.minecraft.util.datafix.fixes.EntityRenameFix
    protected Pair<String, Typed<?>> fix(final String name, final Typed<?> entity) {
        String str;
        if (!name.equals("Minecart")) {
            return Pair.of(name, entity);
        }
        int id = ((Dynamic) entity.getOrCreate(DSL.remainderFinder())).get("Type").asInt(0);
        switch (id) {
            case 1:
                str = "MinecartChest";
                break;
            case 2:
                str = "MinecartFurnace";
                break;
            default:
                str = "MinecartRideable";
                break;
        }
        String newName = str;
        Type<?> newType = (Type) getOutputSchema().findChoiceType(References.ENTITY).types().get(newName);
        return Pair.of(newName, ExtraDataFixUtils.writeAndReadTypedOrThrow(entity, newType, dynamic -> {
            return dynamic.remove("Type");
        }));
    }
}
