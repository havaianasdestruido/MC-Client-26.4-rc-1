package com.mojang.realmsclient.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsError;
import com.mojang.realmsclient.dto.BackupList;
import com.mojang.realmsclient.dto.DownloadSessionResponseDto;
import com.mojang.realmsclient.dto.GuardedSerializer;
import com.mojang.realmsclient.dto.InviteCodeList;
import com.mojang.realmsclient.dto.InviteCodeRequestDto;
import com.mojang.realmsclient.dto.Ops;
import com.mojang.realmsclient.dto.OutboundPlayer;
import com.mojang.realmsclient.dto.PendingInvite;
import com.mojang.realmsclient.dto.PendingInvitesList;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.dto.PreferredRegionsDto;
import com.mojang.realmsclient.dto.RealmTierConfigurationDto;
import com.mojang.realmsclient.dto.RealmsConfigurationDto;
import com.mojang.realmsclient.dto.RealmsDescriptionDto;
import com.mojang.realmsclient.dto.RealmsJoinInformation;
import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsRegion;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerList;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.dto.RealmsSetting;
import com.mojang.realmsclient.dto.RealmsSlotUpdateDto;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.RealmsWorldResetDto;
import com.mojang.realmsclient.dto.RegionSelectionPreference;
import com.mojang.realmsclient.dto.RegionSelectionPreferenceDto;
import com.mojang.realmsclient.dto.Subscription;
import com.mojang.realmsclient.dto.UploadInfo;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsHttpException;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.exception.RetryCallException;
import com.mojang.realmsclient.util.UploadTokenCache;
import com.mojang.util.UndashedUuid;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.LenientJsonParser;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/RealmsClient.class */
public class RealmsClient {
    private final CompletableFuture<Set<String>> featureFlags;
    private final String sessionId;
    private final String username;
    private final Minecraft minecraft;
    private static final String WORLDS_RESOURCE_PATH = "worlds";
    private static final String INVITES_RESOURCE_PATH = "invites";
    private static final String MCO_RESOURCE_PATH = "mco";
    private static final String SUBSCRIPTION_RESOURCE = "subscriptions";
    private static final String ACTIVITIES_RESOURCE = "activities";
    private static final String OPS_RESOURCE = "ops";
    private static final String REGIONS_RESOURCE = "regions/ping/stat";
    private static final String PREFERRED_REGION_RESOURCE = "regions/preferredRegions";
    private static final String TRIALS_RESOURCE = "trial";
    private static final String NOTIFICATIONS_RESOURCE = "notifications";
    private static final String FEATURE_FLAGS_RESOURCE = "feature/v1";
    private static final String INVITE_CODES_RESOURCE = "api/v1.0/invite/codes";
    private static final String CONTENT_UPLOAD_RESOURCE = "api/v1.0/realms/$REALM_ID/slots/$SLOT_ID/upload";
    private static final String CONTENT_V2_UPLOAD_FLAG = "v2upload";
    private static final String CONTENT_DOWNLOAD_RESOURCE = "api/v1.0/realms/$REALM_ID/slots/$SLOT_ID/download/latest";
    private static final String CONTENT_V2_DOWNLOAD_FLAG = "download_v2";
    private static final String ACCEPT_HEADER = "Accept";
    private static final String APPLICATION_JSON = "application/json";
    private static final String CLIENT_VERSION_HEADER = "Client-Version";
    private static final String MOJANG_AUTH_HEADER = "x-mojangauth";
    private static final String REALMS_PLATFORM_HEADER = "X-Realms-Platform";
    private static final String PATH_INVITE_CODES_UPDATE = "/update";
    private static final String PATH_INVITE_CODES_DELETE = "/delete/$CODE";
    private static final String PATH_INVITE_CODES_USE = "/use";
    private static final String PATH_LIST_ALL_REALMS = "/listUserWorldsOfType/any";
    private static final String PATH_CREATE_SNAPSHOT_REALM = "/$PARENT_WORLD_ID/createPrereleaseRealm";
    private static final String PATH_SNAPSHOT_ELIGIBLE_REALMS = "/listPrereleaseEligibleWorlds";
    private static final String PATH_INITIALIZE = "/$WORLD_ID/initialize";
    private static final String PATH_GET_LIVESTATS = "/liveplayerlist";
    private static final String PATH_GET_SUBSCRIPTION = "/$WORLD_ID";
    private static final String PATH_OP = "/$WORLD_ID/$PROFILE_UUID";
    private static final String PATH_PUT_INTO_MINIGAMES_MODE = "/minigames/$MINIGAME_ID/$WORLD_ID";
    private static final String PATH_AVAILABLE = "/available";
    private static final String PATH_TEMPLATES = "/templates/$WORLD_TYPE";
    private static final String PATH_WORLD_JOIN = "/v1/$ID/join/pc";
    private static final String PATH_WORLD_GET = "/$ID";
    private static final String PATH_WORLD_INVITES = "/$WORLD_ID";
    private static final String PATH_WORLD_UNINVITE = "/$WORLD_ID/invite/$UUID";
    private static final String PATH_PENDING_INVITES = "/pending";
    private static final String PATH_ACCEPT_INVITE = "/accept/$INVITATION_ID";
    private static final String PATH_REJECT_INVITE = "/reject/$INVITATION_ID";
    private static final String PATH_UNINVITE_MYSELF = "/$WORLD_ID";
    private static final String PATH_WORLD_CONFIGURE = "/$WORLD_ID/configuration";
    private static final String PATH_WORLD_TIER_CONFIGURATION = "/$WORLD_ID/configuration/tier";
    private static final String PATH_WORLD_RENDER_DISTANCE = "/$WORLD_ID/configuration/renderDistance/$RENDER_DISTANCE";
    private static final String PATH_WORLD_SIM_DISTANCE = "/$WORLD_ID/configuration/simDistance/$SIM_DISTANCE";
    private static final String PATH_SLOT = "/$WORLD_ID/slot/$SLOT_ID";
    private static final String PATH_WORLD_OPEN = "/$WORLD_ID/open";
    private static final String PATH_WORLD_CLOSE = "/$WORLD_ID/close";
    private static final String PATH_WORLD_RESET = "/$WORLD_ID/reset";
    private static final String PATH_DELETE_WORLD = "/$WORLD_ID";
    private static final String PATH_WORLD_BACKUPS = "/$WORLD_ID/backups";
    private static final String PATH_WORLD_DOWNLOAD = "/$WORLD_ID/slot/$SLOT_ID/download";
    private static final String PATH_WORLD_UPLOAD = "/$WORLD_ID/backups/upload";
    private static final String PATH_CLIENT_COMPATIBLE = "/client/compatible";
    private static final String PATH_TOS_AGREED = "/tos/agreed";
    private static final String PATH_NEWS = "/v1/news";
    private static final String PATH_MARK_NOTIFICATIONS_SEEN = "/seen";
    private static final String PATH_DISMISS_NOTIFICATIONS = "/dismiss";
    public static final Environment ENVIRONMENT = (Environment) Optional.ofNullable(System.getenv("realms.environment")).or(() -> {
        return Optional.ofNullable(System.getProperty("realms.environment"));
    }).flatMap(Environment::byName).orElse(Environment.PRODUCTION);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static volatile RealmsClient realmsClientInstance = null;
    private static final GuardedSerializer GSON = new GuardedSerializer();

