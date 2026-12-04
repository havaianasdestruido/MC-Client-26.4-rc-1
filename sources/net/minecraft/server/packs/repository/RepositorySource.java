package net.minecraft.server.packs.repository;

import java.util.function.Consumer;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/server/packs/repository/RepositorySource.class */
public interface RepositorySource {
    void loadPacks(Consumer<Pack> result);
}
