package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/PoiTypeRenameFix.class */
public class PoiTypeRenameFix extends AbstractPoiSectionFix {
    private final Function<String, String> renamer;

    public PoiTypeRenameFix(final Schema outputSchema, final String name, final Function<String, String> renamer) {
        super(outputSchema, name);
        this.renamer = renamer;
    }

    @Override // net.minecraft.util.datafix.fixes.AbstractPoiSectionFix
    protected <T> Stream<Dynamic<T>> processRecords(final Stream<Dynamic<T>> stream) {
        return (Stream<Dynamic<T>>) stream.map(element -> {
            return element.update(ChunkRegionIoEvent.Fields.TYPE, type -> {
                DataResult map = type.asString().map(this.renamer);
                Objects.requireNonNull(type);
                return (Dynamic) DataFixUtils.orElse(map.map(this::createString).result(), type);
            });
        });
    }
}
