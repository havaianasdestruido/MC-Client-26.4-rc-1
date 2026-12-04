package net.minecraft.world.inventory;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ContainerLevelAccess.class */
public interface ContainerLevelAccess {
    public static final ContainerLevelAccess NULL = new ContainerLevelAccess() { // from class: net.minecraft.world.inventory.ContainerLevelAccess.1
        @Override // net.minecraft.world.inventory.ContainerLevelAccess
        public <T> Optional<T> evaluate(final BiFunction<Level, BlockPos, T> action) {
            return Optional.empty();
        }
    };

    <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> action);

    static ContainerLevelAccess create(final Level level, final BlockPos pos) {
        return new ContainerLevelAccess() { // from class: net.minecraft.world.inventory.ContainerLevelAccess.2
            @Override // net.minecraft.world.inventory.ContainerLevelAccess
            public <T> Optional<T> evaluate(final BiFunction<Level, BlockPos, T> action) {
                return Optional.of(action.apply(Level.this, pos));
            }
        };
    }

    default <T> T evaluate(final BiFunction<Level, BlockPos, T> action, final T defaultValue) {
        return evaluate(action).orElse(defaultValue);
    }

    default void execute(final BiConsumer<Level, BlockPos> action) {
        evaluate(level, pos -> {
            action.accept(level, pos);
            return Optional.empty();
        });
    }
}
