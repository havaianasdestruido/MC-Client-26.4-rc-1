package net.minecraft.world.level.storage;

import java.util.Locale;
import net.minecraft.CrashReportCategory;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/ServerLevelData.class */
public interface ServerLevelData extends WritableLevelData {
    String getLevelName();

    GameType getGameType();

    boolean isInitialized();

    void setInitialized(boolean initialized);

    boolean isAllowCommands();

    void setAllowCommands(boolean allowCommands);

    void setGameType(GameType gameType);

    void setGameTime(final long time);

    @Override // net.minecraft.world.level.storage.LevelData
    default void fillCrashReportCategory(final CrashReportCategory category, final LevelHeightAccessor levelHeightAccessor) {
        super.fillCrashReportCategory(category, levelHeightAccessor);
        category.setDetail("Level name", this::getLevelName);
        category.setDetail("Level game mode", () -> {
            return String.format(Locale.ROOT, "Game mode: %s (ID %d). Hardcore: %b. Commands: %b", getGameType().getName(), Integer.valueOf(getGameType().getId()), Boolean.valueOf(isHardcore()), Boolean.valueOf(isAllowCommands()));
        });
    }
}