    /* loaded from: client (1).jar:com/mojang/realmsclient/client/RealmsClient$CompatibleVersionResponse.class */
    public enum CompatibleVersionResponse {
        COMPATIBLE,
        OUTDATED,
        OTHER
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/client/RealmsClient$Environment.class */
    public enum Environment {
        PRODUCTION("pc.realms.minecraft.net", "java.frontendlegacy.realms.minecraft-services.net", "java.frontend.realms.minecraft-services.net", "https"),
        STAGE("pc-stage.realms.minecraft.net", "java.frontendlegacy.stage-c2a40e62.realms.minecraft-services.net", "java.frontend.stage-c2a40e62.realms.minecraft-services.net", "https"),
        LOCAL("localhost:8080", "localhost:8080", "localhost:8080", "http");
        
        public final String baseUrl;
        public final String alternativeUrl;
        public final String frontendV2Url;
        public final String protocol;

        Environment(final String baseUrl, final String alternativeUrl, final String frontendV2Url, final String protocol) {
            this.baseUrl = baseUrl;
            this.alternativeUrl = alternativeUrl;
            this.frontendV2Url = frontendV2Url;
            this.protocol = protocol;
        }

        public static Optional<Environment> byName(final String name) {
            String lowerCase = name.toLowerCase(Locale.ROOT);
            boolean z = true;
            switch (lowerCase.hashCode()) {
                case -1897523141:
                    if (lowerCase.equals("staging")) {
                        z = true;
                        break;
                    }
                    break;
                case 103145323:
                    if (lowerCase.equals("local")) {
                        z = true;
                        break;
                    }
                    break;
                case 109757182:
                    if (lowerCase.equals("stage")) {
                        z = true;
                        break;
                    }
                    break;
                case 1753018553:
                    if (lowerCase.equals("production")) {
                        z = false;
                        break;
                    }
                    break;
            }
            switch (z) {
                case false:
                    return Optional.of(PRODUCTION);
                case true:
                    return Optional.of(LOCAL);
                case true:
                case true:
                    return Optional.of(STAGE);
                default:
                    return Optional.empty();
            }
        }
    }

