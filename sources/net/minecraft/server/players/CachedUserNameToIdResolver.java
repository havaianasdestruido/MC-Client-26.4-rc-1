package net.minecraft.server.players;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import net.minecraft.util.StringUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/players/CachedUserNameToIdResolver.class */
public class CachedUserNameToIdResolver implements UserNameToIdResolver {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int GAMEPROFILES_MRU_LIMIT = 1000;
    private static final int GAMEPROFILES_EXPIRATION_MONTHS = 1;
    private final GameProfileRepository profileRepository;
    private final File file;
    private boolean resolveOfflineUsers = true;
    private final Map<String, GameProfileInfo> profilesByName = new ConcurrentHashMap();
    private final Map<UUID, GameProfileInfo> profilesByUUID = new ConcurrentHashMap();
    private final Gson gson = new GsonBuilder().create();
    private final AtomicLong operationCount = new AtomicLong();

    public CachedUserNameToIdResolver(final GameProfileRepository profileRepository, final File file) {
        this.profileRepository = profileRepository;
        this.file = file;
        Lists.reverse(load()).forEach(this::safeAdd);
    }

    private void safeAdd(final GameProfileInfo profileInfo) {
        NameAndId nameAndId = profileInfo.nameAndId();
        profileInfo.setLastAccess(getNextOperation());
        this.profilesByName.put(nameAndId.name().toLowerCase(Locale.ROOT), profileInfo);
        this.profilesByUUID.put(nameAndId.id(), profileInfo);
    }

    private Optional<NameAndId> lookupGameProfile(final GameProfileRepository profileRepository, final String name) {
        if (!StringUtil.isValidPlayerName(name)) {
            return createUnknownProfile(name);
        }
        Optional<NameAndId> profile = profileRepository.findProfileByName(name).map(NameAndId::new);
        if (profile.isEmpty()) {
            return createUnknownProfile(name);
        }
        return profile;
    }

    private Optional<NameAndId> createUnknownProfile(final String name) {
        if (this.resolveOfflineUsers) {
            return Optional.of(NameAndId.createOffline(name));
        }
        return Optional.empty();
    }

    @Override // net.minecraft.server.players.UserNameToIdResolver
    public void resolveOfflineUsers(final boolean value) {
        this.resolveOfflineUsers = value;
    }

    @Override // net.minecraft.server.players.UserNameToIdResolver
    public void add(final NameAndId nameAndId) {
        addInternal(nameAndId);
    }

    private GameProfileInfo addInternal(final NameAndId profile) {
        Calendar c = Calendar.getInstance(TimeZone.getDefault(), Locale.ROOT);
        c.setTime(new Date());
        c.add(2, 1);
        Date expirationDate = c.getTime();
        GameProfileInfo profileInfo = new GameProfileInfo(profile, expirationDate);
        safeAdd(profileInfo);
        save();
        return profileInfo;
    }

    private long getNextOperation() {
        return this.operationCount.incrementAndGet();
    }

    @Override // net.minecraft.server.players.UserNameToIdResolver
    public Optional<NameAndId> get(final String name) {
        Optional<NameAndId> result;
        String userName = name.toLowerCase(Locale.ROOT);
        GameProfileInfo profileInfo = this.profilesByName.get(userName);
        boolean needsSave = false;
        if (profileInfo != null && new Date().getTime() >= profileInfo.expirationDate.getTime()) {
            this.profilesByUUID.remove(profileInfo.nameAndId().id());
            this.profilesByName.remove(profileInfo.nameAndId().name().toLowerCase(Locale.ROOT));
            needsSave = true;
            profileInfo = null;
        }
        if (profileInfo != null) {
            profileInfo.setLastAccess(getNextOperation());
            result = Optional.of(profileInfo.nameAndId());
        } else {
            Optional<NameAndId> profile = lookupGameProfile(this.profileRepository, userName);
            if (profile.isPresent()) {
                result = Optional.of(addInternal(profile.get()).nameAndId());
                needsSave = false;
            } else {
                result = Optional.empty();
            }
        }
        if (needsSave) {
            save();
        }
        return result;
    }

