package net.minecraft.server.commands.data;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.ContextFloatProviderArgument;
import net.minecraft.commands.arguments.ContextIntProviderArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.NbtTagArgument;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.gametest.framework.GameTestDimensions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.ArgProvider;
import net.minecraft.server.commands.LootContextSources;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

/* loaded from: client (1).jar:net/minecraft/server/commands/data/DataCommands.class */
public class DataCommands {
    private static final SimpleCommandExceptionType ERROR_MERGE_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.data.merge.failed"));
    private static final DynamicCommandExceptionType ERROR_GET_NOT_NUMBER = new DynamicCommandExceptionType(path -> {
        return Component.translatableEscape("commands.data.get.invalid", path);
    });
    private static final DynamicCommandExceptionType ERROR_GET_NON_EXISTENT = new DynamicCommandExceptionType(path -> {
        return Component.translatableEscape("commands.data.get.unknown", path);
    });
    private static final SimpleCommandExceptionType ERROR_MULTIPLE_TAGS = new SimpleCommandExceptionType(Component.translatable("commands.data.get.multiple"));
    private static final DynamicCommandExceptionType ERROR_EXPECTED_OBJECT = new DynamicCommandExceptionType(node -> {
        return Component.translatableEscape("commands.data.modify.expected_object", node);
    });
    private static final DynamicCommandExceptionType ERROR_EXPECTED_VALUE = new DynamicCommandExceptionType(node -> {
        return Component.translatableEscape("commands.data.modify.expected_value", node);
    });
    private static final Dynamic2CommandExceptionType ERROR_INVALID_SUBSTRING = new Dynamic2CommandExceptionType(start, end -> {
        return Component.translatableEscape("commands.data.modify.invalid_substring", start, end);
    });
    public static final List<ArgProvider.Factory<DataAccessor>> ALL_PROVIDERS = List.of(EntityDataAccessor.PROVIDER, BlockDataAccessor.PROVIDER, StorageDataAccessor.PROVIDER);
    public static final List<ArgProvider<DataAccessor>> TARGET_PROVIDERS = ArgProvider.buildList(JigsawBlockEntity.TARGET, ALL_PROVIDERS);
    public static final List<ArgProvider<DataAccessor>> SOURCE_PROVIDERS = ArgProvider.buildList("source", ALL_PROVIDERS);

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/data/DataCommands$DataManipulator.class */
    public interface DataManipulator {
        int modify(CommandContext<CommandSourceStack> context, CompoundTag targetData, NbtPathArgument.NbtPath targetPath, List<Tag> source) throws CommandSyntaxException;
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/data/DataCommands$DataManipulatorDecorator.class */
    public interface DataManipulatorDecorator {
        ArgumentBuilder<CommandSourceStack, ?> create(DataManipulator manipulator);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/data/DataCommands$StringProcessor.class */
    public interface StringProcessor {
        String process(String string) throws CommandSyntaxException;
    }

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
    /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.server.commands.data.DataCommands.getAsText(net.minecraft.nbt.Tag):java.lang.String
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
    private static java.lang.String getAsText(net.minecraft.nbt.Tag r5) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        /*
            r0 = r5
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r6 = r0
            r0 = 0
            r7 = r0
            r0 = r6
            r1 = r7
            // decode failed: Can't encode constant CLASS as encoded value
            r6 = r1
            r1 = -1
            r2 = r7
            r3 = 0
            r2 = r2[r3]
            r3 = r6
            net.minecraft.nbt.StringTag r3 = (net.minecraft.nbt.StringTag) r3
            r8 = r3
            r3 = r8
            java.lang.String r3 = r3.value()
            r10 = r3
            r3 = r10
            r9 = r3
            r3 = r9
            goto L54
            r4 = r6
            net.minecraft.nbt.PrimitiveTag r4 = (net.minecraft.nbt.PrimitiveTag) r4
            r10 = r4
            r4 = r10
            java.lang.String r4 = r4.toString()
            goto L54
            com.mojang.brigadier.exceptions.DynamicCommandExceptionType r5 = net.minecraft.server.commands.data.DataCommands.ERROR_EXPECTED_VALUE
            r6 = r5
            com.mojang.brigadier.exceptions.CommandSyntaxException r5 = r5.create(r6)
            throw r5
            return r3
            r6 = r2
            java.lang.MatchException r2 = new java.lang.MatchException
            r4 = move-exception
            r5 = r6
            java.lang.String r5 = r5.toString()
            r6 = r6
            r4.<init>(r5, r6)
            throw r3
            r0 = 0
            r-1 = r-1[r0]
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.commands.data.DataCommands.getAsText(net.minecraft.nbt.Tag):java.lang.String");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0015: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x0015: INVOKE_CUSTOM, method: net.minecraft.server.commands.data.DataCommands.getData(net.minecraft.commands.CommandSourceStack, net.minecraft.server.commands.data.DataAccessor, net.minecraft.commands.arguments.NbtPathArgument$NbtPath):int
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
    /* JADX INFO: Access modifiers changed from: private */
    public static int getData(net.minecraft.commands.CommandSourceStack r5, net.minecraft.server.commands.data.DataAccessor r6, net.minecraft.commands.arguments.NbtPathArgument.NbtPath r7) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        /*
            r0 = r7
            r1 = r6
            net.minecraft.nbt.Tag r0 = getSingleTag(r0, r1)
            r8 = r0
            r0 = r8
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r10 = r0
            r0 = 0
            r11 = r0
            r0 = r10
            r1 = r11
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r5
            r3 = 1
            r4 = r7
            r6 = r4
            r1[r2] = r3
            int r-1 = r-1 + r0
            int r-2 = r-2 >> r-1
            java.lang.MatchException r-1 = new java.lang.MatchException
            r0 = r-1
            r1 = 0
            r2 = 0
            r0.<init>(r1, r2)
            throw r-1
            r0 = r10
            net.minecraft.nbt.NumericTag r0 = (net.minecraft.nbt.NumericTag) r0
            r12 = r0
            r0 = r12
            double r0 = r0.doubleValue()
            int r0 = net.minecraft.util.Mth.floor(r0)
            goto La2
            r1 = r10
            net.minecraft.nbt.CollectionTag r1 = (net.minecraft.nbt.CollectionTag) r1
            r13 = r1
            r1 = r13
            int r1 = r1.size()
            goto La2
            r2 = r10
            net.minecraft.nbt.CompoundTag r2 = (net.minecraft.nbt.CompoundTag) r2
            r14 = r2
            r2 = r14
            int r2 = r2.size()
            goto La2
            r3 = r10
            net.minecraft.nbt.StringTag r3 = (net.minecraft.nbt.StringTag) r3
            r15 = r3
            r3 = r15
            java.lang.String r3 = r3.value()
            r17 = r3
            r3 = r17
            r16 = r3
            r3 = r16
            int r3 = r3.length()
            goto La2
            r4 = r10
            net.minecraft.nbt.EndTag r4 = (net.minecraft.nbt.EndTag) r4
            r17 = r4
            com.mojang.brigadier.exceptions.DynamicCommandExceptionType r4 = net.minecraft.server.commands.data.DataCommands.ERROR_GET_NON_EXISTENT
            r5 = r7
            java.lang.String r5 = r5.toString()
            com.mojang.brigadier.exceptions.CommandSyntaxException r4 = r4.create(r5)
            throw r4
            r9 = r0
            r0 = r5
            r1 = r6
            r2 = r8
            int r1 = () -> { // java.util.function.Supplier.get():java.lang.Object
                return lambda$getData$0(r1, r2);
            }
            r2 = 0
            r0.sendSuccess(r1, r2)
            r0 = r9
            return r0
            r10 = r-1
            java.lang.MatchException r-1 = new java.lang.MatchException
            r0 = r-1
            r1 = r10
            java.lang.String r1 = r1.toString()
            r2 = r10
            r0.<init>(r1, r2)
            throw r-1
            r0 = 0
            long r-1 = r-1 ^ r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.commands.data.DataCommands.getData(net.minecraft.commands.CommandSourceStack, net.minecraft.server.commands.data.DataAccessor, net.minecraft.commands.arguments.NbtPathArgument$NbtPath):int");
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("data").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
        for (ArgProvider<DataAccessor> targetProvider : TARGET_PROVIDERS) {
            root.then(targetProvider.wrap(Commands.literal("merge"), p -> {
                return p.then(Commands.argument("nbt", CompoundTagArgument.compoundTag()).executes(c -> {
                    return mergeData((CommandSourceStack) c.getSource(), (DataAccessor) targetProvider.access(c), CompoundTagArgument.getCompoundTag(c, "nbt"));
                }));
            })).then(targetProvider.wrap(Commands.literal("get"), p2 -> {
                return p2.executes(c -> {
                    return getData((CommandSourceStack) c.getSource(), (DataAccessor) targetProvider.access(c));
                }).then(Commands.argument("path", NbtPathArgument.nbtPath()).executes(c2 -> {
                    return getData((CommandSourceStack) c2.getSource(), (DataAccessor) targetProvider.access(c2), NbtPathArgument.getPath(c2, "path"));
                }).then(Commands.argument("scale", DoubleArgument.doubleArg()).executes(c3 -> {
                    return getNumeric((CommandSourceStack) c3.getSource(), (DataAccessor) targetProvider.access(c3), NbtPathArgument.getPath(c3, "path"), DoubleArgument.getDouble(c3, "scale"));
                })));
            })).then(targetProvider.wrap(Commands.literal("remove"), p3 -> {
                return p3.then(Commands.argument("path", NbtPathArgument.nbtPath()).executes(c -> {
                    return removeData((CommandSourceStack) c.getSource(), (DataAccessor) targetProvider.access(c), NbtPathArgument.getPath(c, "path"));
                }));
            })).then(decorateModification(parent, rest -> {
                parent.then(Commands.literal("insert").then(Commands.argument("index", IntegerArgument.integer()).then(rest.create(context, target, targetPath, source -> {
                    return targetPath.insert(IntegerArgument.getInteger(context, "index"), target, source);
                })))).then(Commands.literal("prepend").then(rest.create(context2, target2, targetPath2, source2 -> {
                    return targetPath2.insert(0, target2, source2);
                }))).then(Commands.literal("append").then(rest.create(context3, target3, targetPath3, source3 -> {
                    return targetPath3.insert(-1, target3, source3);
                }))).then(Commands.literal("set").then(rest.create(context4, target4, targetPath4, source4 -> {
                    return targetPath4.set(target4, (Tag) Iterables.getLast(source4));
                }))).then(Commands.literal("merge").then(rest.create(context5, target5, targetPath5, source5 -> {
                    CompoundTag combinedSources = new CompoundTag();
                    Iterator i$ = source5.iterator();
                    while (i$.hasNext()) {
                        Tag sourceTag = (Tag) i$.next();
                        if (NbtPathArgument.NbtPath.isTooDeep(sourceTag, 0)) {
                            throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
                        }
                        if (sourceTag instanceof CompoundTag) {
                            CompoundTag tag = (CompoundTag) sourceTag;
                            combinedSources.merge(tag);
                        } else {
                            throw ERROR_EXPECTED_OBJECT.create(sourceTag);
                        }
                    }
                    Collection<Tag> targets = targetPath5.getOrCreate(target5, CompoundTag::new);
                    int changedCount = 0;
                    for (Tag targetTag : targets) {
                        if (!(targetTag instanceof CompoundTag)) {
                            throw ERROR_EXPECTED_OBJECT.create(targetTag);
                        }
                        CompoundTag targetObject = (CompoundTag) targetTag;
                        CompoundTag originalTarget = targetObject.copy();
                        targetObject.merge(combinedSources);
                        changedCount += originalTarget.equals(targetObject) ? 0 : 1;
                    }
                    return changedCount;
                })));
            }));
        }
        dispatcher.register(root);
    }

    private static List<Tag> stringifyTagList(final List<Tag> source, final StringProcessor stringProcessor) throws CommandSyntaxException {
        List<Tag> result = new ArrayList<>(source.size());
        for (Tag tag : source) {
            String text = getAsText(tag);
            result.add(StringTag.valueOf(stringProcessor.process(text)));
        }
        return result;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> decorateModification(final BiConsumer<ArgumentBuilder<CommandSourceStack, ?>, DataManipulatorDecorator> nodeSupplier) {
        ArgumentBuilder<CommandSourceStack, ?> literal = Commands.literal("modify");
        for (ArgProvider<DataAccessor> targetProvider : TARGET_PROVIDERS) {
            targetProvider.wrap(literal, t -> {
                RequiredArgumentBuilder argument = Commands.argument("targetPath", NbtPathArgument.nbtPath());
                for (ArgProvider<DataAccessor> sourceProvider : SOURCE_PROVIDERS) {
                    nodeSupplier.accept(argument, manipulator -> {
                        return sourceProvider.wrap(Commands.literal("from"), s -> {
                            return s.executes(c -> {
                                return manipulateData(c, targetProvider, manipulator, getSingletonSource(c, sourceProvider));
                            }).then(Commands.argument("sourcePath", NbtPathArgument.nbtPath()).executes(c2 -> {
                                return manipulateData(c2, targetProvider, manipulator, resolveSourcePath(c2, sourceProvider));
                            }));
                        });
                    });
                    nodeSupplier.accept(argument, manipulator2 -> {
                        return sourceProvider.wrap(Commands.literal("string"), s -> {
                            return s.executes(c -> {
                                return manipulateData(c, targetProvider, manipulator2, stringifyTagList(getSingletonSource(c, sourceProvider), str -> {
                                    return str;
                                }));
                            }).then(Commands.argument("sourcePath", NbtPathArgument.nbtPath()).executes(c2 -> {
                                return manipulateData(c2, targetProvider, manipulator2, stringifyTagList(resolveSourcePath(c2, sourceProvider), str -> {
                                    return str;
                                }));
                            }).then(Commands.argument("start", IntegerArgument.integer()).executes(c3 -> {
                                return manipulateData(c3, targetProvider, manipulator2, stringifyTagList(resolveSourcePath(c3, sourceProvider), str -> {
                                    return substring(str, IntegerArgument.getInteger(c3, "start"));
                                }));
                            }).then(Commands.argument(GameTestDimensions.END, IntegerArgument.integer()).executes(c4 -> {
                                return manipulateData(c4, targetProvider, manipulator2, stringifyTagList(resolveSourcePath(c4, sourceProvider), str -> {
                                    return substring(str, IntegerArgument.getInteger(c4, "start"), IntegerArgument.getInteger(c4, GameTestDimensions.END));
                                }));
                            }))));
                        });
                    });
                }
                nodeSupplier.accept(argument, manipulator3 -> {
                    return LootContextSources.addContextSources(Commands.literal("compute"), contextDecorator, contextKeySet, output -> {
                        output.accept(Commands.literal("float").then(Commands.argument("provider", ContextFloatProviderArgument.floatProvider(contextKeySet)).executes(c -> {
                            LootContext lootContext = contextDecorator.createContext(c);
                            ValidationWrapper<ContextFloatProvider> provider = ContextFloatProviderArgument.getFloatProvider(c, "provider");
                            float value = provider.validateAndGet(contextKeySet).value().getFloat(lootContext);
                            return manipulateData(c, targetProvider, manipulator3, List.of(FloatTag.valueOf(value)));
                        })));
                        output.accept(Commands.literal("integer").then(Commands.argument("provider", ContextIntProviderArgument.intProvider(contextKeySet)).executes(c2 -> {
                            LootContext lootContext = contextDecorator.createContext(c2);
                            ValidationWrapper<ContextIntProvider> provider = ContextIntProviderArgument.getIntProvider(c2, "provider");
                            int value = provider.validateAndGet(contextKeySet).value().getInt(lootContext);
                            return manipulateData(c2, targetProvider, manipulator3, List.of(IntTag.valueOf(value)));
                        })));
                    });
                });
                nodeSupplier.accept(argument, manipulator4 -> {
                    return Commands.literal("value").then(Commands.argument("value", NbtTagArgument.nbtTag()).executes(c -> {
                        List<Tag> source = Collections.singletonList(NbtTagArgument.getNbtTag(c, "value"));
                        return manipulateData(c, targetProvider, manipulator4, source);
                    }));
                });
                return t.then(argument);
            });
        }
        return literal;
    }

    private static String validatedSubstring(final String input, final int start, final int end) throws CommandSyntaxException {
        if (start < 0 || end > input.length() || start > end) {
            throw ERROR_INVALID_SUBSTRING.create(Integer.valueOf(start), Integer.valueOf(end));
        }
        return input.substring(start, end);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String substring(final String input, final int start, final int end) throws CommandSyntaxException {
        int length = input.length();
        int absoluteStart = getOffset(start, length);
        int absoluteEnd = getOffset(end, length);
        return validatedSubstring(input, absoluteStart, absoluteEnd);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String substring(final String input, final int start) throws CommandSyntaxException {
        int length = input.length();
        return validatedSubstring(input, getOffset(start, length), length);
    }

    private static int getOffset(final int index, final int length) {
        return index >= 0 ? index : length + index;
    }

    private static List<Tag> getSingletonSource(final CommandContext<CommandSourceStack> context, final ArgProvider<DataAccessor> sourceProvider) throws CommandSyntaxException {
        DataAccessor source = sourceProvider.access(context);
        return Collections.singletonList(source.getData());
    }

    private static List<Tag> resolveSourcePath(final CommandContext<CommandSourceStack> context, final ArgProvider<DataAccessor> sourceProvider) throws CommandSyntaxException {
        DataAccessor source = sourceProvider.access(context);
        NbtPathArgument.NbtPath sourcePath = NbtPathArgument.getPath(context, "sourcePath");
        return sourcePath.get(source.getData());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int manipulateData(final CommandContext<CommandSourceStack> context, final ArgProvider<DataAccessor> targetProvider, final DataManipulator manipulator, final List<Tag> source) throws CommandSyntaxException {
        DataAccessor target = targetProvider.access(context);
        NbtPathArgument.NbtPath targetPath = NbtPathArgument.getPath(context, "targetPath");
        CompoundTag targetData = target.getData();
        int result = manipulator.modify(context, targetData, targetPath, source);
        if (result == 0) {
            throw ERROR_MERGE_UNCHANGED.create();
        }
        target.setData(targetData);
        ((CommandSourceStack) context.getSource()).sendSuccess(() -> {
            return target.getModifiedSuccess();
        }, true);
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removeData(final CommandSourceStack source, final DataAccessor accessor, final NbtPathArgument.NbtPath path) throws CommandSyntaxException {
        CompoundTag result = accessor.getData();
        int count = path.remove(result);
        if (count == 0) {
            throw ERROR_MERGE_UNCHANGED.create();
        }
        accessor.setData(result);
        source.sendSuccess(() -> {
            return accessor.getModifiedSuccess();
        }, true);
        return count;
    }

    public static Tag getSingleTag(final NbtPathArgument.NbtPath path, final DataAccessor accessor) throws CommandSyntaxException {
        Collection<Tag> tags = path.get(accessor.getData());
        Iterator<Tag> iterator = tags.iterator();
        Tag result = iterator.next();
        if (iterator.hasNext()) {
            throw ERROR_MULTIPLE_TAGS.create();
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getNumeric(final CommandSourceStack source, final DataAccessor accessor, final NbtPathArgument.NbtPath path, final double scale) throws CommandSyntaxException {
        Tag tag = getSingleTag(path, accessor);
        if (!(tag instanceof NumericTag)) {
            throw ERROR_GET_NOT_NUMBER.create(path.toString());
        }
        NumericTag numericTag = (NumericTag) tag;
        int result = Mth.floor(numericTag.doubleValue() * scale);
        source.sendSuccess(() -> {
            return accessor.getPrintSuccess(path, scale, result);
        }, false);
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getData(final CommandSourceStack source, final DataAccessor accessor) throws CommandSyntaxException {
        CompoundTag data = accessor.getData();
        source.sendSuccess(() -> {
            return accessor.getPrintSuccess(data);
        }, false);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int mergeData(final CommandSourceStack source, final DataAccessor accessor, final CompoundTag nbt) throws CommandSyntaxException {
        CompoundTag old = accessor.getData();
        if (NbtPathArgument.NbtPath.isTooDeep(nbt, 0)) {
            throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
        }
        CompoundTag result = old.copy().merge(nbt);
        if (old.equals(result)) {
            throw ERROR_MERGE_UNCHANGED.create();
        }
        accessor.setData(result);
        source.sendSuccess(() -> {
            return accessor.getModifiedSuccess();
        }, true);
        return 1;
    }
}
