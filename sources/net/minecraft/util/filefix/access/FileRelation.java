package net.minecraft.util.filefix.access;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.slf4j.Logger;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/util/filefix/access/FileRelation.class */
public interface FileRelation {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final FileRelation ORIGIN = (v0) -> {
        return List.of(v0);
    };
    public static final FileRelation REGION = basePath -> {
        return List.of(basePath.resolve("region"));
    };
    public static final FileRelation DATA = basePath -> {
        return List.of(basePath.resolve("data"));
    };
    public static final FileRelation PLAYER_DATA = basePath -> {
        return List.of(basePath.resolve("players/data"));
    };
    public static final FileRelation DIMENSIONS = FileRelation::discoverDimensions;
    public static final FileRelation DIMENSIONS_DATA = DIMENSIONS.resolve(DATA);
    public static final FileRelation GENERATED_NAMESPACES = ORIGIN.resolve(basePath -> {
        return directoriesInPath(basePath.resolve("generated"));
    });
    public static final FileRelation OLD_OVERWORLD = ORIGIN;
    public static final FileRelation OLD_NETHER = ORIGIN.resolve(basePath -> {
        return List.of(basePath.resolve("DIM-1"));
    });
    public static final FileRelation OLD_END = ORIGIN.resolve(basePath -> {
        return List.of(basePath.resolve("DIM1"));
    });

    List<Path> getPaths(final Path basePath);

    static FileRelation forDataFileInDimension(final String dimension, final String fileName) {
        return basePath -> {
            return List.of(basePath.resolve("dimensions/minecraft/" + dimension + "/data/" + fileName));
        };
    }

    default FileRelation forFile(final String fileName) {
        return resolve(basePath -> {
            return List.of(basePath.resolve(fileName));
        });
    }

    default FileRelation resolve(final FileRelation other) {
        return basePath -> {
            return getPaths(basePath).stream().flatMap(path -> {
                return other.getPaths(path).stream();
            }).toList();
        };
    }

    default FileRelation join(final FileRelation... relations) {
        return basePath -> {
            Set<Path> paths = new HashSet<>();
            for (FileRelation relation : relations) {
                paths.addAll(relation.getPaths(basePath));
            }
            return List.copyOf(paths);
        };
    }

    private static List<Path> discoverDimensions(final Path basePath) {
        Path dimensionsRoot = basePath.resolve("dimensions");
        if (!Files.exists(dimensionsRoot, new LinkOption[0])) {
            return getDefaultDimensions(basePath);
        }
        try {
            Stream<Path> namespacePaths = Files.list(dimensionsRoot);
            List<Path> discoveredDimensions = namespacePaths.filter(x$0 -> {
                return Files.isDirectory(x$0, new LinkOption[0]);
            }).flatMap(path -> {
                return directoriesInPath(path).stream();
            }).toList();
            List<Path> defaultDimensions = discoveredDimensions.isEmpty() ? getDefaultDimensions(basePath) : discoveredDimensions;
            if (namespacePaths != null) {
                namespacePaths.close();
            }
            return defaultDimensions;
        } catch (IOException e) {
            LOGGER.warn("Failed to discover dimensions, assuming default: {}", e.toString());
            return getDefaultDimensions(basePath);
        }
    }

    static List<Path> directoriesInPath(final Path path) {
        try {
            Stream<Path> dimensionPaths = Files.list(path);
            List<Path> list = dimensionPaths.filter(x$0 -> {
                return Files.isDirectory(x$0, new LinkOption[0]);
            }).toList();
            if (dimensionPaths != null) {
                dimensionPaths.close();
            }
            return list;
        } catch (IOException e) {
            return List.of();
        }
    }

    private static List<Path> getDefaultDimensions(final Path basePath) {
        return List.of(basePath.resolve("dimensions/minecraft/overworld"), basePath.resolve("dimensions/minecraft/the_nether"), basePath.resolve("dimensions/minecraft/the_end"));
    }
}
