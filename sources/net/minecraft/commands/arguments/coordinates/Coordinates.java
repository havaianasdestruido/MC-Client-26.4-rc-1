package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.WorldCoordinate;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/coordinates/Coordinates.class */
public interface Coordinates {
    Vec3 getPosition(CommandSourceStack sender);

    Vec2 getRotation(CommandSourceStack sender);

    boolean isXRelative();

    boolean isYRelative();

    boolean isZRelative();

    static Coordinates parseXYZ(final StringReader reader, final WorldCoordinate.Parser parser) throws CommandSyntaxException {
        return parseXYZ(reader, parser, parser);
    }

    static Coordinates parseXYZ(final StringReader reader, final WorldCoordinate.Parser parserXZ, final WorldCoordinate.Parser parserY) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '^') {
            return LocalCoordinates.parseXYZ(reader);
        }
        return WorldCoordinates.parseXYZ(reader, parserXZ, parserY);
    }

    static Coordinates parseXZ(final StringReader reader, final WorldCoordinate.Parser parser) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '^') {
            return LocalCoordinates.parseXZ(reader);
        }
        return WorldCoordinates.parseXZ(reader, parser);
    }

    static Collection<SuggestionContext.TextCoordinates> suggestAbsoluteCoordinates(final CommandContext<? extends SuggestionContext> context, final String remainder) {
        if (!remainder.isEmpty() && remainder.charAt(0) == '^') {
            return Collections.singleton(SuggestionContext.TextCoordinates.DEFAULT_LOCAL);
        }
        return ((SuggestionContext) context.getSource()).absoluteCoordinates();
    }

    static Collection<SuggestionContext.TextCoordinates> suggestRelevantCoordinates(final CommandContext<? extends SuggestionContext> context, final String remainder) {
        if (!remainder.isEmpty() && remainder.charAt(0) == '^') {
            return Collections.singleton(SuggestionContext.TextCoordinates.DEFAULT_LOCAL);
        }
        return ((SuggestionContext) context.getSource()).relevantCoordinates();
    }

    default BlockPos getBlockPos(final CommandSourceStack sender) {
        return BlockPos.containing(getPosition(sender));
    }
}
