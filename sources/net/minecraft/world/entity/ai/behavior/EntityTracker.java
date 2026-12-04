package net.minecraft.world.entity.ai.behavior;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/EntityTracker.class */
public class EntityTracker implements PositionTracker {
    private final Entity entity;
    private final boolean trackEyeHeight;
    private final boolean targetEyeHeight;

    public EntityTracker(final Entity entity, final boolean trackEyeHeight) {
        this(entity, trackEyeHeight, false);
    }

    public EntityTracker(final Entity entity, final boolean trackEyeHeight, final boolean targetEyeHeight) {
        this.entity = entity;
        this.trackEyeHeight = trackEyeHeight;
        this.targetEyeHeight = targetEyeHeight;
    }

    @Override // net.minecraft.world.entity.ai.behavior.PositionTracker
    public Vec3 currentPosition() {
        return this.trackEyeHeight ? this.entity.position().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.entity.getEyeHeight(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) : this.entity.position();
    }

    @Override // net.minecraft.world.entity.ai.behavior.PositionTracker
    public BlockPos currentBlockPosition() {
        return this.targetEyeHeight ? BlockPos.containing(this.entity.getEyePosition()) : this.entity.blockPosition();
    }

    @Override // net.minecraft.world.entity.ai.behavior.PositionTracker
    public boolean isVisibleBy(final LivingEntity body) {
        Entity entity = this.entity;
        if (!(entity instanceof LivingEntity)) {
            return true;
        }
        LivingEntity livingEntity = (LivingEntity) entity;
        if (!livingEntity.isAlive()) {
            return false;
        }
        Optional<U> memory = body.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        return memory.isPresent() && ((NearestVisibleLivingEntities) memory.get()).contains(livingEntity);
    }

    public Entity getEntity() {
        return this.entity;
    }

    public String toString() {
        return "EntityTracker for " + String.valueOf(this.entity);
    }
}
