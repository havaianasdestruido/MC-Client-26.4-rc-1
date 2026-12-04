package net.minecraft.util.profiling.jfr.serialize;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.LongSerializationPolicy;
import com.mojang.datafixers.util.Pair;
import java.time.Duration;
import java.util.DoubleSummaryStatistics;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.jfr.Percentiles;
import net.minecraft.util.profiling.jfr.event.ChunkGenerationEvent;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.util.profiling.jfr.event.ClientFpsEvent;
import net.minecraft.util.profiling.jfr.event.PacketEvent;
import net.minecraft.util.profiling.jfr.event.StructureGenerationEvent;
import net.minecraft.util.profiling.jfr.parse.JfrStatsResult;
import net.minecraft.util.profiling.jfr.stats.ChunkGenStat;
import net.minecraft.util.profiling.jfr.stats.ChunkIdentification;
import net.minecraft.util.profiling.jfr.stats.CpuLoadStat;
import net.minecraft.util.profiling.jfr.stats.FileIOStat;
import net.minecraft.util.profiling.jfr.stats.FpsStat;
import net.minecraft.util.profiling.jfr.stats.GcHeapStat;
import net.minecraft.util.profiling.jfr.stats.IoSummary;
import net.minecraft.util.profiling.jfr.stats.PacketIdentification;
import net.minecraft.util.profiling.jfr.stats.StructureGenStat;
import net.minecraft.util.profiling.jfr.stats.ThreadAllocationStat;
import net.minecraft.util.profiling.jfr.stats.TickTimeStat;
import net.minecraft.util.profiling.jfr.stats.TimedStatSummary;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/serialize/JfrResultJsonSerializer.class */
public class JfrResultJsonSerializer {
    private static final String BYTES_PER_SECOND = "bytesPerSecond";
    private static final String COUNT = "count";
    private static final String DURATION_NANOS_TOTAL = "durationNanosTotal";
    private static final String TOTAL_BYTES = "totalBytes";
    private static final String COUNT_PER_SECOND = "countPerSecond";
    private final Gson gson = new GsonBuilder().setPrettyPrinting().setLongSerializationPolicy(LongSerializationPolicy.DEFAULT).create();

    private static void serializePacketId(final PacketIdentification identifier, final JsonObject output) {
        output.addProperty(PacketEvent.Fields.PROTOCOL_ID, identifier.protocolId());
        output.addProperty(PacketEvent.Fields.PACKET_ID, identifier.packetId());
    }

    private static void serializeChunkId(final ChunkIdentification identifier, final JsonObject output) {
        output.addProperty("level", identifier.level());
        output.addProperty(ChunkRegionIoEvent.Fields.DIMENSION, identifier.dimension());
        output.addProperty("x", Integer.valueOf(identifier.x()));
        output.addProperty("z", Integer.valueOf(identifier.z()));
    }

    public String format(final JfrStatsResult jfrStats) {
        JsonObject root = new JsonObject();
        root.addProperty("startedEpoch", Long.valueOf(jfrStats.recordingStarted().toEpochMilli()));
        root.addProperty("endedEpoch", Long.valueOf(jfrStats.recordingEnded().toEpochMilli()));
        root.addProperty("durationMs", Long.valueOf(jfrStats.recordingDuration().toMillis()));
        Duration worldCreationDuration = jfrStats.worldCreationDuration();
        if (worldCreationDuration != null) {
            root.addProperty("worldGenDurationMs", Long.valueOf(worldCreationDuration.toMillis()));
        }
        root.add("heap", heap(jfrStats.heapSummary()));
        root.add("cpuPercent", cpu(jfrStats.cpuLoadStats()));
        root.add("network", network(jfrStats));
        root.add("fileIO", fileIO(jfrStats));
        root.add(ClientFpsEvent.Fields.FPS, fps(jfrStats.fps()));
        root.add("serverTick", serverTicks(jfrStats.serverTickTimes()));
        root.add("threadAllocation", threadAllocations(jfrStats.threadAllocationSummary()));
        root.add("chunkGen", chunkGen(jfrStats.chunkGenSummary()));
        root.add("structureGen", structureGen(jfrStats.structureGenStats()));
        return this.gson.toJson(root);
    }

