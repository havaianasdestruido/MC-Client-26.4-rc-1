package net.minecraft.gametest.framework;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceSelectorArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gametest.framework.TestFinder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundGameTestHighlightPosPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.InCommandFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import org.apache.commons.lang3.mutable.MutableInt;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/TestCommand.class */
public class TestCommand {
    public static final int TEST_NEARBY_SEARCH_RADIUS = 15;
    public static final int TEST_FULL_SEARCH_RADIUS = 250;
    public static final int VERIFY_TEST_GRID_AXIS_SIZE = 10;
    public static final int VERIFY_TEST_BATCH_SIZE = 100;
    private static final int DEFAULT_CLEAR_RADIUS = 250;
    private static final int MAX_CLEAR_RADIUS = 1024;
    private static final int TEST_POS_Z_OFFSET_FROM_PLAYER = 3;
    private static final int DEFAULT_X_SIZE = 5;
    private static final int DEFAULT_Y_SIZE = 5;
    private static final int DEFAULT_Z_SIZE = 5;
    private static final SimpleCommandExceptionType CLEAR_NO_TESTS = new SimpleCommandExceptionType(Component.translatable("commands.test.clear.error.no_tests"));
    private static final SimpleCommandExceptionType RESET_NO_TESTS = new SimpleCommandExceptionType(Component.translatable("commands.test.reset.error.no_tests"));
    private static final SimpleCommandExceptionType TEST_INSTANCE_COULD_NOT_BE_FOUND = new SimpleCommandExceptionType(Component.translatable("commands.test.error.test_instance_not_found"));
    private static final SimpleCommandExceptionType NO_STRUCTURES_TO_EXPORT = new SimpleCommandExceptionType(Component.literal("Could not find any structures to export"));
    private static final SimpleCommandExceptionType NO_TEST_INSTANCES = new SimpleCommandExceptionType(Component.translatable("commands.test.error.no_test_instances"));
    private static final Dynamic3CommandExceptionType NO_TEST_CONTAINING = new Dynamic3CommandExceptionType(x, y, z -> {
        return Component.translatableEscape("commands.test.error.no_test_containing_pos", x, y, z);
    });
    private static final DynamicCommandExceptionType TOO_LARGE = new DynamicCommandExceptionType(size -> {
        return Component.translatableEscape("commands.test.error.too_large", size);
    });
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_TEST_INSTANCE_IDS = SuggestionProviders.serverOnly(minecraftServer, context, builder -> {
        return suggestTestInstanceIds(context, builder);
    });

