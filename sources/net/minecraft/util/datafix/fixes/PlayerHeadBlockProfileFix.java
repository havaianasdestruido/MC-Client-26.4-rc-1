package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/PlayerHeadBlockProfileFix.class */
public class PlayerHeadBlockProfileFix extends NamedEntityFix {
    public PlayerHeadBlockProfileFix(final Schema outputSchema) {
        super(outputSchema, false, "PlayerHeadBlockProfileFix", References.BLOCK_ENTITY, "minecraft:skull");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fix);
    }

    private <T> Dynamic<T> fix(Dynamic<T> entity) {
        Optional<Dynamic<T>> skullOwner = entity.get("SkullOwner").result();
        Optional<Dynamic<T>> extraType = entity.get("ExtraType").result();
        Optional<Dynamic<T>> profile = skullOwner.or(() -> {
            return extraType;
        });
        if (profile.isEmpty()) {
            return entity;
        }
        return entity.remove("SkullOwner").remove("ExtraType").set("profile", ItemStackComponentizationFix.fixProfile(profile.get()));
    }
}
