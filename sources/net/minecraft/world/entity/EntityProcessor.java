package net.minecraft.world.entity;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/entity/EntityProcessor.class */
public interface EntityProcessor {
    public static final EntityProcessor NOP = input -> {
        return input;
    };

    Entity process(Entity input);
}
