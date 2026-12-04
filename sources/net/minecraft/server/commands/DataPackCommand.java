package net.minecraft.server.commands;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.util.FileUtil;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/commands/DataPackCommand.class */
public class DataPackCommand {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_PACK = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.datapack.unknown", id);
    });
    private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_ENABLED = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.datapack.enable.failed", id);
    });
    private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_DISABLED = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.datapack.disable.failed", id);
    });
    private static final DynamicCommandExceptionType ERROR_CANNOT_DISABLE_FEATURE = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.datapack.disable.failed.feature", id);
    });
    private static final Dynamic2CommandExceptionType ERROR_PACK_FEATURES_NOT_ENABLED = new Dynamic2CommandExceptionType(id, flags -> {
        return Component.translatableEscape("commands.datapack.enable.failed.no_flags", id, flags);
    });
    private static final DynamicCommandExceptionType ERROR_PACK_INVALID_NAME = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.datapack.create.invalid_name", id);
    });
    private static final DynamicCommandExceptionType ERROR_PACK_INVALID_FULL_NAME = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.datapack.create.invalid_full_name", id);
    });
    private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_EXISTS = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.datapack.create.already_exists", id);
    });
    private static final Dynamic2CommandExceptionType ERROR_PACK_METADATA_ENCODE_FAILURE = new Dynamic2CommandExceptionType(id, error -> {
        return Component.translatableEscape("commands.datapack.create.metadata_encode_failure", id, error);
    });
    private static final DynamicCommandExceptionType ERROR_PACK_IO_FAILURE = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.datapack.create.io_failure", id);
    });
    private static final SuggestionProvider<CommandSourceStack> SELECTED_PACKS = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggest((Stream<String>) server.getPackRepository().getSelectedIds().stream().map(StringArgumentType::escapeIfRequired), builder);
    });
    private static final SuggestionProvider<CommandSourceStack> UNSELECTED_PACKS = SuggestionProviders.serverOnly(server, context, builder -> {
        PackRepository packRepository = server.getPackRepository();
        Collection<String> selectedIds = packRepository.getSelectedIds();
        FeatureFlagSet enabledFeatures = ((SuggestionContext) context.getSource()).enabledFeatures();
        return SuggestionContext.suggest(packRepository.getAvailablePacks().stream().filter(pack -> {
            return pack.getRequestedFeatures().isSubsetOf(enabledFeatures);
        }).map((v0) -> {
            return v0.getId();
        }).filter(id -> {
            return !selectedIds.contains(id);
        }).map(StringArgumentType::escapeIfRequired), builder);
    });

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/DataPackCommand$Inserter.class */
    public interface Inserter {
        void apply(final List<Pack> selected, final Pack pack) throws CommandSyntaxException;
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("datapack").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("enable").then(Commands.argument(JigsawBlockEntity.NAME, StringArgument.string()).suggests(UNSELECTED_PACKS).executes(c -> {
            return enablePack((CommandSourceStack) c.getSource(), getPack(c, JigsawBlockEntity.NAME, true), l, p -> {
                p.getDefaultPosition().insert(l, p, (v0) -> {
                    return v0.selectionConfig();
                }, false);
            });
        }).then(Commands.literal("after").then(Commands.argument("existing", StringArgument.string()).suggests(SELECTED_PACKS).executes(c2 -> {
            return enablePack((CommandSourceStack) c2.getSource(), getPack(c2, JigsawBlockEntity.NAME, true), l, p -> {
                l.add(l.indexOf(getPack(c2, "existing", false)) + 1, p);
            });
        }))).then(Commands.literal("before").then(Commands.argument("existing", StringArgument.string()).suggests(SELECTED_PACKS).executes(c3 -> {
            return enablePack((CommandSourceStack) c3.getSource(), getPack(c3, JigsawBlockEntity.NAME, true), l, p -> {
                l.add(l.indexOf(getPack(c3, "existing", false)), p);
            });
        }))).then(Commands.literal("last").executes(c4 -> {
            return enablePack((CommandSourceStack) c4.getSource(), getPack(c4, JigsawBlockEntity.NAME, true), (v0, v1) -> {
                v0.add(v1);
            });
        })).then(Commands.literal("first").executes(c5 -> {
            return enablePack((CommandSourceStack) c5.getSource(), getPack(c5, JigsawBlockEntity.NAME, true), l, p -> {
                l.add(0, p);
            });
        })))).then(Commands.literal("disable").then(Commands.argument(JigsawBlockEntity.NAME, StringArgument.string()).suggests(SELECTED_PACKS).executes(c6 -> {
            return disablePack((CommandSourceStack) c6.getSource(), getPack(c6, JigsawBlockEntity.NAME, false));
        }))).then(Commands.literal("list").executes(c7 -> {
            return listPacks((CommandSourceStack) c7.getSource());
        }).then(Commands.literal("available").executes(c8 -> {
            return listAvailablePacks((CommandSourceStack) c8.getSource());
        })).then(Commands.literal("enabled").executes(c9 -> {
            return listEnabledPacks((CommandSourceStack) c9.getSource());
        }))).then(Commands.literal("create").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS)).then(Commands.argument("id", StringArgument.string()).then(Commands.argument("description", ComponentArgument.textComponent()).executes(c10 -> {
            return createPack((CommandSourceStack) c10.getSource(), StringArgument.getString(c10, "id"), ComponentArgument.getResolvedComponent(c10, "description"));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int createPack(final CommandSourceStack source, final String id, final Component description) throws CommandSyntaxException {
        Path datapackDir = source.getServer().getWorldPath(LevelResource.DATAPACK_DIR);
        if (!FileUtil.isValidPathSegment(id)) {
            throw ERROR_PACK_INVALID_NAME.create(id);
        }
        if (!FileUtil.isPathPartPortable(id)) {
            throw ERROR_PACK_INVALID_FULL_NAME.create(id);
        }
        Path packDir = datapackDir.resolve(id);
        if (Files.exists(packDir, new LinkOption[0])) {
            throw ERROR_PACK_ALREADY_EXISTS.create(id);
        }
        PackMetadataSection packMetadataSection = new PackMetadataSection(description, SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).minorRange());
        DataResult<JsonElement> encodedMeta = PackMetadataSection.SERVER_TYPE.codec().encodeStart(JsonOps.INSTANCE, packMetadataSection);
        Optional<DataResult.Error<JsonElement>> error = encodedMeta.error();
        if (error.isPresent()) {
            throw ERROR_PACK_METADATA_ENCODE_FAILURE.create(id, error.get().message());
        }
        JsonObject topMcmeta = new JsonObject();
        topMcmeta.add(PackMetadataSection.SERVER_TYPE.name(), (JsonElement) encodedMeta.getOrThrow());
        try {
            Files.createDirectory(packDir, new FileAttribute[0]);
            Files.createDirectory(packDir.resolve(PackType.SERVER_DATA.getDirectory()), new FileAttribute[0]);
            BufferedWriter mcmetaFile = Files.newBufferedWriter(packDir.resolve(PackResources.PACK_META), StandardCharsets.UTF_8, new OpenOption[0]);
            JsonWriter jsonWriter = new JsonWriter(mcmetaFile);
            try {
                jsonWriter.setSerializeNulls(false);
                jsonWriter.setIndent("  ");
                GsonHelper.writeValue(jsonWriter, topMcmeta, null);
                jsonWriter.close();
                if (mcmetaFile != null) {
                    mcmetaFile.close();
                }
                source.sendSuccess(() -> {
                    return Component.translatable("commands.datapack.create.success", id);
                }, true);
                return 1;
            } catch (Throwable th) {
                try {
                    jsonWriter.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to create pack at {}", datapackDir.toAbsolutePath(), e);
            throw ERROR_PACK_IO_FAILURE.create(id);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int enablePack(final CommandSourceStack source, final Pack unopened, final Inserter inserter) throws CommandSyntaxException {
        PackRepository packRepository = source.getServer().getPackRepository();
        List<Pack> selected = new ArrayList<>(packRepository.getSelectedPacks());
        inserter.apply(selected, unopened);
        source.sendSuccess(() -> {
            return Component.translatable("commands.datapack.modify.enable", unopened.getChatLink(true));
        }, true);
        ReloadCommand.reloadPacks((Collection) selected.stream().map((v0) -> {
            return v0.getId();
        }).collect(Collectors.toList()), source);
        return selected.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int disablePack(final CommandSourceStack source, final Pack unopened) {
        PackRepository packRepository = source.getServer().getPackRepository();
        List<Pack> selected = new ArrayList<>(packRepository.getSelectedPacks());
        selected.remove(unopened);
        source.sendSuccess(() -> {
            return Component.translatable("commands.datapack.modify.disable", unopened.getChatLink(true));
        }, true);
        ReloadCommand.reloadPacks((Collection) selected.stream().map((v0) -> {
            return v0.getId();
        }).collect(Collectors.toList()), source);
        return selected.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listPacks(final CommandSourceStack source) {
        return listEnabledPacks(source) + listAvailablePacks(source);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listAvailablePacks(final CommandSourceStack source) {
        PackRepository repository = source.getServer().getPackRepository();
        repository.reload();
        Collection<Pack> selectedPacks = repository.getSelectedPacks();
        Collection<Pack> availablePacks = repository.getAvailablePacks();
        FeatureFlagSet enabledFeatures = source.enabledFeatures();
        List<Pack> unselectedPacks = availablePacks.stream().filter(p -> {
            return !selectedPacks.contains(p) && p.getRequestedFeatures().isSubsetOf(enabledFeatures);
        }).toList();
        if (unselectedPacks.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.datapack.list.available.none");
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.datapack.list.available.success", Integer.valueOf(unselectedPacks.size()), ComponentUtils.formatList(unselectedPacks, p2 -> {
                    return p2.getChatLink(false);
                }));
            }, false);
        }
        return unselectedPacks.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listEnabledPacks(final CommandSourceStack source) {
        PackRepository repository = source.getServer().getPackRepository();
        repository.reload();
        Collection<? extends Pack> selectedPacks = repository.getSelectedPacks();
        if (selectedPacks.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.datapack.list.enabled.none");
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.datapack.list.enabled.success", Integer.valueOf(selectedPacks.size()), ComponentUtils.formatList(selectedPacks, p -> {
                    return p.getChatLink(true);
                }));
            }, false);
        }
        return selectedPacks.size();
    }

    private static Pack getPack(final CommandContext<CommandSourceStack> context, final String name, final boolean enabling) throws CommandSyntaxException {
        String id = StringArgument.getString(context, name);
        PackRepository repository = ((CommandSourceStack) context.getSource()).getServer().getPackRepository();
        Pack pack = repository.getPack(id);
        if (pack == null) {
            throw ERROR_UNKNOWN_PACK.create(id);
        }
        boolean enabled = repository.getSelectedPacks().contains(pack);
        if (enabling && enabled) {
            throw ERROR_PACK_ALREADY_ENABLED.create(id);
        }
        if (!enabling && !enabled) {
            throw ERROR_PACK_ALREADY_DISABLED.create(id);
        }
        FeatureFlagSet availableFeatures = ((CommandSourceStack) context.getSource()).enabledFeatures();
        FeatureFlagSet requestedFeatures = pack.getRequestedFeatures();
        if (!enabling && !requestedFeatures.isEmpty() && pack.getPackSource() == PackSource.FEATURE) {
            throw ERROR_CANNOT_DISABLE_FEATURE.create(id);
        }
        if (!requestedFeatures.isSubsetOf(availableFeatures)) {
            throw ERROR_PACK_FEATURES_NOT_ENABLED.create(id, FeatureFlags.printMissingFlags(availableFeatures, requestedFeatures));
        }
        return pack;
    }
}
