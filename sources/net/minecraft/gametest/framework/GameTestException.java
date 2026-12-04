package net.minecraft.gametest.framework;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestException.class */
public abstract class GameTestException extends RuntimeException {
    public abstract Component getDescription();

    public GameTestException(final String message) {
        super(message);
    }
}
