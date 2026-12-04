package net.minecraft.util.profiling.jfr.parse;

import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import net.minecraft.util.profiling.jfr.event.ChunkGenerationEvent;
import net.minecraft.util.profiling.jfr.event.ChunkRegionReadEvent;
import net.minecraft.util.profiling.jfr.event.ChunkRegionWriteEvent;
import net.minecraft.util.profiling.jfr.event.ClientFpsEvent;
import net.minecraft.util.profiling.jfr.event.PacketReceivedEvent;
import net.minecraft.util.profiling.jfr.event.PacketSentEvent;
import net.minecraft.util.profiling.jfr.event.ServerTickTimeEvent;
import net.minecraft.util.profiling.jfr.event.StructureGenerationEvent;
import net.minecraft.util.profiling.jfr.event.WorldLoadFinishedEvent;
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

/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/parse/JfrStatsParser.class */
public class JfrStatsParser {
    private int garbageCollections;
    private Instant recordingStarted = Instant.EPOCH;
    private Instant recordingEnded = Instant.EPOCH;
    private final List<ChunkGenStat> chunkGenStats = new ArrayList();
    private final List<StructureGenStat> structureGenStats = new ArrayList();
    private final List<CpuLoadStat> cpuLoadStat = new ArrayList();
    private final Map<PacketIdentification, MutableCountAndSize> receivedPackets = new HashMap();
    private final Map<PacketIdentification, MutableCountAndSize> sentPackets = new HashMap();
    private final Map<ChunkIdentification, MutableCountAndSize> readChunks = new HashMap();
    private final Map<ChunkIdentification, MutableCountAndSize> writtenChunks = new HashMap();
    private final List<FileIOStat> fileWrites = new ArrayList();
    private final List<FileIOStat> fileReads = new ArrayList();
    private Duration gcTotalDuration = Duration.ZERO;
    private final List<GcHeapStat> gcHeapStats = new ArrayList();
    private final List<ThreadAllocationStat> threadAllocationStats = new ArrayList();
    private final List<FpsStat> fps = new ArrayList();
    private final List<TickTimeStat> serverTickTimes = new ArrayList();
    private Duration worldCreationDuration = null;

    private JfrStatsParser(final Stream<RecordedEvent> events) {
        capture(events);
    }