    @Override // net.minecraft.server.players.UserNameToIdResolver
    public Optional<NameAndId> get(final UUID id) {
        GameProfileInfo profileInfo = this.profilesByUUID.get(id);
        if (profileInfo == null) {
            return Optional.empty();
        }
        profileInfo.setLastAccess(getNextOperation());
        return Optional.of(profileInfo.nameAndId());
    }

    private static DateFormat createDateFormat() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
    }

    private List<GameProfileInfo> load() {
        Reader reader;
        List<GameProfileInfo> result = new ArrayList<>();
        try {
            try {
                reader = Files.newReader(this.file, StandardCharsets.UTF_8);
            } catch (FileNotFoundException e) {
            }
        } catch (IOException | JsonParseException e2) {
            LOGGER.warn("Failed to load profile cache {}", this.file, e2);
        }
        try {
            JsonArray entryList = (JsonArray) this.gson.fromJson(reader, JsonArray.class);
            if (entryList != null) {
                DateFormat dateFormat = createDateFormat();
                entryList.forEach(element -> {
                    Optional<GameProfileInfo> readGameProfile = readGameProfile(element, dateFormat);
                    Objects.requireNonNull(result);
                    readGameProfile.ifPresent((v1) -> {
                        r1.add(v1);
                    });
                });
                if (reader != null) {
                    reader.close();
                }
                return result;
            }
            if (reader != null) {
                reader.close();
            }
            return result;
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

    @Override // net.minecraft.server.players.UserNameToIdResolver
    public void save() {
        JsonArray entryList = new JsonArray();
        DateFormat dateFormat = createDateFormat();
        getTopMRUProfiles(1000).forEach(entry -> {
            entryList.add(writeGameProfile(entry, dateFormat));
        });
        String toSave = this.gson.toJson(entryList);
        try {
            Writer writer = Files.newWriter(this.file, StandardCharsets.UTF_8);
            writer.write(toSave);
            if (writer != null) {
                writer.close();
            }
        } catch (IOException e) {
        }
    }

    private Stream<GameProfileInfo> getTopMRUProfiles(final int limit) {
        return ImmutableList.copyOf(this.profilesByUUID.values()).stream().sorted(Comparator.comparing((v0) -> {
            return v0.lastAccess();
        }).reversed()).limit(limit);
    }

    private static JsonElement writeGameProfile(final GameProfileInfo src, final DateFormat dateFormat) {
        JsonObject object = new JsonObject();
        src.nameAndId().appendTo(object);
        object.addProperty("expiresOn", dateFormat.format(src.expirationDate()));
        return object;
    }

    private static Optional<GameProfileInfo> readGameProfile(final JsonElement json, final DateFormat dateFormat) {
        JsonObject object;
        NameAndId nameAndId;
        JsonElement expirationElement;
        if (json.isJsonObject() && (nameAndId = NameAndId.fromJson((object = json.getAsJsonObject()))) != null && (expirationElement = object.get("expiresOn")) != null) {
            String dateAsString = expirationElement.getAsString();
            try {
                Date expirationDate = dateFormat.parse(dateAsString);
                return Optional.of(new GameProfileInfo(nameAndId, expirationDate));
            } catch (ParseException e) {
                LOGGER.warn("Failed to parse date {}", dateAsString, e);
            }
        }
        return Optional.empty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/players/CachedUserNameToIdResolver$GameProfileInfo.class */
    public static class GameProfileInfo {
        private final NameAndId nameAndId;
        private final Date expirationDate;
        private volatile long lastAccess;

        private GameProfileInfo(final NameAndId nameAndId, final Date expirationDate) {
            this.nameAndId = nameAndId;
            this.expirationDate = expirationDate;
        }

        public NameAndId nameAndId() {
            return this.nameAndId;
        }

        public Date expirationDate() {
            return this.expirationDate;
        }

        public void setLastAccess(final long currentOperation) {
            this.lastAccess = currentOperation;
        }

        public long lastAccess() {
            return this.lastAccess;
        }
    }
}
