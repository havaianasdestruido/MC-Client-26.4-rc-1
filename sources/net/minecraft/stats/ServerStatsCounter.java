package net.minecraft.stats;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FileUtil;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.SavedDataStorage;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/stats/ServerStatsCounter.class */
public class ServerStatsCounter extends StatsCounter {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Codec<Map<Stat<?>, Integer>> STATS_CODEC = Codec.dispatchedMap(BuiltInRegistries.STAT_TYPE.byNameCodec(), Util.memoize(ServerStatsCounter::createTypedStatsCodec)).xmap(groupedStats -> {
        Map<Stat<?>, Integer> stats = new HashMap<>();
        groupedStats.forEach(type, values -> {
            stats.putAll(values);
        });
        return stats;
    }, map -> {
        return (Map) map.entrySet().stream().collect(Collectors.groupingBy(entry -> {
            return ((Stat) entry.getKey()).getType();
        }, Util.toMap()));
    });
    private final Path file;
    private final Set<Stat<?>> dirty = new HashSet();

    private static <T> Codec<Map<Stat<?>, Integer>> createTypedStatsCodec(final StatType<T> type) {
        Codec<T> valueCodec = type.getRegistry().byNameCodec();
        Objects.requireNonNull(type);
        Codec<Stat<?>> statCodec = valueCodec.flatComapMap(this::get, stat -> {
            if (stat.getType() == type) {
                return DataResult.success(stat.getValue());
            }
            return DataResult.error(() -> {
                return "Expected type " + String.valueOf(type) + ", but got " + String.valueOf(stat.getType());
            });
        });
        return Codec.unboundedMap(statCodec, Codec.INT);
    }

    public ServerStatsCounter(final MinecraftServer server, final Path file) {
        this.file = file;
        if (Files.isRegularFile(file, new LinkOption[0])) {
            try {
                Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8);
                try {
                    JsonElement element = StrictJsonParser.parse(reader);
                    parse(server.getFixerUpper(), element);
                    if (reader != null) {
                        reader.close();
                    }
                } catch (Throwable th) {
                    if (reader != null) {
                        try {
                            reader.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (JsonParseException e) {
                LOGGER.error("Couldn't parse statistics file {}", file, e);
            } catch (IOException e2) {
                LOGGER.error("Couldn't read statistics file {}", file, e2);
            }
        }
    }

    public void save() {
        try {
            FileUtil.createDirectoriesSafe(this.file.getParent());
            Writer writer = Files.newBufferedWriter(this.file, StandardCharsets.UTF_8, new OpenOption[0]);
            GSON.toJson(toJson(), GSON.newJsonWriter(writer));
            if (writer != null) {
                writer.close();
            }
        } catch (IOException | JsonIOException e) {
            LOGGER.error("Couldn't save stats to {}", this.file, e);
        }
    }

    @Override // net.minecraft.stats.StatsCounter
    public void setValue(final Player player, final Stat<?> stat, final int count) {
        super.setValue(player, stat, count);
        this.dirty.add(stat);
    }

    public void parse(final DataFixer fixerUpper, final JsonElement element) {
        Dynamic<JsonElement> data = new Dynamic<>(JsonOps.INSTANCE, element);
        this.stats.putAll((Map) STATS_CODEC.parse(DataFixTypes.STATS.updateToCurrentVersion(fixerUpper, data, NbtUtils.getDataVersion((Dynamic<?>) data, (int) SavedDataStorage.LEGACY_DATA_VERSION)).get("stats").orElseEmptyMap()).resultOrPartial(error -> {
            LOGGER.error("Failed to parse statistics for {}: {}", this.file, error);
        }).orElse(Map.of()));
    }

    protected JsonElement toJson() {
        JsonObject result = new JsonObject();
        result.add("stats", (JsonElement) STATS_CODEC.encodeStart(JsonOps.INSTANCE, this.stats).getOrThrow());
        result.addProperty(SharedConstants.DATA_VERSION_TAG, Integer.valueOf(SharedConstants.getCurrentVersion().dataVersion().version()));
        return result;
    }

    public void markAllDirty() {
        this.dirty.addAll(this.stats.keySet());
    }

    public void sendStats(final ServerPlayer player) {
        Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
        for (Stat<?> stat : this.dirty) {
            object2IntOpenHashMap.put(stat, getValue(stat));
        }
        this.dirty.clear();
        player.connection.send(new ClientboundAwardStatsPacket(object2IntOpenHashMap));
    }
}
