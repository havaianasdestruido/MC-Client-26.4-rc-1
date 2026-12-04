package net.minecraft.gametest;

import net.minecraft.SharedConstants;
import net.minecraft.gametest.framework.GameTestMainUtil;

/* loaded from: client (1).jar:net/minecraft/gametest/Main.class */
public class Main {
    public static void main(final String[] args) throws Exception {
        SharedConstants.tryDetectVersion();
        GameTestMainUtil.runGameTestServer(args, path -> {
        });
    }
}
