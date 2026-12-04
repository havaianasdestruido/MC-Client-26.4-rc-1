package net.minecraft.util;

import com.mojang.serialization.DataResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import org.apache.commons.io.FilenameUtils;

/* loaded from: client (1).jar:net/minecraft/util/FileUtil.class */
public class FileUtil {
    private static final int MAX_FILE_NAME = 255;
    public static final char[] ILLEGAL_FILE_CHARACTERS = {'/', '\n', '\r', '\t', 0, '\f', '`', '?', '*', '\\', '<', '>', '|', '\"', ':'};
    private static final Pattern COPY_COUNTER_PATTERN = Pattern.compile("(<name>.*) \\((<count>\\d*)\\)", 66);
    private static final Pattern RESERVED_WINDOWS_FILENAMES = Pattern.compile(".*\\.|(?:COM|CLOCK\\$|CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])(?:\\..*)?", 2);
    private static final Pattern STRICT_PATH_SEGMENT_CHECK = Pattern.compile("[-._a-z0-9]+");

    public static String sanitizeName(String baseName) {
        char[] cArr;
        for (char replacer : ILLEGAL_FILE_CHARACTERS) {
            baseName = baseName.replace(replacer, '_');
        }
        return baseName.replaceAll("[./\"]", PalettedPermutations.DEFAULT_SEPARATOR);
    }

    public static String findAvailableName(final Path baseDir, String baseName, final String suffix) throws IOException {
        String baseName2 = sanitizeName(baseName);
        if (!isPathPartPortable(baseName2)) {
            baseName2 = "_" + baseName2 + "_";
        }
        Matcher matcher = COPY_COUNTER_PATTERN.matcher(baseName2);
        int count = 0;
        if (matcher.matches()) {
            baseName2 = matcher.group(JigsawBlockEntity.NAME);
            count = Integer.parseInt(matcher.group(ItemInstance.FIELD_COUNT));
        }
        if (baseName2.length() > 255 - suffix.length()) {
            baseName2 = baseName2.substring(0, 255 - suffix.length());
        }
        while (true) {
            String nameToTest = baseName2;
            if (count != 0) {
                String countSuffix = " (" + count + ")";
                int length = 255 - countSuffix.length();
                if (nameToTest.length() > length) {
                    nameToTest = nameToTest.substring(0, length);
                }
                nameToTest = nameToTest + countSuffix;
            }
            Path fullPath = baseDir.resolve(nameToTest + suffix);
            try {
                Path created = Files.createDirectory(fullPath, new FileAttribute[0]);
                Files.deleteIfExists(created);
                return baseDir.relativize(created).toString();
            } catch (FileAlreadyExistsException e) {
                count++;
            }
        }
    }

    public static boolean isPathPortable(final Path path) {
        for (Path part : path) {
            if (!isPathPartPortable(part.toString())) {
                return false;
            }
        }
        return true;
    }

    public static boolean isPathPartPortable(final String name) {
        return !RESERVED_WINDOWS_FILENAMES.matcher(name).matches();
    }

    public static String getFullResourcePath(final String filename) {
        return FilenameUtils.getFullPath(filename).replace(File.separator, "/");
    }

    public static String normalizeResourcePath(final String filename) {
        return FilenameUtils.normalize(filename).replace(File.separator, "/");
    }

    public static DataResult<List<String>> decomposePath(final String path) {
        int segmentEnd = path.indexOf(47);
        if (segmentEnd == -1) {
            boolean z = true;
            switch (path.hashCode()) {
                case 0:
                    if (path.equals(LocalTime.ROOT_LOCALE)) {
                        z = false;
                        break;
                    }
                    break;
                case 46:
                    if (path.equals(".")) {
                        z = true;
                        break;
                    }
                    break;
                case 1472:
                    if (path.equals("..")) {
                        z = true;
                        break;
                    }
                    break;
            }
            switch (z) {
                case false:
                case true:
                case true:
                    return DataResult.error(() -> {
                        return "Invalid path '" + path + "'";
                    });
                default:
                    if (!containsAllowedCharactersOnly(path)) {
                        return DataResult.error(() -> {
                            return "Invalid path '" + path + "'";
                        });
                    }
                    return DataResult.success(List.of(path));
            }
        }
        List<String> result = new ArrayList<>();
        int segmentStart = 0;
        boolean lastSegment = false;
        while (true) {
            String segment = path.substring(segmentStart, segmentEnd);
            boolean z2 = true;
            switch (segment.hashCode()) {
                case 0:
                    if (segment.equals(LocalTime.ROOT_LOCALE)) {
                        z2 = false;
                        break;
                    }
                    break;
                case 46:
                    if (segment.equals(".")) {
                        z2 = true;
                        break;
                    }
                    break;
                case 1472:
                    if (segment.equals("..")) {
                        z2 = true;
                        break;
                    }
                    break;
            }
            switch (z2) {
                case false:
                case true:
                case true:
                    return DataResult.error(() -> {
                        return "Invalid segment '" + segment + "' in path '" + path + "'";
                    });
                default:
                    if (!containsAllowedCharactersOnly(segment)) {
                        return DataResult.error(() -> {
                            return "Invalid segment '" + segment + "' in path '" + path + "'";
                        });
                    }
                    result.add(segment);
                    if (lastSegment) {
                        return DataResult.success(result);
                    }
                    segmentStart = segmentEnd + 1;
                    segmentEnd = path.indexOf(47, segmentStart);
                    if (segmentEnd == -1) {
                        segmentEnd = path.length();
                        lastSegment = true;
                    }
            }
        }
    }

    public static Path resolvePath(final Path root, final List<String> segments) {
        int size = segments.size();
        switch (size) {
            case 0:
                return root;
            case 1:
                return root.resolve(segments.get(0));
            default:
                String[] rest = new String[size - 1];
                for (int i = 1; i < size; i++) {
                    rest[i - 1] = segments.get(i);
                }
                return root.resolve(root.getFileSystem().getPath(segments.get(0), rest));
        }
    }

    private static boolean containsAllowedCharactersOnly(final String segment) {
        return STRICT_PATH_SEGMENT_CHECK.matcher(segment).matches();
    }

    public static boolean isValidPathSegment(final String segment) {
        return (segment.equals("..") || segment.equals(".") || !containsAllowedCharactersOnly(segment)) ? false : true;
    }

    public static void validatePath(final String... path) {
        if (path.length == 0) {
            throw new IllegalArgumentException("Path must have at least one element");
        }
        for (String segment : path) {
            if (!isValidPathSegment(segment)) {
                throw new IllegalArgumentException("Illegal segment " + segment + " in path " + Arrays.toString(path));
            }
        }
    }

    public static void createDirectoriesSafe(final Path dir) throws IOException {
        Files.createDirectories(Files.exists(dir, new LinkOption[0]) ? dir.toRealPath(new LinkOption[0]) : dir, new FileAttribute[0]);
    }

    public static boolean isEmptyPath(final Path path) {
        return path.getNameCount() == 1 && path.getFileName().toString().isEmpty();
    }
}
