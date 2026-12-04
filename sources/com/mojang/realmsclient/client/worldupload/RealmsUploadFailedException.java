package com.mojang.realmsclient.client.worldupload;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/RealmsUploadFailedException.class */
public class RealmsUploadFailedException extends RealmsUploadException {
    private final Component errorMessage;

    public RealmsUploadFailedException(final Component errorMessage) {
        this.errorMessage = errorMessage;
    }

    public RealmsUploadFailedException(final String errorMessage) {
        this(Component.literal(errorMessage));
    }

    @Override // com.mojang.realmsclient.client.worldupload.RealmsUploadException
    public Component getStatusMessage() {
        return Component.translatable("mco.upload.failed", this.errorMessage);
    }
}
