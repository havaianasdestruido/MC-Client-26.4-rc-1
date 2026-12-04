package net.minecraft.world.level;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;

/* loaded from: client (1).jar:net/minecraft/world/level/LocalMobCapCalculator.class */
public class LocalMobCapCalculator {
    private final Long2ObjectMap<List<ServerPlayer>> playersNearChunk = new Long2ObjectOpenHashMap();
    private final Map<ServerPlayer, MobCounts> playerMobCounts = new HashMap();
    private final ChunkMap chunkMap;

    public LocalMobCapCalculator(final ChunkMap chunkMap) {
        this.chunkMap = chunkMap;
    }

    private List<ServerPlayer> getPlayersNear(final ChunkPos pos) {
        return (List) this.playersNearChunk.computeIfAbsent(pos.pack(), key -> {
            return this.chunkMap.getPlayersCloseForSpawning(pos);
        });
    }

    public void addMob(final ChunkPos pos, final MobCategory category) {
        for (ServerPlayer player : getPlayersNear(pos)) {
            this.playerMobCounts.computeIfAbsent(player, key -> {
                return new MobCounts();
            }).add(category);
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:5:0x0014  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean canSpawn(final net.minecraft.world.entity.MobCategory r4, final net.minecraft.world.level.ChunkPos r5) {
        /*
            r3 = this;
            r0 = r3
            r1 = r5
            java.util.List r0 = r0.getPlayersNear(r1)
            java.util.Iterator r0 = r0.iterator()
            r6 = r0
        Lb:
            r0 = r6
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L42
            r0 = r6
            java.lang.Object r0 = r0.next()
            net.minecraft.server.level.ServerPlayer r0 = (net.minecraft.server.level.ServerPlayer) r0
            r7 = r0
            r0 = r3
            java.util.Map<net.minecraft.server.level.ServerPlayer, net.minecraft.world.level.LocalMobCapCalculator$MobCounts> r0 = r0.playerMobCounts
            r1 = r7
            java.lang.Object r0 = r0.get(r1)
            net.minecraft.world.level.LocalMobCapCalculator$MobCounts r0 = (net.minecraft.world.level.LocalMobCapCalculator.MobCounts) r0
            r8 = r0
            r0 = r8
            if (r0 == 0) goto L3d
            r0 = r8
            r1 = r4
            boolean r0 = r0.canSpawn(r1)
            if (r0 == 0) goto L3f
        L3d:
            r0 = 1
            return r0
        L3f:
            goto Lb
        L42:
            r0 = 0
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.LocalMobCapCalculator.canSpawn(net.minecraft.world.entity.MobCategory, net.minecraft.world.level.ChunkPos):boolean");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/LocalMobCapCalculator$MobCounts.class */
    public static class MobCounts {
        private final Object2IntMap<MobCategory> counts = new Object2IntOpenHashMap(MobCategory.values().length);

        private MobCounts() {
        }

        public void add(final MobCategory category) {
            this.counts.computeInt(category, k, count -> {
                return Integer.valueOf(count == null ? 1 : count.intValue() + 1);
            });
        }

        public boolean canSpawn(final MobCategory category) {
            return this.counts.getOrDefault(category, 0) < category.getMaxInstancesPerChunk();
        }
    }
}
