package net.minecraft.world.level.storage;

import java.nio.file.Path;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.CommonColors;
import net.minecraft.util.StringUtil;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import org.apache.commons.lang3.StringUtils;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelSummary.class */
public class LevelSummary implements Comparable<LevelSummary> {
    public static final Component PLAY_WORLD = Component.translatable("selectWorld.select");
    public static final Component UPGRADE_AND_PLAY_WORLD = Component.translatable("selectWorld.upgrade_and_play");
    private final LevelSettings settings;
    private final LevelVersion levelVersion;
    private final String levelId;
    private final boolean requiresManualConversion;
    private final boolean requiresFileFixing;
    private final boolean locked;
    private final boolean experimental;
    private final Path icon;
    private Component info;

    public LevelSummary(final LevelSettings settings, final LevelVersion levelVersion, final String levelId, final boolean requiresManualConversion, final boolean requiresFileFixing, final boolean locked, final boolean experimental, final Path icon) {
        this.settings = settings;
        this.levelVersion = levelVersion;
        this.levelId = levelId;
        this.requiresFileFixing = requiresFileFixing;
        this.locked = locked;
        this.experimental = experimental;
        this.icon = icon;
        this.requiresManualConversion = requiresManualConversion;
    }

    public String getLevelId() {
        return this.levelId;
    }

    public String getLevelName() {
        return StringUtils.isEmpty(this.settings.levelName()) ? this.levelId : this.settings.levelName();
    }

    public Path getIcon() {
        return this.icon;
    }

    public boolean requiresManualConversion() {
        return this.requiresManualConversion;
    }

    public boolean requiresFileFixing() {
        return this.requiresFileFixing;
    }

    public boolean isExperimental() {
        return this.experimental;
    }

    public long getLastPlayed() {
        return this.levelVersion.lastPlayed();
    }

    @Override // java.lang.Comparable
    public int compareTo(final LevelSummary rhs) {
        if (getLastPlayed() < rhs.getLastPlayed()) {
            return 1;
        }
        if (getLastPlayed() > rhs.getLastPlayed()) {
            return -1;
        }
        return this.levelId.compareTo(rhs.levelId);
    }

    public LevelSettings getSettings() {
        return this.settings;
    }

    public GameType getGameMode() {
        return this.settings.gameType();
    }

    public boolean isHardcore() {
        return this.settings.difficultySettings().hardcore();
    }

    public boolean hasCommands() {
        return this.settings.allowCommands();
    }

    public MutableComponent getWorldVersionName() {
        if (StringUtil.isNullOrEmpty(this.levelVersion.minecraftVersionName())) {
            return Component.translatable("selectWorld.versionUnknown");
        }
        return Component.literal(this.levelVersion.minecraftVersionName());
    }

    public LevelVersion levelVersion() {
        return this.levelVersion;
    }

    public boolean shouldBackup() {
        return backupStatus().shouldBackup();
    }

    public boolean isDowngrade() {
        return backupStatus() == BackupStatus.DOWNGRADE;
    }

    public BackupStatus backupStatus() {
        WorldVersion currentVersion = SharedConstants.getCurrentVersion();
        int currentVersionNumber = currentVersion.dataVersion().version();
        int levelVersionNumber = this.levelVersion.minecraftVersion().version();
        if (DataFixers.getFileFixer().requiresFileFixing(levelVersionNumber)) {
            return BackupStatus.FILE_FIXING_REQUIRED;
        }
        if (!currentVersion.stable() && levelVersionNumber < currentVersionNumber) {
            return BackupStatus.UPGRADE_TO_SNAPSHOT;
        }
        if (levelVersionNumber > currentVersionNumber) {
            return BackupStatus.DOWNGRADE;
        }
        return BackupStatus.NONE;
    }

    public boolean isLocked() {
        return this.locked;
    }

    public boolean isDisabled() {
        return isLocked() || requiresManualConversion() || !isCompatible();
    }

    public boolean isCompatible() {
        return SharedConstants.getCurrentVersion().dataVersion().isCompatible(this.levelVersion.minecraftVersion());
    }

    public Component getInfo() {
        if (this.info == null) {
            this.info = createInfo();
        }
        return this.info;
    }

