package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeDebugFormat;
import net.minecraft.world.attribute.EnvironmentAttributeDebugger;
import net.minecraft.world.attribute.EnvironmentAttributeLayerValues;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/server/commands/EnvironmentAttributeCommand.class */
public class EnvironmentAttributeCommand {
    public static final PermissionCheck PERMISSION_CHECK = new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("environmentattribute").requires(Commands.hasPermission(PERMISSION_CHECK)).then(Commands.argument("attribute", ResourceArgument.resource(Registries.ENVIRONMENT_ATTRIBUTE)).then(Commands.literal("get").executes(c -> {
            return getValue((CommandSourceStack) c.getSource(), getAttribute(c), ((CommandSourceStack) c.getSource()).getPosition());
        }).then(Commands.argument("pos", Vec3Argument.vec3()).executes(c2 -> {
            return getValue((CommandSourceStack) c2.getSource(), getAttribute(c2), Vec3Argument.getVec3(c2, "pos"));
        })))));
    }

    private static Holder.Reference<EnvironmentAttribute<?>> getAttribute(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return ResourceArgument.getResource(context, "attribute", Registries.ENVIRONMENT_ATTRIBUTE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getValue(final CommandSourceStack source, final Holder.Reference<EnvironmentAttribute<?>> attributeHolder, final Vec3 pos) {
        ServerLevel level = source.getLevel();
        EnvironmentAttributeLayerValues layerValues = EnvironmentAttributeDebugger.getValuePerLayer(level, attributeHolder.value(), pos);
        source.sendSuccess(() -> {
            return Component.literal(String.valueOf(attributeHolder.key().identifier()) + " = " + EnvironmentAttributeDebugFormat.describeValue(layerValues.finalValue()));
        }, false);
        for (EnvironmentAttributeLayerValues.LayerValue layer : layerValues.layers()) {
            String prefix = layer.disabled() ? "  [disabled] " : "  ";
            String index = layer.layerIndex() >= 0 ? layer.layerIndex() + ". " : LocalTime.ROOT_LOCALE;
            String line = prefix + index + layer.kind() + (layer.modifier() != null ? " " + layer.modifier() : LocalTime.ROOT_LOCALE) + " -> " + EnvironmentAttributeDebugFormat.describeValue(layer.value());
            source.sendSuccess(() -> {
                return Component.literal(line);
            }, false);
        }
        return 1;
    }
}
