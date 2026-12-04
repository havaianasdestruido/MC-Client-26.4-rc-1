package net.minecraft.util.profiling;

import java.nio.file.Path;
import java.util.List;

/* loaded from: client (1).jar:net/minecraft/util/profiling/ProfileResults.class */
public interface ProfileResults {
    public static final char PATH_SEPARATOR = 30;

    List<ResultField> getTimes(String path);

    boolean saveResults(Path file);

    long getStartTimeNano();

    int getStartTimeTicks();

    long getEndTimeNano();

    int getEndTimeTicks();

    String getProfilerResults();

    default long getNanoDuration() {
        return getEndTimeNano() - getStartTimeNano();
    }

    default int getTickDuration() {
        return getEndTimeTicks() - getStartTimeTicks();
    }

    static String demanglePath(final String path) {
        return path.replace((char) 30, '.');
    }
}
