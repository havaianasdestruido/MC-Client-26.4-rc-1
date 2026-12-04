package net.minecraft.util.profiling;

import it.unimi.dsi.fastutil.objects.Object2LongMap;

/* loaded from: client (1).jar:net/minecraft/util/profiling/ProfilerPathEntry.class */
public interface ProfilerPathEntry {
    long getDuration();

    long getMaxDuration();

    long getCount();

    Object2LongMap<String> getCounters();
}
