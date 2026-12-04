package net.minecraft.client.renderer.chunk;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportUtil;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;

/* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionCopy.class */
public class SectionCopy {
    private final Map<BlockPos, BlockEntity> blockEntities;
    private final PalettedContainer<BlockState> section;
    private final LevelHeightAccessor levelHeightAccessor;

    public SectionCopy(final LevelChunk levelChunk, final int sectionIndex) {
        this.levelHeightAccessor = levelChunk;
        this.blockEntities = ImmutableMap.copyOf(levelChunk.getBlockEntities());
        if (levelChunk instanceof EmptyLevelChunk) {
            this.section = null;
            return;
        }
        LevelChunkSection[] sections = levelChunk.getSections();
        if (sectionIndex < 0 || sectionIndex >= sections.length) {
            this.section = null;
            return;
        }
        LevelChunkSection levelChunkSection = sections[sectionIndex];
        this.section = levelChunkSection.hasOnlyAir() ? null : levelChunkSection.getStates().copy();
    }

    public BlockEntity getBlockEntity(final BlockPos pos) {
        return this.blockEntities.get(pos);
    }

    public BlockState getBlockState(final BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (this.section == null) {
            return Blocks.AIR.defaultBlockState();
        }
        try {
            return this.section.get(x & 15, y & 15, z & 15);
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Getting block state");
            CrashReportCategory category = report.addCategory("Block being got");
            category.setDetail("Location", () -> {
                return CrashReportUtil.formatLocation(this.levelHeightAccessor, x, y, z);
            });
            throw new ReportedException(report);
        }
    }
}