    public static RealmsClient getOrCreate() {
        Minecraft minecraft = Minecraft.getInstance();
        return getOrCreate(minecraft);
    }

    public static RealmsClient getOrCreate(final Minecraft minecraft) {
        String username = minecraft.getUser().getName();
        String sessionId = minecraft.getUser().getSessionId();
        RealmsClient realmsClient = realmsClientInstance;
        if (realmsClient != null) {
            return realmsClient;
        }
        synchronized (RealmsClient.class) {
            RealmsClient rc = realmsClientInstance;
            if (rc != null) {
                return rc;
            }
            RealmsClient rc2 = new RealmsClient(sessionId, username, minecraft);
            realmsClientInstance = rc2;
            return rc2;
        }
    }

    private RealmsClient(final String sessionId, final String username, final Minecraft minecraft) {
        this.sessionId = sessionId;
        this.username = username;
        this.minecraft = minecraft;
        RealmsClientConfig.setProxy(minecraft.getProxy());
        this.featureFlags = CompletableFuture.supplyAsync(this::fetchFeatureFlags, Util.nonCriticalIoPool());
    }

    public Set<String> getFeatureFlags() {
        return this.featureFlags.join();
    }

    public boolean isContentV2UploadEnabled() {
        return getFeatureFlags().contains(CONTENT_V2_UPLOAD_FLAG);
    }

    private boolean isContentV2DownloadEnabled() {
        return getFeatureFlags().contains(CONTENT_V2_DOWNLOAD_FLAG);
    }

    private Set<String> fetchFeatureFlags() {
        if (Minecraft.getInstance().isOfflineDeveloperMode()) {
            return Set.of();
        }
        String asciiUrl = url(FEATURE_FLAGS_RESOURCE, null, false);
        try {
            String returnJson = execute(Request.get(asciiUrl, 5000, 10000));
            JsonArray object = LenientJsonParser.parse(returnJson).getAsJsonArray();
            Set<String> featureFlags = (Set) object.asList().stream().map((v0) -> {
                return v0.getAsString();
            }).collect(Collectors.toSet());
            LOGGER.debug("Fetched Realms feature flags: {}", featureFlags);
            return featureFlags;
        } catch (RealmsServiceException e) {
            LOGGER.error("Failed to fetch Realms feature flags", e);
            return Set.of();
        } catch (Exception e2) {
            LOGGER.error("Could not parse Realms feature flags", e2);
            return Set.of();
        }
    }

    public RealmsServerList listRealms() throws RealmsServiceException {
        String asciiUrl = url(WORLDS_RESOURCE_PATH);
        if (RealmsMainScreen.isSnapshot()) {
            asciiUrl = asciiUrl + "/listUserWorldsOfType/any";
        }
        String json = execute(Request.get(asciiUrl));
        return RealmsServerList.parse(GSON, json);
    }

    public List<RealmsServer> listSnapshotEligibleRealms() throws RealmsServiceException {
        String asciiUrl = url("worlds/listPrereleaseEligibleWorlds");
        String json = execute(Request.get(asciiUrl));
        return RealmsServerList.parse(GSON, json).servers();
    }

    public RealmsServer createSnapshotRealm(final Long parentId) throws RealmsServiceException {
        String parentIdString = String.valueOf(parentId);
        String url = url("worlds" + PATH_CREATE_SNAPSHOT_REALM.replace("$PARENT_WORLD_ID", parentIdString));
        return RealmsServer.parse(GSON, execute(Request.post(url, parentIdString)));
    }

    public List<RealmsNotification> getNotifications() throws RealmsServiceException {
        String endpoint = url(NOTIFICATIONS_RESOURCE);
        String responseJson = execute(Request.get(endpoint));
        return RealmsNotification.parseList(responseJson);
    }

