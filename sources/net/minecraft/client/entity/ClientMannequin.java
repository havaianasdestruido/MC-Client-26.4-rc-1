package net.minecraft.client.entity;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/entity/ClientMannequin.class */
public class ClientMannequin extends Mannequin implements ClientAvatarEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final PlayerSkin DEFAULT_SKIN = DefaultPlayerSkin.get(Mannequin.DEFAULT_PROFILE.partialProfile());
    private final ClientAvatarState avatarState;
    private CompletableFuture<Optional<PlayerSkin>> skinLookup;
    private PlayerSkin skin;
    private final PlayerSkinRenderCache skinRenderCache;

    public static void registerOverrides(final PlayerSkinRenderCache cache) {
        Mannequin.constructor = type, level -> {
            if (level instanceof ClientLevel) {
                return new ClientMannequin(level, cache);
            }
            return new Mannequin(type, level);
        };
    }

    public ClientMannequin(final Level level, final PlayerSkinRenderCache skinRenderCache) {
        super(level);
        this.avatarState = new ClientAvatarState();
        this.skin = DEFAULT_SKIN;
        this.skinRenderCache = skinRenderCache;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        this.avatarState.tick(position(), getDeltaMovement());
        if (this.skinLookup != null && this.skinLookup.isDone()) {
            try {
                this.skinLookup.get().ifPresent(this::setSkin);
                this.skinLookup = null;
            } catch (Exception e) {
                LOGGER.error("Error when trying to look up skin", e);
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (accessor.equals(DATA_PROFILE)) {
            updateSkin();
        }
    }

    private void updateSkin() {
        if (this.skinLookup != null) {
            CompletableFuture<Optional<PlayerSkin>> future = this.skinLookup;
            this.skinLookup = null;
            future.cancel(false);
        }
        this.skinLookup = this.skinRenderCache.lookup(getProfile()).thenApply(info -> {
            return info.map((v0) -> {
                return v0.playerSkin();
            });
        });
    }

    @Override // net.minecraft.client.entity.ClientAvatarEntity
    public ClientAvatarState avatarState() {
        return this.avatarState;
    }

    @Override // net.minecraft.client.entity.ClientAvatarEntity
    public PlayerSkin getSkin() {
        return this.skin;
    }

    private void setSkin(final PlayerSkin skin) {
        this.skin = skin;
    }

    @Override // net.minecraft.world.entity.Entity
    public Component belowNameDisplay() {
        return getDescription();
    }

    @Override // net.minecraft.client.entity.ClientAvatarEntity
    public Parrot.Variant getParrotVariantOnShoulder(final boolean left) {
        return null;
    }

    @Override // net.minecraft.client.entity.ClientAvatarEntity
    public boolean showExtraEars() {
        return false;
    }
}