    private JsonElement heap(final GcHeapStat.Summary heapSummary) {
        JsonObject json = new JsonObject();
        json.addProperty("allocationRateBytesPerSecond", Double.valueOf(heapSummary.allocationRateBytesPerSecond()));
        json.addProperty("gcCount", Integer.valueOf(heapSummary.totalGCs()));
        json.addProperty("gcOverHeadPercent", Float.valueOf(heapSummary.gcOverHead()));
        json.addProperty("gcTotalDurationMs", Long.valueOf(heapSummary.gcTotalDuration().toMillis()));
        return json;
    }

    private JsonElement structureGen(final List<StructureGenStat> structureGenStats) {
        JsonObject root = new JsonObject();
        Optional<TimedStatSummary<StructureGenStat>> optionalSummary = TimedStatSummary.summary(structureGenStats);
        if (optionalSummary.isEmpty()) {
            return root;
        }
        TimedStatSummary<StructureGenStat> summary = optionalSummary.get();
        JsonArray structureJsonArray = new JsonArray();
        root.add("structure", structureJsonArray);
        ((Map) structureGenStats.stream().collect(Collectors.groupingBy((v0) -> {
            return v0.structureName();
        }))).forEach(structureName, timedStat -> {
            JsonElement jsonElement;
            Optional<TimedStatSummary<StructureGenStat>> optionalStatSummary = TimedStatSummary.summary(timedStat);
            if (optionalStatSummary.isEmpty()) {
                return;
            }
            TimedStatSummary<StructureGenStat> statSummary = optionalStatSummary.get();
            JsonObject structureJson = new JsonObject();
            structureJsonArray.add(structureJson);
            structureJson.addProperty(JigsawBlockEntity.NAME, structureName);
            structureJson.addProperty("count", Integer.valueOf(statSummary.count()));
            structureJson.addProperty(DURATION_NANOS_TOTAL, Long.valueOf(statSummary.totalDuration().toNanos()));
            structureJson.addProperty("durationNanosAvg", Long.valueOf(statSummary.totalDuration().toNanos() / statSummary.count()));
            JsonObject percentiles = (JsonObject) Util.make(new JsonObject(), self -> {
                structureJson.add("durationNanosPercentiles", self);
            });
            statSummary.percentilesNanos().forEach(percentile, v -> {
                percentiles.addProperty("p" + percentile, v);
            });
            Function<StructureGenStat, JsonElement> structureGenStatJsonGenerator = structureGen -> {
                JsonObject result = new JsonObject();
                result.addProperty("durationNanos", Long.valueOf(structureGen.duration().toNanos()));
                result.addProperty("chunkPosX", Integer.valueOf(structureGen.chunkPos().x()));
                result.addProperty("chunkPosZ", Integer.valueOf(structureGen.chunkPos().z()));
                result.addProperty("structureName", structureGen.structureName());
                result.addProperty("level", structureGen.level());
                result.addProperty(StructureGenerationEvent.Fields.SUCCESS, Boolean.valueOf(structureGen.success()));
                return result;
            };
            root.add("fastest", structureGenStatJsonGenerator.apply((StructureGenStat) summary.fastest()));
            root.add("slowest", structureGenStatJsonGenerator.apply((StructureGenStat) summary.slowest()));
            if (summary.secondSlowest() != null) {
                jsonElement = structureGenStatJsonGenerator.apply((StructureGenStat) summary.secondSlowest());
            } else {
                jsonElement = JsonNull.INSTANCE;
            }
            root.add("secondSlowest", jsonElement);
        });
        return root;
    }

