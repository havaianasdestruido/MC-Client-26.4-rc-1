package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/JukeboxTicksSinceSongStartedFix.class */
public class JukeboxTicksSinceSongStartedFix extends NamedEntityFix {
    public JukeboxTicksSinceSongStartedFix(final Schema outputSchema) {
        super(outputSchema, false, "JukeboxTicksSinceSongStartedFix", References.BLOCK_ENTITY, "minecraft:jukebox");
    }

    public Dynamic<?> fixTag(final Dynamic<?> input) {
        long ticksSinceSongStarted = input.get("TickCount").asLong(0L) - input.get("RecordStartTick").asLong(0L);
        Dynamic<?> result = input.remove("IsPlaying").remove("TickCount").remove("RecordStartTick");
        if (ticksSinceSongStarted > 0) {
            return result.set(JukeboxBlockEntity.TICKS_SINCE_SONG_STARTED_TAG_ID, input.createLong(ticksSinceSongStarted));
        }
        return result;
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixTag);
    }
}
