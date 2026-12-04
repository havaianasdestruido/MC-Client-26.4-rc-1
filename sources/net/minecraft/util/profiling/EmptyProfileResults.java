package net.minecraft.util.profiling;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/profiling/EmptyProfileResults.class */
public class EmptyProfileResults implements ProfileResults {
    public static final EmptyProfileResults EMPTY = new EmptyProfileResults();

    private EmptyProfileResults() {
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public List<ResultField> getTimes(final String path) {
        return Collections.emptyList();
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public boolean saveResults(final Path file) {
        return false;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public long getStartTimeNano() {
        return 0L;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public int getStartTimeTicks() {
        return 0;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public long getEndTimeNano() {
        return 0L;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public int getEndTimeTicks() {
        return 0;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public String getProfilerResults() {
        return LocalTime.ROOT_LOCALE;
    }
}
