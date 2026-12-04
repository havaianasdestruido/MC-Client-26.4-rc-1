package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityCatSplitFix.class */
public class EntityCatSplitFix extends SimpleEntityRenameFix {
    public EntityCatSplitFix(final Schema outputSchema, final boolean changesType) {
        super("EntityCatSplitFix", outputSchema, changesType);
    }

    @Override // net.minecraft.util.datafix.fixes.SimpleEntityRenameFix
    protected Pair<String, Dynamic<?>> getNewNameAndTag(final String name, Dynamic<?> tag) {
        if (Objects.equals("minecraft:ocelot", name)) {
            int type = tag.get("CatType").asInt(0);
            if (type == 0) {
                String ownerName = tag.get("Owner").asString(LocalTime.ROOT_LOCALE);
                String ownerUUID = tag.get("OwnerUUID").asString(LocalTime.ROOT_LOCALE);
                if (!ownerName.isEmpty() || !ownerUUID.isEmpty()) {
                    tag = tag.set("Trusting", tag.createBoolean(true));
                }
            } else if (type > 0 && type < 4) {
                Dynamic<?> tag2 = tag.set("CatType", tag.createInt(type));
                return Pair.of("minecraft:cat", tag2.set("OwnerUUID", tag2.createString(tag2.get("OwnerUUID").asString(LocalTime.ROOT_LOCALE))));
            }
        }
        return Pair.of(name, tag);
    }
}
