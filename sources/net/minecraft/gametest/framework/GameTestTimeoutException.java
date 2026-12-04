package net.minecraft.gametest.framework;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestTimeoutException.class */
public class GameTestTimeoutException extends GameTestException {
    protected final Component message;

    public GameTestTimeoutException(final Component message) {
        super(message.getString());
        this.message = message;
    }

    @Override // net.minecraft.gametest.framework.GameTestException
    public Component getDescription() {
        return this.message;
    }
}
