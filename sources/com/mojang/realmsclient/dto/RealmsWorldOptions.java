package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import com.mojang.realmsclient.dto.RealmsServer;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.StringUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;

/* loaded from: client (1).jar:com/mojang/realmsclient/dto/RealmsWorldOptions.class */
public class RealmsWorldOptions extends ValueObject implements ReflectionBasedSerialization {
    @SerializedName("spawnProtection")
    public int spawnProtection;
    @SerializedName("forceGameMode")
    public boolean forceGameMode;
    @SerializedName("difficulty")
    public int difficulty;
    @SerializedName("gameMode")
    public int gameMode;
    @SerializedName("slotName")
    private String slotName;
    @SerializedName("version")
    public String version;
    @SerializedName("compatibility")
    public RealmsServer.Compatibility compatibility;
    @SerializedName("worldTemplateId")
    public long templateId;
    @SerializedName("worldTemplateImage")
    public String templateImage;
    @Exclude
    public boolean empty;

    private RealmsWorldOptions() {
        this.spawnProtection = 0;
        this.forceGameMode = false;
        this.difficulty = 2;
        this.gameMode = 0;
        this.slotName = LocalTime.ROOT_LOCALE;
        this.version = LocalTime.ROOT_LOCALE;
        this.compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
        this.templateId = -1L;
        this.templateImage = null;
    }

    public RealmsWorldOptions(final int spawnProtection, final int difficulty, final int gameMode, final boolean forceGameMode, final String slotName, final String version, final RealmsServer.Compatibility compatibility) {
        this.spawnProtection = 0;
        this.forceGameMode = false;
        this.difficulty = 2;
        this.gameMode = 0;
        this.slotName = LocalTime.ROOT_LOCALE;
        this.version = LocalTime.ROOT_LOCALE;
        this.compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
        this.templateId = -1L;
        this.templateImage = null;
        this.spawnProtection = spawnProtection;
        this.difficulty = difficulty;
        this.gameMode = gameMode;
        this.forceGameMode = forceGameMode;
        this.slotName = slotName;
        this.version = version;
        this.compatibility = compatibility;
    }

    public static RealmsWorldOptions createDefaults() {
        return new RealmsWorldOptions();
    }

    public static RealmsWorldOptions createDefaultsWith(final GameType gameMode, final Difficulty difficulty, final boolean hardcore, final String version, final String worldName) {
        RealmsWorldOptions options = createDefaults();
        options.difficulty = difficulty.getId();
        options.gameMode = gameMode.getId();
        options.slotName = worldName;
        options.version = version;
        return options;
    }

    public static RealmsWorldOptions createFromSettings(final LevelSettings settings, final String worldVersion) {
        return createDefaultsWith(settings.gameType(), settings.difficultySettings().difficulty(), settings.difficultySettings().hardcore(), worldVersion, settings.levelName());
    }

    public static RealmsWorldOptions createEmptyDefaults() {
        RealmsWorldOptions options = createDefaults();
        options.setEmpty(true);
        return options;
    }

    public void setEmpty(final boolean empty) {
        this.empty = empty;
    }

    public static RealmsWorldOptions parse(final GuardedSerializer gson, final String json) {
        RealmsWorldOptions options = (RealmsWorldOptions) gson.fromJson(json, RealmsWorldOptions.class);
        if (options == null) {
            return createDefaults();
        }
        finalize(options);
        return options;
    }

    private static void finalize(final RealmsWorldOptions options) {
        if (options.slotName == null) {
            options.slotName = LocalTime.ROOT_LOCALE;
        }
        if (options.version == null) {
            options.version = LocalTime.ROOT_LOCALE;
        }
        if (options.compatibility == null) {
            options.compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
        }
    }

    public String getSlotName(final int i) {
        if (StringUtil.isBlank(this.slotName)) {
            if (this.empty) {
                return I18n.get("mco.configure.world.slot.empty", new Object[0]);
            }
            return getDefaultSlotName(i);
        }
        return this.slotName;
    }

    public String getDefaultSlotName(final int i) {
        return I18n.get("mco.configure.world.slot", Integer.valueOf(i));
    }

    public RealmsWorldOptions copy() {
        return new RealmsWorldOptions(this.spawnProtection, this.difficulty, this.gameMode, this.forceGameMode, this.slotName, this.version, this.compatibility);
    }
}