    public static JfrStatsResult parse(final Path path) {
        try {
            final RecordingFile recordingFile = new RecordingFile(path);
            Iterator<RecordedEvent> iterator = new Iterator<RecordedEvent>() { // from class: net.minecraft.util.profiling.jfr.parse.JfrStatsParser.1
                @Override // java.util.Iterator
                public boolean hasNext() {
                    return recordingFile.hasMoreEvents();
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // java.util.Iterator
                public RecordedEvent next() {
                    if (!hasNext()) {
                        throw new NoSuchElementException();
                    }
                    try {
                        return recordingFile.readEvent();
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
            };
            Stream<RecordedEvent> events = StreamSupport.stream(Spliterators.spliteratorUnknownSize(iterator, 1297), false);
            JfrStatsResult results = new JfrStatsParser(events).results();
            recordingFile.close();
            return results;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private JfrStatsResult results() {
        Duration recordingDuration = Duration.between(this.recordingStarted, this.recordingEnded);
        return new JfrStatsResult(this.recordingStarted, this.recordingEnded, recordingDuration, this.worldCreationDuration, this.fps, this.serverTickTimes, this.cpuLoadStat, GcHeapStat.summary(recordingDuration, this.gcHeapStats, this.gcTotalDuration, this.garbageCollections), ThreadAllocationStat.summary(this.threadAllocationStats), collectIoStats(recordingDuration, this.receivedPackets), collectIoStats(recordingDuration, this.sentPackets), collectIoStats(recordingDuration, this.writtenChunks), collectIoStats(recordingDuration, this.readChunks), FileIOStat.summary(recordingDuration, this.fileWrites), FileIOStat.summary(recordingDuration, this.fileReads), this.chunkGenStats, this.structureGenStats);
    }

    private void capture(final Stream<RecordedEvent> events) {
        events.forEach(event -> {
            if (event.getEndTime().isAfter(this.recordingEnded) || this.recordingEnded.equals(Instant.EPOCH)) {
                this.recordingEnded = event.getEndTime();
            }
            if (event.getStartTime().isBefore(this.recordingStarted) || this.recordingStarted.equals(Instant.EPOCH)) {
                this.recordingStarted = event.getStartTime();
            }
            String s0$ = event.getEventType().getName();
            int tmp1$ = -1;
            switch (s0$.hashCode()) {
                case -1839589802:
                    if (s0$.equals("jdk.GarbageCollection")) {
                        tmp1$ = 14;
                        break;
                    }
                    break;
                case -1477302047:
                    if (s0$.equals("jdk.GCHeapSummary")) {
                        tmp1$ = 10;
                        break;
                    }
                    break;
                case -1402114806:
                    if (s0$.equals(StructureGenerationEvent.EVENT_NAME)) {
                        tmp1$ = 1;
                        break;
                    }
                    break;
                case -1062263542:
                    if (s0$.equals("jdk.ThreadAllocationStatistics")) {
                        tmp1$ = 9;
                        break;
                    }
                    break;
                case -996376789:
                    if (s0$.equals(WorldLoadFinishedEvent.EVENT_NAME)) {
                        tmp1$ = 2;
                        break;
                    }
                    break;
                case -975336810:
                    if (s0$.equals(ChunkRegionReadEvent.EVENT_NAME)) {
                        tmp1$ = 7;
                        break;
                    }
                    break;
                case -561696959:
                    if (s0$.equals(PacketSentEvent.NAME)) {
                        tmp1$ = 6;
                        break;
                    }
                    break;
                case -425698066:
                    if (s0$.equals(ServerTickTimeEvent.EVENT_NAME)) {
                        tmp1$ = 4;
                        break;
                    }
                    break;
                case -270233553:
                    if (s0$.equals("jdk.FileRead")) {
                        tmp1$ = 13;
                        break;
                    }
                    break;
                case -165656865:
                    if (s0$.equals(ChunkRegionWriteEvent.EVENT_NAME)) {
                        tmp1$ = 8;
                        break;
                    }
                    break;
                case 12419581:
                    if (s0$.equals(ClientFpsEvent.EVENT_NAME)) {
                        tmp1$ = 3;
                        break;
                    }
                    break;
                case 217707622:
                    if (s0$.equals("jdk.FileWrite")) {
                        tmp1$ = 12;
                        break;
                    }
                    break;
                case 470410257:
                    if (s0$.equals("jdk.CPULoad")) {
                        tmp1$ = 11;
                        break;
                    }
                    break;
                case 849431818:
                    if (s0$.equals(PacketReceivedEvent.NAME)) {
                        tmp1$ = 5;
                        break;
                    }
                    break;
                case 1320933636:
                    if (s0$.equals(ChunkGenerationEvent.EVENT_NAME)) {
                        tmp1$ = 0;
                        break;
                    }
                    break;
            }
            switch (tmp1$) {
                case 0:
                    this.chunkGenStats.add(ChunkGenStat.from(event));
                    return;
                case 1:
                    this.structureGenStats.add(StructureGenStat.from(event));
                    return;
                case 2:
                    this.worldCreationDuration = event.getDuration();
                    return;
                case 3:
                    this.fps.add(FpsStat.from(event, ClientFpsEvent.Fields.FPS));
                    return;
                case 4:
                    this.serverTickTimes.add(TickTimeStat.from(event));
                    return;
                case 5:
                    incrementPacket(event, event.getInt("bytes"), this.receivedPackets);
                    return;
                case 6:
                    incrementPacket(event, event.getInt("bytes"), this.sentPackets);
                    return;
                case 7:
                    incrementChunk(event, event.getInt("bytes"), this.readChunks);
                    return;
                case 8:
                    incrementChunk(event, event.getInt("bytes"), this.writtenChunks);
                    return;
                case 9:
                    this.threadAllocationStats.add(ThreadAllocationStat.from(event));
                    return;
                case 10:
                    this.gcHeapStats.add(GcHeapStat.from(event));
                    return;
                case 11:
                    this.cpuLoadStat.add(CpuLoadStat.from(event));
                    return;
                case 12:
                    appendFileIO(event, this.fileWrites, "bytesWritten");
                    return;
                case 13:
                    appendFileIO(event, this.fileReads, "bytesRead");
                    return;
                case 14:
                    this.garbageCollections++;
                    this.gcTotalDuration = this.gcTotalDuration.plus(event.getDuration());
                    return;
                default:
                    return;
            }
        });
    }

    private void incrementPacket(final RecordedEvent event, final int packetSize, final Map<PacketIdentification, MutableCountAndSize> packets) {
        packets.computeIfAbsent(PacketIdentification.from(event), ignored -> {
            return new MutableCountAndSize();
        }).increment(packetSize);
    }

    private void incrementChunk(final RecordedEvent event, final int chunkSize, final Map<ChunkIdentification, MutableCountAndSize> packets) {
        packets.computeIfAbsent(ChunkIdentification.from(event), ignored -> {
            return new MutableCountAndSize();
        }).increment(chunkSize);
    }

    private void appendFileIO(final RecordedEvent event, final List<FileIOStat> stats, final String sizeField) {
        stats.add(new FileIOStat(event.getDuration(), event.getString("path"), event.getLong(sizeField)));
    }

    private static <T> IoSummary<T> collectIoStats(final Duration recordingDuration, final Map<T, MutableCountAndSize> packetStats) {
        List<Pair<T, IoSummary.CountAndSize>> summaryStats = packetStats.entrySet().stream().map(e -> {
            return Pair.of(e.getKey(), ((MutableCountAndSize) e.getValue()).toCountAndSize());
        }).toList();
        return new IoSummary<>(recordingDuration, summaryStats);
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/parse/JfrStatsParser$MutableCountAndSize.class */
    public static final class MutableCountAndSize {
        private long count;
        private long totalSize;

        public void increment(final int bytes) {
            this.totalSize += bytes;
            this.count++;
        }

        public IoSummary.CountAndSize toCountAndSize() {
            return new IoSummary.CountAndSize(this.count, this.totalSize);
        }
    }
}
