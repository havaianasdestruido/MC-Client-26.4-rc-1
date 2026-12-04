package net.minecraft.server.packs;

import java.io.InputStream;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.resources.IoSupplier;

/* loaded from: client (1).jar:net/minecraft/server/packs/PackResources.class */
public interface PackResources extends PackMetadataResources {
    public static final String METADATA_EXTENSION = ".mcmeta";
    public static final String PACK_META = "pack.mcmeta";

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/packs/PackResources$Filter.class */
    public interface Filter {
        boolean isFiltered(Identifier resourceId);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/packs/PackResources$ResourceOutput.class */
    public interface ResourceOutput extends BiConsumer<Identifier, IoSupplier<InputStream>> {
    }

    IoSupplier<InputStream> getResource(PackType type, Identifier location);

    void listResources(PackType type, String namespace, String directory, ResourceOutput output);

    Set<String> getNamespaces(PackType type);

    default String packId() {
        return location().id();
    }

    default Optional<KnownPack> knownPackInfo() {
        return location().knownPackInfo();
    }
}
