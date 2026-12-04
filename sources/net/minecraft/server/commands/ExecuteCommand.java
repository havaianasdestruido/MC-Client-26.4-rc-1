package net.minecraft.server.commands;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.HeightmapTypeArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.LootPredicateArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.SlotSourceArgument;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.SwizzleArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.execution.tasks.FallthroughTask;
import net.minecraft.commands.execution.tasks.IsolatedCall;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.commands.suggestions.SuggestSummonableEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestDimensions;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.commands.data.DataAccessor;
import net.minecraft.server.commands.data.DataCommands;
import net.minecraft.server.commands.item.ItemAccessor;
import net.minecraft.server.commands.item.ItemCommands;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.util.profiling.jfr.event.StructureGenerationEvent;
import net.minecraft.world.Stopwatch;
import net.minecraft.world.Stopwatches;
import net.minecraft.world.entity.Attackable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.slot.SlotCollection;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/commands/ExecuteCommand.class */
public class ExecuteCommand {
    private static final int MAX_TEST_AREA = 32768;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType(max, count -> {
        return Component.translatableEscape("commands.execute.blocks.toobig", max, count);
    });
    private static final SimpleCommandExceptionType ERROR_CONDITIONAL_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.execute.conditional.fail"));
    private static final DynamicCommandExceptionType ERROR_CONDITIONAL_FAILED_COUNT = new DynamicCommandExceptionType(count -> {
        return Component.translatableEscape("commands.execute.conditional.fail_count", count);
    });
    @VisibleForTesting
    public static final Dynamic2CommandExceptionType ERROR_FUNCTION_CONDITION_INSTANTATION_FAILURE = new Dynamic2CommandExceptionType(id, reason -> {
        return Component.translatableEscape("commands.execute.function.instantiationFailure", id, reason);
    });

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/ExecuteCommand$CommandNumericPredicate.class */
    public interface CommandNumericPredicate {
        int test(CommandContext<CommandSourceStack> c) throws CommandSyntaxException;
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/ExecuteCommand$CommandPredicate.class */
    public interface CommandPredicate {
        boolean test(CommandContext<CommandSourceStack> c) throws CommandSyntaxException;
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/ExecuteCommand$IntBiPredicate.class */
    public interface IntBiPredicate {
        boolean test(int a, int b);
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> execute = dispatcher.register(Commands.literal("execute").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)));
        dispatcher.register(Commands.literal("execute").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("run").redirect(dispatcher.getRoot())).then(addConditionals(execute, Commands.literal("if"), true)).then(addConditionals(execute, Commands.literal("unless"), false)).then(Commands.literal("as").then(Commands.argument("targets", EntityArgument.entities()).fork(execute, c -> {
            List<CommandSourceStack> result = new ArrayList<>();
            for (Entity entity : EntityArgument.getOptionalEntities(c, "targets")) {
                result.add(((CommandSourceStack) c.getSource()).withEntity(entity));
            }
            return result;
        }))).then(Commands.literal("at").then(Commands.argument("targets", EntityArgument.entities()).fork(execute, c2 -> {
            List<CommandSourceStack> result = new ArrayList<>();
            for (Entity entity : EntityArgument.getOptionalEntities(c2, "targets")) {
                result.add(((CommandSourceStack) c2.getSource()).withLevel((ServerLevel) entity.level()).withPosition(entity.position()).withRotation(entity.getRotationVector()));
            }
            return result;
        }))).then(Commands.literal("store").then(wrapStores(execute, Commands.literal("result"), true)).then(wrapStores(execute, Commands.literal(StructureGenerationEvent.Fields.SUCCESS), false))).then(Commands.literal("positioned").then(Commands.argument("pos", Vec3Argument.vec3()).redirect(execute, c3 -> {
            return ((CommandSourceStack) c3.getSource()).withPosition(Vec3Argument.getVec3(c3, "pos")).withAnchor(EntityAnchorArgument.Anchor.FEET);
        })).then(Commands.literal("as").then(Commands.argument("targets", EntityArgument.entities()).fork(execute, c4 -> {
            List<CommandSourceStack> result = new ArrayList<>();
            for (Entity entity : EntityArgument.getOptionalEntities(c4, "targets")) {
                result.add(((CommandSourceStack) c4.getSource()).withPosition(entity.position()));
            }
            return result;
        }))).then(Commands.literal("over").then(Commands.argument("heightmap", HeightmapTypeArgument.heightmap()).redirect(execute, c5 -> {
            Vec3 position = ((CommandSourceStack) c5.getSource()).getPosition();
            ServerLevel level = ((CommandSourceStack) c5.getSource()).getLevel();
            double x = position.x();
            double z = position.z();
            if (!level.hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) {
                throw BlockPosArgument.ERROR_NOT_LOADED.create();
            }
            int height = level.getHeight(HeightmapTypeArgument.getHeightmap(c5, "heightmap"), Mth.floor(x), Mth.floor(z));
            return ((CommandSourceStack) c5.getSource()).withPosition(new Vec3(x, height, z));
        })))).then(Commands.literal("rotated").then(Commands.argument("rot", RotationArgument.rotation()).redirect(execute, c6 -> {
            return ((CommandSourceStack) c6.getSource()).withRotation(RotationArgument.getRotation(c6, "rot").getRotation((CommandSourceStack) c6.getSource()));
        })).then(Commands.literal("as").then(Commands.argument("targets", EntityArgument.entities()).fork(execute, c7 -> {
            List<CommandSourceStack> result = new ArrayList<>();
            for (Entity entity : EntityArgument.getOptionalEntities(c7, "targets")) {
                result.add(((CommandSourceStack) c7.getSource()).withRotation(entity.getRotationVector()));
            }
            return result;
        })))).then(Commands.literal("facing").then(Commands.literal(SpawnData.ENTITY_TAG).then(Commands.argument("targets", EntityArgument.entities()).then(Commands.argument("anchor", EntityAnchorArgument.anchor()).fork(execute, c8 -> {
            List<CommandSourceStack> result = new ArrayList<>();
            EntityAnchorArgument.Anchor anchor = EntityAnchorArgument.getAnchor(c8, "anchor");
            for (Entity entity : EntityArgument.getOptionalEntities(c8, "targets")) {
                result.add(((CommandSourceStack) c8.getSource()).facing(entity, anchor));
            }
            return result;
        })))).then(Commands.argument("pos", Vec3Argument.vec3()).redirect(execute, c9 -> {
            return ((CommandSourceStack) c9.getSource()).facing(Vec3Argument.getVec3(c9, "pos"));
        }))).then(Commands.literal("align").then(Commands.argument("axes", SwizzleArgument.swizzle()).redirect(execute, c10 -> {
            return ((CommandSourceStack) c10.getSource()).withPosition(((CommandSourceStack) c10.getSource()).getPosition().align(SwizzleArgument.getSwizzle(c10, "axes")));
        }))).then(Commands.literal("anchored").then(Commands.argument("anchor", EntityAnchorArgument.anchor()).redirect(execute, c11 -> {
            return ((CommandSourceStack) c11.getSource()).withAnchor(EntityAnchorArgument.getAnchor(c11, "anchor"));
        }))).then(Commands.literal("in").then(Commands.argument(ChunkRegionIoEvent.Fields.DIMENSION, DimensionArgument.dimension()).redirect(execute, c12 -> {
            return ((CommandSourceStack) c12.getSource()).withLevel(DimensionArgument.getDimension(c12, ChunkRegionIoEvent.Fields.DIMENSION));
        }))).then(Commands.literal("summon").then(Commands.argument(SpawnData.ENTITY_TAG, ResourceArgument.resource(Registries.ENTITY_TYPE)).suggests(SuggestSummonableEntities.suggestSummonableEntities()).redirect(execute, c13 -> {
            return spawnEntityAndRedirect((CommandSourceStack) c13.getSource(), ResourceArgument.getSummonableEntityType(c13, SpawnData.ENTITY_TAG));
        }))).then(createRelationOperations(execute, Commands.literal("on"))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> wrapStores(final LiteralCommandNode<CommandSourceStack> execute, final LiteralArgumentBuilder<CommandSourceStack> literal, final boolean storeResult) {
        literal.then(Commands.literal("score").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).redirect(execute, c -> {
            return storeValue((CommandSourceStack) c.getSource(), ScoreHolderArgument.getNames(c, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getObjective(c, "objective"), storeResult);
        }))));
        literal.then(Commands.literal("bossbar").then(Commands.argument("id", IdentifierArgument.id()).suggests(BossBarCommands.SUGGEST_BOSS_BAR).then(Commands.literal("value").redirect(execute, c2 -> {
            return storeValue((CommandSourceStack) c2.getSource(), BossBarCommands.getBossBar(c2), true, storeResult);
        })).then(Commands.literal("max").redirect(execute, c3 -> {
            return storeValue((CommandSourceStack) c3.getSource(), BossBarCommands.getBossBar(c3), false, storeResult);
        }))));
        for (ArgProvider<DataAccessor> provider : DataCommands.TARGET_PROVIDERS) {
            provider.wrap(literal, p -> {
                return p.then(Commands.argument("path", NbtPathArgument.nbtPath()).then(Commands.literal("int").then(Commands.argument("scale", DoubleArgument.doubleArg()).redirect(execute, c4 -> {
                    return storeData((CommandSourceStack) c4.getSource(), (DataAccessor) provider.access(c4), NbtPathArgument.getPath(c4, "path"), v -> {
                        return IntTag.valueOf((int) (v * DoubleArgument.getDouble(c4, "scale")));
                    }, storeResult);
                }))).then(Commands.literal("float").then(Commands.argument("scale", DoubleArgument.doubleArg()).redirect(execute, c5 -> {
                    return storeData((CommandSourceStack) c5.getSource(), (DataAccessor) provider.access(c5), NbtPathArgument.getPath(c5, "path"), v -> {
                        return FloatTag.valueOf((float) (v * DoubleArgument.getDouble(c5, "scale")));
                    }, storeResult);
                }))).then(Commands.literal("short").then(Commands.argument("scale", DoubleArgument.doubleArg()).redirect(execute, c6 -> {
                    return storeData((CommandSourceStack) c6.getSource(), (DataAccessor) provider.access(c6), NbtPathArgument.getPath(c6, "path"), v -> {
                        return ShortTag.valueOf((short) (v * DoubleArgument.getDouble(c6, "scale")));
                    }, storeResult);
                }))).then(Commands.literal("long").then(Commands.argument("scale", DoubleArgument.doubleArg()).redirect(execute, c7 -> {
                    return storeData((CommandSourceStack) c7.getSource(), (DataAccessor) provider.access(c7), NbtPathArgument.getPath(c7, "path"), v -> {
                        return LongTag.valueOf((long) (v * DoubleArgument.getDouble(c7, "scale")));
                    }, storeResult);
                }))).then(Commands.literal("double").then(Commands.argument("scale", DoubleArgument.doubleArg()).redirect(execute, c8 -> {
                    return storeData((CommandSourceStack) c8.getSource(), (DataAccessor) provider.access(c8), NbtPathArgument.getPath(c8, "path"), v -> {
                        return DoubleTag.valueOf(v * DoubleArgument.getDouble(c8, "scale"));
                    }, storeResult);
                }))).then(Commands.literal("byte").then(Commands.argument("scale", DoubleArgument.doubleArg()).redirect(execute, c9 -> {
                    return storeData((CommandSourceStack) c9.getSource(), (DataAccessor) provider.access(c9), NbtPathArgument.getPath(c9, "path"), v -> {
                        return ByteTag.valueOf((byte) (v * DoubleArgument.getDouble(c9, "scale")));
                    }, storeResult);
                }))));
            });
        }
        return literal;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static CommandSourceStack storeValue(final CommandSourceStack source, final Collection<? extends ScoreHolder> names, final Objective objective, final boolean storeResult) {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        return source.withCallback(success, result -> {
            Iterator i$ = names.iterator();
            while (i$.hasNext()) {
                ScoreHolder name = (ScoreHolder) i$.next();
                ScoreAccess score = scoreboard.getOrCreatePlayerScore(name, objective);
                int value = storeResult ? result : success ? 1 : 0;
                score.set(value);
            }
        }, CommandResultCallback::chain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static CommandSourceStack storeValue(final CommandSourceStack source, final CustomBossEvent event, final boolean storeIntoValue, final boolean storeResult) {
        return source.withCallback(success, result -> {
            int value = storeResult ? result : success ? 1 : 0;
            if (storeIntoValue) {
                event.setValue(value);
            } else {
                event.setMax(value);
            }
        }, CommandResultCallback::chain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static CommandSourceStack storeData(final CommandSourceStack source, final DataAccessor accessor, final NbtPathArgument.NbtPath path, final IntFunction<Tag> constructor, final boolean storeResult) {
        return source.withCallback(success, result -> {
            try {
                CompoundTag data = accessor.getData();
                int value = storeResult ? result : success ? 1 : 0;
                path.set(data, (Tag) constructor.apply(value));
                accessor.setData(data);
            } catch (CommandSyntaxException e) {
            }
        }, CommandResultCallback::chain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isChunkLoaded(final ServerLevel level, final BlockPos pos) {
        ChunkPos chunkPos = ChunkPos.containing(pos);
        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
        return chunk != null && chunk.getFullStatus() == FullChunkStatus.ENTITY_TICKING && level.areEntitiesLoaded(chunkPos.pack());
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addConditionals(final CommandNode<CommandSourceStack> execute, final LiteralArgumentBuilder<CommandSourceStack> parent, final boolean expected) {
        parent.then(Commands.literal("block").then(Commands.argument("pos", BlockPosArgument.blockPos()).then(addConditional(execute, Commands.argument("block", BlockPredicateArgument.blockPredicate()), expected, c -> {
            return BlockPredicateArgument.getBlockPredicate(c, "block").test(new BlockInWorld(((CommandSourceStack) c.getSource()).getLevel(), BlockPosArgument.getLoadedBlockPos(c, "pos"), true));
        })))).then(Commands.literal("biome").then(Commands.argument("pos", BlockPosArgument.blockPos()).then(addConditional(execute, Commands.argument("biome", ResourceOrTagArgument.resourceOrTag(Registries.BIOME)), expected, c2 -> {
            return ResourceOrTagArgument.getResourceOrTag(c2, "biome", Registries.BIOME).test(((CommandSourceStack) c2.getSource()).getLevel().getBiome(BlockPosArgument.getLoadedBlockPos(c2, "pos")));
        })))).then(Commands.literal("loaded").then(addConditional(execute, Commands.argument("pos", BlockPosArgument.blockPos()), expected, c3 -> {
            return isChunkLoaded(((CommandSourceStack) c3.getSource()).getLevel(), BlockPosArgument.getBlockPos(c3, "pos"));
        }))).then(Commands.literal(ChunkRegionIoEvent.Fields.DIMENSION).then(addConditional(execute, Commands.argument(ChunkRegionIoEvent.Fields.DIMENSION, DimensionArgument.dimension()), expected, c4 -> {
            return DimensionArgument.getDimension(c4, ChunkRegionIoEvent.Fields.DIMENSION) == ((CommandSourceStack) c4.getSource()).getLevel();
        }))).then(Commands.literal("score").then(Commands.argument(JigsawBlockEntity.TARGET, ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("targetObjective", ObjectiveArgument.objective()).then(Commands.literal("=").then(Commands.argument("source", ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(addConditional(execute, Commands.argument("sourceObjective", ObjectiveArgument.objective()), expected, c5 -> {
            return checkScore(c5, a, b -> {
                return a == b;
            });
        })))).then(Commands.literal("<").then(Commands.argument("source", ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(addConditional(execute, Commands.argument("sourceObjective", ObjectiveArgument.objective()), expected, c6 -> {
            return checkScore(c6, a, b -> {
                return a < b;
            });
        })))).then(Commands.literal("<=").then(Commands.argument("source", ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(addConditional(execute, Commands.argument("sourceObjective", ObjectiveArgument.objective()), expected, c7 -> {
            return checkScore(c7, a, b -> {
                return a <= b;
            });
        })))).then(Commands.literal(">").then(Commands.argument("source", ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(addConditional(execute, Commands.argument("sourceObjective", ObjectiveArgument.objective()), expected, c8 -> {
            return checkScore(c8, a, b -> {
                return a > b;
            });
        })))).then(Commands.literal(">=").then(Commands.argument("source", ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(addConditional(execute, Commands.argument("sourceObjective", ObjectiveArgument.objective()), expected, c9 -> {
            return checkScore(c9, a, b -> {
                return a >= b;
            });
        })))).then(Commands.literal("matches").then(addConditional(execute, Commands.argument("range", RangeArgument.intRange()), expected, c10 -> {
            return checkScore(c10, RangeArgument.Ints.getRange(c10, "range"));
        })))))).then(Commands.literal(StructureTemplate.BLOCKS_TAG).then(Commands.argument("start", BlockPosArgument.blockPos()).then(Commands.argument(GameTestDimensions.END, BlockPosArgument.blockPos()).then(Commands.argument("destination", BlockPosArgument.blockPos()).then(addIfBlocksConditional(execute, Commands.literal("all"), expected, false)).then(addIfBlocksConditional(execute, Commands.literal("masked"), expected, true)))))).then(Commands.literal(SpawnData.ENTITY_TAG).then(Commands.argument(StructureTemplate.ENTITIES_TAG, EntityArgument.entities()).fork(execute, c11 -> {
            return expect(c11, expected, !EntityArgument.getOptionalEntities(c11, StructureTemplate.ENTITIES_TAG).isEmpty());
        }).executes(createNumericConditionalHandler(expected, c12 -> {
            return EntityArgument.getOptionalEntities(c12, StructureTemplate.ENTITIES_TAG).size();
        })))).then(Commands.literal("predicate").then(addConditional(execute, Commands.argument("predicate", LootPredicateArgument.lootPredicate(LootContextParamSets.COMMAND_PREDICATE)), expected, c13 -> {
            return checkCustomPredicate((CommandSourceStack) c13.getSource(), LootPredicateArgument.getLootPredicate(c13, "predicate"));
        }))).then(Commands.literal("function").then(Commands.argument(JigsawBlockEntity.NAME, FunctionArgument.functions()).suggests(FunctionCommand.SUGGEST_FUNCTION).fork(execute, new ExecuteIfFunctionCustomModifier(expected)))).then(Commands.literal("stopwatch").then(Commands.argument("id", IdentifierArgument.id()).suggests(StopwatchCommand.SUGGEST_STOPWATCHES).then(addConditional(execute, Commands.argument("range", RangeArgument.floatRange()), expected, c14 -> {
            return checkStopwatch(c14, RangeArgument.Floats.getRange(c14, "range"));
        }))));
        for (ArgProvider<DataAccessor> provider : DataCommands.SOURCE_PROVIDERS) {
            parent.then(provider.wrap(Commands.literal("data"), p -> {
                return p.then(Commands.argument("path", NbtPathArgument.nbtPath()).fork(execute, c15 -> {
                    return expect(c15, expected, checkMatchingData((DataAccessor) provider.access(c15), NbtPathArgument.getPath(c15, "path")) > 0);
                }).executes(createNumericConditionalHandler(expected, c16 -> {
                    return checkMatchingData((DataAccessor) provider.access(c16), NbtPathArgument.getPath(c16, "path"));
                })));
            }));
        }
        for (ArgProvider<ItemAccessor<?>> provider2 : ItemCommands.SOURCE_PROVIDERS) {
            parent.then(provider2.wrap(Commands.literal("items"), p2 -> {
                return p2.then(Commands.argument("slots", SlotSourceArgument.slotSource(ItemCommands.SLOT_SOURCE_CONTEXT)).then(Commands.argument("item_predicate", ItemPredicateArgument.itemPredicate()).fork(execute, c15 -> {
                    return expect(c15, expected, countItems((CommandSourceStack) c15.getSource(), (ItemAccessor) provider2.access(c15), SlotSourceArgument.getSlotSource(c15, "slots"), ItemPredicateArgument.getItemPredicate(c15, "item_predicate")) > 0);
                }).executes(createNumericConditionalHandler(expected, c16 -> {
                    return countItems((CommandSourceStack) c16.getSource(), (ItemAccessor) provider2.access(c16), SlotSourceArgument.getSlotSource(c16, "slots"), ItemPredicateArgument.getItemPredicate(c16, "item_predicate"));
                }))));
            })).then(provider2.wrap(Commands.literal("slots"), p3 -> {
                return p3.then(Commands.argument("slots", SlotSourceArgument.slotSource(ItemCommands.SLOT_SOURCE_CONTEXT)).fork(execute, c15 -> {
                    return expect(c15, expected, countSlots((CommandSourceStack) c15.getSource(), (ItemAccessor) provider2.access(c15), SlotSourceArgument.getSlotSource(c15, "slots")) > 0);
                }).executes(createNumericConditionalHandler(expected, c16 -> {
                    return countSlots((CommandSourceStack) c16.getSource(), (ItemAccessor) provider2.access(c16), SlotSourceArgument.getSlotSource(c16, "slots"));
                })));
            }));
        }
        return parent;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int countItems(final CommandSourceStack source, final ItemAccessor<?> accessor, final SlotSourceArgument.SlotResult slotSource, final Predicate<ItemStack> predicate) throws CommandSyntaxException {
        SlotCollection slots = accessor.getSlots(source, slotSource.value());
        return slots.itemCopies().filter(predicate).mapToInt((v0) -> {
            return v0.getCount();
        }).sum();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int countSlots(final CommandSourceStack source, final ItemAccessor<?> accessor, final SlotSourceArgument.SlotResult slotSource) throws CommandSyntaxException {
        SlotCollection slots = accessor.getSlots(source, slotSource.value());
        return slots.size();
    }

    private static Command<CommandSourceStack> createNumericConditionalHandler(final boolean expected, final CommandNumericPredicate condition) {
        if (expected) {
            return c -> {
                int count = condition.test(c);
                if (count > 0) {
                    ((CommandSourceStack) c.getSource()).sendSuccess(() -> {
                        return Component.translatable("commands.execute.conditional.pass_count", Integer.valueOf(count));
                    }, false);
                    return count;
                }
                throw ERROR_CONDITIONAL_FAILED.create();
            };
        }
        return c2 -> {
            int count = condition.test(c2);
            if (count == 0) {
                ((CommandSourceStack) c2.getSource()).sendSuccess(() -> {
                    return Component.translatable("commands.execute.conditional.pass");
                }, false);
                return 1;
            }
            throw ERROR_CONDITIONAL_FAILED_COUNT.create(Integer.valueOf(count));
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int checkMatchingData(final DataAccessor accessor, final NbtPathArgument.NbtPath path) throws CommandSyntaxException {
        return path.countMatching(accessor.getData());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean checkScore(final CommandContext<CommandSourceStack> context, final IntBiPredicate operation) throws CommandSyntaxException {
        MinecraftServer server = ((CommandSourceStack) context.getSource()).getServer();
        ScoreHolder target = ScoreHolderArgument.getName(server, context, JigsawBlockEntity.TARGET, ScoreHolderArgument.EMPTY_WILDCARD);
        Objective targetObjective = ObjectiveArgument.getObjective(context, "targetObjective");
        ScoreHolder source = ScoreHolderArgument.getName(server, context, "source", ScoreHolderArgument.EMPTY_WILDCARD);
        Objective sourceObjective = ObjectiveArgument.getObjective(context, "sourceObjective");
        Scoreboard scoreboard = server.getScoreboard();
        ReadOnlyScoreInfo a = scoreboard.getPlayerScoreInfo(target, targetObjective);
        ReadOnlyScoreInfo b = scoreboard.getPlayerScoreInfo(source, sourceObjective);
        if (a == null || b == null) {
            return false;
        }
        return operation.test(a.value(), b.value());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean checkScore(final CommandContext<CommandSourceStack> context, final MinMaxBounds.Ints range) throws CommandSyntaxException {
        MinecraftServer server = ((CommandSourceStack) context.getSource()).getServer();
        ScoreHolder target = ScoreHolderArgument.getName(server, context, JigsawBlockEntity.TARGET, ScoreHolderArgument.EMPTY_WILDCARD);
        Objective targetObjective = ObjectiveArgument.getObjective(context, "targetObjective");
        Scoreboard scoreboard = server.getScoreboard();
        ReadOnlyScoreInfo scoreInfo = scoreboard.getPlayerScoreInfo(target, targetObjective);
        if (scoreInfo == null) {
            return false;
        }
        return range.matches(scoreInfo.value());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean checkStopwatch(final CommandContext<CommandSourceStack> context, final MinMaxBounds.Doubles range) throws CommandSyntaxException {
        Identifier id = IdentifierArgument.getId(context, "id");
        Stopwatches stopwatches = ((CommandSourceStack) context.getSource()).getServer().getStopwatches();
        Stopwatch stopwatch = stopwatches.get(id);
        if (stopwatch == null) {
            throw StopwatchCommand.ERROR_DOES_NOT_EXIST.create(id);
        }
        long currentTime = Stopwatches.currentTime();
        double elapsedSeconds = stopwatch.elapsedSeconds(currentTime);
        return range.matches(elapsedSeconds);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean checkCustomPredicate(final CommandSourceStack source, final ValidationWrapper<LootItemCondition> predicateWrapper) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        Holder<LootItemCondition> predicate = predicateWrapper.validateAndGet(LootContextParamSets.COMMAND_PREDICATE);
        LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, source.getPosition()).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).create(LootContextParamSets.COMMAND_PREDICATE);
        LootContext context = new LootContext.Builder(lootParams).create(Optional.empty());
        context.pushVisitedElement(LootContext.createVisitedEntry(predicate.value()));
        return predicate.value().test(context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Collection<CommandSourceStack> expect(final CommandContext<CommandSourceStack> context, final boolean expected, final boolean result) {
        if (result == expected) {
            return Collections.singleton((CommandSourceStack) context.getSource());
        }
        return Collections.emptyList();
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addConditional(final CommandNode<CommandSourceStack> root, final ArgumentBuilder<CommandSourceStack, ?> argument, final boolean expected, final CommandPredicate predicate) {
        return argument.fork(root, c -> {
            return expect(c, expected, predicate.test(c));
        }).executes(c2 -> {
            if (expected == predicate.test(c2)) {
                ((CommandSourceStack) c2.getSource()).sendSuccess(() -> {
                    return Component.translatable("commands.execute.conditional.pass");
                }, false);
                return 1;
            }
            throw ERROR_CONDITIONAL_FAILED.create();
        });
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addIfBlocksConditional(final CommandNode<CommandSourceStack> root, final ArgumentBuilder<CommandSourceStack, ?> argument, final boolean expected, final boolean skipAir) {
        return argument.fork(root, c -> {
            return expect(c, expected, checkRegions(c, skipAir).isPresent());
        }).executes(expected ? c2 -> {
            return checkIfRegions(c2, skipAir);
        } : c3 -> {
            return checkUnlessRegions(c3, skipAir);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int checkIfRegions(final CommandContext<CommandSourceStack> context, final boolean skipAir) throws CommandSyntaxException {
        OptionalInt count = checkRegions(context, skipAir);
        if (count.isPresent()) {
            ((CommandSourceStack) context.getSource()).sendSuccess(() -> {
                return Component.translatable("commands.execute.conditional.pass_count", Integer.valueOf(count.getAsInt()));
            }, false);
            return count.getAsInt();
        }
        throw ERROR_CONDITIONAL_FAILED.create();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int checkUnlessRegions(final CommandContext<CommandSourceStack> context, final boolean skipAir) throws CommandSyntaxException {
        OptionalInt count = checkRegions(context, skipAir);
        if (count.isPresent()) {
            throw ERROR_CONDITIONAL_FAILED_COUNT.create(Integer.valueOf(count.getAsInt()));
        }
        ((CommandSourceStack) context.getSource()).sendSuccess(() -> {
            return Component.translatable("commands.execute.conditional.pass");
        }, false);
        return 1;
    }

    private static OptionalInt checkRegions(final CommandContext<CommandSourceStack> context, final boolean skipAir) throws CommandSyntaxException {
        return checkRegions(((CommandSourceStack) context.getSource()).getLevel(), BlockPosArgument.getLoadedBlockPos(context, "start"), BlockPosArgument.getLoadedBlockPos(context, GameTestDimensions.END), BlockPosArgument.getLoadedBlockPos(context, "destination"), skipAir);
    }

    private static OptionalInt checkRegions(final ServerLevel level, final BlockPos startPos, final BlockPos endPos, final BlockPos destPos, final boolean skipAir) throws CommandSyntaxException {
        BoundingBox from = BoundingBox.fromCorners(startPos, endPos);
        BoundingBox destination = BoundingBox.fromCorners(destPos, destPos.offset(from.getLength()));
        BlockPos offset = new BlockPos(destination.minX() - from.minX(), destination.minY() - from.minY(), destination.minZ() - from.minZ());
        long area = from.getXSpan() * from.getYSpan() * from.getZSpan();
        if (area > 32768) {
            throw ERROR_AREA_TOO_LARGE.create(32768, Long.valueOf(area));
        }
        int count = 0;
        HolderGetter.Provider registryAccess = level.registryAccess();
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(LOGGER);
        try {
            for (int z = from.minZ(); z <= from.maxZ(); z++) {
                for (int y = from.minY(); y <= from.maxY(); y++) {
                    for (int x = from.minX(); x <= from.maxX(); x++) {
                        BlockPos sourcePos = new BlockPos(x, y, z);
                        BlockPos destinationPos = sourcePos.offset((Vec3i) offset);
                        BlockState sourceBlock = level.getBlockState(sourcePos);
                        if (!skipAir || !sourceBlock.is((BlockState) Blocks.AIR)) {
                            if (sourceBlock != level.getBlockState(destinationPos)) {
                                OptionalInt empty = OptionalInt.empty();
                                reporter.close();
                                return empty;
                            }
                            BlockEntity sourceBlockEntity = level.getBlockEntity(sourcePos);
                            BlockEntity destinationBlockEntity = level.getBlockEntity(destinationPos);
                            if (sourceBlockEntity != null) {
                                if (destinationBlockEntity == null) {
                                    OptionalInt empty2 = OptionalInt.empty();
                                    reporter.close();
                                    return empty2;
                                } else if (destinationBlockEntity.getType() != sourceBlockEntity.getType()) {
                                    OptionalInt empty3 = OptionalInt.empty();
                                    reporter.close();
                                    return empty3;
                                } else if (!sourceBlockEntity.components().equals(destinationBlockEntity.components())) {
                                    OptionalInt empty4 = OptionalInt.empty();
                                    reporter.close();
                                    return empty4;
                                } else {
                                    TagValueOutput sourceOutput = TagValueOutput.createWithContext(reporter.forChild(sourceBlockEntity.problemPath()), registryAccess);
                                    sourceBlockEntity.saveCustomOnly(sourceOutput);
                                    CompoundTag sourceTag = sourceOutput.buildResult();
                                    TagValueOutput destinationOutput = TagValueOutput.createWithContext(reporter.forChild(destinationBlockEntity.problemPath()), registryAccess);
                                    destinationBlockEntity.saveCustomOnly(destinationOutput);
                                    CompoundTag destinationTag = destinationOutput.buildResult();
                                    if (!sourceTag.equals(destinationTag)) {
                                        OptionalInt empty5 = OptionalInt.empty();
                                        reporter.close();
                                        return empty5;
                                    }
                                }
                            }
                            count++;
                        }
                    }
                }
            }
            reporter.close();
            return OptionalInt.of(count);
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private static RedirectModifier<CommandSourceStack> expandOneToOneEntityRelation(final Function<Entity, Optional<Entity>> unpacker) {
        return context -> {
            CommandSourceStack source = (CommandSourceStack) context.getSource();
            Entity entity = source.getEntity();
            if (entity == null) {
                return List.of();
            }
            return (Collection) ((Optional) unpacker.apply(entity)).filter(e -> {
                return !e.isRemoved();
            }).map(e2 -> {
                return List.of(source.withEntity(e2));
            }).orElse(List.of());
        };
    }

    private static RedirectModifier<CommandSourceStack> expandOneToManyEntityRelation(final Function<Entity, Stream<Entity>> unpacker) {
        return context -> {
            CommandSourceStack source = (CommandSourceStack) context.getSource();
            Entity entity = source.getEntity();
            if (entity == null) {
                return List.of();
            }
            Stream filter = ((Stream) unpacker.apply(entity)).filter(e -> {
                return !e.isRemoved();
            });
            Objects.requireNonNull(source);
            return filter.map(this::withEntity).toList();
        };
    }

    private static LiteralArgumentBuilder<CommandSourceStack> createRelationOperations(final CommandNode<CommandSourceStack> execute, final LiteralArgumentBuilder<CommandSourceStack> on) {
        return on.then(Commands.literal("owner").fork(execute, expandOneToOneEntityRelation(e -> {
            if (e instanceof OwnableEntity) {
                OwnableEntity ownableEntity = (OwnableEntity) e;
                return Optional.ofNullable(ownableEntity.getOwner());
            }
            return Optional.empty();
        }))).then(Commands.literal("leasher").fork(execute, expandOneToOneEntityRelation(e2 -> {
            if (e2 instanceof Leashable) {
                Leashable leashable = (Leashable) e2;
                return Optional.ofNullable(leashable.getLeashHolder());
            }
            return Optional.empty();
        }))).then(Commands.literal(JigsawBlockEntity.TARGET).fork(execute, expandOneToOneEntityRelation(e3 -> {
            if (e3 instanceof Targeting) {
                Targeting targeting = (Targeting) e3;
                return Optional.ofNullable(targeting.getTarget());
            }
            return Optional.empty();
        }))).then(Commands.literal("attacker").fork(execute, expandOneToOneEntityRelation(e4 -> {
            if (e4 instanceof Attackable) {
                Attackable attackable = (Attackable) e4;
                return Optional.ofNullable(attackable.getLastAttacker());
            }
            return Optional.empty();
        }))).then(Commands.literal("vehicle").fork(execute, expandOneToOneEntityRelation(e5 -> {
            return Optional.ofNullable(e5.getVehicle());
        }))).then(Commands.literal("controller").fork(execute, expandOneToOneEntityRelation(e6 -> {
            return Optional.ofNullable(e6.getControllingPassenger());
        }))).then(Commands.literal("origin").fork(execute, expandOneToOneEntityRelation(e7 -> {
            if (e7 instanceof TraceableEntity) {
                TraceableEntity traceable = (TraceableEntity) e7;
                return Optional.ofNullable(traceable.getOwner());
            }
            return Optional.empty();
        }))).then(Commands.literal("passengers").fork(execute, expandOneToManyEntityRelation(e8 -> {
            return e8.getPassengers().stream();
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static CommandSourceStack spawnEntityAndRedirect(final CommandSourceStack source, final Holder.Reference<EntityType<?>> type) throws CommandSyntaxException {
        Entity entity = SummonCommand.createEntity(source, type, source.getPosition(), new CompoundTag(), true);
        return source.withEntity(entity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/ExecuteCommand$ExecuteIfFunctionCustomModifier.class */
    public static class ExecuteIfFunctionCustomModifier implements CustomModifierExecutor.ModifierAdapter<CommandSourceStack> {
        private final IntPredicate check;

        @Override // net.minecraft.commands.execution.CustomModifierExecutor
        public /* bridge */ /* synthetic */ void apply(final Object originalSource, final List currentSources, final ContextChain currentStep, final ChainModifiers modifiers, final ExecutionControl output) {
            apply((CommandSourceStack) originalSource, (List<CommandSourceStack>) currentSources, (ContextChain<CommandSourceStack>) currentStep, modifiers, (ExecutionControl<CommandSourceStack>) output);
        }

        private ExecuteIfFunctionCustomModifier(final boolean check) {
            this.check = check ? value -> {
                return value != 0;
            } : value2 -> {
                return value2 == 0;
            };
        }

        public void apply(final CommandSourceStack originalSource, final List<CommandSourceStack> currentSources, final ContextChain<CommandSourceStack> currentStep, final ChainModifiers modifiers, final ExecutionControl<CommandSourceStack> output) {
            ExecuteCommand.scheduleFunctionConditionsAndTest(originalSource, currentSources, FunctionCommand::modifySenderForExecution, this.check, currentStep, null, output, c -> {
                return FunctionArgument.getFunctions(c, JigsawBlockEntity.NAME);
            }, modifiers);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static <T extends ExecutionCommandSource<T>> void scheduleFunctionConditionsAndTest(final T originalSource, final List<T> currentSources, final Function<T, T> functionContextModifier, final IntPredicate check, final ContextChain<T> currentStep, final CompoundTag parameters, final ExecutionControl<T> output, final InCommandFunction<CommandContext<T>, Collection<CommandFunction<T>>> functionGetter, final ChainModifiers modifiers) {
        List<T> filteredSources = new ArrayList<>(currentSources.size());
        try {
            Collection<CommandFunction<T>> functionsToRun = functionGetter.apply(currentStep.getTopContext().copyFor(originalSource));
            int functionCount = functionsToRun.size();
            if (functionCount == 0) {
                return;
            }
            List<InstantiatedFunction<T>> instantiatedFunctions = new ArrayList<>(functionCount);
            try {
                for (CommandFunction<T> function : functionsToRun) {
                    try {
                        instantiatedFunctions.add(function.instantiate(parameters));
                    } catch (FunctionInstantiationException e) {
                        throw ERROR_FUNCTION_CONDITION_INSTANTATION_FAILURE.create(function.id(), e.messageComponent());
                    }
                }
            } catch (CommandSyntaxException e2) {
                originalSource.handleError(e2, modifiers.isForked(), output.tracer());
            }
            for (T source : currentSources) {
                ExecutionCommandSource executionCommandSource = (ExecutionCommandSource) functionContextModifier.apply(source.clearCallbacks());
                CommandResultCallback functionCallback = success, result -> {
                    if (check.test(result)) {
                        filteredSources.add(source);
                    }
                };
                output.queueNext(new IsolatedCall(o -> {
                    Iterator i$ = instantiatedFunctions.iterator();
                    while (i$.hasNext()) {
                        o.queueNext(new CallFunction((InstantiatedFunction) i$.next(), o.currentFrame().returnValueConsumer(), true).bind(executionCommandSource));
                    }
                    o.queueNext(FallthroughTask.instance());
                }, functionCallback));
            }
            ContextChain<T> nextStage = currentStep.nextStage();
            String input = currentStep.getTopContext().getInput();
            output.queueNext(new BuildContexts.Continuation(input, nextStage, modifiers, originalSource, filteredSources));
        } catch (CommandSyntaxException e3) {
            originalSource.handleError(e3, modifiers.isForked(), output.tracer());
        }
    }
}
