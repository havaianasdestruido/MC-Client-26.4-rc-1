package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/DamageCommand.class */
public class DamageCommand {
    private static final SimpleCommandExceptionType ERROR_INVULNERABLE = new SimpleCommandExceptionType(Component.translatable("commands.damage.invulnerable"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("damage").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.entity()).then(Commands.argument("amount", FloatArgument.floatArg(0.0f)).executes(c -> {
            return damage((CommandSourceStack) c.getSource(), EntityArgument.getEntity(c, JigsawBlockEntity.TARGET), FloatArgument.getFloat(c, "amount"), ((CommandSourceStack) c.getSource()).getLevel().damageSources().generic());
        }).then(Commands.argument("damageType", ResourceArgument.resource(Registries.DAMAGE_TYPE)).executes(c2 -> {
            return damage((CommandSourceStack) c2.getSource(), EntityArgument.getEntity(c2, JigsawBlockEntity.TARGET), FloatArgument.getFloat(c2, "amount"), new DamageSource(ResourceArgument.getResource(c2, "damageType", Registries.DAMAGE_TYPE)));
        }).then(Commands.literal("at").then(Commands.argument("location", Vec3Argument.vec3()).executes(c3 -> {
            return damage((CommandSourceStack) c3.getSource(), EntityArgument.getEntity(c3, JigsawBlockEntity.TARGET), FloatArgument.getFloat(c3, "amount"), new DamageSource(ResourceArgument.getResource(c3, "damageType", Registries.DAMAGE_TYPE), Vec3Argument.getVec3(c3, "location")));
        }))).then(Commands.literal("by").then(Commands.argument(SpawnData.ENTITY_TAG, EntityArgument.entity()).executes(c4 -> {
            return damage((CommandSourceStack) c4.getSource(), EntityArgument.getEntity(c4, JigsawBlockEntity.TARGET), FloatArgument.getFloat(c4, "amount"), new DamageSource(ResourceArgument.getResource(c4, "damageType", Registries.DAMAGE_TYPE), EntityArgument.getEntity(c4, SpawnData.ENTITY_TAG)));
        }).then(Commands.literal("from").then(Commands.argument("cause", EntityArgument.entity()).executes(c5 -> {
            return damage((CommandSourceStack) c5.getSource(), EntityArgument.getEntity(c5, JigsawBlockEntity.TARGET), FloatArgument.getFloat(c5, "amount"), new DamageSource(ResourceArgument.getResource(c5, "damageType", Registries.DAMAGE_TYPE), EntityArgument.getEntity(c5, SpawnData.ENTITY_TAG), EntityArgument.getEntity(c5, "cause")));
        })))))))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int damage(final CommandSourceStack stack, final Entity target, final float amount, final DamageSource source) throws CommandSyntaxException {
        if (target.hurtServer(stack.getLevel(), source, amount)) {
            stack.sendSuccess(() -> {
                return Component.translatable("commands.damage.success", Float.valueOf(amount), target.getDisplayName());
            }, true);
            return 1;
        }
        throw ERROR_INVULNERABLE.create();
    }
}