    private JsonElement chunkGen(final List<Pair<ChunkStatus, TimedStatSummary<ChunkGenStat>>> chunkGenSummary) {
        JsonElement jsonElement;
        JsonObject json = new JsonObject();
        if (chunkGenSummary.isEmpty()) {
            return json;
        }
        json.addProperty(DURATION_NANOS_TOTAL, Double.valueOf(chunkGenSummary.stream().mapToDouble(it -> {
            return ((TimedStatSummary) it.getSecond()).totalDuration().toNanos();
        }).sum()));
        JsonArray chunkJsonArray = (JsonArray) Util.make(new JsonArray(), self -> {
            json.add("status", self);
        });
        for (Pair<ChunkStatus, TimedStatSummary<ChunkGenStat>> summaryByStatus : chunkGenSummary) {
            TimedStatSummary<ChunkGenStat> chunkStat = (TimedStatSummary) summaryByStatus.getSecond();
            JsonObject jsonObject = new JsonObject();
            Objects.requireNonNull(chunkJsonArray);
            JsonObject chunkStatusJson = (JsonObject) Util.make(jsonObject, (v1) -> {
                r1.add(v1);
            });
            chunkStatusJson.addProperty(StructureTemplate.BLOCK_TAG_STATE, ((ChunkStatus) summaryByStatus.getFirst()).toString());
            chunkStatusJson.addProperty("count", Integer.valueOf(chunkStat.count()));
            chunkStatusJson.addProperty(DURATION_NANOS_TOTAL, Long.valueOf(chunkStat.totalDuration().toNanos()));
            chunkStatusJson.addProperty("durationNanosAvg", Long.valueOf(chunkStat.totalDuration().toNanos() / chunkStat.count()));
            JsonObject percentiles = (JsonObject) Util.make(new JsonObject(), self2 -> {
                chunkStatusJson.add("durationNanosPercentiles", self2);
            });
            chunkStat.percentilesNanos().forEach(percentile, value -> {
                percentiles.addProperty("p" + percentile, value);
            });
            Function<ChunkGenStat, JsonElement> chunkGenStatJsonGenerator = chunk -> {
                JsonObject chunkGenStatJson = new JsonObject();
                chunkGenStatJson.addProperty("durationNanos", Long.valueOf(chunk.duration().toNanos()));
                chunkGenStatJson.addProperty("level", chunk.level());
                chunkGenStatJson.addProperty("chunkPosX", Integer.valueOf(chunk.chunkPos().x()));
                chunkGenStatJson.addProperty("chunkPosZ", Integer.valueOf(chunk.chunkPos().z()));
                chunkGenStatJson.addProperty(ChunkGenerationEvent.Fields.WORLD_POS_X, Integer.valueOf(chunk.worldPos().x()));
                chunkGenStatJson.addProperty(ChunkGenerationEvent.Fields.WORLD_POS_Z, Integer.valueOf(chunk.worldPos().z()));
                return chunkGenStatJson;
            };
            chunkStatusJson.add("fastest", chunkGenStatJsonGenerator.apply(chunkStat.fastest()));
            chunkStatusJson.add("slowest", chunkGenStatJsonGenerator.apply(chunkStat.slowest()));
            if (chunkStat.secondSlowest() != null) {
                jsonElement = chunkGenStatJsonGenerator.apply(chunkStat.secondSlowest());
            } else {
                jsonElement = JsonNull.INSTANCE;
            }
            chunkStatusJson.add("secondSlowest", jsonElement);
        }
        return json;
    }

    private JsonElement threadAllocations(final ThreadAllocationStat.Summary threadAllocationSummary) {
        JsonArray threads = new JsonArray();
        threadAllocationSummary.allocationsPerSecondByThread().forEach(threadName, bytesPerSecond -> {
            threads.add((JsonElement) Util.make(new JsonObject(), json -> {
                json.addProperty("thread", threadName);
                json.addProperty(BYTES_PER_SECOND, bytesPerSecond);
            }));
        });
        return threads;
    }

    private JsonElement serverTicks(final List<TickTimeStat> tickTimeStats) {
        if (tickTimeStats.isEmpty()) {
            return JsonNull.INSTANCE;
        }
        JsonObject json = new JsonObject();
        double[] tickTimesMs = tickTimeStats.stream().mapToDouble(tickTimeStat -> {
            return tickTimeStat.currentAverage().toNanos() / 1000000.0d;
        }).toArray();
        DoubleSummaryStatistics summary = DoubleStream.of(tickTimesMs).summaryStatistics();
        json.addProperty("minMs", Double.valueOf(summary.getMin()));
        json.addProperty("averageMs", Double.valueOf(summary.getAverage()));
        json.addProperty("maxMs", Double.valueOf(summary.getMax()));
        Map<Integer, Double> percentiles = Percentiles.evaluate(tickTimesMs);
        percentiles.forEach(percentile, value -> {
            json.addProperty("p" + percentile, value);
        });
        return json;
    }

    private JsonElement fps(final List<FpsStat> fpsStats) {
        if (fpsStats.isEmpty()) {
            return JsonNull.INSTANCE;
        }
        JsonObject json = new JsonObject();
        int[] fps = fpsStats.stream().mapToInt((v0) -> {
            return v0.fps();
        }).toArray();
        IntSummaryStatistics summary = IntStream.of(fps).summaryStatistics();
        json.addProperty("minFps", Integer.valueOf(summary.getMin()));
        json.addProperty("averageFps", Double.valueOf(summary.getAverage()));
        json.addProperty("maxFps", Integer.valueOf(summary.getMax()));
        Map<Integer, Double> percentiles = Percentiles.evaluate(fps);
        percentiles.forEach(percentile, value -> {
            json.addProperty("p" + percentile, value);
        });
        return json;
    }

