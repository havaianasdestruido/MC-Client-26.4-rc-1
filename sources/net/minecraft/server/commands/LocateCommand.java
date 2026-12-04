package net.minecraft.server.commands;

import com.google.common.base.Stopwatch;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.time.Duration;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/commands/LocateCommand.class */
public class LocateCommand {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final DynamicCommandExceptionType ERROR_STRUCTURE_NOT_FOUND = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("commands.locate.structure.not_found", value);
    });
    private static final DynamicCommandExceptionType ERROR_BIOME_NOT_FOUND = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("commands.locate.biome.not_found", value);
    });
    private static final DynamicCommandExceptionType ERROR_POI_NOT_FOUND = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("commands.locate.poi.not_found", value);
    });
    private static final int MAX_STRUCTURE_SEARCH_RADIUS = 100;
    private static final int MAX_BIOME_SEARCH_RADIUS = 6400;
    private static final int BIOME_SAMPLE_RESOLUTION_HORIZONTAL = 32;
    private static final int BIOME_SAMPLE_RESOLUTION_VERTICAL = 64;
    private static final int POI_SEARCH_RADIUS = 256;

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("locate").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("structure").then(Commands.argument("structure", ResourceOrTagArgument.resourceOrTag(Registries.STRUCTURE)).executes(c -> {
            return locateStructure((CommandSourceStack) c.getSource(), ResourceOrTagArgument.getResourceOrTag(c, "structure", Registries.STRUCTURE));
        }))).then(Commands.literal("biome").then(Commands.argument("biome", ResourceOrTagArgument.resourceOrTag(Registries.BIOME)).executes(c2 -> {
            return locateBiome((CommandSourceStack) c2.getSource(), ResourceOrTagArgument.getResourceOrTag(c2, "biome", Registries.BIOME));
        }))).then(Commands.literal("poi").then(Commands.argument("poi", ResourceOrTagArgument.resourceOrTag(Registries.POINT_OF_INTEREST_TYPE)).executes(c3 -> {
            return locatePoi((CommandSourceStack) c3.getSource(), ResourceOrTagArgument.getResourceOrTag(c3, "poi", Registries.POINT_OF_INTEREST_TYPE));
        }))));
    }

    private static HolderSet<Structure> getHolders(final ResourceOrTagArgument.Result<Structure> resourceOrTag, final Registry<Structure> registry) {
        return (HolderSet) Either.unwrap(resourceOrTag.unwrap().mapLeft(xva$0 -> {
            return HolderSet.direct(xva$0);
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int locateStructure(final CommandSourceStack source, final ResourceOrTagArgument.Result<Structure> resourceOrTag) throws CommandSyntaxException {
        Registry<Structure> registry = source.getLevel().registryAccess().lookupOrThrow((ResourceKey) Registries.STRUCTURE);
        HolderSet<Structure> target = getHolders(resourceOrTag, registry);
        BlockPos sourcePos = BlockPos.containing(source.getPosition());
        ServerLevel serverLevel = source.getLevel();
        Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        Pair<BlockPos, Holder<Structure>> nearest = serverLevel.getChunkSource().getGenerator().findNearestMapStructure(serverLevel, target, sourcePos, 100, false);
        stopwatch.stop();
        if (nearest == null) {
            throw ERROR_STRUCTURE_NOT_FOUND.create(resourceOrTag.asPrintable());
        }
        return showLocateResult(source, (ResourceOrTagArgument.Result<?>) resourceOrTag, sourcePos, (Pair<BlockPos, ? extends Holder<?>>) nearest, "commands.locate.structure.success", false, stopwatch.elapsed());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int locateBiome(final CommandSourceStack source, final ResourceOrTagArgument.Result<Biome> elementOrTag) throws CommandSyntaxException {
        BlockPos sourcePos = BlockPos.containing(source.getPosition());
        Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        Pair<BlockPos, Holder<Biome>> nearest = source.getLevel().findClosestBiome3d(elementOrTag, sourcePos, MAX_BIOME_SEARCH_RADIUS, 32, 64);
        stopwatch.stop();
        if (nearest == null) {
            throw ERROR_BIOME_NOT_FOUND.create(elementOrTag.asPrintable());
        }
        return showLocateResult(source, (ResourceOrTagArgument.Result<?>) elementOrTag, sourcePos, (Pair<BlockPos, ? extends Holder<?>>) nearest, "commands.locate.biome.success", true, stopwatch.elapsed());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int locatePoi(final CommandSourceStack source, final ResourceOrTagArgument.Result<PoiType> resourceOrTag) throws CommandSyntaxException {
        BlockPos sourcePos = BlockPos.containing(source.getPosition());
        ServerLevel serverLevel = source.getLevel();
        Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        Optional<Pair<Holder<PoiType>, BlockPos>> closestWithType = serverLevel.getPoiManager().findClosestWithType(resourceOrTag, sourcePos, 256, PoiManager.Occupancy.ANY);
        stopwatch.stop();
        if (closestWithType.isEmpty()) {
            throw ERROR_POI_NOT_FOUND.create(resourceOrTag.asPrintable());
        }
        return showLocateResult(source, (ResourceOrTagArgument.Result<?>) resourceOrTag, sourcePos, (Pair<BlockPos, ? extends Holder<?>>) closestWithType.get().swap(), "commands.locate.poi.success", false, stopwatch.elapsed());
    }

    public static int showLocateResult(final CommandSourceStack source, final ResourceOrTagArgument.Result<?> name, final BlockPos sourcePos, final Pair<BlockPos, ? extends Holder<?>> found, final String successMessageKey, final boolean includeY, final Duration taskDuration) {
        String foundName = (String) name.unwrap().map(reference -> {
            return name.asPrintable();
        }, named -> {
            return name.asPrintable() + " (" + ((Holder) found.getSecond()).getRegisteredName() + ")";
        });
        return showLocateResult(source, sourcePos, found, successMessageKey, includeY, foundName, taskDuration);
    }

    private static int showLocateResult(final CommandSourceStack source, final BlockPos sourcePos, final Pair<BlockPos, ? extends Holder<?>> found, final String successMessageKey, final boolean includeY, final String foundName, final Duration taskDuration) {
        int floor;
        BlockPos foundPos = (BlockPos) found.getFirst();
        if (includeY) {
            floor = Mth.floor(Mth.sqrt((float) sourcePos.distSqr(foundPos)));
        } else {
            floor = Mth.floor(dist(sourcePos.getX(), sourcePos.getZ(), foundPos.getX(), foundPos.getZ()));
        }
        int distance = floor;
        String displayedY = includeY ? String.valueOf(foundPos.getY()) : "~";
        Component coordinates = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", Integer.valueOf(foundPos.getX()), displayedY, Integer.valueOf(foundPos.getZ()))).withStyle(s -> {
            return s.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.SuggestCommand("/tp @s " + foundPos.getX() + " " + displayedY + " " + foundPos.getZ())).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip")));
        });
        source.sendSuccess(() -> {
            return Component.translatable(successMessageKey, foundName, coordinates, Integer.valueOf(distance));
        }, false);
        LOGGER.info("Locating element {} took {} ms", foundName, Long.valueOf(taskDuration.toMillis()));
        return distance;
    }

    private static float dist(final int x1, final int z1, final int x2, final int z2) {
        int dx = x2 - x1;
        int dz = z2 - z1;
        return Mth.sqrt((dx * dx) + (dz * dz));
    }
}
