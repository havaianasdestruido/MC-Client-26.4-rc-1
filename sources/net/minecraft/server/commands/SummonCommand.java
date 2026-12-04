package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.suggestions.SuggestSummonableEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/server/commands/SummonCommand.class */
public class SummonCommand {
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.summon.failed"));
    private static final SimpleCommandExceptionType ERROR_FAILED_PEACEFUL = new SimpleCommandExceptionType(Component.translatable("commands.summon.failed.peaceful"));
    private static final SimpleCommandExceptionType ERROR_DUPLICATE_UUID = new SimpleCommandExceptionType(Component.translatable("commands.summon.failed.uuid"));
    private static final SimpleCommandExceptionType INVALID_POSITION = new SimpleCommandExceptionType(Component.translatable("commands.summon.invalidPosition"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("summon").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument(SpawnData.ENTITY_TAG, ResourceArgument.resource(Registries.ENTITY_TYPE)).suggests(SuggestSummonableEntities.suggestSummonableEntities()).executes(c -> {
            return spawnEntity((CommandSourceStack) c.getSource(), ResourceArgument.getSummonableEntityType(c, SpawnData.ENTITY_TAG), ((CommandSourceStack) c.getSource()).getPosition(), new CompoundTag(), true);
        }).then(Commands.argument("pos", Vec3Argument.vec3()).executes(c2 -> {
            return spawnEntity((CommandSourceStack) c2.getSource(), ResourceArgument.getSummonableEntityType(c2, SpawnData.ENTITY_TAG), Vec3Argument.getVec3(c2, "pos"), new CompoundTag(), true);
        }).then(Commands.argument("nbt", CompoundTagArgument.compoundTag()).executes(c3 -> {
            return spawnEntity((CommandSourceStack) c3.getSource(), ResourceArgument.getSummonableEntityType(c3, SpawnData.ENTITY_TAG), Vec3Argument.getVec3(c3, "pos"), CompoundTagArgument.getCompoundTag(c3, "nbt"), false);
        })))));
    }

    public static Entity createEntity(final CommandSourceStack source, final Holder.Reference<EntityType<?>> type, final Vec3 pos, final CompoundTag nbt, final boolean finalize) throws CommandSyntaxException {
        BlockPos blockPos = BlockPos.containing(pos);
        if (!Level.isInSpawnableBounds(blockPos)) {
            throw INVALID_POSITION.create();
        }
        if (source.getLevel().getDifficulty() == Difficulty.PEACEFUL && !type.value().isAllowedInPeaceful()) {
            throw ERROR_FAILED_PEACEFUL.create();
        }
        CompoundTag entityTag = nbt.copy();
        entityTag.putString("id", type.key().identifier().toString());
        ServerLevel level = source.getLevel();
        Entity entity = EntityType.loadEntityRecursive(entityTag, level, new EntitySpawnRequest(EntitySpawnReason.COMMAND, false), e -> {
            e.snapTo(pos.x, pos.y, pos.z, e.getYRot(), e.getXRot());
            return e;
        });
        if (entity == null) {
            throw ERROR_FAILED.create();
        }
        if (finalize && (entity instanceof Mob)) {
            Mob mob = (Mob) entity;
            mob.finalizeSpawn(source.getLevel(), source.getLevel().getCurrentDifficultyAt(entity.blockPosition()), EntitySpawnReason.COMMAND, null);
        }
        if (!level.tryAddFreshEntityWithPassengers(entity)) {
            throw ERROR_DUPLICATE_UUID.create();
        }
        return entity;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int spawnEntity(final CommandSourceStack source, final Holder.Reference<EntityType<?>> type, final Vec3 pos, final CompoundTag nbt, final boolean finalize) throws CommandSyntaxException {
        Entity entity = createEntity(source, type, pos, nbt, finalize);
        source.sendSuccess(() -> {
            return Component.translatable("commands.summon.success", entity.getDisplayName());
        }, true);
        return 1;
    }
}
