package com.mojang.realmsclient.client.worldupload;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/RealmsUploadWorldNotClosedException.class */
public class RealmsUploadWorldNotClosedException extends RealmsUploadException {
    @Override // com.mojang.realmsclient.client.worldupload.RealmsUploadException
    public Component getStatusMessage() {
        return Component.translatable("mco.upload.close.failure");
    }
}
