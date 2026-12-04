package net.minecraft.world.entity.vehicle.minecart;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/MinecartSpawner.class */
public class MinecartSpawner extends AbstractMinecart {
    private final BaseSpawner spawner;
    private final Runnable ticker;

    public MinecartSpawner(final EntityType<? extends MinecartSpawner> type, final Level level) {
        super(type, level);
        this.spawner = new BaseSpawner(this) { // from class: net.minecraft.world.entity.vehicle.minecart.MinecartSpawner.1
            final /* synthetic */ MinecartSpawner this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.level.BaseSpawner
            public void broadcastEvent(final Level level2, final BlockPos pos, final int id) {
                level2.broadcastEntityEvent(this.this$0, (byte) id);
            }
        };
        this.ticker = createTicker(level);
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    protected Item getDropItem() {
        return Items.MINECART;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.MINECART);
    }

    private Runnable createTicker(final Level level) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            return () -> {
                this.spawner.serverTick(serverLevel, blockPosition());
            };
        }
        return () -> {
            this.spawner.clientTick(level, blockPosition());
        };
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.SPAWNER.defaultBlockState();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.spawner.load(level(), blockPosition(), input);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.spawner.save(output);
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        this.spawner.onEventTriggered(level(), id);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        this.ticker.run();
    }

    public BaseSpawner getSpawner() {
        return this.spawner;
    }
}
