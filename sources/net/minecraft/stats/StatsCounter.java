package net.minecraft.stats;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.entity.player.Player;

/* loaded from: client (1).jar:net/minecraft/stats/StatsCounter.class */
public class StatsCounter {
    protected final Object2IntMap<Stat<?>> stats = Object2IntMaps.synchronize(new Object2IntOpenHashMap());

    public StatsCounter() {
        this.stats.defaultReturnValue(0);
    }

    public void increment(final Player player, final Stat<?> stat, final int count) {
        int result = (int) Math.min(getValue(stat) + count, 2147483647L);
        setValue(player, stat, result);
    }

    public void setValue(final Player player, final Stat<?> stat, final int count) {
        this.stats.put(stat, count);
    }

    public <T> int getValue(final StatType<T> type, final T key) {
        if (type.contains(key)) {
            return getValue(type.get(key));
        }
        return 0;
    }

    public int getValue(final Stat<?> stat) {
        return this.stats.getInt(stat);
    }
}
