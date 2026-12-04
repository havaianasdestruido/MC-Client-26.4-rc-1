package net.minecraft.data;

import com.google.common.hash.HashCode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import net.minecraft.util.FileUtil;

/* loaded from: client (1).jar:net/minecraft/data/CachedOutput.class */
public interface CachedOutput {
    public static final CachedOutput NO_CACHE = path, input, hash -> {
        FileUtil.createDirectoriesSafe(path.getParent());
        Files.write(path, input, new OpenOption[0]);
    };

    void writeIfNeeded(Path path, byte[] input, HashCode hash) throws IOException;
}
