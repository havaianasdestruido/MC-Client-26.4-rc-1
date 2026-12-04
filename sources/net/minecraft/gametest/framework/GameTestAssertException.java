package net.minecraft.gametest.framework;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestAssertException.class */
public class GameTestAssertException extends GameTestException {
    protected final Component message;
    protected final int tick;

    public GameTestAssertException(final Component message, final int tick) {
        super(message.getString());
        this.message = message;
        this.tick = tick;
    }

    @Override // net.minecraft.gametest.framework.GameTestException
    public Component getDescription() {
        return Component.translatable("test.error.tick", this.message, Integer.valueOf(this.tick));
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        return getDescription().getString();
    }
}
