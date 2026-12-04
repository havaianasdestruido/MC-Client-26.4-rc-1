package net.minecraft.data.structures;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import net.minecraft.DetectedVersion;
import net.minecraft.SharedConstants;
import net.minecraft.data.CachedOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.Bootstrap;

/* loaded from: client (1).jar:net/minecraft/data/structures/SnbtDatafixer.class */
public class SnbtDatafixer {
    public static void main(final String[] args) throws IOException {
        SharedConstants.setVersion(DetectedVersion.BUILT_IN);
        Bootstrap.bootStrap();
        for (String dir : args) {
            updateInDirectory(dir);
        }
    }

    private static void updateInDirectory(final String structureDir) throws IOException {
        Stream<Path> walk = Files.walk(Paths.get(structureDir, new String[0]), new FileVisitOption[0]);
        try {
            walk.filter(path -> {
                return path.toString().endsWith(".snbt");
            }).forEach(path2 -> {
                try {
                    String snbt = Files.readString(path2);
                    CompoundTag readSnbt = NbtUtils.snbtToStructure(snbt);
                    CompoundTag updatedTag = StructureUpdater.update(path2.toString(), readSnbt);
                    NbtToSnbt.writeSnbt(CachedOutput.NO_CACHE, path2, NbtUtils.structureToSnbt(updatedTag));
                } catch (CommandSyntaxException | IOException e) {
                    throw new RuntimeException((Throwable) e);
                }
            });
            if (walk != null) {
                walk.close();
            }
        } catch (Throwable th) {
            if (walk != null) {
                try {
                    walk.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }
}
