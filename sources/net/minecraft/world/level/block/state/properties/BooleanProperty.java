package net.minecraft.world.level.block.state.properties;

import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.SnbtOperations;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/properties/BooleanProperty.class */
public final class BooleanProperty extends Property<Boolean> {
    private static final List<Boolean> VALUES = List.of(true, false);
    private static final int TRUE_INDEX = 0;
    private static final int FALSE_INDEX = 1;

    private BooleanProperty(final String name) {
        super(name, Boolean.class);
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public List<Boolean> getPossibleValues() {
        return VALUES;
    }

    public static BooleanProperty create(final String name) {
        return new BooleanProperty(name);
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public Optional<Boolean> getValue(final String name) {
        boolean z = true;
        switch (name.hashCode()) {
            case 3569038:
                if (name.equals(SnbtOperations.BUILTIN_TRUE)) {
                    z = false;
                    break;
                }
                break;
            case 97196323:
                if (name.equals(SnbtOperations.BUILTIN_FALSE)) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case false:
                return Optional.of(true);
            case true:
                return Optional.of(false);
            default:
                return Optional.empty();
        }
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public String getName(final Boolean value) {
        return value.toString();
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public int getInternalIndex(final Boolean value) {
        return value.booleanValue() ? 0 : 1;
    }
}