    private static JsonArray uuidListToJsonArray(final List<UUID> uuids) {
        JsonArray array = new JsonArray();
        for (UUID uuid : uuids) {
            if (uuid != null) {
                array.add(uuid.toString());
            }
        }
        return array;
    }

    public void notificationsSeen(final List<UUID> notificationUuids) throws RealmsServiceException {
        String endpoint = url("notifications/seen");
        execute(Request.post(endpoint, GSON.toJson((JsonElement) uuidListToJsonArray(notificationUuids))));
    }

    public void notificationsDismiss(final List<UUID> notificationUuids) throws RealmsServiceException {
        String endpoint = url("notifications/dismiss");
        execute(Request.post(endpoint, GSON.toJson((JsonElement) uuidListToJsonArray(notificationUuids))));
    }

    public RealmsServer getOwnRealm(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_GET.replace("$ID", String.valueOf(realmId)));
        String json = execute(Request.get(asciiUrl));
        return RealmsServer.parse(GSON, json);
    }

    public RealmTierConfigurationDto getRealmTierConfiguration(final long realmId) throws RealmsServiceException {
        RealmTierConfigurationDto tierConfiguration;
        String asciiUrl = url("worlds" + PATH_WORLD_TIER_CONFIGURATION.replace("$WORLD_ID", String.valueOf(realmId)));
        String json = execute(Request.get(asciiUrl));
        try {
            tierConfiguration = (RealmTierConfigurationDto) GSON.fromJson(json, RealmTierConfigurationDto.class);
        } catch (Exception e) {
            LOGGER.error("Could not parse Realm tier configuration", e);
        }
        if (tierConfiguration != null && tierConfiguration.renderDistance() != null && tierConfiguration.simDistance() != null) {
            return tierConfiguration;
        }
        LOGGER.error("Could not parse Realm tier configuration: {}", json);
        throw new RealmsServiceException(RealmsError.CustomError.configurationError());
    }