    /* JADX INFO: Access modifiers changed from: private */
    public static int reset(final TestFinder finder) throws CommandSyntaxException {
        stopTests();
        int count = toGameTestInfos(finder.source(), RetryOptions.noRetries(), finder).map(info -> {
            return Integer.valueOf(resetGameTestInfo(finder.source(), info));
        }).toList().size();
        if (count == 0) {
            throw CLEAR_NO_TESTS.create();
        }
        finder.source().sendSuccess(() -> {
            return Component.translatable("commands.test.reset.success", Integer.valueOf(count));
        }, true);
        return count;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clear(final TestFinder finder) throws CommandSyntaxException {
        stopTests();
        CommandSourceStack source = finder.source();
        MinecraftServer server = source.getServer();
        List<TestInstanceBlockEntity> tests = finder.findTestPos().flatMap(globalPos -> {
            return server.getLevel(globalPos.dimension()).getBlockEntity(globalPos.pos(), BlockEntityTypes.TEST_INSTANCE_BLOCK).stream();
        }).toList();
        for (TestInstanceBlockEntity testInstanceBlockEntity : tests) {
            ServerLevel level = (ServerLevel) testInstanceBlockEntity.getLevel();
            StructureUtils.clearSpaceForStructure(testInstanceBlockEntity.getTestBoundingBox(), level);
            testInstanceBlockEntity.removeBarriers();
            level.destroyBlock(testInstanceBlockEntity.getBlockPos(), false);
        }
        if (tests.isEmpty()) {
            throw CLEAR_NO_TESTS.create();
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.test.clear.success", Integer.valueOf(tests.size()));
        }, true);
        return tests.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int export(final TestFinder finder) throws CommandSyntaxException {
        CommandSourceStack source = finder.source();
        int count = 0;
        boolean allGood = true;
        for (GlobalPos pos : finder.findTestPos()) {
            ServerLevel level = source.getServer().getLevel(pos.dimension());
            BlockEntity blockEntity = level.getBlockEntity(pos.pos());
            if (blockEntity instanceof TestInstanceBlockEntity) {
                TestInstanceBlockEntity blockEntity2 = (TestInstanceBlockEntity) blockEntity;
                Objects.requireNonNull(source);
                if (!blockEntity2.exportTest(this::sendSystemMessage)) {
                    allGood = false;
                }
                count++;
            } else {
                throw TEST_INSTANCE_COULD_NOT_BE_FOUND.create();
            }
        }
        if (count == 0) {
            throw NO_STRUCTURES_TO_EXPORT.create();
        }
        String message = "Exported " + count + " structures";
        finder.source().sendSuccess(() -> {
            return Component.literal(message);
        }, true);
        return allGood ? 0 : 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int verify(final TestFinder finder) {
        Rotation[] values;
        stopTests();
        CommandSourceStack source = finder.source();
        Function<ResourceKey<Level>, BlockPos> testPos = dimension -> {
            return createTestPositionAround(source, dimension);
        };
        Collection<GameTestInfo> infos = Stream.concat(toGameTestInfos(source, RetryOptions.noRetries(), finder), toGameTestInfo(source, RetryOptions.noRetries(), finder, 0)).toList();
        FailedTestTracker.forgetFailedTests();
        Collection<GameTestBatch> batches = new ArrayList<>();
        for (GameTestInfo info : infos) {
            for (Rotation rotation : Rotation.values()) {
                Collection<GameTestInfo> transformedInfos = new ArrayList<>();
                for (int i = 0; i < 100; i++) {
                    GameTestInfo copyInfo = new GameTestInfo(info.getTestHolder(), rotation, info.getLevel(), new RetryOptions(1, true));
                    copyInfo.setTestBlockPos(info.getTestBlockPos());
                    transformedInfos.add(copyInfo);
                }
                GameTestBatch batch = GameTestBatchFactory.toGameTestBatch(transformedInfos, info.getTest().batch(), rotation.ordinal(), info.getLevel().dimension());
                batches.add(batch);
            }
        }
        StructureGridSpawner spawner = new StructureGridSpawner(testPos, 10, true);
        GameTestRunner runner = GameTestRunner.Builder.fromBatches(batches, source.getServer()).batcher(GameTestBatchFactory.fromGameTestInfo(100)).newStructureSpawner(spawner).existingStructureSpawner(spawner).haltOnError().clearBetweenBatches().build();
        return trackAndStartRunner(source, runner);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int run(final TestFinder finder, final RetryOptions retryOptions, final int extraRotationSteps, final int testsPerRow) {
        List<GameTestInfo> testsToRun;
        stopTests();
        CommandSourceStack source = finder.source();
        Map<Boolean, List<GameTestInfo>> infos = (Map) Stream.concat(toGameTestInfos(source, retryOptions, finder), toGameTestInfo(source, retryOptions, finder, extraRotationSteps)).collect(Collectors.partitioningBy(test -> {
            return test.getTest().manualOnly();
        }));
        if (infos.get(true).isEmpty() && infos.get(false).isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.test.no_tests");
            }, false);
            return 0;
        }
        FailedTestTracker.forgetFailedTests();
        Function<ResourceKey<Level>, BlockPos> testPos = dimension -> {
            return createTestPositionAround(source, dimension);
        };
        if (infos.get(false).isEmpty()) {
            testsToRun = infos.get(true);
        } else {
            testsToRun = infos.get(false);
        }
        GameTestRunner runner = GameTestRunner.Builder.fromInfo(testsToRun, source.getServer()).newStructureSpawner(new StructureGridSpawner(testPos, testsPerRow, false)).build();
        List<GameTestInfo> list = testsToRun;
        source.sendSuccess(() -> {
            return Component.translatable("commands.test.run.running", Integer.valueOf(list.size()));
        }, false);
        return trackAndStartRunner(source, runner);
    }

    private static Stream<GlobalPos> findSelectedTestPositionsAcrossDimensions(final TestFinder finder) {
        Set<ResourceKey<GameTestInstance>> selectedTests = (Set) finder.findTests().map((v0) -> {
            return v0.key();
        }).collect(Collectors.toSet());
        if (selectedTests.isEmpty()) {
            return Stream.empty();
        }
        CommandSourceStack source = finder.source();
        MinecraftServer server = source.getServer();
        BlockPos sourcePos = BlockPos.containing(source.getPosition());
        List<GlobalPos> matches = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            Stream map = StructureUtils.findTestBlocks(sourcePos, 250, level).flatMap(pos -> {
                return level.getBlockEntity(pos, BlockEntityTypes.TEST_INSTANCE_BLOCK).stream();
            }).filter(blockEntity -> {
                Optional<ResourceKey<GameTestInstance>> test = blockEntity.test();
                Objects.requireNonNull(selectedTests);
                return test.filter((v1) -> {
                    return r1.contains(v1);
                }).isPresent();
            }).map(blockEntity2 -> {
                return new GlobalPos(level.dimension(), blockEntity2.getBlockPos());
            });
            Objects.requireNonNull(matches);
            map.forEach((v1) -> {
                r1.add(v1);
            });
        }
        return matches.stream();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int locate(final TestFinder finder) throws CommandSyntaxException {
        CommandSourceStack source = finder.source();
        source.sendSystemMessage(Component.translatable("commands.test.locate.started"));
        MutableInt structuresFound = new MutableInt(0);
        MinecraftServer server = source.getServer();
        BlockPos sourcePos = BlockPos.containing(source.getPosition());
        ResourceKey<Level> sourceDimension = source.getLevel().dimension();
        ReferenceArraySet referenceArraySet = new ReferenceArraySet();
        Stream.concat(finder.findTestPos(), findSelectedTestPositionsAcrossDimensions(finder)).distinct().forEach(structurePos -> {
            String str;
            BlockEntity patt0$temp = server.getLevel(structurePos.dimension()).getBlockEntity(structurePos.pos());
            if (!(patt0$temp instanceof TestInstanceBlockEntity)) {
                return;
            }
            TestInstanceBlockEntity testBlock = (TestInstanceBlockEntity) patt0$temp;
            referenceArraySet.add(structurePos.dimension());
            Direction facingDirection = testBlock.getRotation().rotate(Direction.NORTH);
            BlockPos teleportPosition = testBlock.getBlockPos().relative(facingDirection, 3);
            int teleportYRot = (int) facingDirection.getOpposite().toYRot();
            String dimensionId = structurePos.dimension().identifier().toString();
            String tpCommand = String.format(Locale.ROOT, "/execute in %s run tp @s %d %d %d %d 0", dimensionId, Integer.valueOf(teleportPosition.getX()), Integer.valueOf(teleportPosition.getY()), Integer.valueOf(teleportPosition.getZ()), Integer.valueOf(teleportYRot));
            int dx = sourcePos.getX() - structurePos.pos().getX();
            int dz = sourcePos.getZ() - structurePos.pos().getZ();
            if (structurePos.dimension().equals(sourceDimension)) {
                str = Integer.toString(Mth.floor(Mth.sqrt((dx * dx) + (dz * dz))));
            } else {
                str = "N/A";
            }
            String distance = str;
            Component coordinates = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", Integer.valueOf(structurePos.pos().getX()), Integer.valueOf(structurePos.pos().getY()), Integer.valueOf(structurePos.pos().getZ())).append(Component.literal(" ->[" + structurePos.dimension().identifier().getPath() + "]"))).withStyle(s -> {
                return s.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.SuggestCommand(tpCommand)).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip")));
            });
            source.sendSuccess(() -> {
                return Component.translatable("commands.test.locate.found", coordinates, distance);
            }, false);
            structuresFound.increment();
        });
        int structures = structuresFound.intValue();
        if (structures == 0) {
            throw NO_TEST_INSTANCES.create();
        }
        outputPlayerCoordinates(source, referenceArraySet);
        source.sendSuccess(() -> {
            return Component.translatable("commands.test.locate.done", Integer.valueOf(structures));
        }, true);
        return structures;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptions(final ArgumentBuilder<CommandSourceStack, ?> runArgument, final InCommandFunction<CommandContext<CommandSourceStack>, TestFinder> finder, final Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> then) {
        return runArgument.executes(c -> {
            return run((TestFinder) finder.apply(c), RetryOptions.noRetries(), 0, 8);
        }).then(Commands.argument("numberOfTimes", IntegerArgument.integer(0)).executes(c2 -> {
            return run((TestFinder) finder.apply(c2), new RetryOptions(IntegerArgument.getInteger(c2, "numberOfTimes"), false), 0, 8);
        }).then(then.apply(Commands.argument("untilFailed", BooleanArgument.bool()).executes(c3 -> {
            return run((TestFinder) finder.apply(c3), new RetryOptions(IntegerArgument.getInteger(c3, "numberOfTimes"), BooleanArgument.getBool(c3, "untilFailed")), 0, 8);
        }))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptions(final ArgumentBuilder<CommandSourceStack, ?> runArgument, final InCommandFunction<CommandContext<CommandSourceStack>, TestFinder> finder) {
        return runWithRetryOptions(runArgument, finder, a -> {
            return a;
        });
    }

    private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptionsAndBuildInfo(final ArgumentBuilder<CommandSourceStack, ?> runArgument, final InCommandFunction<CommandContext<CommandSourceStack>, TestFinder> finder) {
        return runWithRetryOptions(runArgument, finder, then -> {
            return then.then(Commands.argument("rotationSteps", IntegerArgument.integer(0, 3)).executes(c -> {
                return run((TestFinder) finder.apply(c), new RetryOptions(IntegerArgument.getInteger(c, "numberOfTimes"), BooleanArgument.getBool(c, "untilFailed")), IntegerArgument.getInteger(c, "rotationSteps"), 8);
            }).then(Commands.argument("testsPerRow", IntegerArgument.integer()).executes(c2 -> {
                return run((TestFinder) finder.apply(c2), new RetryOptions(IntegerArgument.getInteger(c2, "numberOfTimes"), BooleanArgument.getBool(c2, "untilFailed")), IntegerArgument.getInteger(c2, "rotationSteps"), IntegerArgument.getInteger(c2, "testsPerRow"));
            })));
        });
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        ArgumentBuilder<CommandSourceStack, ?> runFailedWithRequiredTestsFlag = runWithRetryOptionsAndBuildInfo(Commands.argument("onlyRequiredTests", BooleanArgument.bool()), c -> {
            return TestFinder.builder().failedTests(c, BooleanArgument.getBool(c, "onlyRequiredTests"));
        });
        LiteralArgumentBuilder<CommandSourceStack> literal = Commands.literal("runthese");
        TestFinder.Builder builder = TestFinder.builder();
        Objects.requireNonNull(builder);
        LiteralArgumentBuilder<CommandSourceStack> literal2 = Commands.literal("runclosest");
        TestFinder.Builder builder2 = TestFinder.builder();
        Objects.requireNonNull(builder2);
        LiteralArgumentBuilder<CommandSourceStack> literal3 = Commands.literal("runthat");
        TestFinder.Builder builder3 = TestFinder.builder();
        Objects.requireNonNull(builder3);
        ArgumentBuilder then = Commands.literal("runfailed").then(runFailedWithRequiredTestsFlag);
        TestFinder.Builder builder4 = TestFinder.builder();
        Objects.requireNonNull(builder4);
        LiteralArgumentBuilder<CommandSourceStack> testCommand = Commands.literal("test").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("run").then(runWithRetryOptionsAndBuildInfo(Commands.argument(BuiltInPackSource.TESTS_ID, ResourceSelectorArgument.resourceSelector(Registries.TEST_INSTANCE)).suggests(SUGGEST_TEST_INSTANCE_IDS), c2 -> {
            return TestFinder.builder().byResourceSelection(c2, ResourceSelectorArgument.getAndLookupSelectedResources(c2, BuiltInPackSource.TESTS_ID));
        }))).then(Commands.literal("runmultiple").then(Commands.argument(BuiltInPackSource.TESTS_ID, ResourceSelectorArgument.resourceSelector(Registries.TEST_INSTANCE)).suggests(SUGGEST_TEST_INSTANCE_IDS).executes(c3 -> {
            return run(TestFinder.builder().byResourceSelection(c3, ResourceSelectorArgument.getAndLookupSelectedResources(c3, BuiltInPackSource.TESTS_ID)), RetryOptions.noRetries(), 0, 8);
        }).then(Commands.argument("amount", IntegerArgument.integer()).executes(c4 -> {
            return run(TestFinder.builder().createMultipleCopies(IntegerArgument.getInteger(c4, "amount")).byResourceSelection(c4, ResourceSelectorArgument.getAndLookupSelectedResources(c4, BuiltInPackSource.TESTS_ID)), RetryOptions.noRetries(), 0, 8);
        })))).then(runWithRetryOptions(literal, this::allNearby)).then(runWithRetryOptions(literal2, this::nearest)).then(runWithRetryOptions(literal3, this::lookedAt)).then(runWithRetryOptionsAndBuildInfo(then, this::failedTests)).then(Commands.literal("verify").then(Commands.argument(BuiltInPackSource.TESTS_ID, ResourceSelectorArgument.resourceSelector(Registries.TEST_INSTANCE)).suggests(SUGGEST_TEST_INSTANCE_IDS).executes(c5 -> {
            return verify(TestFinder.builder().byResourceSelection(c5, ResourceSelectorArgument.getAndLookupSelectedResources(c5, BuiltInPackSource.TESTS_ID)));
        }))).then(Commands.literal("locate").then(Commands.argument(BuiltInPackSource.TESTS_ID, ResourceSelectorArgument.resourceSelector(Registries.TEST_INSTANCE)).suggests(SUGGEST_TEST_INSTANCE_IDS).executes(c6 -> {
            return locate(TestFinder.builder().byResourceSelection(c6, ResourceSelectorArgument.getAndLookupSelectedResources(c6, BuiltInPackSource.TESTS_ID)));
        }))).then(Commands.literal("resetclosest").executes(c7 -> {
            return reset(TestFinder.builder().nearest(c7));
        })).then(Commands.literal("resetthese").executes(c8 -> {
            return reset(TestFinder.builder().allNearby(c8));
        })).then(Commands.literal("resetthat").executes(c9 -> {
            return reset(TestFinder.builder().lookedAt(c9));
        })).then(Commands.literal("clearthat").executes(c10 -> {
            return clear(TestFinder.builder().lookedAt(c10));
        })).then(Commands.literal("clearthese").executes(c11 -> {
            return clear(TestFinder.builder().allNearby(c11));
        })).then(Commands.literal("clearall").executes(c12 -> {
            return clear(TestFinder.builder().radius(c12, 250));
        }).then(Commands.argument("radius", IntegerArgument.integer()).executes(c13 -> {
            return clear(TestFinder.builder().radius(c13, Math.clamp(IntegerArgument.getInteger(c13, "radius"), 0, 1024)));
        }))).then(Commands.literal("stop").executes(commandContext -> {
            return stopTests();
        })).then(Commands.literal("pos").executes(c14 -> {
            return showPos((CommandSourceStack) c14.getSource(), "pos");
        }).then(Commands.argument("var", StringArgument.word()).executes(c15 -> {
            return showPos((CommandSourceStack) c15.getSource(), StringArgument.getString(c15, "var"));
        }))).then(Commands.literal("create").then(Commands.argument("id", IdentifierArgument.id()).executes(c16 -> {
            return createNewStructure((CommandSourceStack) c16.getSource(), IdentifierArgument.getId(c16, "id"), 5, 5, 5);
        }).then(Commands.argument(Display.TAG_WIDTH, IntegerArgument.integer()).executes(c17 -> {
            return createNewStructure((CommandSourceStack) c17.getSource(), IdentifierArgument.getId(c17, "id"), IntegerArgument.getInteger(c17, Display.TAG_WIDTH), IntegerArgument.getInteger(c17, Display.TAG_WIDTH), IntegerArgument.getInteger(c17, Display.TAG_WIDTH));
        }).then(Commands.argument(Display.TAG_HEIGHT, IntegerArgument.integer()).then(Commands.argument("depth", IntegerArgument.integer()).executes(c18 -> {
            return createNewStructure((CommandSourceStack) c18.getSource(), IdentifierArgument.getId(c18, "id"), IntegerArgument.getInteger(c18, Display.TAG_WIDTH), IntegerArgument.getInteger(c18, Display.TAG_HEIGHT), IntegerArgument.getInteger(c18, "depth"));
        }))))));
        if (DevUtil.IS_RUNNING_IN_IDE) {
            testCommand = (LiteralArgumentBuilder) testCommand.then(Commands.literal("export").then(Commands.argument("test", ResourceArgument.resource(Registries.TEST_INSTANCE)).suggests(SUGGEST_TEST_INSTANCE_IDS).executes(c19 -> {
                return exportTestStructure((CommandSourceStack) c19.getSource(), ResourceArgument.getResource(c19, "test", Registries.TEST_INSTANCE));
            }))).then(Commands.literal("exportclosest").executes(c20 -> {
                return export(TestFinder.builder().nearest(c20));
            })).then(Commands.literal("exportthese").executes(c21 -> {
                return export(TestFinder.builder().allNearby(c21));
            })).then(Commands.literal("exportthat").executes(c22 -> {
                return export(TestFinder.builder().lookedAt(c22));
            }));
        }
        dispatcher.register(testCommand);
    }

    private static String displayTestId(final Identifier id) {
        return "minecraft".equals(id.getNamespace()) ? id.getPath() : id.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static CompletableFuture<Suggestions> suggestTestInstanceIds(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        List<Identifier> testIds = ((SuggestionContext) context.getSource()).holderLookups().lookupOrThrow((ResourceKey) Registries.TEST_INSTANCE).listElementIds().map((v0) -> {
            return v0.identifier();
        }).toList();
        SuggestionContext.filterResources(testIds, builder.getRemaining().toLowerCase(Locale.ROOT), id -> {
            return id;
        }, id2 -> {
            builder.suggest(displayTestId(id2));
        });
        return builder.buildFuture();
    }

    private static int resetGameTestInfo(final CommandSourceStack source, final GameTestInfo testInfo) {
        TestInstanceBlockEntity blockEntity = testInfo.getTestInstanceBlockEntity();
        Objects.requireNonNull(source);
        blockEntity.resetTest(this::sendSystemMessage);
        return 1;
    }

    private static Stream<GameTestInfo> toGameTestInfos(final CommandSourceStack source, final RetryOptions retryOptions, final TestPosFinder finder) {
        return finder.findTestPos().map(pos -> {
            return createGameTestInfo(pos, source, retryOptions);
        }).flatMap((v0) -> {
            return v0.stream();
        });
    }

    private static Stream<GameTestInfo> toGameTestInfo(final CommandSourceStack source, final RetryOptions retryOptions, final TestInstanceFinder finder, final int rotationSteps) {
        return finder.findTests().filter(test -> {
            return verifyStructureExists(source, ((GameTestInstance) test.value()).structure());
        }).flatMap(test2 -> {
            ResourceKey<Level> dimension = ((GameTestInstance) test2.value()).info().dimension();
            ServerLevel level = source.getServer().getLevel(dimension);
            if (level == null) {
                source.sendFailure(Component.literal("Could not resolve level for dimension: " + String.valueOf(dimension.identifier())));
                return Stream.empty();
            }
            return Stream.of(new GameTestInfo(test2, StructureUtils.getRotationForRotationSteps(rotationSteps), level, retryOptions));
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Optional<GameTestInfo> createGameTestInfo(final GlobalPos testBlockPos, final CommandSourceStack source, final RetryOptions retryOptions) {
        ServerLevel level = source.getServer().getLevel(testBlockPos.dimension());
        BlockEntity blockEntity = level.getBlockEntity(testBlockPos.pos());
        if (!(blockEntity instanceof TestInstanceBlockEntity)) {
            source.sendFailure(Component.translatable("commands.test.error.test_instance_not_found.position", Integer.valueOf(testBlockPos.pos().getX()), Integer.valueOf(testBlockPos.pos().getY()), Integer.valueOf(testBlockPos.pos().getZ())));
            return Optional.empty();
        }
        TestInstanceBlockEntity blockEntity2 = (TestInstanceBlockEntity) blockEntity;
        Optional<ResourceKey<GameTestInstance>> test = blockEntity2.test();
        HolderGetter lookupOrThrow = source.holderGetters().lookupOrThrow(Registries.TEST_INSTANCE);
        Objects.requireNonNull(lookupOrThrow);
        Optional<U> flatMap = test.flatMap(this::get);
        if (flatMap.isEmpty()) {
            source.sendFailure(Component.translatable("commands.test.error.non_existant_test", blockEntity2.getTestName()));
            return Optional.empty();
        }
        Holder.Reference<GameTestInstance> test2 = (Holder.Reference) flatMap.get();
        GameTestInfo testInfo = new GameTestInfo(test2, blockEntity2.getRotation(), level, retryOptions);
        testInfo.setTestBlockPos(testBlockPos.pos());
        if (!verifyStructureExists(source, testInfo.getStructure())) {
            return Optional.empty();
        }
        return Optional.of(testInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int createNewStructure(final CommandSourceStack source, final Identifier id, final int xSize, final int ySize, final int zSize) throws CommandSyntaxException {
        if (xSize > 48 || ySize > 48 || zSize > 48) {
            throw TOO_LARGE.create(48);
        }
        ServerLevel level = source.getLevel();
        BlockPos testPos = createTestPositionAround(source, level.dimension());
        TestInstanceBlockEntity test = StructureUtils.createNewEmptyTest(id, testPos, new Vec3i(xSize, ySize, zSize), Rotation.NONE, level);
        BlockPos low = test.getStructurePos();
        BlockPos high = low.offset(xSize - 1, 0, zSize - 1);
        BlockPos.betweenClosedStream(low, high).forEach(blockPos -> {
            level.setBlockAndUpdate(blockPos, Blocks.BEDROCK.defaultBlockState());
        });
        source.sendSuccess(() -> {
            return Component.translatable("commands.test.create.success", test.getTestName());
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int showPos(final CommandSourceStack source, final String varName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BlockHitResult pick = (BlockHitResult) player.pick(10.0d, 1.0f, false);
        BlockPos targetPosAbsolute = pick.getBlockPos();
        ServerLevel level = source.getLevel();
        Optional<BlockPos> testBlockPos = StructureUtils.findTestContainingPos(targetPosAbsolute, 15, level);
        if (testBlockPos.isEmpty()) {
            testBlockPos = StructureUtils.findTestContainingPos(targetPosAbsolute, 250, level);
        }
        if (testBlockPos.isEmpty()) {
            throw NO_TEST_CONTAINING.create(Integer.valueOf(targetPosAbsolute.getX()), Integer.valueOf(targetPosAbsolute.getY()), Integer.valueOf(targetPosAbsolute.getZ()));
        }
        BlockEntity blockEntity = level.getBlockEntity(testBlockPos.get());
        if (!(blockEntity instanceof TestInstanceBlockEntity)) {
            throw TEST_INSTANCE_COULD_NOT_BE_FOUND.create();
        }
        TestInstanceBlockEntity testBlockEntity = (TestInstanceBlockEntity) blockEntity;
        BlockPos testOrigin = testBlockEntity.getStructurePos();
        BlockPos targetPosRelative = targetPosAbsolute.subtract((Vec3i) testOrigin);
        String targetPosDescription = targetPosRelative.getX() + ", " + targetPosRelative.getY() + ", " + targetPosRelative.getZ();
        String testName = testBlockEntity.getTestName().getString();
        Component coords = Component.translatable("commands.test.coordinates", Integer.valueOf(targetPosRelative.getX()), Integer.valueOf(targetPosRelative.getY()), Integer.valueOf(targetPosRelative.getZ())).setStyle(Style.EMPTY.withBold(true).withColor(ChatFormatting.GREEN).withHoverEvent(new HoverEvent.ShowText(Component.translatable("commands.test.coordinates.copy"))).withClickEvent(new ClickEvent.CopyToClipboard("final BlockPos " + varName + " = new BlockPos(" + targetPosDescription + ");")));
        source.sendSuccess(() -> {
            return Component.translatable("commands.test.relative_position", testName, coords);
        }, false);
        player.connection.send(new ClientboundGameTestHighlightPosPacket(targetPosAbsolute, targetPosRelative));
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int stopTests() {
        GameTestTicker.SINGLETON.clear();
        return 1;
    }

    public static int trackAndStartRunner(final CommandSourceStack source, final GameTestRunner runner) {
        runner.addListener(new TestBatchSummaryDisplayer(source));
        MultipleTestTracker tracker = new MultipleTestTracker(runner.getTestInfos());
        tracker.addListener(new TestSummaryDisplayer(source, tracker));
        tracker.addFailureListener(testInfo -> {
            FailedTestTracker.rememberFailedTest(testInfo.getTestHolder());
        });
        runner.start();
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int exportTestStructure(final CommandSourceStack source, final Holder<GameTestInstance> test) {
        ServerLevel level = source.getLevel();
        Identifier structure = test.value().structure();
        Objects.requireNonNull(source);
        if (!TestInstanceBlockEntity.export(level, structure, this::sendSystemMessage)) {
            return 0;
        }
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean verifyStructureExists(final CommandSourceStack source, final Identifier structure) {
        if (source.getLevel().getStructureTemplateManager().get(structure).isEmpty()) {
            source.sendFailure(Component.translatable("commands.test.error.structure_not_found", Component.translationArg(structure)));
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static BlockPos createTestPositionAround(final CommandSourceStack source, final ResourceKey<Level> dimension) {
        Info info = playerAndTestInfo(source, dimension);
        return new BlockPos(info.playerPos.getX(), info.surfaceY, info.playerPos.getZ() + 3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/gametest/framework/TestCommand$Info.class */
    public static final class Info extends Record {
        private final ServerPlayer player;
        private final BlockPos playerPos;
        private final BlockPos testPos;
        private final int surfaceY;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.gametest.framework.TestCommand.Info.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.gametest.framework.TestCommand.Info.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.gametest.framework.TestCommand.Info.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.gametest.framework.TestCommand.Info.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.gametest.framework.TestCommand.Info.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.gametest.framework.TestCommand.Info.equals(java.lang.Object):boolean");
        }

        private Info(ServerPlayer player, BlockPos playerPos, BlockPos testPos, int surfaceY) {
            this.player = player;
            this.playerPos = playerPos;
            this.testPos = testPos;
            this.surfaceY = surfaceY;
        }

        public ServerPlayer player() {
            return this.player;
        }

        public BlockPos playerPos() {
            return this.playerPos;
        }

        public BlockPos testPos() {
            return this.testPos;
        }

        public int surfaceY() {
            return this.surfaceY;
        }
    }

    private static Info playerAndTestInfo(final CommandSourceStack source, final ResourceKey<Level> dimension) {
        ServerPlayer serverPlayer = source.getPlayer();
        BlockPos playerPos = BlockPos.containing(serverPlayer == null ? source.getPosition() : serverPlayer.position());
        BlockPos testPos = new BlockPos(playerPos.getX(), 384, playerPos.getZ());
        ServerLevel level = source.getServer().getLevel(dimension);
        level.getChunk(testPos);
        int surfaceY = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, testPos).getY();
        return new Info(source.getPlayer(), playerPos, testPos, surfaceY);
    }

    private static void outputTestCoordinates(final CommandSourceStack source, final Set<ResourceKey<Level>> testDimensions) {
        for (ResourceKey<Level> testDimensionKey : testDimensions) {
            Info testInfo = playerAndTestInfo(source, testDimensionKey);
            Info playerInfo = playerAndTestInfo(source, source.getLevel().dimension());
            if (isPlayerInCurrentTestDimension(playerInfo, testDimensions)) {
                return;
            }
            String testDimension = testDimensionKey.identifier().toString();
            Component testCoordinates = ComponentUtils.wrapInSquareBrackets(Component.translatable("test.run.coordinates", Integer.valueOf(testInfo.playerPos.getX()), Integer.valueOf(testInfo.surfaceY), Integer.valueOf(testInfo.playerPos.getZ()), testDimension.substring(testDimension.indexOf(58) + 1))).withStyle(s -> {
                return s.withColor(ChatFormatting.YELLOW).withClickEvent(new ClickEvent.SuggestCommand("/execute in " + testDimension + " run tp @s " + testInfo.playerPos.getX() + " " + testInfo.surfaceY + " " + testInfo.playerPos.getZ() + " 0 0")).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip")));
            });
            source.sendSuccess(() -> {
                return testCoordinates;
            }, false);
        }
    }

    private static void outputPlayerCoordinates(final CommandSourceStack source, final Set<ResourceKey<Level>> testDimensions) {
        ServerPlayer player;
        Info playerInfo = playerAndTestInfo(source, source.getLevel().dimension());
        if (isPlayerInCurrentTestDimension(playerInfo, testDimensions) || (player = playerInfo.player) == null) {
            return;
        }
        float playerRotation = player.getYRot();
        float playerPitch = player.getXRot();
        ResourceKey<Level> playerDimensionKey = player.level().dimension();
        String playerDimension = playerDimensionKey.identifier().toString();
        Component playerCoordinates = ComponentUtils.wrapInSquareBrackets(Component.translatable("test.player.coordinates", Integer.valueOf(playerInfo.playerPos.getX()), Integer.valueOf(playerInfo.playerPos.getY()), Integer.valueOf(playerInfo.playerPos.getZ()), playerDimension.substring(playerDimension.indexOf(58) + 1))).withStyle(s -> {
            return s.withColor(ChatFormatting.GOLD).withClickEvent(new ClickEvent.SuggestCommand("/execute in " + playerDimension + " run tp @s " + playerInfo.playerPos.getX() + " " + playerInfo.playerPos.getY() + " " + playerInfo.playerPos.getZ() + " " + Mth.floor(playerRotation) + " " + Mth.floor(playerPitch))).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip")));
        });
        source.sendSuccess(() -> {
            return playerCoordinates;
        }, false);
    }

    private static boolean isPlayerInCurrentTestDimension(final Info playerInfo, final Set<ResourceKey<Level>> testDimensions) {
        ServerPlayer player = playerInfo.player;
        if (player == null) {
            return false;
        }
        ResourceKey<Level> playerDimensionKey = player.level().dimension();
        return testDimensions.size() <= 1 && testDimensions.contains(playerDimensionKey) && testDimensions.contains(Level.OVERWORLD);
    }

    /* loaded from: client (1).jar:net/minecraft/gametest/framework/TestCommand$TestSummaryDisplayer.class */
    public static final class TestSummaryDisplayer implements GameTestListener {
        private final CommandSourceStack source;
        private final MultipleTestTracker tracker;
        private final Set<ResourceKey<Level>> dimensions = new ReferenceArraySet();

        public TestSummaryDisplayer(final CommandSourceStack source, final MultipleTestTracker tracker) {
            this.source = source;
            this.tracker = tracker;
        }

        @Override // net.minecraft.gametest.framework.GameTestListener
        public void testStructureLoaded(final GameTestInfo testInfo) {
        }

        @Override // net.minecraft.gametest.framework.GameTestListener
        public void testPassed(final GameTestInfo testInfo, final GameTestRunner runner) {
            this.dimensions.add(testInfo.getTest().dimension());
            showTestSummaryIfAllDone();
        }

        @Override // net.minecraft.gametest.framework.GameTestListener
        public void testFailed(final GameTestInfo testInfo, final GameTestRunner runner) {
            this.dimensions.add(testInfo.getTest().dimension());
            showTestSummaryIfAllDone();
        }

        @Override // net.minecraft.gametest.framework.GameTestListener
        public void testAddedForRerun(final GameTestInfo original, final GameTestInfo copy, final GameTestRunner runner) {
            this.tracker.addTestToTrack(copy);
        }

        private void showTestSummaryIfAllDone() {
            if (this.tracker.isDone()) {
                this.source.sendSuccess(() -> {
                    return Component.translatable("commands.test.summary", Integer.valueOf(this.tracker.getTotalCount())).withStyle(ChatFormatting.WHITE);
                }, true);
                if (this.tracker.hasFailedRequired()) {
                    this.source.sendFailure(Component.translatable("commands.test.summary.failed", Integer.valueOf(this.tracker.getFailedRequiredCount())));
                } else {
                    this.source.sendSuccess(() -> {
                        return Component.translatable("commands.test.summary.all_required_passed").withStyle(ChatFormatting.GREEN);
                    }, true);
                }
                if (this.tracker.hasFailedOptional()) {
                    this.source.sendSystemMessage(Component.translatable("commands.test.summary.optional_failed", Integer.valueOf(this.tracker.getFailedOptionalCount())));
                }
                TestCommand.outputPlayerCoordinates(this.source, this.dimensions);
                TestCommand.outputTestCoordinates(this.source, this.dimensions);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/gametest/framework/TestCommand$TestBatchSummaryDisplayer.class */
    public static final class TestBatchSummaryDisplayer extends Record implements GameTestBatchListener {
        private final CommandSourceStack source;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.gametest.framework.TestCommand.TestBatchSummaryDisplayer.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.gametest.framework.TestCommand.TestBatchSummaryDisplayer.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.gametest.framework.TestCommand.TestBatchSummaryDisplayer.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.gametest.framework.TestCommand.TestBatchSummaryDisplayer.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.gametest.framework.TestCommand.TestBatchSummaryDisplayer.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.gametest.framework.TestCommand.TestBatchSummaryDisplayer.equals(java.lang.Object):boolean");
        }

        private TestBatchSummaryDisplayer(CommandSourceStack source) {
            this.source = source;
        }

        public CommandSourceStack source() {
            return this.source;
        }

        @Override // net.minecraft.gametest.framework.GameTestBatchListener
        public void testBatchStarting(final GameTestBatch batch) {
            this.source.sendSuccess(() -> {
                return Component.translatable("commands.test.batch.starting", batch.environment().getRegisteredName(), Integer.valueOf(batch.index()));
            }, true);
        }

        @Override // net.minecraft.gametest.framework.GameTestBatchListener
        public void testBatchFinished(final GameTestBatch batch) {
        }
    }
}
