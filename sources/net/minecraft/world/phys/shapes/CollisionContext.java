package net.minecraft.world.phys.shapes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.EntityCollisionContext;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/CollisionContext.class */
public interface CollisionContext {
    /*  JADX ERROR: Dependency scan failed at insn: 0x000B: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.world.phys.shapes.CollisionContext.of(net.minecraft.world.entity.Entity):net.minecraft.world.phys.shapes.CollisionContext
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    /*  JADX ERROR: Failed to decode insn: 0x001F: CONST, method: net.minecraft.world.phys.shapes.CollisionContext.of(net.minecraft.world.entity.Entity):net.minecraft.world.phys.shapes.CollisionContext
        java.lang.ArrayIndexOutOfBoundsException
        */
    static net.minecraft.world.phys.shapes.CollisionContext of(net.minecraft.world.entity.Entity r6) {
        /*
            r0 = r6
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r7 = r0
            r0 = 0
            r8 = r0
            r0 = r7
            r1 = r8
            // decode failed: Can't encode constant CLASS as encoded value
            r7 = r1
            r1 = 0
            // decode failed: null
            r9 = r1
            r1 = r9
            net.minecraft.world.level.Level r1 = r1.level()
            boolean r1 = net.minecraft.world.entity.vehicle.minecart.AbstractMinecart.useExperimentalMovement(r1)
            if (r1 == 0) goto L39
            net.minecraft.world.phys.shapes.MinecartCollisionContext r1 = new net.minecraft.world.phys.shapes.MinecartCollisionContext
            r2 = r1
            r3 = r9
            r4 = 0
            r2.<init>(r3, r4)
            goto L50
            net.minecraft.world.phys.shapes.EntityCollisionContext r1 = new net.minecraft.world.phys.shapes.EntityCollisionContext
            r2 = r1
            r3 = r6
            r4 = 0
            r5 = 0
            r2.<init>(r3, r4, r5)
            goto L50
            net.minecraft.world.phys.shapes.EntityCollisionContext r2 = new net.minecraft.world.phys.shapes.EntityCollisionContext
            r3 = r2
            r4 = r6
            r5 = 0
            r6 = 0
            r3.<init>(r4, r5, r6)
            return r1
            r1 = 0
            r-1[r0] = r1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.phys.shapes.CollisionContext.of(net.minecraft.world.entity.Entity):net.minecraft.world.phys.shapes.CollisionContext");
    }

    boolean isDescending();

    boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue);

    boolean isHoldingItem(final Item item);

    boolean alwaysCollideWithFluid();

    boolean canStandOnFluid(final FluidState fluidStateAbove, final FluidState fluid);

    VoxelShape getCollisionShape(BlockState state, CollisionGetter collisionGetter, BlockPos pos);

    static CollisionContext empty() {
        return EntityCollisionContext.Empty.WITHOUT_FLUID_COLLISIONS;
    }

    static CollisionContext emptyWithFluidCollisions() {
        return EntityCollisionContext.Empty.WITH_FLUID_COLLISIONS;
    }

    static CollisionContext of(final Entity entity, final boolean alwaysCollideWithFluid) {
        return new EntityCollisionContext(entity, alwaysCollideWithFluid, false);
    }

    static CollisionContext positionContext(final double y) {
        return new PositionCollisionContext(y);
    }

    static CollisionContext placementContext(final Player player) {
        return new EntityCollisionContext(player != null ? player.isDescending() : false, true, player != null ? player.getY() : -1.7976931348623157E308d, player != null ? player.getMainHandItem() : ItemStack.EMPTY, false, player);
    }

    static CollisionContext withPosition(final Entity entity, final double position) {
        ItemStack itemStack;
        boolean isDescending = entity != null ? entity.isDescending() : false;
        double d = entity != null ? position : -1.7976931348623157E308d;
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            itemStack = livingEntity.getMainHandItem();
        } else {
            itemStack = ItemStack.EMPTY;
        }
        return new EntityCollisionContext(isDescending, true, d, itemStack, false, entity);
    }

    default boolean isPlacement() {
        return false;
    }
}
