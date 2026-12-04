package net.minecraft.world.level.storage;

import com.mojang.serialization.Lifecycle;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.CrashReportCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.Difficulty;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/WorldData.class */
public interface WorldData {
    public static final int ANVIL_VERSION_ID = 19133;
    public static final int MCREGION_VERSION_ID = 19132;

    WorldDataConfiguration getDataConfiguration();

    void setDataConfiguration(final WorldDataConfiguration dataConfiguration);

    boolean wasModded();

    Set<String> getKnownServerBrands();

    Set<String> getRemovedFeatureFlags();

    void setModdedInfo(final String serverBrand, final boolean isModded);

    ServerLevelData overworldData();

    LevelSettings getLevelSettings();

    CompoundTag createTag(UUID singlePlayerUUID);

    boolean isHardcore();

    int getVersion();

    String getLevelName();

    GameType getGameType();

    void setGameType(GameType gameType);

    boolean isAllowCommands();

    void setAllowCommands(final boolean allowCommands);

    Difficulty getDifficulty();

    void setDifficulty(final Difficulty difficulty);

    boolean isDifficultyLocked();

    void setDifficultyLocked(final boolean difficultyLocked);

    UUID getSinglePlayerUUID();

    boolean isFlatWorld();

    boolean isDebugWorld();

    Lifecycle worldGenSettingsLifecycle();

    default void fillCrashReportCategory(final CrashReportCategory category) {
        category.setDetail("Known server brands", () -> {
            return String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, getKnownServerBrands());
        });
        category.setDetail("Removed feature flags", () -> {
            return String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, getRemovedFeatureFlags());
        });
        category.setDetail("Level was modded", () -> {
            return Boolean.toString(wasModded());
        });
        category.setDetail("Level storage version", () -> {
            int version = getVersion();
            return String.format(Locale.ROOT, "0x%05X - %s", Integer.valueOf(version), getStorageVersionName(version));
        });
    }

    default String getStorageVersionName(final int version) {
        switch (version) {
            case MCREGION_VERSION_ID /* 19132 */:
                return "McRegion";
            case ANVIL_VERSION_ID /* 19133 */:
                return "Anvil";
            default:
                return "Unknown?";
        }
    }

    default FeatureFlagSet enabledFeatures() {
        return getDataConfiguration().enabledFeatures();
    }
}
