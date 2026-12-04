package net.minecraft.data.structures;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/data/structures/NbtToSnbt.class */
public class NbtToSnbt implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Iterable<Path> inputFolders;
    private final PackOutput output;

    public NbtToSnbt(final PackOutput output, final Collection<Path> inputFolders) {
        this.inputFolders = inputFolders;
        this.output = output;
    }

    @Override // net.minecraft.data.DataProvider
    public CompletableFuture<?> run(final CachedOutput cache) {
        Path output = this.output.getOutputFolder();
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        for (Path input : this.inputFolders) {
            tasks.add(CompletableFuture.supplyAsync(() -> {
                try {
                    Stream<Path> walk = Files.walk(input, new FileVisitOption[0]);
                    CompletableFuture<Void> allOf = CompletableFuture.allOf((CompletableFuture[]) walk.filter(path -> {
                        return path.toString().endsWith(".nbt");
                    }).map(path2 -> {
                        return CompletableFuture.runAsync(() -> {
                            convertStructure(cache, path2, getName(input, path2), output);
                        }, Util.ioPool());
                    }).toArray(x$0 -> {
                        return new CompletableFuture[x$0];
                    }));
                    if (walk != null) {
                        walk.close();
                    }
                    return allOf;
                } catch (IOException e) {
                    LOGGER.error("Failed to read structure input directory", e);
                    return CompletableFuture.completedFuture(null);
                }
            }, Util.backgroundExecutor().forName("NbtToSnbt")).thenCompose(v -> {
                return v;
            }));
        }
        return CompletableFuture.allOf((CompletableFuture[]) tasks.toArray(x$0 -> {
            return new CompletableFuture[x$0];
        }));
    }

    @Override // net.minecraft.data.DataProvider
    public final String getName() {
        return "NBT -> SNBT";
    }

    private static String getName(final Path root, final Path path) {
        String name = root.relativize(path).toString().replaceAll("\\\\", "/");
        return name.substring(0, name.length() - ".nbt".length());
    }

    public static Path convertStructure(final CachedOutput cache, final Path path, final String name, final Path output) {
        try {
            InputStream rawInput = Files.newInputStream(path, new OpenOption[0]);
            InputStream input = new FastBufferedInputStream(rawInput);
            try {
                Path resultPath = output.resolve(name + ".snbt");
                CompoundTag structure = NbtIo.readCompressed(input, NbtAccounter.unlimitedHeap());
                writeSnbt(cache, resultPath, NbtUtils.structureToSnbt(NbtUtils.addCurrentDataVersion(DataFixTypes.STRUCTURE.updateToCurrentVersion(DataFixers.getDataFixer(), structure, NbtUtils.getDataVersion(structure)))));
                LOGGER.info("Converted {} from NBT to SNBT", name);
                input.close();
                if (rawInput != null) {
                    rawInput.close();
                }
                return resultPath;
            } catch (Throwable th) {
                try {
                    input.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException e) {
            LOGGER.error("Couldn't convert {} from NBT to SNBT at {}", new Object[]{name, path, e});
            return null;
        }
    }

    public static void writeSnbt(final CachedOutput cache, final Path destination, final String text) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        HashingOutputStream hashedBytes = new HashingOutputStream(Hashing.sha1(), bytes);
        hashedBytes.write(text.getBytes(StandardCharsets.UTF_8));
        hashedBytes.write(10);
        cache.writeIfNeeded(destination, bytes.toByteArray(), hashedBytes.hash());
    }
}
