package net.minecraft;

import java.util.Locale;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/CrashReportUtil.class */
public class CrashReportUtil {
    public static String formatLocation(final LevelHeightAccessor levelHeightAccessor, final double x, final double y, final double z) {
        return String.format(Locale.ROOT, "%.2f,%.2f,%.2f - %s", Double.valueOf(x), Double.valueOf(y), Double.valueOf(z), formatLocation(levelHeightAccessor, BlockPos.containing(x, y, z)));
    }

    public static String formatLocation(final LevelHeightAccessor levelHeightAccessor, final BlockPos pos) {
        return formatLocation(levelHeightAccessor, pos.getX(), pos.getY(), pos.getZ());
    }

    public static String formatLocation(final LevelHeightAccessor levelHeightAccessor, final int x, final int y, final int z) {
        StringBuilder result = new StringBuilder();
        try {
            result.append(String.format(Locale.ROOT, "World: (%d,%d,%d)", Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z)));
        } catch (Throwable th) {
            result.append("(Error finding world loc)");
        }
        result.append(ComponentUtils.DEFAULT_SEPARATOR_TEXT);
        try {
            int sectionX = SectionPos.blockToSectionCoord(x);
            int sectionY = SectionPos.blockToSectionCoord(y);
            int sectionZ = SectionPos.blockToSectionCoord(z);
            int relativeX = x & 15;
            int relativeY = y & 15;
            int relativeZ = z & 15;
            int minBlockX = SectionPos.sectionToBlockCoord(sectionX);
            int minBlockY = levelHeightAccessor.getMinY();
            int minBlockZ = SectionPos.sectionToBlockCoord(sectionZ);
            int maxBlockX = SectionPos.sectionToBlockCoord(sectionX + 1) - 1;
            int maxBlockY = levelHeightAccessor.getMaxY();
            int maxBlockZ = SectionPos.sectionToBlockCoord(sectionZ + 1) - 1;
            result.append(String.format(Locale.ROOT, "Section: (at %d,%d,%d in %d,%d,%d; chunk contains blocks %d,%d,%d to %d,%d,%d)", Integer.valueOf(relativeX), Integer.valueOf(relativeY), Integer.valueOf(relativeZ), Integer.valueOf(sectionX), Integer.valueOf(sectionY), Integer.valueOf(sectionZ), Integer.valueOf(minBlockX), Integer.valueOf(minBlockY), Integer.valueOf(minBlockZ), Integer.valueOf(maxBlockX), Integer.valueOf(maxBlockY), Integer.valueOf(maxBlockZ)));
        } catch (Throwable th2) {
            result.append("(Error finding chunk loc)");
        }
        result.append(ComponentUtils.DEFAULT_SEPARATOR_TEXT);
        try {
            int regionX = x >> 9;
            int regionZ = z >> 9;
            int minChunkX = regionX << 5;
            int minChunkZ = regionZ << 5;
            int maxChunkX = ((regionX + 1) << 5) - 1;
            int maxChunkZ = ((regionZ + 1) << 5) - 1;
            int minBlockX2 = regionX << 9;
            int minBlockY2 = levelHeightAccessor.getMinY();
            int minBlockZ2 = regionZ << 9;
            int maxBlockX2 = ((regionX + 1) << 9) - 1;
            int maxBlockY2 = levelHeightAccessor.getMaxY();
            int maxBlockZ2 = ((regionZ + 1) << 9) - 1;
            result.append(String.format(Locale.ROOT, "Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,%d,%d to %d,%d,%d)", Integer.valueOf(regionX), Integer.valueOf(regionZ), Integer.valueOf(minChunkX), Integer.valueOf(minChunkZ), Integer.valueOf(maxChunkX), Integer.valueOf(maxChunkZ), Integer.valueOf(minBlockX2), Integer.valueOf(minBlockY2), Integer.valueOf(minBlockZ2), Integer.valueOf(maxBlockX2), Integer.valueOf(maxBlockY2), Integer.valueOf(maxBlockZ2)));
        } catch (Throwable th3) {
            result.append("(Error finding world loc)");
        }
        return result.toString();
    }

    public static void populateBlockDetails(final CrashReportCategory category, final LevelHeightAccessor levelHeightAccessor, final BlockPos pos, final BlockState state) {
        Objects.requireNonNull(state);
        category.setDetail("Block", this::toString);
        populateBlockLocationDetails(category, levelHeightAccessor, pos);
    }

    public static CrashReportCategory populateBlockLocationDetails(final CrashReportCategory category, final LevelHeightAccessor levelHeightAccessor, final BlockPos pos) {
        return category.setDetail("Block location", () -> {
            return formatLocation(levelHeightAccessor, pos);
        });
    }
}
