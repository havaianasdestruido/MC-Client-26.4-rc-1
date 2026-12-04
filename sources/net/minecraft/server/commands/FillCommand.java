package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/* loaded from: client (1).jar:net/minecraft/server/commands/FillCommand.class */
public class FillCommand {
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType(max, count -> {
        return Component.translatableEscape("commands.fill.toobig", max, count);
    });
    private static final BlockInput HOLLOW_CORE = new BlockInput(Blocks.AIR.defaultBlockState(), Collections.emptySet(), null);
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.fill.failed"));

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/FillCommand$Affector.class */
    public interface Affector {
        public static final Affector NOOP = l, p -> {
            return false;
        };

        boolean affect(final ServerLevel level, final BlockPos pos);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/FillCommand$Filter.class */
    public interface Filter {
        public static final Filter NOOP = r, p, b, l -> {
            return b;
        };

        BlockInput filter(final BoundingBox region, final BlockPos pos, final BlockInput block, final ServerLevel level);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/FillCommand$NullableCommandFunction.class */
    public interface NullableCommandFunction<T, R> {
        R apply(T t) throws CommandSyntaxException;
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("fill").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument("from", BlockPosArgument.blockPos()).then(Commands.argument("to", BlockPosArgument.blockPos()).then(wrapWithMode(Commands.argument("block", BlockStateArgument.block()), c -> {
            return BlockPosArgument.getLoadedBlockPos(c, "from");
        }, c2 -> {
            return BlockPosArgument.getLoadedBlockPos(c2, "to");
        }, c3 -> {
            return BlockStateArgument.getBlock(c3, "block");
        }, c4 -> {
            return null;
        }).then(Commands.literal("replace").executes(c5 -> {
            return fillBlocks((CommandSourceStack) c5.getSource(), BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(c5, "from"), BlockPosArgument.getLoadedBlockPos(c5, "to")), BlockStateArgument.getBlock(c5, "block"), Mode.REPLACE, null, false);
        }).then(wrapWithMode(Commands.argument("filter", BlockPredicateArgument.blockPredicate()), c6 -> {
            return BlockPosArgument.getLoadedBlockPos(c6, "from");
        }, c7 -> {
            return BlockPosArgument.getLoadedBlockPos(c7, "to");
        }, c8 -> {
            return BlockStateArgument.getBlock(c8, "block");
        }, c9 -> {
            return BlockPredicateArgument.getBlockPredicate(c9, "filter");
        }))).then(Commands.literal("keep").executes(c10 -> {
            return fillBlocks((CommandSourceStack) c10.getSource(), BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(c10, "from"), BlockPosArgument.getLoadedBlockPos(c10, "to")), BlockStateArgument.getBlock(c10, "block"), Mode.REPLACE, b -> {
                return b.getLevel().isEmptyBlock(b.getPos());
            }, false);
        }))))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> wrapWithMode(final ArgumentBuilder<CommandSourceStack, ?> builder, final InCommandFunction<CommandContext<CommandSourceStack>, BlockPos> from, final InCommandFunction<CommandContext<CommandSourceStack>, BlockPos> to, final InCommandFunction<CommandContext<CommandSourceStack>, BlockInput> block, final NullableCommandFunction<CommandContext<CommandSourceStack>, Predicate<BlockInWorld>> filter) {
        return builder.executes(c -> {
            return fillBlocks((CommandSourceStack) c.getSource(), BoundingBox.fromCorners((Vec3i) from.apply(c), (Vec3i) to.apply(c)), (BlockInput) block.apply(c), Mode.REPLACE, (Predicate) filter.apply(c), false);
        }).then(Commands.literal("outline").executes(c2 -> {
            return fillBlocks((CommandSourceStack) c2.getSource(), BoundingBox.fromCorners((Vec3i) from.apply(c2), (Vec3i) to.apply(c2)), (BlockInput) block.apply(c2), Mode.OUTLINE, (Predicate) filter.apply(c2), false);
        })).then(Commands.literal("hollow").executes(c3 -> {
            return fillBlocks((CommandSourceStack) c3.getSource(), BoundingBox.fromCorners((Vec3i) from.apply(c3), (Vec3i) to.apply(c3)), (BlockInput) block.apply(c3), Mode.HOLLOW, (Predicate) filter.apply(c3), false);
        })).then(Commands.literal("destroy").executes(c4 -> {
            return fillBlocks((CommandSourceStack) c4.getSource(), BoundingBox.fromCorners((Vec3i) from.apply(c4), (Vec3i) to.apply(c4)), (BlockInput) block.apply(c4), Mode.DESTROY, (Predicate) filter.apply(c4), false);
        })).then(Commands.literal("strict").executes(c5 -> {
            return fillBlocks((CommandSourceStack) c5.getSource(), BoundingBox.fromCorners((Vec3i) from.apply(c5), (Vec3i) to.apply(c5)), (BlockInput) block.apply(c5), Mode.REPLACE, (Predicate) filter.apply(c5), true);
        }));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.server.commands.FillCommand$1UpdatedPosition  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/server/commands/FillCommand$1UpdatedPosition.class */
    public static final class C1UpdatedPosition extends Record {
        private final BlockPos pos;
        private final BlockState oldState;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.commands.FillCommand.1UpdatedPosition.toString():java.lang.String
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
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.commands.FillCommand.C1UpdatedPosition.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.commands.FillCommand.1UpdatedPosition.hashCode():int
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
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.commands.FillCommand.C1UpdatedPosition.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.commands.FillCommand.1UpdatedPosition.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.commands.FillCommand.C1UpdatedPosition.equals(java.lang.Object):boolean");
        }

        C1UpdatedPosition(BlockPos pos, BlockState oldState) {
            this.pos = pos;
            this.oldState = oldState;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public BlockState oldState() {
            return this.oldState;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int fillBlocks(final CommandSourceStack source, final BoundingBox region, final BlockInput target, final Mode mode, final Predicate<BlockInWorld> predicate, final boolean strict) throws CommandSyntaxException {
        long area = region.getXSpan() * region.getYSpan() * region.getZSpan();
        int limit = ((Integer) source.getLevel().getGameRules().get(GameRules.MAX_BLOCK_MODIFICATIONS)).intValue();
        if (area > limit) {
            throw ERROR_AREA_TOO_LARGE.create(Integer.valueOf(limit), Long.valueOf(area));
        }
        List<C1UpdatedPosition> updatePositions = new ArrayList<>();
        ServerLevel level = source.getLevel();
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(region.minX(), region.minY(), region.minZ(), region.maxX(), region.maxY(), region.maxZ())) {
            if (predicate == null || predicate.test(new BlockInWorld(level, pos, true))) {
                BlockState oldState = level.getBlockState(pos);
                boolean affected = false;
                if (mode.affector.affect(level, pos)) {
                    affected = true;
                }
                BlockInput block = mode.filter.filter(region, pos, target, level);
                if (block == null) {
                    if (affected) {
                        count++;
                    }
                } else if (!block.place(level, pos, 2 | (strict ? Block.UPDATE_SKIP_ALL_SIDEEFFECTS : 256))) {
                    if (affected) {
                        count++;
                    }
                } else {
                    if (!strict) {
                        updatePositions.add(new C1UpdatedPosition(pos.immutable(), oldState));
                    }
                    count++;
                }
            }
        }
        for (C1UpdatedPosition pos2 : updatePositions) {
            level.updateNeighboursOnBlockSet(pos2.pos, pos2.oldState);
        }
        if (count == 0) {
            throw ERROR_FAILED.create();
        }
        int finalCount = count;
        source.sendSuccess(() -> {
            return Component.translatable("commands.fill.success", Integer.valueOf(finalCount));
        }, true);
        return count;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/FillCommand$Mode.class */
    public enum Mode {
        REPLACE(Affector.NOOP, Filter.NOOP),
        OUTLINE(Affector.NOOP, r, p, b, l -> {
            if (p.getX() == r.minX() || p.getX() == r.maxX() || p.getY() == r.minY() || p.getY() == r.maxY() || p.getZ() == r.minZ() || p.getZ() == r.maxZ()) {
                return b;
            }
            return null;
        }),
        HOLLOW(Affector.NOOP, r2, p2, b2, l2 -> {
            if (p2.getX() == r2.minX() || p2.getX() == r2.maxX() || p2.getY() == r2.minY() || p2.getY() == r2.maxY() || p2.getZ() == r2.minZ() || p2.getZ() == r2.maxZ()) {
                return b2;
            }
            return FillCommand.HOLLOW_CORE;
        }),
        DESTROY(l3, p3 -> {
            return l3.destroyBlock(p3, true);
        }, Filter.NOOP);
        
        public final Filter filter;
        public final Affector affector;

        Mode(final Affector affector, final Filter filter) {
            this.affector = affector;
            this.filter = filter;
        }
    }
}
