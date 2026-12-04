package net.minecraft.world.level.block.state.predicate;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/predicate/BlockStatePredicate.class */
public class BlockStatePredicate implements Predicate<BlockState> {
    public static final Predicate<BlockState> ANY = input -> {
        return true;
    };
    private final StateDefinition<Block, BlockState> definition;
    private final Map<Property<?>, Predicate<Object>> properties = new HashMap();

    private BlockStatePredicate(final StateDefinition<Block, BlockState> definition) {
        this.definition = definition;
    }

    public static BlockStatePredicate forBlock(final Block block) {
        return new BlockStatePredicate(block.getStateDefinition());
    }

    @Override // java.util.function.Predicate
    public boolean test(final BlockState input) {
        if (input == null || !input.getBlock().equals(this.definition.getOwner())) {
            return false;
        }
        if (this.properties.isEmpty()) {
            return true;
        }
        for (Map.Entry<Property<?>, Predicate<Object>> entry : this.properties.entrySet()) {
            if (!applies(input, entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    protected <T extends Comparable<T>> boolean applies(final BlockState input, final Property<T> key, final Predicate<Object> predicate) {
        return predicate.test(input.getValue(key));
    }

    public <V extends Comparable<V>> BlockStatePredicate where(final Property<V> property, final Predicate<Object> predicate) {
        if (!this.definition.getProperties().contains(property)) {
            throw new IllegalArgumentException(String.valueOf(this.definition) + " cannot support property " + String.valueOf(property));
        }
        this.properties.put(property, predicate);
        return this;
    }
}
