package net.minecraft.world.level.chunk;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/CarverOutput.class */
public interface CarverOutput {
    void carve(int x, int y, int z);

    int minY();

    int maxY();
}
