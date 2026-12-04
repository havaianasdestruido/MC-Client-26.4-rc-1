package net.minecraft.world.level.storage;

import com.google.common.collect.Iterables;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.util.FileUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/SavedDataStorage.class */
public class SavedDataStorage implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int LEGACY_DATA_VERSION = 1343;
    private final DataFixer fixerUpper;
    private final HolderGetter.Provider registries;
    private final Path dataFolder;
    private boolean closed;
    private final Map<SavedDataType<?>, Optional<SavedData>> cache = new HashMap();
    private CompletableFuture<?> pendingWriteFuture = CompletableFuture.completedFuture(null);

    public SavedDataStorage(final Path dataFolder, final DataFixer fixerUpper, final HolderGetter.Provider registries) {
        this.fixerUpper = fixerUpper;
        this.dataFolder = dataFolder;
        this.registries = registries;
    }

    private Path getDataFile(final Identifier id) {
        Path path = id.withSuffix(".dat").resolveAgainst(this.dataFolder);
        if (!path.toAbsolutePath().startsWith(this.dataFolder.toAbsolutePath())) {
            throw new IllegalArgumentException("SavedDataStorage attempted file access outside of data directory: {}" + String.valueOf(path));
        }
        return path;
    }

    public <T extends SavedData> T computeIfAbsent(final SavedDataType<T> type) {
        T data = (T) get(type);
        if (data != null) {
            return data;
        }
        T newData = type.constructor().get();
        set(type, newData);
        return newData;
    }

    public <T extends SavedData> T get(final SavedDataType<T> type) {
        Optional<SavedData> data = this.cache.get(type);
        if (data == null) {
            data = Optional.ofNullable(readSavedData(type));
            this.cache.put(type, data);
        }
        return (T) data.orElse(null);
    }

    private <T extends SavedData> T readSavedData(final SavedDataType<T> type) {
        try {
            Path file = getDataFile(type.id());
            if (Files.exists(file, new LinkOption[0])) {
                CompoundTag tag = readTagFromDisk(file, type.dataFixType(), SharedConstants.getCurrentVersion().dataVersion().version());
                RegistryOps<Tag> ops = this.registries.createSerializationContext(NbtOps.INSTANCE);
                return (T) type.codec().parse(ops, tag.get("data")).resultOrPartial(error -> {
                    LOGGER.error("Failed to parse saved data for '{}': {}", type, error);
                }).orElse(null);
            }
            return null;
        } catch (Exception e) {
            LOGGER.error("Error loading saved data: {}", type, e);
            return null;
        }
    }

    public <T extends SavedData> void set(final SavedDataType<T> type, final T data) {
        this.cache.put(type, Optional.of(data));
        data.setDirty();
    }

    public CompoundTag readTagFromDisk(final Path dataFile, final DataFixTypes type, final int newVersion) throws IOException {
        CompoundTag tag;
        InputStream in = Files.newInputStream(dataFile, new OpenOption[0]);
        try {
            PushbackInputStream inputStream = new PushbackInputStream(new FastBufferedInputStream(in), 2);
            if (isGzip(inputStream)) {
                tag = NbtIo.readCompressed(inputStream, NbtAccounter.unlimitedHeap());
            } else {
                DataInputStream dis = new DataInputStream(inputStream);
                try {
                    tag = NbtIo.read(dis);
                    dis.close();
                } catch (Throwable th) {
                    try {
                        dis.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            }
            int version = NbtUtils.getDataVersion(tag, (int) LEGACY_DATA_VERSION);
            CompoundTag update = type.update(this.fixerUpper, tag, version, newVersion);
            inputStream.close();
            if (in != null) {
                in.close();
            }
            return update;
        } catch (Throwable th3) {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
    }

    private boolean isGzip(final PushbackInputStream inputStream) throws IOException {
        byte[] header = new byte[2];
        boolean gzip = false;
        int read = inputStream.read(header, 0, 2);
        if (read == 2) {
            int fullHeader = ((header[1] & 255) << 8) | (header[0] & 255);
            if (fullHeader == 35615) {
                gzip = true;
            }
        }
        if (read != 0) {
            inputStream.unread(header, 0, read);
        }
        return gzip;
    }

    public CompletableFuture<?> scheduleSave() {
        if (this.closed) {
            throw new IllegalStateException("Trying to schedule save when SavedDataStorage is already closed");
        }
        Map<SavedDataType<?>, CompoundTag> tagsToSave = collectDirtyTagsToSave();
        if (tagsToSave.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        int threads = Util.maxAllowedExecutorThreads();
        int taskCount = tagsToSave.size();
        if (taskCount > threads) {
            this.pendingWriteFuture = this.pendingWriteFuture.thenCompose(ignored -> {
                List<CompletableFuture<?>> tasks = new ArrayList<>(threads);
                int bucketSize = Mth.positiveCeilDiv(taskCount, threads);
                for (List<Map.Entry<SavedDataType<?>, CompoundTag>> entries : Iterables.partition(tagsToSave.entrySet(), bucketSize)) {
                    tasks.add(CompletableFuture.runAsync(() -> {
                        Iterator i$ = entries.iterator();
                        while (i$.hasNext()) {
                            Map.Entry<SavedDataType<?>, CompoundTag> entry = (Map.Entry) i$.next();
                            tryWrite(entry.getKey(), entry.getValue());
                        }
                    }, Util.ioPool()));
                }
                return CompletableFuture.allOf((CompletableFuture[]) tasks.toArray(x$0 -> {
                    return new CompletableFuture[x$0];
                }));
            });
        } else {
            this.pendingWriteFuture = this.pendingWriteFuture.thenCompose(ignored2 -> {
                return CompletableFuture.allOf((CompletableFuture[]) tagsToSave.entrySet().stream().map(entry -> {
                    return CompletableFuture.runAsync(() -> {
                        tryWrite((SavedDataType) entry.getKey(), (CompoundTag) entry.getValue());
                    }, Util.ioPool());
                }).toArray(x$0 -> {
                    return new CompletableFuture[x$0];
                }));
            });
        }
        return this.pendingWriteFuture;
    }

    private Map<SavedDataType<?>, CompoundTag> collectDirtyTagsToSave() {
        Object2ObjectArrayMap object2ObjectArrayMap = new Object2ObjectArrayMap();
        RegistryOps<Tag> ops = this.registries.createSerializationContext(NbtOps.INSTANCE);
        this.cache.forEach(type, optional -> {
            optional.filter((v0) -> {
                return v0.isDirty();
            }).ifPresent(data -> {
                object2ObjectArrayMap.put(type, encodeUnchecked(type, data, ops));
                data.setDirty(false);
            });
        });
        return object2ObjectArrayMap;
    }

    private <T extends SavedData> CompoundTag encodeUnchecked(final SavedDataType<T> type, final SavedData data, final RegistryOps<Tag> ops) {
        Codec<T> codec = type.codec();
        CompoundTag tag = new CompoundTag();
        tag.put("data", (Tag) codec.encodeStart(ops, data).getOrThrow());
        NbtUtils.addCurrentDataVersion(tag);
        return tag;
    }

    private void tryWrite(final SavedDataType<?> type, final CompoundTag tag) {
        Path path = getDataFile(type.id());
        try {
            FileUtil.createDirectoriesSafe(path.getParent());
            NbtIo.writeCompressed(tag, path);
        } catch (IOException e) {
            LOGGER.error("Could not save data to {}", path.getFileName(), e);
        }
    }

    public void saveAndJoin() {
        scheduleSave().join();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        if (this.closed) {
            throw new IllegalStateException("Trying to close SavedDataStorage when it is already closed");
        }
        saveAndJoin();
        this.closed = true;
    }
}
