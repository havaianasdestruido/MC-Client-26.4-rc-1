package net.minecraft.server.packs;

import java.io.IOException;
import java.io.InputStream;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;

/* loaded from: client (1).jar:net/minecraft/server/packs/PackMetadataResources.class */
public interface PackMetadataResources extends AutoCloseable {
    PackLocationInfo location();

    IoSupplier<InputStream> getRootResource(String... path);

    <T> T getMetadataSection(MetadataSectionType<T> metadataSerializer) throws IOException;

    @Override // java.lang.AutoCloseable
    void close();
}
