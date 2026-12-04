package com.mojang.realmsclient.util;

import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.GuardedSerializer;
import com.mojang.realmsclient.dto.ReflectionBasedSerialization;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/RealmsPersistence.class */
public class RealmsPersistence {
    private static final String FILE_NAME = "realms_persistence.json";
    private static final GuardedSerializer GSON = new GuardedSerializer();
    private static final Logger LOGGER = LogUtils.getLogger();

    /* loaded from: client (1).jar:com/mojang/realmsclient/util/RealmsPersistence$RealmsPersistenceData.class */
    public static class RealmsPersistenceData implements ReflectionBasedSerialization {
        @SerializedName("newsLink")
        public URI newsLink;
        @SerializedName("hasUnreadNews")
        public boolean hasUnreadNews;
    }

    public RealmsPersistenceData read() {
        return readFile();
    }

    public void save(final RealmsPersistenceData data) {
        writeFile(data);
    }

    public static RealmsPersistenceData readFile() {
        Path file = getPathToData();
        try {
            String contents = Files.readString(file, StandardCharsets.UTF_8);
            RealmsPersistenceData realmsPersistenceData = (RealmsPersistenceData) GSON.fromJson(contents, RealmsPersistenceData.class);
            if (realmsPersistenceData != null) {
                return realmsPersistenceData;
            }
        } catch (NoSuchFileException e) {
        } catch (Exception e2) {
            LOGGER.warn("Failed to read Realms storage {}", file, e2);
        }
        return new RealmsPersistenceData();
    }

    public static void writeFile(final RealmsPersistenceData data) {
        Path file = getPathToData();
        try {
            Files.writeString(file, GSON.toJson(data), StandardCharsets.UTF_8, new OpenOption[0]);
        } catch (Exception e) {
        }
    }

    private static Path getPathToData() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve(FILE_NAME);
    }
}
