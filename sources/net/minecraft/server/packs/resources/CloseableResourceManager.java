package net.minecraft.server.packs.resources;

/* loaded from: client (1).jar:net/minecraft/server/packs/resources/CloseableResourceManager.class */
public interface CloseableResourceManager extends ResourceManager, AutoCloseable {
    @Override // java.lang.AutoCloseable
    void close();
}
