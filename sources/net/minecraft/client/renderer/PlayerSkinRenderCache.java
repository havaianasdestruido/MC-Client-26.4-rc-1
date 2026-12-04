package net.minecraft.client.renderer;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;

/* loaded from: client (1).jar:net/minecraft/client/renderer/PlayerSkinRenderCache.class */
public class PlayerSkinRenderCache {
    public static final RenderType DEFAULT_PLAYER_SKIN_RENDER_TYPE = playerSkinRenderType(DefaultPlayerSkin.getDefaultSkin());
    public static final Duration CACHE_DURATION = Duration.ofMinutes(5);
    private final LoadingCache<ResolvableProfile, CompletableFuture<Optional<RenderInfo>>> renderInfoCache = CacheBuilder.newBuilder().expireAfterAccess(CACHE_DURATION).build(new CacheLoader<ResolvableProfile, CompletableFuture<Optional<RenderInfo>>>(this) { // from class: net.minecraft.client.renderer.PlayerSkinRenderCache.1
        final /* synthetic */ PlayerSkinRenderCache this$0;

        {
            Objects.requireNonNull(this);
            this.this$0 = this;
        }

        public CompletableFuture<Optional<RenderInfo>> load(final ResolvableProfile profile) {
            return profile.resolveProfile(this.this$0.profileResolver).thenCompose(resolvedProfile -> {
                return this.this$0.skinManager.get(resolvedProfile).thenApply(playerSkin -> {
                    return playerSkin.map(skin -> {
                        return new RenderInfo(this.this$0, resolvedProfile, skin, profile.skinPatch());
                    });
                });
            });
        }
    });
    private final LoadingCache<ResolvableProfile, RenderInfo> defaultSkinCache = CacheBuilder.newBuilder().expireAfterAccess(CACHE_DURATION).build(new CacheLoader<ResolvableProfile, RenderInfo>(this) { // from class: net.minecraft.client.renderer.PlayerSkinRenderCache.2
        final /* synthetic */ PlayerSkinRenderCache this$0;

        {
            Objects.requireNonNull(this);
            this.this$0 = this;
        }

        public RenderInfo load(final ResolvableProfile profile) {
            GameProfile temporaryProfile = profile.partialProfile();
            return new RenderInfo(this.this$0, temporaryProfile, DefaultPlayerSkin.get(temporaryProfile), profile.skinPatch());
        }
    });
    private final TextureManager textureManager;
    private final SkinManager skinManager;
    private final ProfileResolver profileResolver;

    public PlayerSkinRenderCache(final TextureManager textureManager, final SkinManager skinManager, final ProfileResolver profileResolver) {
        this.textureManager = textureManager;
        this.skinManager = skinManager;
        this.profileResolver = profileResolver;
    }

    public RenderInfo getOrDefault(final ResolvableProfile profile) {
        RenderInfo result = lookup(profile).getNow(Optional.empty()).orElse(null);
        if (result != null) {
            return result;
        }
        return (RenderInfo) this.defaultSkinCache.getUnchecked(profile);
    }

    public Supplier<RenderInfo> createLookup(final ResolvableProfile profile) {
        RenderInfo defaultForProfile = (RenderInfo) this.defaultSkinCache.getUnchecked(profile);
        CompletableFuture<Optional<RenderInfo>> future = (CompletableFuture) this.renderInfoCache.getUnchecked(profile);
        Optional<RenderInfo> currentValue = future.getNow(null);
        if (currentValue != null) {
            RenderInfo finalValue = currentValue.orElse(defaultForProfile);
            return () -> {
                return finalValue;
            };
        }
        return () -> {
            return (RenderInfo) ((Optional) future.getNow(Optional.empty())).orElse(defaultForProfile);
        };
    }

    public Supplier<PlayerSkin> createSkinLookup(final ResolvableProfile profile) {
        Supplier<RenderInfo> lookup = createLookup(profile);
        return () -> {
            return ((RenderInfo) lookup.get()).playerSkin();
        };
    }

    public CompletableFuture<Optional<RenderInfo>> lookup(final ResolvableProfile profile) {
        return (CompletableFuture) this.renderInfoCache.getUnchecked(profile);
    }

    private static RenderType playerSkinRenderType(final PlayerSkin playerSkin) {
        return SkullBlockRenderer.getPlayerSkinRenderType(playerSkin.body().texturePath());
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/PlayerSkinRenderCache$RenderInfo.class */
    public final class RenderInfo {
        private final GameProfile gameProfile;
        private final PlayerSkin playerSkin;
        private RenderType itemRenderType;
        private GpuTextureView textureView;
        private GlyphRenderTypes glyphRenderTypes;
        final /* synthetic */ PlayerSkinRenderCache this$0;

        public RenderInfo(final PlayerSkinRenderCache this$0, final GameProfile gameProfile, final PlayerSkin playerSkin, final PlayerSkin.Patch patch) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.gameProfile = gameProfile;
            this.playerSkin = playerSkin.with(patch);
        }

        public GameProfile gameProfile() {
            return this.gameProfile;
        }

        public PlayerSkin playerSkin() {
            return this.playerSkin;
        }

        public RenderType renderType() {
            if (this.itemRenderType == null) {
                this.itemRenderType = PlayerSkinRenderCache.playerSkinRenderType(this.playerSkin);
            }
            return this.itemRenderType;
        }

        public GpuTextureView textureView() {
            if (this.textureView == null) {
                this.textureView = this.this$0.textureManager.getTexture(this.playerSkin.body().texturePath()).textureView();
            }
            return this.textureView;
        }

        public GlyphRenderTypes glyphRenderTypes() {
            if (this.glyphRenderTypes == null) {
                this.glyphRenderTypes = GlyphRenderTypes.createForColorTexture(this.playerSkin.body().texturePath());
            }
            return this.glyphRenderTypes;
        }

        public boolean equals(final Object o) {
            if (this != o) {
                if (o instanceof RenderInfo) {
                    RenderInfo that = (RenderInfo) o;
                    if (!this.gameProfile.equals(that.gameProfile) || !this.playerSkin.equals(that.playerSkin)) {
                    }
                }
                return false;
            }
            return true;
        }

        public int hashCode() {
            int result = (31 * 1) + this.gameProfile.hashCode();
            return (31 * result) + this.playerSkin.hashCode();
        }
    }
}
