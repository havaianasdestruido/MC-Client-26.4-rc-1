package net.minecraft.world.phys.shapes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/EntityCollisionContext.class */
public class EntityCollisionContext implements CollisionContext {
    private final boolean descending;
    private final double entityBottom;
    private final boolean placement;
    private final ItemStack heldItem;
    private final boolean alwaysCollideWithFluid;
    private final Entity entity;

    /* JADX INFO: Access modifiers changed from: protected */
    public EntityCollisionContext(final boolean descending, final boolean placement, final double entityBottom, final ItemStack heldItem, final boolean alwaysCollideWithFluid, final Entity entity) {
        this.descending = descending;
        this.placement = placement;
        this.entityBottom = entityBottom;
        this.heldItem = heldItem;
        this.alwaysCollideWithFluid = alwaysCollideWithFluid;
        this.entity = entity;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Illegal instructions before constructor call */
    @java.lang.Deprecated
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public EntityCollisionContext(final net.minecraft.world.entity.Entity r10, final boolean r11, final boolean r12) {
        /*
            r9 = this;
            r0 = r9
            r1 = r10
            boolean r1 = r1.isDescending()
            r2 = r12
            r3 = r10
            double r3 = r3.getY()
            r4 = r10
            boolean r4 = r4 instanceof net.minecraft.world.entity.LivingEntity
            if (r4 == 0) goto L1f
            r4 = r10
            net.minecraft.world.entity.LivingEntity r4 = (net.minecraft.world.entity.LivingEntity) r4
            r13 = r4
            r4 = r13
            net.minecraft.world.item.ItemStack r4 = r4.getMainHandItem()
            goto L22
        L1f:
            net.minecraft.world.item.ItemStack r4 = net.minecraft.world.item.ItemStack.EMPTY
        L22:
            r5 = r11
            r6 = r10
            r0.<init>(r1, r2, r3, r4, r5, r6)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.phys.shapes.EntityCollisionContext.<init>(net.minecraft.world.entity.Entity, boolean, boolean):void");
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean isHoldingItem(final Item item) {
        return this.heldItem.is((ItemStack) item);
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean alwaysCollideWithFluid() {
        return this.alwaysCollideWithFluid;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean canStandOnFluid(final FluidState fluidStateAbove, final FluidState fluid) {
        Entity entity = this.entity;
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            return livingEntity.canStandOnFluid(fluid) && !fluidStateAbove.is((FluidState) fluid.getType());
        }
        return false;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public VoxelShape getCollisionShape(final BlockState state, final CollisionGetter collisionGetter, final BlockPos pos) {
        return state.getCollisionShape(collisionGetter, pos, this);
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean isDescending() {
        return this.descending;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue) {
        return this.entityBottom > (((double) pos.getY()) + shape.max(Direction.Axis.Y)) - 9.999999747378752E-6d;
    }

    public Entity getEntity() {
        return this.entity;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean isPlacement() {
        return this.placement;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/phys/shapes/EntityCollisionContext$Empty.class */
    public static class Empty extends EntityCollisionContext {
        protected static final CollisionContext WITHOUT_FLUID_COLLISIONS = new Empty(false);
        protected static final CollisionContext WITH_FLUID_COLLISIONS = new Empty(true);

        public Empty(final boolean alwaysCollideWithFluid) {
            super(false, false, -1.7976931348623157E308d, ItemStack.EMPTY, alwaysCollideWithFluid, null);
        }

        @Override // net.minecraft.world.phys.shapes.EntityCollisionContext, net.minecraft.world.phys.shapes.CollisionContext
        public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue) {
            return defaultValue;
        }
    }
}
