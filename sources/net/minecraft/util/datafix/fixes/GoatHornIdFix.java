package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/GoatHornIdFix.class */
public class GoatHornIdFix extends ItemStackTagRemainderFix {
    private static final String[] INSTRUMENTS = {"minecraft:ponder_goat_horn", "minecraft:sing_goat_horn", "minecraft:seek_goat_horn", "minecraft:feel_goat_horn", "minecraft:admire_goat_horn", "minecraft:call_goat_horn", "minecraft:yearn_goat_horn", "minecraft:dream_goat_horn"};

    public GoatHornIdFix(final Schema outputSchema) {
        super(outputSchema, "GoatHornIdFix", id -> {
            return id.equals("minecraft:goat_horn");
        });
    }

    @Override // net.minecraft.util.datafix.fixes.ItemStackTagRemainderFix
    protected <T> Dynamic<T> fixItemStackTag(final Dynamic<T> tag) {
        int soundVariant = tag.get("SoundVariant").asInt(0);
        String soundId = INSTRUMENTS[(soundVariant < 0 || soundVariant >= INSTRUMENTS.length) ? 0 : soundVariant];
        return tag.remove("SoundVariant").set("instrument", tag.createString(soundId));
    }
}
