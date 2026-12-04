package net.minecraft.util.filefix.fixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.filefix.FileFix;
import net.minecraft.util.filefix.access.CompressedNbt;
import net.minecraft.util.filefix.access.FileAccess;
import net.minecraft.util.filefix.access.FileRelation;
import net.minecraft.util.filefix.access.FileResourceTypes;
import net.minecraft.util.filefix.access.LevelDat;
import net.minecraft.util.filefix.access.PlayerData;
import net.minecraft.util.filefix.access.SavedDataNbt;
import net.minecraft.util.worldupdate.UpgradeProgress;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/filefix/fixes/LevelDatToSavedDataFileFix.class */
public class LevelDatToSavedDataFileFix extends FileFix {
    private static final UUID FALLBACK_SINGLE_PLAYER_UUID = Util.NIL_UUID;
    private static final String OVERWORLD = "overworld";
    private static final String THE_NETHER = "the_nether";
    private static final String THE_END = "the_end";
    private static final String WORLD_BORDER_KEY = "world_border";
    private static final String WORLD_BORDER_FILE_NAME = "minecraft/world_border.dat";

    public LevelDatToSavedDataFileFix(final Schema schema) {
        super(schema);
    }

    @Override // net.minecraft.util.filefix.FileFix
    public void makeFixer() {
        addFileContentFix(files -> {
            FileAccess<LevelDat> levelDat = files.getFileAccess(FileResourceTypes.LEVEL_DAT, FileRelation.ORIGIN.forFile("level.dat"));
            FileAccess<SavedDataNbt> dragonFight = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_ENDER_DRAGON_FIGHT), FileRelation.forDataFileInDimension(THE_END, "minecraft/ender_dragon_fight.dat"));
            FileAccess<PlayerData> fallbackPlayerData = files.getFileAccess(FileResourceTypes.PLAYER_DATA, FileRelation.PLAYER_DATA.forFile(String.valueOf(FALLBACK_SINGLE_PLAYER_UUID) + ".dat"));
            FileAccess<SavedDataNbt> wanderingTrader = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_WANDERING_TRADER), FileRelation.DATA.forFile("minecraft/wandering_trader.dat"));
            FileAccess<SavedDataNbt> customBossEvents = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_CUSTOM_BOSS_EVENTS), FileRelation.DATA.forFile("minecraft/custom_boss_events.dat"));
            FileAccess<SavedDataNbt> weatherData = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_WEATHER), FileRelation.DATA.forFile("minecraft/weather.dat"));
            FileAccess<SavedDataNbt> scheduledEvents = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_SCHEDULED_EVENTS), FileRelation.DATA.forFile("minecraft/scheduled_events.dat"));
            FileAccess<SavedDataNbt> worldBorderOverworld = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_WORLD_BORDER), FileRelation.forDataFileInDimension(OVERWORLD, WORLD_BORDER_FILE_NAME));
            FileAccess<SavedDataNbt> worldBorderNether = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_WORLD_BORDER), FileRelation.forDataFileInDimension(THE_NETHER, WORLD_BORDER_FILE_NAME));
            FileAccess<SavedDataNbt> worldBorderEnd = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_WORLD_BORDER), FileRelation.forDataFileInDimension(THE_END, WORLD_BORDER_FILE_NAME));
            FileAccess<SavedDataNbt> gameRules = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_GAME_RULES), FileRelation.DATA.forFile("minecraft/game_rules.dat"));
            FileAccess<SavedDataNbt> worldGenSettings = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_WORLD_GEN_SETTINGS), FileRelation.DATA.forFile("minecraft/world_gen_settings.dat"));
            FileAccess<SavedDataNbt> worldClocks = files.getFileAccess(FileResourceTypes.savedData(References.SAVED_DATA_WORLD_CLOCKS), FileRelation.DATA.forFile("minecraft/world_clocks.dat"));
            return upgradeProgress -> {
                upgradeProgress.setType(UpgradeProgress.Type.FILES);
                LevelDat levelDatFile = (LevelDat) levelDat.getOnlyFile();
                Optional<Dynamic<Tag>> readData = levelDatFile.read();
                if (readData.isEmpty()) {
                    return;
                }
                Dynamic<?> content = readData.get();
                levelDatFile.write(extractToFile(worldClocks, extractWorldGenSettingsToFile(worldGenSettings, extractToFile(gameRules, extractWorldBorderToFiles(worldBorderOverworld, worldBorderNether, worldBorderEnd, extractToFile(scheduledEvents, extractToFile(weatherData, extractToFile(customBossEvents, extractToFile(wanderingTrader, extractPlayerDataToFile(fallbackPlayerData, extractToFile(dragonFight, content, "dragon_fight")), "wandering_trader_migration_data"), "CustomBossEvents"), "weather_data"), "scheduled_events")), "game_rules")), "world_clocks"));
            };
        });
    }

    private static Dynamic<?> extractToFile(final FileAccess<? extends CompressedNbt> targetFile, final Dynamic<?> content, final String key) {
        OptionalDynamic<?> tagOpt = content.get(key);
        if (tagOpt.result().isEmpty()) {
            return content;
        }
        Dynamic<?> tag = (Dynamic) tagOpt.result().get();
        targetFile.getOnlyFile().write(tag);
        return content.remove(key);
    }

    private Dynamic<?> extractPlayerDataToFile(final FileAccess<PlayerData> fallbackFile, final Dynamic<?> content) {
        Dynamic<?> usedUuid;
        OptionalDynamic<?> playerTagOpt = content.get("Player");
        if (playerTagOpt.result().isEmpty()) {
            return content;
        }
        Dynamic<?> playerTag = (Dynamic) playerTagOpt.result().get();
        int dataVersion = NbtUtils.getDataVersion(playerTag);
        Dynamic<?> playerTagFixed = DataFixTypes.PLAYER.update(DataFixers.getDataFixer(), playerTag, dataVersion, getVersion());
        Optional<? extends Dynamic<?>> playerUuid = playerTagFixed.get(Entity.TAG_UUID).result();
        if (playerUuid.isPresent()) {
            usedUuid = playerUuid.get();
        } else {
            fallbackFile.getOnlyFile().write(playerTagFixed);
            usedUuid = content.createIntList(Arrays.stream(UUIDUtil.uuidToIntArray(FALLBACK_SINGLE_PLAYER_UUID)));
        }
        return content.remove("Player").set("singleplayer_uuid", usedUuid);
    }

    private static Dynamic<?> extractWorldBorderToFiles(final FileAccess<? extends CompressedNbt> worldBorderOverworld, final FileAccess<? extends CompressedNbt> worldBorderNether, final FileAccess<? extends CompressedNbt> worldBorderEnd, final Dynamic<?> content) {
        extractWorldBorderToFile(worldBorderOverworld, content, 1.0d);
        extractWorldBorderToFile(worldBorderNether, content, 8.0d);
        extractWorldBorderToFile(worldBorderEnd, content, 1.0d);
        return content.remove(WORLD_BORDER_KEY);
    }

    private static void extractWorldBorderToFile(final FileAccess<? extends CompressedNbt> targetFile, final Dynamic<?> content, final double divider) {
        OptionalDynamic<?> worldBorderTagOpt = content.get(WORLD_BORDER_KEY);
        if (worldBorderTagOpt.result().isEmpty()) {
            return;
        }
        Dynamic<?> worldBorderTag = ((Dynamic) worldBorderTagOpt.result().get()).update("center_x", x -> {
            return x.createDouble(x.asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) / divider);
        }).update("center_z", z -> {
            return z.createDouble(z.asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) / divider);
        });
        targetFile.getOnlyFile().write(worldBorderTag);
    }

    private Dynamic<?> extractWorldGenSettingsToFile(final FileAccess<? extends CompressedNbt> targetFile, final Dynamic<?> content) {
        OptionalDynamic<?> worldGenSettingsTagOpt = content.get("world_gen_settings");
        if (worldGenSettingsTagOpt.result().isEmpty()) {
            return content;
        }
        Dynamic<?> worldGenSettingsTag = (Dynamic) worldGenSettingsTagOpt.result().get();
        int dataVersion = NbtUtils.getDataVersion(content);
        Dynamic<?> worldGenSettingsTagFixed = DataFixTypes.WORLD_GEN_SETTINGS.update(DataFixers.getDataFixer(), worldGenSettingsTag, dataVersion, getVersion());
        targetFile.getOnlyFile().write(worldGenSettingsTagFixed);
        return content.remove("world_gen_settings");
    }
}