    private JsonElement fileIO(final JfrStatsResult jfrStats) {
        JsonObject json = new JsonObject();
        json.add("write", fileIoSummary(jfrStats.fileWrites()));
        json.add("read", fileIoSummary(jfrStats.fileReads()));
        json.add("chunksRead", ioSummary(jfrStats.readChunks(), JfrResultJsonSerializer::serializeChunkId));
        json.add("chunksWritten", ioSummary(jfrStats.writtenChunks(), JfrResultJsonSerializer::serializeChunkId));
        return json;
    }

    private JsonElement fileIoSummary(final FileIOStat.Summary io) {
        JsonObject json = new JsonObject();
        json.addProperty(TOTAL_BYTES, Long.valueOf(io.totalBytes()));
        json.addProperty("count", Long.valueOf(io.counts()));
        json.addProperty(BYTES_PER_SECOND, Double.valueOf(io.bytesPerSecond()));
        json.addProperty(COUNT_PER_SECOND, Double.valueOf(io.countsPerSecond()));
        JsonArray topContributors = new JsonArray();
        json.add("topContributors", topContributors);
        io.topTenContributorsByTotalBytes().forEach(contributor -> {
            JsonObject contributorJson = new JsonObject();
            topContributors.add(contributorJson);
            contributorJson.addProperty("path", (String) contributor.getFirst());
            contributorJson.addProperty(TOTAL_BYTES, (Number) contributor.getSecond());
        });
        return json;
    }

    private JsonElement network(final JfrStatsResult jfrStats) {
        JsonObject json = new JsonObject();
        json.add("sent", ioSummary(jfrStats.sentPacketsSummary(), JfrResultJsonSerializer::serializePacketId));
        json.add("received", ioSummary(jfrStats.receivedPacketsSummary(), JfrResultJsonSerializer::serializePacketId));
        return json;
    }

    private <T> JsonElement ioSummary(final IoSummary<T> summary, final BiConsumer<T, JsonObject> elementWriter) {
        JsonObject json = new JsonObject();
        json.addProperty(TOTAL_BYTES, Long.valueOf(summary.getTotalSize()));
        json.addProperty("count", Long.valueOf(summary.getTotalCount()));
        json.addProperty(BYTES_PER_SECOND, Double.valueOf(summary.getSizePerSecond()));
        json.addProperty(COUNT_PER_SECOND, Double.valueOf(summary.getCountsPerSecond()));
        JsonArray topContributors = new JsonArray();
        json.add("topContributors", topContributors);
        summary.largestSizeContributors().forEach(contributor -> {
            JsonObject contributorJson = new JsonObject();
            topContributors.add(contributorJson);
            Object first = contributor.getFirst();
            IoSummary.CountAndSize countAndSize = (IoSummary.CountAndSize) contributor.getSecond();
            elementWriter.accept(first, contributorJson);
            contributorJson.addProperty(TOTAL_BYTES, Long.valueOf(countAndSize.totalSize()));
            contributorJson.addProperty("count", Long.valueOf(countAndSize.totalCount()));
            contributorJson.addProperty("averageSize", Float.valueOf(countAndSize.averageSize()));
        });
        return json;
    }

    private JsonElement cpu(final List<CpuLoadStat> cpuStats) {
        JsonObject json = new JsonObject();
        BiFunction<List<CpuLoadStat>, ToDoubleFunction<CpuLoadStat>, JsonObject> transformer = cpuLoadStats, extractor -> {
            JsonObject jsonGroup = new JsonObject();
            DoubleSummaryStatistics stats = cpuLoadStats.stream().mapToDouble(extractor).summaryStatistics();
            jsonGroup.addProperty("min", Double.valueOf(stats.getMin()));
            jsonGroup.addProperty("average", Double.valueOf(stats.getAverage()));
            jsonGroup.addProperty("max", Double.valueOf(stats.getMax()));
            return jsonGroup;
        };
        json.add("jvm", (JsonElement) transformer.apply(cpuStats, (v0) -> {
            return v0.jvm();
        }));
        json.add("userJvm", (JsonElement) transformer.apply(cpuStats, (v0) -> {
            return v0.userJvm();
        }));
        json.add("system", (JsonElement) transformer.apply(cpuStats, (v0) -> {
            return v0.system();
        }));
        return json;
    }
}
