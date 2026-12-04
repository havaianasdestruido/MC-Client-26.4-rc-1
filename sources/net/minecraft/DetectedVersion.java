package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.UUID;
import net.minecraft.WorldVersion;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.storage.DataVersion;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/DetectedVersion.class */
public class DetectedVersion {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final WorldVersion BUILT_IN = createBuiltIn(UUID.randomUUID().toString().replaceAll("-", LocalTime.ROOT_LOCALE), "Development Version");

    public static WorldVersion createBuiltIn(final String id, final String name) {
        return createBuiltIn(id, name, false);
    }

    public static WorldVersion createBuiltIn(final String id, final String name, final boolean stable) {
        return new WorldVersion.Simple(id, name, new DataVersion(SharedConstants.WORLD_VERSION, "main"), SharedConstants.getProtocolVersion(), PackFormat.of(104, 0), PackFormat.of(SharedConstants.DATA_PACK_FORMAT_MAJOR, 0), new Date(), stable);
    }

    private static WorldVersion createFromJson(final JsonObject root) {
        JsonObject packVersion = GsonHelper.getAsJsonObject(root, "pack_version");
        return new WorldVersion.Simple(GsonHelper.getAsString(root, "id"), GsonHelper.getAsString(root, JigsawBlockEntity.NAME), new DataVersion(GsonHelper.getAsInt(root, "world_version"), GsonHelper.getAsString(root, "series_id", "main")), GsonHelper.getAsInt(root, "protocol_version"), PackFormat.of(GsonHelper.getAsInt(packVersion, "resource_major"), GsonHelper.getAsInt(packVersion, "resource_minor")), PackFormat.of(GsonHelper.getAsInt(packVersion, "data_major"), GsonHelper.getAsInt(packVersion, "data_minor")), Date.from(ZonedDateTime.parse(GsonHelper.getAsString(root, "build_time")).toInstant()), GsonHelper.getAsBoolean(root, "stable"));
    }

    public static WorldVersion tryDetectVersion() {
        try {
            InputStream stream = DetectedVersion.class.getResourceAsStream("/version.json");
            if (stream == null) {
                LOGGER.warn("Missing version information!");
                WorldVersion worldVersion = BUILT_IN;
                if (stream != null) {
                    stream.close();
                }
                return worldVersion;
            }
            InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            try {
                WorldVersion createFromJson = createFromJson(GsonHelper.parse(reader));
                reader.close();
                if (stream != null) {
                    stream.close();
                }
                return createFromJson;
            } catch (Throwable th) {
                try {
                    reader.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException | JsonParseException e) {
            throw new IllegalStateException("Game version information is corrupt", e);
        }
    }
}