    public void updateRenderDistance(final long realmId, final int renderDistance) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_RENDER_DISTANCE.replace("$WORLD_ID", String.valueOf(realmId)).replace("$RENDER_DISTANCE", String.valueOf(renderDistance)));
        execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE));
    }

    public void updateSimulationDistance(final long realmId, final int simulationDistance) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_SIM_DISTANCE.replace("$WORLD_ID", String.valueOf(realmId)).replace("$SIM_DISTANCE", String.valueOf(simulationDistance)));
        execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE));
    }

    public PreferredRegionsDto getPreferredRegionSelections() throws RealmsServiceException {
        RealmsRegion[] values;
        String asciiUrl = url(PREFERRED_REGION_RESOURCE);
        String json = execute(Request.get(asciiUrl));
        try {
            PreferredRegionsDto preferredRegionsDto = (PreferredRegionsDto) GSON.fromJson(json, PreferredRegionsDto.class);
            if (preferredRegionsDto == null) {
                return PreferredRegionsDto.empty();
            }
            Set<RealmsRegion> regionsInResponse = (Set) preferredRegionsDto.regionData().stream().map((v0) -> {
                return v0.region();
            }).collect(Collectors.toSet());
            for (RealmsRegion region : RealmsRegion.values()) {
                if (region != RealmsRegion.INVALID_REGION && !regionsInResponse.contains(region)) {
                    LOGGER.debug("No realms region matching {} in server response", region);
                }
            }
            return preferredRegionsDto;
        } catch (Exception e) {
            LOGGER.error("Could not parse PreferredRegionSelections", e);
            return PreferredRegionsDto.empty();
        }
    }

    public RealmsServerPlayerLists getLiveStats() throws RealmsServiceException {
        String asciiUrl = url("activities/liveplayerlist");
        String json = execute(Request.get(asciiUrl));
        return RealmsServerPlayerLists.parse(json);
    }

    public RealmsJoinInformation join(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_JOIN.replace("$ID", realmId));
        String json = execute(Request.get(asciiUrl, 5000, 30000));
        return RealmsJoinInformation.parse(GSON, json);
    }

    public void initializeRealm(final long realmId, final String name, final String motd) throws RealmsServiceException {
        RealmsDescriptionDto realmsDescription = new RealmsDescriptionDto(name, motd);
        String asciiUrl = url("worlds" + PATH_INITIALIZE.replace("$WORLD_ID", String.valueOf(realmId)));
        String json = GSON.toJson(realmsDescription);
        execute(Request.post(asciiUrl, json, 5000, 10000));
    }

    public boolean hasParentalConsent() throws RealmsServiceException {
        String asciiUrl = url("mco/available");
        String json = execute(Request.get(asciiUrl));
        return Boolean.parseBoolean(json);
    }

    public CompatibleVersionResponse clientCompatible() throws RealmsServiceException {
        String asciiUrl = url("mco/client/compatible");
        String response = execute(Request.get(asciiUrl));
        try {
            CompatibleVersionResponse result = CompatibleVersionResponse.valueOf(response);
            return result;
        } catch (IllegalArgumentException e) {
            throw new RealmsServiceException(RealmsError.CustomError.unknownCompatibilityResponse(response));
        }
    }

    public void uninvite(final long realmId, final UUID profileId) throws RealmsServiceException {
        String asciiUrl = url("invites" + PATH_WORLD_UNINVITE.replace("$WORLD_ID", String.valueOf(realmId)).replace("$UUID", UndashedUuid.toString(profileId)));
        execute(Request.delete(asciiUrl));
    }

    public void uninviteMyselfFrom(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(realmId)));
        execute(Request.delete(asciiUrl));
    }

    public List<PlayerInfo> invite(final long realmId, final String profileName) throws RealmsServiceException {
        OutboundPlayer playerInfo = new OutboundPlayer();
        playerInfo.name = profileName;
        String asciiUrl = url("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(realmId)));
        String json = execute(Request.post(asciiUrl, GSON.toJson(playerInfo)));
        return RealmsServer.parse(GSON, json).players;
    }

    public InviteCodeList inviteCodes(final long realmId) throws RealmsServiceException {
        Request<?> request = inviteCodesRequest(realmId);
        String json = execute(request);
        return InviteCodeList.parse(json);
    }

    private Request<?> inviteCodesRequest(final long realmId) {
        String asciiUrl = frontendV2Url(INVITE_CODES_RESOURCE, "realmId=" + realmId);
        return frontendV2Request(Request.get(asciiUrl), this.minecraft.getUser().getAccessToken());
    }

    private static Request<?> frontendV2Request(final Request<?> request, final String accessToken) {
        request.connection.setRequestProperty(MOJANG_AUTH_HEADER, accessToken);
        if (ENVIRONMENT == Environment.LOCAL) {
            request.connection.setRequestProperty(REALMS_PLATFORM_HEADER, "Java");
        }
        return request;
    }

    public void createInviteCode(final long realmId, final boolean enabled, final Instant expiration) throws RealmsServiceException {
        InviteCodeRequestDto request = new InviteCodeRequestDto(null, realmId, enabled, expiration == null ? null : Long.valueOf(expiration.toEpochMilli()));
        String asciiUrl = frontendV2Url(INVITE_CODES_RESOURCE, null);
        execute(frontendV2Request(Request.post(asciiUrl, GSON.toJson(request)), this.minecraft.getUser().getAccessToken()));
    }

    public void updateInviteCode(final long realmId, final String code, final boolean enabled, final Instant expiration) throws RealmsServiceException {
        InviteCodeRequestDto request = new InviteCodeRequestDto(code, realmId, enabled, expiration == null ? null : Long.valueOf(expiration.toEpochMilli()));
        String asciiUrl = frontendV2Url("api/v1.0/invite/codes/update", null);
        execute(frontendV2Request(Request.post(asciiUrl, GSON.toJson(request)), this.minecraft.getUser().getAccessToken()));
    }

    public void deleteInviteCode(final String code) throws RealmsServiceException {
        String asciiUrl = frontendV2Url("api/v1.0/invite/codes" + PATH_INVITE_CODES_DELETE.replace("$CODE", code), null);
        execute(frontendV2Request(Request.delete(asciiUrl), this.minecraft.getUser().getAccessToken()));
    }

    public void redeemInviteCode(final String code) throws RealmsServiceException {
        String asciiUrl = frontendV2Url("api/v1.0/invite/codes/use", null) + "/" + code.trim();
        Request<?> request = frontendV2Request(Request.post(asciiUrl, LocalTime.ROOT_LOCALE), this.minecraft.getUser().getAccessToken());
        request.connection.setRequestProperty(ACCEPT_HEADER, APPLICATION_JSON);
        execute(request);
    }

    public BackupList backupsFor(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_BACKUPS.replace("$WORLD_ID", String.valueOf(realmId)));
        String json = execute(Request.get(asciiUrl));
        return BackupList.parse(json);
    }

    public void updateConfiguration(final long realmId, final String name, final String description, final RegionSelectionPreferenceDto regionSelectionPreference, final int slotId, final RealmsWorldOptions options, final List<RealmsSetting> settings) throws RealmsServiceException {
        RegionSelectionPreferenceDto preferenceDto = regionSelectionPreference != null ? regionSelectionPreference : new RegionSelectionPreferenceDto(RegionSelectionPreference.DEFAULT_SELECTION, null);
        RealmsDescriptionDto realmsDescription = new RealmsDescriptionDto(name, description);
        RealmsSlotUpdateDto slotUpdateDto = new RealmsSlotUpdateDto(slotId, options, RealmsSetting.isHardcore(settings));
        RealmsConfigurationDto realmsConfiguration = new RealmsConfigurationDto(slotUpdateDto, settings, preferenceDto, realmsDescription);
        String asciiUrl = url("worlds" + PATH_WORLD_CONFIGURE.replace("$WORLD_ID", String.valueOf(realmId)));
        execute(Request.post(asciiUrl, GSON.toJson(realmsConfiguration)));
    }

    public void updateSlot(final long realmId, final int slotId, final RealmsWorldOptions options, final List<RealmsSetting> settings) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_SLOT.replace("$WORLD_ID", String.valueOf(realmId)).replace("$SLOT_ID", String.valueOf(slotId)));
        String json = GSON.toJson(new RealmsSlotUpdateDto(slotId, options, RealmsSetting.isHardcore(settings)));
        execute(Request.post(asciiUrl, json));
    }

    public boolean switchSlot(final long realmId, final int slot) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_SLOT.replace("$WORLD_ID", String.valueOf(realmId)).replace("$SLOT_ID", String.valueOf(slot)));
        String json = execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE));
        return Boolean.valueOf(json).booleanValue();
    }

    public void restoreWorld(final long realmId, final String backupId) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_BACKUPS.replace("$WORLD_ID", String.valueOf(realmId)), "backupId=" + backupId);
        execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE, 40000, 600000));
    }

    public WorldTemplatePaginatedList fetchWorldTemplates(final int page, final int pageSize, final RealmsServer.WorldType type) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_TEMPLATES.replace("$WORLD_TYPE", type.toString()), String.format(Locale.ROOT, "page=%d&pageSize=%d", Integer.valueOf(page), Integer.valueOf(pageSize)));
        String json = execute(Request.get(asciiUrl));
        return WorldTemplatePaginatedList.parse(json);
    }

    public Boolean putIntoMinigameMode(final long realmId, final String minigameId) throws RealmsServiceException {
        String path = PATH_PUT_INTO_MINIGAMES_MODE.replace("$MINIGAME_ID", minigameId).replace("$WORLD_ID", String.valueOf(realmId));
        String asciiUrl = url("worlds" + path);
        return Boolean.valueOf(execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE)));
    }

    public Ops op(final long realmId, final UUID profileId) throws RealmsServiceException {
        String path = PATH_OP.replace("$WORLD_ID", String.valueOf(realmId)).replace("$PROFILE_UUID", UndashedUuid.toString(profileId));
        String asciiUrl = url("ops" + path);
        return Ops.parse(execute(Request.post(asciiUrl, LocalTime.ROOT_LOCALE)));
    }

    public Ops deop(final long realmId, final UUID profileId) throws RealmsServiceException {
        String path = PATH_OP.replace("$WORLD_ID", String.valueOf(realmId)).replace("$PROFILE_UUID", UndashedUuid.toString(profileId));
        String asciiUrl = url("ops" + path);
        return Ops.parse(execute(Request.delete(asciiUrl)));
    }

    public Boolean open(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_OPEN.replace("$WORLD_ID", String.valueOf(realmId)));
        String json = execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE));
        return Boolean.valueOf(json);
    }

    public Boolean close(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_CLOSE.replace("$WORLD_ID", String.valueOf(realmId)));
        String json = execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE));
        return Boolean.valueOf(json);
    }

    public Boolean resetWorldWithTemplate(final long realmId, final String worldTemplateId) throws RealmsServiceException {
        RealmsWorldResetDto worldReset = new RealmsWorldResetDto(null, Long.valueOf(worldTemplateId).longValue(), -1, false, Set.of());
        String asciiUrl = url("worlds" + PATH_WORLD_RESET.replace("$WORLD_ID", String.valueOf(realmId)));
        String json = execute(Request.post(asciiUrl, GSON.toJson(worldReset), 30000, 80000));
        return Boolean.valueOf(json);
    }

    public Subscription subscriptionFor(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(realmId)));
        String json = execute(Request.get(asciiUrl));
        return Subscription.parse(json);
    }

    public int pendingInvitesCount() throws RealmsServiceException {
        return pendingInvites().pendingInvites().size();
    }

    public PendingInvitesList pendingInvites() throws RealmsServiceException {
        String asciiUrl = url("invites/pending");
        String json = execute(Request.get(asciiUrl));
        PendingInvitesList list = PendingInvitesList.parse(json);
        list.pendingInvites().removeIf(this::isBlocked);
        return list;
    }

    private boolean isBlocked(final PendingInvite invite) {
        return this.minecraft.getPlayerSocialManager().isBlocked(invite.realmOwnerUuid());
    }

    public void acceptInvitation(final String invitationId) throws RealmsServiceException {
        String asciiUrl = url("invites" + PATH_ACCEPT_INVITE.replace("$INVITATION_ID", invitationId));
        execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE));
    }

    public WorldDownload requestDownloadInfo(final long realmId, final int slotId) throws RealmsServiceException {
        if (isContentV2DownloadEnabled()) {
            return requestContentV2DownloadInfo(realmId, slotId);
        }
        String asciiUrl = url("worlds" + PATH_WORLD_DOWNLOAD.replace("$WORLD_ID", String.valueOf(realmId)).replace("$SLOT_ID", String.valueOf(slotId)));
        String json = execute(Request.get(asciiUrl));
        return WorldDownload.parse(json);
    }

    private WorldDownload requestContentV2DownloadInfo(final long realmId, final int slotId) throws RealmsServiceException {
        DownloadSessionResponseDto.Result result;
        String resource = CONTENT_DOWNLOAD_RESOURCE.replace("$REALM_ID", String.valueOf(realmId)).replace("$SLOT_ID", String.valueOf(slotId));
        String json = execute(contentV2Request(resource, "type=Vanilla", LocalTime.ROOT_LOCALE), true);
        try {
            DownloadSessionResponseDto responseDto = (DownloadSessionResponseDto) GSON.fromJson(json, DownloadSessionResponseDto.class);
            result = responseDto == null ? null : responseDto.result();
        } catch (JsonParseException e) {
            LOGGER.error("Could not parse Realms download session", e);
        }
        if (result != null && "Ready".equals(result.status()) && result.downloadUrl() != null) {
            return new WorldDownload(result.downloadUrl(), (String) Objects.requireNonNullElse(result.resourcePackUrl(), LocalTime.ROOT_LOCALE), (String) Objects.requireNonNullElse(result.resourcePackHash(), LocalTime.ROOT_LOCALE));
        }
        LOGGER.error("Realms download session was not ready: {}", result == null ? null : result.status());
        throw new RealmsServiceException(RealmsError.CustomError.downloadFailed());
    }

    private Request<?> contentV2Request(final String resource, final String queryString, final String body) {
        Request<?> request = frontendV2Request(Request.post(frontendV2Url(resource, queryString), body), this.minecraft.getUser().getAccessToken());
        request.connection.setRequestProperty(CLIENT_VERSION_HEADER, SharedConstants.getCurrentVersion().name());
        request.connection.setRequestProperty(REALMS_PLATFORM_HEADER, "Java");
        request.connection.setInstanceFollowRedirects(false);
        return request;
    }

    public UploadInfo requestUploadInfo(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("worlds" + PATH_WORLD_UPLOAD.replace("$WORLD_ID", String.valueOf(realmId)));
        String uploadToken = UploadTokenCache.get(realmId);
        UploadInfo uploadInfo = UploadInfo.parse(execute(Request.put(asciiUrl, UploadInfo.createRequest(uploadToken))));
        if (uploadInfo != null) {
            UploadTokenCache.put(realmId, uploadInfo.token());
        }
        return uploadInfo;
    }

    public CompletableFuture<String> createContentV2UploadSession(final long realmId, final int slotId, final String archiveFormat) {
        String resource = CONTENT_UPLOAD_RESOURCE.replace("$REALM_ID", String.valueOf(realmId)).replace("$SLOT_ID", String.valueOf(slotId));
        JsonObject body = new JsonObject();
        body.addProperty("archiveFormat", archiveFormat);
        Request<?> request = contentV2Request(resource, null, body.toString());
        CompletableFuture<String> response = CompletableFuture.supplyAsync(() -> {
            try {
                return execute(request, true);
            } catch (RealmsServiceException e) {
                throw new CompletionException(e);
            }
        }, Util.nonCriticalIoPool());
        response.whenComplete(result, error -> {
            if (error != null) {
                request.cancel();
            }
        });
        return response;
    }

    public void rejectInvitation(final String invitationId) throws RealmsServiceException {
        String asciiUrl = url("invites" + PATH_REJECT_INVITE.replace("$INVITATION_ID", invitationId));
        execute(Request.put(asciiUrl, LocalTime.ROOT_LOCALE));
    }

    public void agreeToTos() throws RealmsServiceException {
        String asciiUrl = url("mco/tos/agreed");
        execute(Request.post(asciiUrl, LocalTime.ROOT_LOCALE));
    }

    public RealmsNews getNews() throws RealmsServiceException {
        String asciiUrl = url("mco/v1/news");
        String returnJson = execute(Request.get(asciiUrl, 5000, 10000));
        return RealmsNews.parse(returnJson);
    }

    public void sendPingResults(final PingResult pingResult) throws RealmsServiceException {
        String asciiUrl = url(REGIONS_RESOURCE);
        execute(Request.post(asciiUrl, GSON.toJson(pingResult)));
    }

    public Boolean trialAvailable() throws RealmsServiceException {
        String asciiUrl = url(TRIALS_RESOURCE);
        String json = execute(Request.get(asciiUrl));
        return Boolean.valueOf(json);
    }

    public void deleteRealm(final long realmId) throws RealmsServiceException {
        String asciiUrl = url("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(realmId)));
        execute(Request.delete(asciiUrl));
    }

    private String url(final String path) throws RealmsServiceException {
        return url(path, null);
    }

    private String url(final String path, final String queryString) {
        return url(path, queryString, getFeatureFlags().contains("realms_in_aks"));
    }

    private static String url(final String path, final String queryString, final boolean useAlternativeURL) {
        try {
            return new URI(ENVIRONMENT.protocol, useAlternativeURL ? ENVIRONMENT.alternativeUrl : ENVIRONMENT.baseUrl, "/" + path, queryString, null).toASCIIString();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException(path, e);
        }
    }

    private static String frontendV2Url(final String path, final String queryString) {
        try {
            return new URI(ENVIRONMENT.protocol, ENVIRONMENT.frontendV2Url, "/" + path, queryString, null).toASCIIString();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException(path, e);
        }
    }

    private String execute(final Request<?> request) throws RealmsServiceException {
        return execute(request, false);
    }

    private String execute(final Request<?> request, final boolean requireOkResponse) throws RealmsServiceException {
        request.cookie("sid", this.sessionId);
        request.cookie("user", this.username);
        WorldVersion version = SharedConstants.getCurrentVersion();
        request.cookie("version", version.name());
        request.addVersionHeaders(version.id(), version.protocolVersion(), RealmsMainScreen.isSnapshot());
        try {
            int responseCode = request.responseCode();
            String retryAfterHeader = requireOkResponse ? request.getHeader("Retry-After") : null;
            if (responseCode == 503 || responseCode == 277) {
                int pauseTime = request.getRetryAfterHeader();
                throw new RetryCallException(pauseTime, responseCode, retryAfterHeader);
            }
            String responseText = request.text();
            if (requireOkResponse && (responseCode < 200 || responseCode >= 300)) {
                throw new RealmsServiceException(RealmsError.CustomError.noPayload(responseCode), retryAfterHeader);
            }
            if (responseCode < 200 || responseCode >= 300) {
                if (responseCode == 401) {
                    String authenticationHeader = request.getHeader("WWW-Authenticate");
                    LOGGER.info("Could not authorize you against Realms server: {}", authenticationHeader);
                    throw new RealmsServiceException(new RealmsError.AuthenticationError(authenticationHeader));
                }
                String contentType = request.connection.getContentType();
                if (contentType != null && contentType.startsWith("text/html")) {
                    throw new RealmsServiceException(RealmsError.CustomError.htmlPayload(responseCode, responseText));
                }
                RealmsError error = RealmsError.parse(responseCode, responseText);
                throw new RealmsServiceException(error);
            }
            return responseText;
        } catch (RealmsHttpException e) {
            throw new RealmsServiceException(RealmsError.CustomError.connectivityError(e));
        }
    }
}