    private Component createInfo() {
        MutableComponent translatable;
        if (isLocked()) {
            return Component.translatable("selectWorld.locked").withStyle(ChatFormatting.RED);
        }
        if (requiresManualConversion()) {
            return Component.translatable("selectWorld.conversion").withStyle(ChatFormatting.RED);
        }
        if (!isCompatible()) {
            return Component.translatable("selectWorld.incompatible.info", getWorldVersionName()).withStyle(ChatFormatting.RED);
        }
        if (isHardcore()) {
            translatable = Component.empty().append(Component.translatable("gameMode.hardcore").withColor(CommonColors.RED));
        } else {
            translatable = Component.translatable("gameMode." + getGameMode().getName());
        }
        MutableComponent result = translatable;
        if (hasCommands()) {
            result.append(ComponentUtils.DEFAULT_SEPARATOR_TEXT).append(Component.translatable("selectWorld.commands"));
        }
        if (isExperimental()) {
            result.append(ComponentUtils.DEFAULT_SEPARATOR_TEXT).append(Component.translatable("selectWorld.experimental").withStyle(ChatFormatting.YELLOW));
        }
        MutableComponent worldVersionName = getWorldVersionName();
        MutableComponent decoratedVersionName = Component.literal(ComponentUtils.DEFAULT_SEPARATOR_TEXT).append(Component.translatable("selectWorld.version")).append(CommonComponents.SPACE);
        if (shouldBackup()) {
            decoratedVersionName.append(worldVersionName.withStyle(isDowngrade() ? ChatFormatting.RED : ChatFormatting.ITALIC));
        } else {
            decoratedVersionName.append(worldVersionName);
        }
        result.append(decoratedVersionName);
        return result;
    }

    public Component primaryActionMessage() {
        if (requiresFileFixing()) {
            return UPGRADE_AND_PLAY_WORLD;
        }
        return PLAY_WORLD;
    }

    public boolean primaryActionActive() {
        return !isDisabled();
    }

    public boolean canUpload() {
        return (requiresManualConversion() || isLocked()) ? false : true;
    }

    public boolean canEdit() {
        return (isDisabled() || requiresFileFixing()) ? false : true;
    }

    public boolean canRecreate() {
        return (isDisabled() || requiresFileFixing()) ? false : true;
    }

    public boolean canDelete() {
        return true;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelSummary$BackupStatus.class */
    public enum BackupStatus {
        NONE(false, false, LocalTime.ROOT_LOCALE),
        DOWNGRADE(true, true, "downgrade"),
        UPGRADE_TO_SNAPSHOT(true, false, "snapshot"),
        FILE_FIXING_REQUIRED(true, false, "file_fixing_required");
        
        private final boolean shouldBackup;
        private final boolean severe;
        private final String translationKey;

        BackupStatus(final boolean shouldBackup, final boolean severe, final String translationKey) {
            this.shouldBackup = shouldBackup;
            this.severe = severe;
            this.translationKey = translationKey;
        }

        public boolean shouldBackup() {
            return this.shouldBackup;
        }

        public boolean isSevere() {
            return this.severe;
        }

        public String getTranslationKey() {
            return this.translationKey;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelSummary$SymlinkLevelSummary.class */
    public static class SymlinkLevelSummary extends LevelSummary {
        private static final Component MORE_INFO_BUTTON = Component.translatable("symlink_warning.more_info");
        private static final Component INFO = Component.translatable("symlink_warning.title").withColor(CommonColors.RED);

        @Override // net.minecraft.world.level.storage.LevelSummary, java.lang.Comparable
        public /* bridge */ /* synthetic */ int compareTo(final LevelSummary rhs) {
            return super.compareTo(rhs);
        }

        public SymlinkLevelSummary(final String levelId, final Path icon) {
            super(null, null, levelId, false, false, false, false, icon);
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public String getLevelName() {
            return getLevelId();
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public Component getInfo() {
            return INFO;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public long getLastPlayed() {
            return -1L;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean isDisabled() {
            return false;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public Component primaryActionMessage() {
            return MORE_INFO_BUTTON;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean primaryActionActive() {
            return true;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean canUpload() {
            return false;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean canEdit() {
            return false;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean canRecreate() {
            return false;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelSummary$CorruptedLevelSummary.class */
    public static class CorruptedLevelSummary extends LevelSummary {
        private static final Component INFO = Component.translatable("recover_world.warning").withStyle(style -> {
            return style.withColor(CommonColors.RED);
        });
        private static final Component RECOVER = Component.translatable("recover_world.button");
        private final long lastPlayed;

        @Override // net.minecraft.world.level.storage.LevelSummary, java.lang.Comparable
        public /* bridge */ /* synthetic */ int compareTo(final LevelSummary rhs) {
            return super.compareTo(rhs);
        }

        public CorruptedLevelSummary(final String levelId, final Path icon, final long lastPlayed) {
            super(null, null, levelId, false, false, false, false, icon);
            this.lastPlayed = lastPlayed;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public String getLevelName() {
            return getLevelId();
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public Component getInfo() {
            return INFO;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public long getLastPlayed() {
            return this.lastPlayed;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean isDisabled() {
            return false;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public Component primaryActionMessage() {
            return RECOVER;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean primaryActionActive() {
            return true;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean canUpload() {
            return false;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean canEdit() {
            return false;
        }

        @Override // net.minecraft.world.level.storage.LevelSummary
        public boolean canRecreate() {
            return false;
        }
    }
}
