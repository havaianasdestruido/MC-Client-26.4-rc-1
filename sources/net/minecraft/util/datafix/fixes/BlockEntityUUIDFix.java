package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlockEntityUUIDFix.class */
public class BlockEntityUUIDFix extends AbstractUUIDFix {
    public BlockEntityUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.BLOCK_ENTITY);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("BlockEntityUUIDFix", getInputSchema().getType(this.typeReference), input -> {
            return updateNamedChoice(updateNamedChoice(input, "minecraft:conduit", this::updateConduit), "minecraft:skull", this::updateSkull);
        });
    }

    private Dynamic<?> updateSkull(final Dynamic<?> tag) {
        return (Dynamic) tag.get("Owner").get().map(ownerTag -> {
            return replaceUUIDString(ownerTag, "Id", "Id").orElse(ownerTag);
        }).map(ownerTag2 -> {
            return tag.remove("Owner").set("SkullOwner", ownerTag2);
        }).result().orElse(tag);
    }

    private Dynamic<?> updateConduit(final Dynamic<?> tag) {
        return replaceUUIDMLTag(tag, "target_uuid", "Target").orElse(tag);
    }
}
