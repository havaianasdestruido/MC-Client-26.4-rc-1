package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LodestoneCompassComponentFix.class */
public class LodestoneCompassComponentFix extends DataComponentRemainderFix {
    public LodestoneCompassComponentFix(final Schema outputSchema) {
        super(outputSchema, "LodestoneCompassComponentFix", "minecraft:lodestone_target", "minecraft:lodestone_tracker");
    }

    @Override // net.minecraft.util.datafix.fixes.DataComponentRemainderFix
    protected <T> Dynamic<T> fixComponent(Dynamic<T> input) {
        Optional<Dynamic<T>> pos = input.get("pos").result();
        Optional<Dynamic<T>> dimension = input.get(ChunkRegionIoEvent.Fields.DIMENSION).result();
        Dynamic<T> input2 = input.remove("pos").remove(ChunkRegionIoEvent.Fields.DIMENSION);
        if (pos.isPresent() && dimension.isPresent()) {
            input2 = input2.set(JigsawBlockEntity.TARGET, input2.emptyMap().set("pos", pos.get()).set(ChunkRegionIoEvent.Fields.DIMENSION, dimension.get()));
        }
        return input2;
    }
}
