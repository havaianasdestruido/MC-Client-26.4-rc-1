package net.minecraft.server.players;

import java.util.Optional;
import java.util.UUID;

/* loaded from: client (1).jar:net/minecraft/server/players/UserNameToIdResolver.class */
public interface UserNameToIdResolver {
    void add(NameAndId nameAndId);

    Optional<NameAndId> get(String name);

    Optional<NameAndId> get(UUID id);

    void resolveOfflineUsers(boolean value);

    void save();
}
