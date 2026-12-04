package net.minecraft.gametest.framework;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/UnknownGameTestException.class */
public class UnknownGameTestException extends GameTestException {
    private final Throwable reason;

    public UnknownGameTestException(final Throwable reason) {
        super(reason.getMessage());
        this.reason = reason;
    }

    @Override // net.minecraft.gametest.framework.GameTestException
    public Component getDescription() {
        return Component.translatable("test.error.unknown", this.reason.getMessage());
    }
}
