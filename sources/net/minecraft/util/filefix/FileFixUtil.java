package net.minecraft.util.filefix;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.util.FileUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/filefix/FileFixUtil.class */
public class FileFixUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String NAMESPACE_PATTERN = "([a-z0-9_.-]+)";

    public static void moveFile(final Path baseDirectory, final String from, final String to) throws IOException {
        Path fromAbsolute = baseDirectory.resolve(from);
        if (!Files.exists(fromAbsolute, new LinkOption[0])) {
            return;
        }
        Path toAbsolute = baseDirectory.resolve(to);
        if (Files.exists(toAbsolute, new LinkOption[0])) {
            throw new FileAlreadyExistsException(String.format(Locale.ROOT, "Cannot move file from %s to %s: Target already exists", from, to));
        }
        FileUtil.createDirectoriesSafe(toAbsolute.getParent());
        Files.move(fromAbsolute, toAbsolute, StandardCopyOption.COPY_ATTRIBUTES);
    }

    public static void deleteFileOrEmptyDirectory(final Path baseDirectory, final String file) throws IOException {
        Path toDelete = baseDirectory.resolve(file);
        if (!Files.exists(toDelete, new LinkOption[0])) {
            return;
        }
        if (Files.isDirectory(toDelete, new LinkOption[0])) {
            try {
                Stream<Path> paths = Files.list(toDelete);
                List<Path> files = paths.toList();
                if (files.size() == 1 && ((Path) files.getFirst()).getFileName().toString().equals(".DS_Store")) {
                    LOGGER.debug("Attempting to delete DS_Store at '{}'", toDelete);
                    if (!Files.deleteIfExists((Path) files.getFirst())) {
                        LOGGER.warn("Failed to delete file '{}' at '{}'", files.getFirst(), toDelete);
                    }
                }
                if (paths != null) {
                    paths.close();
                }
                Stream<Path> paths2 = Files.list(toDelete);
                List<Path> files2 = paths2.toList();
                if (paths2 != null) {
                    paths2.close();
                }
                if (!files2.isEmpty()) {
                    LOGGER.warn("Failed to delete directory '{}', as it's not empty. Content: {}", toDelete, files2);
                    return;
                }
            } catch (IOException e) {
                LOGGER.warn("Failed to delete directory '{}' because {}", toDelete, e.toString());
                return;
            }
        }
        Files.deleteIfExists(toDelete);
    }
}
