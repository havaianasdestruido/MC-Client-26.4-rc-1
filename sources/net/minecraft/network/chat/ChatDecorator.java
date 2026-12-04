package net.minecraft.network.chat;

import net.minecraft.server.level.ServerPlayer;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/network/chat/ChatDecorator.class */
public interface ChatDecorator {
    public static final ChatDecorator PLAIN = player, plain -> {
        return plain;
    };

    Component decorate(ServerPlayer player, Component plain);
}
