package net.minecraft.server.jsonrpc.internalapi;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.notifications.NotificationManager;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/internalapi/MinecraftExecutorServiceImpl.class */
public class MinecraftExecutorServiceImpl implements MinecraftExecutorService {
    private final NotificationManager notificationManager;

    public MinecraftExecutorServiceImpl(final NotificationManager notificationManager) {
        this.notificationManager = notificationManager;
    }

    private DedicatedServer server() {
        return (DedicatedServer) Objects.requireNonNull(this.notificationManager.server());
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftExecutorService
    public <V> CompletableFuture<V> submit(final Supplier<V> supplier) {
        return server().submit(supplier);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftExecutorService
    public CompletableFuture<Void> submit(final Runnable runnable) {
        return server().submit(runnable);
    }
}
