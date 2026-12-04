package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OminousBannerRenameFix.class */
public class OminousBannerRenameFix extends ItemStackTagFix {
    public OminousBannerRenameFix(final Schema outputSchema) {
        super(outputSchema, "OminousBannerRenameFix", id -> {
            return id.equals("minecraft:white_banner");
        });
    }

    private <T> Dynamic<T> fixItemStackTag(final Dynamic<T> tag) {
        return tag.update("display", display -> {
            return display.update(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, name -> {
                Optional<String> string = name.asString().result();
                if (string.isPresent()) {
                    return name.createString(string.get().replace("\"translate\":\"block.minecraft.illager_banner\"", "\"translate\":\"block.minecraft.ominous_banner\""));
                }
                return name;
            });
        });
    }

    @Override // net.minecraft.util.datafix.fixes.ItemStackTagFix
    protected Typed<?> fixItemStackTag(final Typed<?> tag) {
        return ExtraDataFixUtils.writeAndReadTypedOrThrow(tag, tag.getType(), this::fixItemStackTag);
    }
}
