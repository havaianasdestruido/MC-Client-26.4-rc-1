package net.minecraft.gametest.framework;

import java.util.stream.Stream;
import net.minecraft.core.GlobalPos;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/gametest/framework/TestPosFinder.class */
public interface TestPosFinder {
    Stream<GlobalPos> findTestPos();
}
