package net.minecraft.server.players;

import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.server.notifications.NotificationService;
import net.minecraft.server.players.StoredUserEntry;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/players/StoredUserList.class */
public abstract class StoredUserList<K, V extends StoredUserEntry<K>> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final File file;
    private final Map<String, V> map = new HashMap();
    protected final NotificationService notificationService;

    protected abstract StoredUserEntry<K> createEntry(final JsonObject object);

    public StoredUserList(final File file, final NotificationService notificationService) {
        this.file = file;
        this.notificationService = notificationService;
    }

    public File getFile() {
        return this.file;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public boolean add(final V infos) {
        String keyForUser = getKeyForUser(infos.getUser());
        V previous = this.map.get(keyForUser);
        if (infos.equals(previous)) {
            return false;
        }
        this.map.put(keyForUser, infos);
        try {
            save();
            return true;
        } catch (IOException e) {
            LOGGER.warn("Could not save the list after adding a user.", e);
            return true;
        }
    }

    public V get(final K user) {
        removeExpired();
        return this.map.get(getKeyForUser(user));
    }

    public boolean remove(final K user) {
        V removed = this.map.remove(getKeyForUser(user));
        if (removed == null) {
            return false;
        }
        try {
            save();
            return true;
        } catch (IOException e) {
            LOGGER.warn("Could not save the list after removing a user.", e);
            return true;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public boolean remove(final StoredUserEntry<K> infos) {
        return remove((StoredUserList<K, V>) Objects.requireNonNull(infos.getUser()));
    }

    public void clear() {
        this.map.clear();
        try {
            save();
        } catch (IOException e) {
            LOGGER.warn("Could not save the list after removing a user.", e);
        }
    }

    public String[] getUserList() {
        return (String[]) this.map.keySet().toArray(new String[0]);
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    protected String getKeyForUser(final K user) {
        return user.toString();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean contains(final K user) {
        return this.map.containsKey(getKeyForUser(user));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void removeExpired() {
        ArrayList<Object> arrayList = new ArrayList();
        for (V entry : this.map.values()) {
            if (entry.hasExpired()) {
                arrayList.add(entry.getUser());
            }
        }
        for (Object obj : arrayList) {
            this.map.remove(getKeyForUser(obj));
        }
    }

    public Collection<V> getEntries() {
        return this.map.values();
    }

    public void save() throws IOException {
        JsonArray result = new JsonArray();
        Stream<R> map = this.map.values().stream().map(entry -> {
            JsonObject jsonObject = new JsonObject();
            Objects.requireNonNull(entry);
            return (JsonObject) Util.make(jsonObject, this::serialize);
        });
        Objects.requireNonNull(result);
        map.forEach((v1) -> {
            r1.add(v1);
        });
        BufferedWriter writer = Files.newWriter(this.file, StandardCharsets.UTF_8);
        try {
            GSON.toJson(result, GSON.newJsonWriter(writer));
            if (writer != null) {
                writer.close();
            }
        } catch (Throwable th) {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void load() throws IOException {
        if (!this.file.exists()) {
            return;
        }
        BufferedReader reader = Files.newReader(this.file, StandardCharsets.UTF_8);
        try {
            this.map.clear();
            JsonArray contents = (JsonArray) GSON.fromJson(reader, JsonArray.class);
            if (contents != null) {
                Iterator it = contents.iterator();
                while (it.hasNext()) {
                    JsonElement element = (JsonElement) it.next();
                    JsonObject object = GsonHelper.convertToJsonObject(element, "entry");
                    StoredUserEntry<K> entry = createEntry(object);
                    if (entry.getUser() != null) {
                        this.map.put(getKeyForUser(entry.getUser()), entry);
                    }
                }
                if (reader != null) {
                    reader.close();
                }
            } else if (reader != null) {
                reader.close();
            }
        } catch (Throwable th) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }
}
