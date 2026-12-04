package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.server.players.ProfileResolver;

/* loaded from: client (1).jar:net/minecraft/client/player/LocalPlayerResolver.class */
public class LocalPlayerResolver implements ProfileResolver {
    private final Minecraft minecraft;
    private final ProfileResolver parentResolver;

    public LocalPlayerResolver(final Minecraft minecraft, final ProfileResolver parentResolver) {
        this.minecraft = minecraft;
        this.parentResolver = parentResolver;
    }

    @Override // net.minecraft.server.players.ProfileResolver
    public Optional<GameProfile> fetchByName(final String name) {
        PlayerInfo playerInfo;
        ClientPacketListener connection = this.minecraft.getConnection();
        if (connection != null && (playerInfo = connection.getPlayerInfoIgnoreCase(name)) != null) {
            return Optional.of(playerInfo.getProfile());
        }
        return this.parentResolver.fetchByName(name);
    }

    @Override // net.minecraft.server.players.ProfileResolver
    public Optional<GameProfile> fetchById(final UUID id) {
        PlayerInfo playerInfo;
        ClientPacketListener connection = this.minecraft.getConnection();
        if (connection != null && (playerInfo = connection.getPlayerInfo(id)) != null) {
            return Optional.of(playerInfo.getProfile());
        }
        return this.parentResolver.fetchById(id);
    }
}
