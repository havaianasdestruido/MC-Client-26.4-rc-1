package net.minecraft.server.level;

import net.minecraft.core.BlockPos;

/* loaded from: client (1).jar:net/minecraft/server/level/BlockDestructionProgress.class */
public class BlockDestructionProgress implements Comparable<BlockDestructionProgress> {
    private final int id;
    private final BlockPos pos;
    private int progress;
    private long updatedRenderTick;

    public BlockDestructionProgress(final int id, final BlockPos pos) {
        this.id = id;
        this.pos = pos;
    }

    public int getId() {
        return this.id;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public void setProgress(int progress) {
        if (progress > 10) {
            progress = 10;
        }
        this.progress = progress;
    }

    public int getProgress() {
        return this.progress;
    }

    public void updateTick(final long tick) {
        this.updatedRenderTick = tick;
    }

    public long getUpdatedRenderTick() {
        return this.updatedRenderTick;
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BlockDestructionProgress that = (BlockDestructionProgress) o;
        return this.id == that.id;
    }

    public int hashCode() {
        return Integer.hashCode(this.id);
    }

    @Override // java.lang.Comparable
    public int compareTo(final BlockDestructionProgress o) {
        if (this.progress != o.progress) {
            return Integer.compare(this.progress, o.progress);
        }
        return Integer.compare(this.id, o.id);
    }
}
