package net.minecraft.world.entity.vehicle.boat;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/boat/Raft.class */
public class Raft extends AbstractBoat {
    public Raft(final EntityType<? extends Raft> type, final Level level, final Supplier<Item> dropItem) {
        super(type, level, dropItem);
    }

    @Override // net.minecraft.world.entity.vehicle.boat.AbstractBoat
    protected double rideHeight(final EntityDimensions dimensions) {
        return dimensions.height() * 0.8888889f;
    }
}
