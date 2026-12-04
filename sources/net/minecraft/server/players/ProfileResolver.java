package net.minecraft.server.players;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.SessionService;
import com.mojang.authlib.services.ProfileResult;
import com.mojang.datafixers.util.Either;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.StringUtil;

/* loaded from: client (1).jar:net/minecraft/server/players/ProfileResolver.class */
public interface ProfileResolver {
    Optional<GameProfile> fetchByName(String name);

    Optional<GameProfile> fetchById(UUID id);

    default Optional<GameProfile> fetchByNameOrId(final Either<String, UUID> nameOrId) {
        return (Optional) nameOrId.map(this::fetchByName, this::fetchById);
    }

    /* loaded from: client (1).jar:net/minecraft/server/players/ProfileResolver$Cached.class */
    public static class Cached implements ProfileResolver {
        private final LoadingCache<String, Optional<GameProfile>> profileCacheByName;
        private final LoadingCache<UUID, Optional<GameProfile>> profileCacheById;

        public Cached(final SessionService sessionService, final UserNameToIdResolver nameToIdCache) {
            this.profileCacheById = CacheBuilder.newBuilder().expireAfterAccess(Duration.ofMinutes(10L)).maximumSize(256L).build(new CacheLoader<UUID, Optional<GameProfile>>(this) { // from class: net.minecraft.server.players.ProfileResolver.Cached.1
                {
                    Objects.requireNonNull(this);
                }

                public Optional<GameProfile> load(final UUID profileId) {
                    ProfileResult result = sessionService.fetchProfile(profileId, true);
                    return Optional.ofNullable(result).map((v0) -> {
                        return v0.profile();
                    });
                }
            });
            this.profileCacheByName = CacheBuilder.newBuilder().expireAfterAccess(Duration.ofMinutes(10L)).maximumSize(256L).build(new CacheLoader<String, Optional<GameProfile>>(this) { // from class: net.minecraft.server.players.ProfileResolver.Cached.2
                final /* synthetic */ Cached this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                public Optional<GameProfile> load(final String name) {
                    return nameToIdCache.get(name).flatMap(nameAndId -> {
                        return (Optional) this.this$0.profileCacheById.getUnchecked(nameAndId.id());
                    });
                }
            });
        }

        @Override // net.minecraft.server.players.ProfileResolver
        public Optional<GameProfile> fetchByName(final String name) {
            if (StringUtil.isValidPlayerName(name)) {
                return (Optional) this.profileCacheByName.getUnchecked(name);
            }
            return Optional.empty();
        }

        @Override // net.minecraft.server.players.ProfileResolver
        public Optional<GameProfile> fetchById(final UUID id) {
            return (Optional) this.profileCacheById.getUnchecked(id);
        }
    }
}
