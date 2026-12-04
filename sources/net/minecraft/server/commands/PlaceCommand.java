package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Optional;
import net.minecraft.IdentifierException;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.FeatureArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.TemplateMirrorArgument;
import net.minecraft.commands.arguments.TemplateRotationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/* loaded from: client (1).jar:net/minecraft/server/commands/PlaceCommand.class */
public class PlaceCommand {
    private static final SimpleCommandExceptionType ERROR_FEATURE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.feature.failed"));
    private static final SimpleCommandExceptionType ERROR_JIGSAW_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.jigsaw.failed"));
    private static final SimpleCommandExceptionType ERROR_STRUCTURE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.structure.failed"));
    private static final DynamicCommandExceptionType ERROR_TEMPLATE_INVALID = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("commands.place.template.invalid", value);
    });
    private static final SimpleCommandExceptionType ERROR_TEMPLATE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.template.failed"));
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_TEMPLATES = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggestResource(server.getStructureTemplateManager().listTemplates(), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("place").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("feature").then(Commands.argument("feature", FeatureArgument.feature()).executes(c -> {
            return placeFeature((CommandSourceStack) c.getSource(), FeatureArgument.getFeature(c, "feature"), BlockPos.containing(((CommandSourceStack) c.getSource()).getPosition()));
        }).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c2 -> {
            return placeFeature((CommandSourceStack) c2.getSource(), FeatureArgument.getFeature(c2, "feature"), BlockPosArgument.getLoadedBlockPos(c2, "pos"));
        })))).then(Commands.literal("jigsaw").then(Commands.argument(JigsawBlockEntity.POOL, ResourceArgument.resource(Registries.TEMPLATE_POOL)).then(Commands.argument(JigsawBlockEntity.TARGET, IdentifierArgument.id()).then(Commands.argument("max_depth", IntegerArgument.integer(1, 20)).executes(c3 -> {
            return placeJigsaw((CommandSourceStack) c3.getSource(), ResourceArgument.getStructureTemplatePool(c3, JigsawBlockEntity.POOL), IdentifierArgument.getId(c3, JigsawBlockEntity.TARGET), IntegerArgument.getInteger(c3, "max_depth"), BlockPos.containing(((CommandSourceStack) c3.getSource()).getPosition()));
        }).then(Commands.argument("position", BlockPosArgument.blockPos()).executes(c4 -> {
            return placeJigsaw((CommandSourceStack) c4.getSource(), ResourceArgument.getStructureTemplatePool(c4, JigsawBlockEntity.POOL), IdentifierArgument.getId(c4, JigsawBlockEntity.TARGET), IntegerArgument.getInteger(c4, "max_depth"), BlockPosArgument.getLoadedBlockPos(c4, "position"));
        })))))).then(Commands.literal("structure").then(Commands.argument("structure", ResourceArgument.resource(Registries.STRUCTURE)).executes(c5 -> {
            return placeStructure((CommandSourceStack) c5.getSource(), ResourceArgument.getStructure(c5, "structure"), BlockPos.containing(((CommandSourceStack) c5.getSource()).getPosition()));
        }).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c6 -> {
            return placeStructure((CommandSourceStack) c6.getSource(), ResourceArgument.getStructure(c6, "structure"), BlockPosArgument.getLoadedBlockPos(c6, "pos"));
        })))).then(Commands.literal("template").then(Commands.argument("template", IdentifierArgument.id()).suggests(SUGGEST_TEMPLATES).executes(c7 -> {
            return placeTemplate((CommandSourceStack) c7.getSource(), IdentifierArgument.getId(c7, "template"), BlockPos.containing(((CommandSourceStack) c7.getSource()).getPosition()), Rotation.NONE, Mirror.NONE, 1.0f, 0, false);
        }).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c8 -> {
            return placeTemplate((CommandSourceStack) c8.getSource(), IdentifierArgument.getId(c8, "template"), BlockPosArgument.getLoadedBlockPos(c8, "pos"), Rotation.NONE, Mirror.NONE, 1.0f, 0, false);
        }).then(Commands.argument("rotation", TemplateRotationArgument.templateRotation()).executes(c9 -> {
            return placeTemplate((CommandSourceStack) c9.getSource(), IdentifierArgument.getId(c9, "template"), BlockPosArgument.getLoadedBlockPos(c9, "pos"), TemplateRotationArgument.getRotation(c9, "rotation"), Mirror.NONE, 1.0f, 0, false);
        }).then(Commands.argument("mirror", TemplateMirrorArgument.templateMirror()).executes(c10 -> {
            return placeTemplate((CommandSourceStack) c10.getSource(), IdentifierArgument.getId(c10, "template"), BlockPosArgument.getLoadedBlockPos(c10, "pos"), TemplateRotationArgument.getRotation(c10, "rotation"), TemplateMirrorArgument.getMirror(c10, "mirror"), 1.0f, 0, false);
        }).then(Commands.argument("integrity", FloatArgument.floatArg(0.0f, 1.0f)).executes(c11 -> {
            return placeTemplate((CommandSourceStack) c11.getSource(), IdentifierArgument.getId(c11, "template"), BlockPosArgument.getLoadedBlockPos(c11, "pos"), TemplateRotationArgument.getRotation(c11, "rotation"), TemplateMirrorArgument.getMirror(c11, "mirror"), FloatArgument.getFloat(c11, "integrity"), 0, false);
        }).then(Commands.argument("seed", IntegerArgument.integer()).executes(c12 -> {
            return placeTemplate((CommandSourceStack) c12.getSource(), IdentifierArgument.getId(c12, "template"), BlockPosArgument.getLoadedBlockPos(c12, "pos"), TemplateRotationArgument.getRotation(c12, "rotation"), TemplateMirrorArgument.getMirror(c12, "mirror"), FloatArgument.getFloat(c12, "integrity"), IntegerArgument.getInteger(c12, "seed"), false);
        }).then(Commands.literal("strict").executes(c13 -> {
            return placeTemplate((CommandSourceStack) c13.getSource(), IdentifierArgument.getId(c13, "template"), BlockPosArgument.getLoadedBlockPos(c13, "pos"), TemplateRotationArgument.getRotation(c13, "rotation"), TemplateMirrorArgument.getMirror(c13, "mirror"), FloatArgument.getFloat(c13, "integrity"), IntegerArgument.getInteger(c13, "seed"), true);
        }))))))))));
    }

    public static int placeFeature(final CommandSourceStack source, final Holder<Feature> featureHolder, final BlockPos pos) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        Feature feature = featureHolder.value();
        ChunkPos chunkPos = ChunkPos.containing(pos);
        checkLoaded(level, new ChunkPos(chunkPos.x() - 1, chunkPos.z() - 1), new ChunkPos(chunkPos.x() + 1, chunkPos.z() + 1));
        if (!feature.place(level, level.getChunkSource().getGenerator(), level.getRandom(), pos)) {
            throw ERROR_FEATURE_FAILED.create();
        }
        Optional<String> key = featureHolder.getRegisteredNameIfPresent();
        if (key.isPresent()) {
            String id = key.get();
            source.sendSuccess(() -> {
                return Component.translatable("commands.place.feature.success", id, Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ()));
            }, true);
            return 1;
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.place.feature.success.inline", Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ()));
        }, true);
        return 1;
    }

    public static int placeJigsaw(final CommandSourceStack source, final Holder<StructureTemplatePool> pool, final Identifier target, final int maxDepth, final BlockPos pos) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        ChunkPos chunk = ChunkPos.containing(pos);
        checkLoaded(level, chunk, chunk);
        if (!JigsawPlacement.generateJigsaw(level, pool, target, maxDepth, pos, false)) {
            throw ERROR_JIGSAW_FAILED.create();
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.place.jigsaw.success", Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ()));
        }, true);
        return 1;
    }

    public static int placeStructure(final CommandSourceStack source, final Holder.Reference<Structure> structureHolder, final BlockPos pos) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        Structure structure = structureHolder.value();
        ChunkGenerator chunkGenerator = level.getChunkSource().getGenerator();
        RandomState randomState = level.getChunkSource().randomState();
        StructureStart start = structure.generate(structureHolder, level.dimension(), source.holderGetters(), chunkGenerator, chunkGenerator.getBiomeSource(), randomState.createClimateSampler(SamplerContext.EMPTY_UNCACHED), randomState, level.getStructureTemplateManager(), level.getSeed(), ChunkPos.containing(pos), level, b -> {
            return true;
        });
        if (start == null) {
            throw ERROR_STRUCTURE_FAILED.create();
        }
        BoundingBox boundingBox = start.getBoundingBox();
        ChunkPos chunkMin = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.minX()), SectionPos.blockToSectionCoord(boundingBox.minZ()));
        ChunkPos chunkMax = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.maxX()), SectionPos.blockToSectionCoord(boundingBox.maxZ()));
        checkLoaded(level, chunkMin, chunkMax);
        ChunkPos.rangeClosed(chunkMin, chunkMax).forEach(c -> {
            start.placeInChunk(level, level.structureManager(), chunkGenerator, level.getRandom(), new BoundingBox(c.getMinBlockX(), level.getMinY(), c.getMinBlockZ(), c.getMaxBlockX(), level.getMaxY() + 1, c.getMaxBlockZ()), c);
        });
        String id = structureHolder.key().identifier().toString();
        source.sendSuccess(() -> {
            return Component.translatable("commands.place.structure.success", id, Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ()));
        }, true);
        return 1;
    }

    public static int placeTemplate(final CommandSourceStack source, final Identifier template, final BlockPos pos, final Rotation rotation, final Mirror mirror, final float integrity, final int seed, final boolean strict) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        StructureTemplateManager manager = level.getStructureTemplateManager();
        try {
            Optional<StructureTemplate> maybeStructureTemplate = manager.get(template);
            if (maybeStructureTemplate.isEmpty()) {
                throw ERROR_TEMPLATE_INVALID.create(template);
            }
            StructureTemplate structureTemplate = maybeStructureTemplate.get();
            checkLoaded(level, ChunkPos.containing(pos), ChunkPos.containing(pos.offset(structureTemplate.getSize())));
            StructurePlaceSettings placeSettings = new StructurePlaceSettings().setMirror(mirror).setRotation(rotation).setKnownShape(strict);
            if (integrity < 1.0f) {
                placeSettings.clearProcessors().addProcessor(new BlockRotProcessor(integrity)).setRandom(StructureBlockEntity.createRandom(seed));
            }
            boolean placed = structureTemplate.placeInWorld(level, pos, pos, placeSettings, StructureBlockEntity.createRandom(seed), 2 | (strict ? Block.UPDATE_SKIP_ALL_SIDEEFFECTS : 0));
            if (!placed) {
                throw ERROR_TEMPLATE_FAILED.create();
            }
            source.sendSuccess(() -> {
                return Component.translatable("commands.place.template.success", Component.translationArg(template), Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ()));
            }, true);
            return 1;
        } catch (IdentifierException e) {
            throw ERROR_TEMPLATE_INVALID.create(template);
        }
    }

    private static void checkLoaded(final ServerLevel level, final ChunkPos chunkMin, final ChunkPos chunkMax) throws CommandSyntaxException {
        if (ChunkPos.rangeClosed(chunkMin, chunkMax).filter(c -> {
            return !level.isLoaded(c.getWorldPosition());
        }).findAny().isPresent()) {
            throw BlockPosArgument.ERROR_NOT_LOADED.create();
        }
    }
}
