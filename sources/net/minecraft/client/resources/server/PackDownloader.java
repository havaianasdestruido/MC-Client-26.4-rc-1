package net.minecraft.client.resources.server;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.resources.server.DownloadQueue;

/* loaded from: client (1).jar:net/minecraft/client/resources/server/PackDownloader.class */
public interface PackDownloader {
    void download(Map<UUID, DownloadQueue.DownloadRequest> requests, Consumer<DownloadQueue.BatchResult> output);
}
