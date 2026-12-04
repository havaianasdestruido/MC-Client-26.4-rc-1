package com.mojang.realmsclient.dto;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/dto/RegionSelectionPreference.class */
public enum RegionSelectionPreference {
    AUTOMATIC_PLAYER(0, "realms.configuration.region_preference.automatic_player"),
    AUTOMATIC_OWNER(1, "realms.configuration.region_preference.automatic_owner"),
    MANUAL(2, LocalTime.ROOT_LOCALE);
    
    public final int id;
    public final String translationKey;
    public static final RegionSelectionPreference DEFAULT_SELECTION = AUTOMATIC_PLAYER;

    RegionSelectionPreference(final int id, final String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/dto/RegionSelectionPreference$RegionSelectionPreferenceJsonAdapter.class */
    public static class RegionSelectionPreferenceJsonAdapter extends TypeAdapter<RegionSelectionPreference> {
        private static final Logger LOGGER = LogUtils.getLogger();

        public void write(final JsonWriter jsonWriter, final RegionSelectionPreference regionSelectionPreference) throws IOException {
            jsonWriter.value(regionSelectionPreference.id);
        }

        /* renamed from: read */
        public RegionSelectionPreference m114read(final JsonReader jsonReader) throws IOException {
            RegionSelectionPreference[] values;
            int id = jsonReader.nextInt();
            for (RegionSelectionPreference value : RegionSelectionPreference.values()) {
                if (value.id == id) {
                    return value;
                }
            }
            LOGGER.warn("Unsupported RegionSelectionPreference {}", Integer.valueOf(id));
            return RegionSelectionPreference.DEFAULT_SELECTION;
        }
    }
}
