package net.minecraft.world.level.storage;

import net.minecraft.CrashReportCategory;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.storage.LevelData;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/DerivedLevelData.class */
public class DerivedLevelData implements ServerLevelData {
    private final WorldData worldData;
    private final ServerLevelData wrapped;

    public DerivedLevelData(final WorldData worldData, final ServerLevelData wrapped) {
        this.worldData = worldData;
        this.wrapped = wrapped;
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public LevelData.RespawnData getRespawnData() {
        return this.wrapped.getRespawnData();
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public long getGameTime() {
        return this.wrapped.getGameTime();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public String getLevelName() {
        return this.worldData.getLevelName();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public GameType getGameType() {
        return this.worldData.getGameType();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public void setGameTime(final long time) {
    }

    @Override // net.minecraft.world.level.storage.WritableLevelData
    public void setSpawn(final LevelData.RespawnData respawnData) {
        this.wrapped.setSpawn(respawnData);
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public void setGameType(final GameType gameType) {
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public boolean isHardcore() {
        return this.worldData.isHardcore();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public boolean isAllowCommands() {
        return this.worldData.isAllowCommands();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public void setAllowCommands(final boolean allowCommands) {
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public boolean isInitialized() {
        return this.wrapped.isInitialized();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public void setInitialized(final boolean initialized) {
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public Difficulty getDifficulty() {
        return this.worldData.getDifficulty();
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public boolean isDifficultyLocked() {
        return this.worldData.isDifficultyLocked();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData, net.minecraft.world.level.storage.LevelData
    public void fillCrashReportCategory(final CrashReportCategory category, final LevelHeightAccessor levelHeightAccessor) {
        category.setDetail("Derived", (Object) true);
        this.wrapped.fillCrashReportCategory(category, levelHeightAccessor);
    }
}
