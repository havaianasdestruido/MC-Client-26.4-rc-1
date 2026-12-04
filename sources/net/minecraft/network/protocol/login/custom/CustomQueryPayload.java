package net.minecraft.network.protocol.login.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/network/protocol/login/custom/CustomQueryPayload.class */
public interface CustomQueryPayload {
    Identifier id();

    void write(FriendlyByteBuf output);
}
