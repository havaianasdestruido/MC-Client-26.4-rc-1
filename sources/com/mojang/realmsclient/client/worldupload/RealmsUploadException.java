package com.mojang.realmsclient.client.worldupload;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/RealmsUploadException.class */
public abstract class RealmsUploadException extends RuntimeException {
    public Component getStatusMessage() {
        return null;
    }

    public Component[] getErrorMessages() {
        return null;
    }
}
