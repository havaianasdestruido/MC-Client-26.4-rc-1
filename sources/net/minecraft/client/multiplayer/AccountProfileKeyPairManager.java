package net.minecraft.client.multiplayer;

import com.google.common.base.Strings;
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.minecraft.InsecurePublicKeyException;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.response.KeyPairResponse;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.security.PublicKey;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.TemporalAmount;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.DevUtil;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.Util;
import net.minecraft.util.crypto.CryptException;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.world.entity.player.ProfileKeyPair;
import net.minecraft.world.entity.player.ProfilePublicKey;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/AccountProfileKeyPairManager.class */
public class AccountProfileKeyPairManager implements ProfileKeyPairManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Duration MINIMUM_PROFILE_KEY_REFRESH_INTERVAL = Duration.ofHours(1);
    private static final Path PROFILE_KEY_PAIR_DIR = Path.of("profilekeys", new String[0]);
    private final UserApiService userApiService;
    private final Path profileKeyPairPath;
    private CompletableFuture<Optional<ProfileKeyPair>> keyPair = CompletableFuture.completedFuture(Optional.empty());
    private Instant nextProfileKeyRefreshTime = Instant.EPOCH;

    public AccountProfileKeyPairManager(final UserApiService userApiService, final UUID profileId, final Path gameDirectory) {
        this.userApiService = userApiService;
        this.profileKeyPairPath = gameDirectory.resolve(PROFILE_KEY_PAIR_DIR).resolve(String.valueOf(profileId) + ".json");
    }

    @Override // net.minecraft.client.multiplayer.ProfileKeyPairManager
    public CompletableFuture<Optional<ProfileKeyPair>> prepareKeyPair() {
        this.nextProfileKeyRefreshTime = Instant.now().plus((TemporalAmount) MINIMUM_PROFILE_KEY_REFRESH_INTERVAL);
        this.keyPair = this.keyPair.thenCompose(this::readOrFetchProfileKeyPair);
        return this.keyPair;
    }

    @Override // net.minecraft.client.multiplayer.ProfileKeyPairManager
    public boolean shouldRefreshKeyPair() {
        if (this.keyPair.isDone() && Instant.now().isAfter(this.nextProfileKeyRefreshTime)) {
            return ((Boolean) this.keyPair.join().map((v0) -> {
                return v0.dueRefresh();
            }).orElse(true)).booleanValue();
        }
        return false;
    }

    private CompletableFuture<Optional<ProfileKeyPair>> readOrFetchProfileKeyPair(final Optional<ProfileKeyPair> cachedKeyPair) {
        return CompletableFuture.supplyAsync(() -> {
            if (cachedKeyPair.isPresent() && !((ProfileKeyPair) cachedKeyPair.get()).dueRefresh()) {
                if (!DevUtil.IS_RUNNING_IN_IDE) {
                    writeProfileKeyPair(null);
                }
                return cachedKeyPair;
            }
            try {
                ProfileKeyPair fetchedKeyPair = fetchProfileKeyPair(this.userApiService);
                writeProfileKeyPair(fetchedKeyPair);
                return Optional.ofNullable(fetchedKeyPair);
            } catch (IOException | CryptException | MinecraftClientException e) {
                LOGGER.error("Failed to retrieve profile key pair", e);
                writeProfileKeyPair(null);
                return cachedKeyPair;
            }
        }, Util.nonCriticalIoPool());
    }

    private Optional<ProfileKeyPair> readProfileKeyPair() {
        if (Files.notExists(this.profileKeyPairPath, new LinkOption[0])) {
            return Optional.empty();
        }
        try {
            BufferedReader bufferedReader = Files.newBufferedReader(this.profileKeyPairPath);
            Optional<ProfileKeyPair> result = ProfileKeyPair.CODEC.parse(JsonOps.INSTANCE, StrictJsonParser.parse(bufferedReader)).result();
            if (bufferedReader != null) {
                bufferedReader.close();
            }
            return result;
        } catch (Exception e) {
            LOGGER.error("Failed to read profile key pair file {}", this.profileKeyPairPath, e);
            return Optional.empty();
        }
    }

    private void writeProfileKeyPair(final ProfileKeyPair profileKeyPair) {
        try {
            Files.deleteIfExists(this.profileKeyPairPath);
        } catch (IOException e) {
            LOGGER.error("Failed to delete profile key pair file {}", this.profileKeyPairPath, e);
        }
        if (profileKeyPair == null || !DevUtil.IS_RUNNING_IN_IDE) {
            return;
        }
        ProfileKeyPair.CODEC.encodeStart(JsonOps.INSTANCE, profileKeyPair).ifSuccess(jsonStr -> {
            try {
                Files.createDirectories(this.profileKeyPairPath.getParent(), new FileAttribute[0]);
                Files.writeString(this.profileKeyPairPath, jsonStr.toString(), new OpenOption[0]);
            } catch (Exception e2) {
                LOGGER.error("Failed to write profile key pair file {}", this.profileKeyPairPath, e2);
            }
        });
    }

    private ProfileKeyPair fetchProfileKeyPair(final UserApiService userApiService) throws CryptException, IOException {
        KeyPairResponse keyPair = userApiService.getKeyPair();
        if (keyPair != null) {
            ProfilePublicKey.Data publicKeyData = parsePublicKey(keyPair);
            return new ProfileKeyPair(SigningCryptoUtils.stringToPemRsaPrivateKey(keyPair.keyPair().privateKey()), new ProfilePublicKey(publicKeyData), Instant.parse(keyPair.refreshedAfter()));
        }
        return null;
    }

    private static ProfilePublicKey.Data parsePublicKey(final KeyPairResponse response) throws CryptException {
        KeyPairResponse.KeyPair keyPair = response.keyPair();
        if (keyPair == null || Strings.isNullOrEmpty(keyPair.publicKey()) || response.publicKeySignature() == null || response.publicKeySignature().array().length == 0) {
            throw new CryptException(new InsecurePublicKeyException.MissingException("Missing public key"));
        }
        try {
            Instant expiresAt = Instant.parse(response.expiresAt());
            PublicKey key = SigningCryptoUtils.stringToRsaPublicKey(keyPair.publicKey());
            ByteBuffer signature = response.publicKeySignature();
            return new ProfilePublicKey.Data(expiresAt, key, signature.array());
        } catch (IllegalArgumentException | DateTimeException e) {
            throw new CryptException(e);
        }
    }
}
