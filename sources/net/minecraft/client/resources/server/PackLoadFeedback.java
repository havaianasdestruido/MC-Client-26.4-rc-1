package net.minecraft.client.resources.server;

import java.util.UUID;

/* loaded from: client (1).jar:net/minecraft/client/resources/server/PackLoadFeedback.class */
public interface PackLoadFeedback {

    /* loaded from: client (1).jar:net/minecraft/client/resources/server/PackLoadFeedback$FinalResult.class */
    public enum FinalResult {
        DECLINED,
        APPLIED,
        DISCARDED,
        DOWNLOAD_FAILED,
        ACTIVATION_FAILED
    }

    /* loaded from: client (1).jar:net/minecraft/client/resources/server/PackLoadFeedback$Update.class */
    public enum Update {
        ACCEPTED,
        DOWNLOADED
    }

    void reportUpdate(UUID id, Update result);

    void reportFinalResult(UUID id, FinalResult result);
}
