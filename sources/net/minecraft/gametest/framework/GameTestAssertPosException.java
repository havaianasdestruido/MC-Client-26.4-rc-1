package net.minecraft.gametest.framework;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestAssertPosException.class */
public class GameTestAssertPosException extends GameTestAssertException {
    private final BlockPos absolutePos;
    private final BlockPos relativePos;

    public GameTestAssertPosException(final Component baseMessage, final BlockPos absolutePos, final BlockPos relativePos, final int tick) {
        super(baseMessage, tick);
        this.absolutePos = absolutePos;
        this.relativePos = relativePos;
    }

    @Override // net.minecraft.gametest.framework.GameTestAssertException, net.minecraft.gametest.framework.GameTestException
    public Component getDescription() {
        return Component.translatable("test.error.position", this.message, Integer.valueOf(this.absolutePos.getX()), Integer.valueOf(this.absolutePos.getY()), Integer.valueOf(this.absolutePos.getZ()), Integer.valueOf(this.relativePos.getX()), Integer.valueOf(this.relativePos.getY()), Integer.valueOf(this.relativePos.getZ()), Integer.valueOf(this.tick));
    }

    public Component getMessageToShowAtBlock() {
        return this.message;
    }

    public BlockPos getRelativePos() {
        return this.relativePos;
    }

    public BlockPos getAbsolutePos() {
        return this.absolutePos;
    }
}
