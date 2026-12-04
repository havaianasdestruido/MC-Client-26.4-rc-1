package net.minecraft.core.dispenser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/DispenseBehavior.class */
public interface DispenseBehavior {
    public static final Codec<DispenseBehavior> DIRECT_CODEC = BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });
    public static final Codec<List<DispenseBehavior>> LIST_CODEC = DIRECT_CODEC.listOf();
    public static final Codec<Holder<List<DispenseBehavior>>> CODEC = RegistryCodecs.holder(Registries.DISPENSE_BEHAVIOR, LIST_CODEC);

    DispenseResult execute(BlockSource source, ItemStack dispensed);

    MapCodec<? extends DispenseBehavior> codec();

    /* loaded from: client (1).jar:net/minecraft/core/dispenser/DispenseBehavior$DispenseResult.class */
    public interface DispenseResult {
        boolean shouldStop();

        /* loaded from: client (1).jar:net/minecraft/core/dispenser/DispenseBehavior$DispenseResult$Success.class */
        public static final class Success extends Record implements DispenseResult {
            private final ItemStack remaining;

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.dispenser.DispenseBehavior.DispenseResult.Success.toString():java.lang.String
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
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final java.lang.String toString() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.dispenser.DispenseBehavior.DispenseResult.Success.toString():java.lang.String");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.dispenser.DispenseBehavior.DispenseResult.Success.hashCode():int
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
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.dispenser.DispenseBehavior.DispenseResult.Success.hashCode():int");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.core.dispenser.DispenseBehavior.DispenseResult.Success.equals(java.lang.Object):boolean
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
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.dispenser.DispenseBehavior.DispenseResult.Success.equals(java.lang.Object):boolean");
            }

            public Success(ItemStack remaining) {
                this.remaining = remaining;
            }

            public ItemStack remaining() {
                return this.remaining;
            }

            @Override // net.minecraft.core.dispenser.DispenseBehavior.DispenseResult
            public boolean shouldStop() {
                return true;
            }
        }

        /* loaded from: client (1).jar:net/minecraft/core/dispenser/DispenseBehavior$DispenseResult$Failure.class */
        public static final class Failure implements DispenseResult {
            public static final Failure INSTANCE = new Failure();

            private Failure() {
            }

            @Override // net.minecraft.core.dispenser.DispenseBehavior.DispenseResult
            public boolean shouldStop() {
                return false;
            }
        }

        /* loaded from: client (1).jar:net/minecraft/core/dispenser/DispenseBehavior$DispenseResult$StoppingFailure.class */
        public static final class StoppingFailure implements DispenseResult {
            public static final StoppingFailure INSTANCE = new StoppingFailure();

            private StoppingFailure() {
            }

            @Override // net.minecraft.core.dispenser.DispenseBehavior.DispenseResult
            public boolean shouldStop() {
                return true;
            }
        }

        static Success success(final ItemStack remaining) {
            return new Success(remaining);
        }

        static Failure failure() {
            return Failure.INSTANCE;
        }

        static StoppingFailure stoppingFailure() {
            return StoppingFailure.INSTANCE;
        }
    }

    static ItemStack dispense(final Iterable<DispenseBehavior> behaviors, final BlockSource source, final ItemStack dispensed) {
        Direction direction = (Direction) source.state().getValue(DispenserBlock.FACING);
        for (DispenseBehavior behavior : behaviors) {
            DispenseResult result = behavior.execute(source, dispensed);
            if (result.shouldStop()) {
                behavior.playAnimation(source, direction);
                if (result instanceof DispenseResult.Success) {
                    try {
                        ItemStack remaining = ((DispenseResult.Success) result).remaining();
                        behavior.playSuccessSound(source);
                        return remaining;
                    } catch (Throwable th) {
                        throw new MatchException(th.toString(), th);
                    }
                }
                behavior.playFailureSound(source);
                return dispensed;
            }
        }
        playDefaultFailureSound(source);
        playDefaultAnimation(source, direction);
        return dispensed;
    }

    default void playSuccessSound(final BlockSource source) {
        playDefaultSuccessSound(source);
    }

    default void playFailureSound(final BlockSource source) {
        playDefaultFailureSound(source);
    }

    default void playAnimation(final BlockSource source, final Direction direction) {
        playDefaultAnimation(source, direction);
    }

    static void playDefaultAnimation(final BlockSource source, final Direction direction) {
        source.level().levelEvent(LevelEvent.PARTICLES_SHOOT_SMOKE, source.pos(), direction.get3DDataValue());
    }

    private static void playDefaultSuccessSound(final BlockSource source) {
        source.level().levelEvent(1000, source.pos(), 0);
    }

    private static void playDefaultFailureSound(final BlockSource source) {
        source.level().levelEvent(LevelEvent.SOUND_DISPENSER_FAIL, source.pos(), 0);
    }

    static DispenseResult consumeWithRemainder(final BlockSource source, final ItemStack dispensed, final ItemStack remainder) {
        dispensed.shrink(1);
        if (dispensed.isEmpty()) {
            return DispenseResult.success(remainder);
        }
        addToInventoryOrDispense(source, remainder);
        return DispenseResult.success(dispensed);
    }

    private static void addToInventoryOrDispense(final BlockSource source, final ItemStack itemStack) {
        ItemStack remainder = source.blockEntity().insertItem(itemStack);
        if (remainder.isEmpty()) {
            return;
        }
        Direction direction = DropItemDispenseBehavior.spawnItem(source, remainder);
        playDefaultSuccessSound(source);
        playDefaultAnimation(source, direction);
    }
}
