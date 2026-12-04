package net.minecraft.server.commands;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.raid.Raids;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/server/commands/RaidCommand.class */
public class RaidCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("raid").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.literal("start").then(Commands.argument("omenlvl", IntegerArgument.integer(0)).executes(c -> {
            return start((CommandSourceStack) c.getSource(), IntegerArgument.getInteger(c, "omenlvl"));
        }))).then(Commands.literal("stop").executes(c2 -> {
            return stop((CommandSourceStack) c2.getSource());
        })).then(Commands.literal("check").executes(c3 -> {
            return check((CommandSourceStack) c3.getSource());
        })).then(Commands.literal("sound").then(Commands.argument(ChunkRegionIoEvent.Fields.TYPE, ComponentArgument.textComponent()).executes(c4 -> {
            return playSound((CommandSourceStack) c4.getSource(), ComponentArgument.getResolvedComponent(c4, ChunkRegionIoEvent.Fields.TYPE));
        }))).then(Commands.literal("spawnleader").executes(c5 -> {
            return spawnLeader((CommandSourceStack) c5.getSource());
        })).then(Commands.literal("setomen").then(Commands.argument("level", IntegerArgument.integer(0)).executes(c6 -> {
            return setRaidOmenLevel((CommandSourceStack) c6.getSource(), IntegerArgument.getInteger(c6, "level"));
        }))).then(Commands.literal("glow").executes(c7 -> {
            return glow((CommandSourceStack) c7.getSource());
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int glow(final CommandSourceStack source) throws CommandSyntaxException {
        Raid raid = getRaid(source.getPlayerOrException());
        if (raid != null) {
            Set<Raider> raiders = raid.getAllRaiders();
            for (Raider raider : raiders) {
                raider.addEffect(new MobEffectInstance(MobEffects.GLOWING, 1000, 1));
            }
            return 1;
        }
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setRaidOmenLevel(final CommandSourceStack source, final int level) throws CommandSyntaxException {
        Raid raid = getRaid(source.getPlayerOrException());
        if (raid != null) {
            int max = raid.getMaxRaidOmenLevel();
            if (level > max) {
                source.sendFailure(Component.literal("Sorry, the max raid omen level you can set is " + max));
                return 1;
            }
            int before = raid.getRaidOmenLevel();
            raid.setRaidOmenLevel(level);
            source.sendSuccess(() -> {
                return Component.literal("Changed village's raid omen level from " + before + " to " + level);
            }, false);
            return 1;
        }
        source.sendFailure(Component.literal("No raid found here"));
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int spawnLeader(final CommandSourceStack source) {
        source.sendSuccess(() -> {
            return Component.literal("Spawned a raid captain");
        }, false);
        Raider raider = EntityTypes.PILLAGER.create(source.getLevel(), EntitySpawnReason.COMMAND);
        if (raider == null) {
            source.sendFailure(Component.literal("Pillager failed to spawn"));
            return 0;
        }
        raider.setPatrolLeader(true);
        raider.setItemSlot(EquipmentSlot.HEAD, Raid.getOminousBannerInstance(source.holderGetters().lookupOrThrow(Registries.BANNER_PATTERN)));
        raider.setPos(source.getPosition().x, source.getPosition().y, source.getPosition().z);
        raider.finalizeSpawn(source.getLevel(), source.getLevel().getCurrentDifficultyAt(BlockPos.containing(source.getPosition())), EntitySpawnReason.COMMAND, null);
        source.getLevel().addFreshEntityWithPassengers(raider);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int playSound(final CommandSourceStack source, final Component type) {
        if (type != null && type.getString().equals("local")) {
            ServerLevel level = source.getLevel();
            Vec3 pos = source.getPosition().add(5.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            level.playSeededSound((Entity) null, pos.x, pos.y, pos.z, SoundEvents.RAID_HORN, SoundSource.NEUTRAL, 2.0f, 1.0f, level.getRandom().nextLong());
            return 1;
        }
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int start(final CommandSourceStack source, final int raidOmenLevel) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BlockPos pos = player.blockPosition();
        if (player.level().isRaided(pos)) {
            source.sendFailure(Component.literal("Raid already started close by"));
            return -1;
        }
        Raids raids = player.level().getRaids();
        Raid raid = raids.createOrExtendRaid(player, player.blockPosition());
        if (raid != null) {
            raid.setRaidOmenLevel(raidOmenLevel);
            raids.setDirty();
            source.sendSuccess(() -> {
                return Component.literal("Created a raid in your local village");
            }, false);
            return 1;
        }
        source.sendFailure(Component.literal("Failed to create a raid in your local village"));
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int stop(final CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BlockPos pos = player.blockPosition();
        Raid raid = player.level().getRaidAt(pos);
        if (raid != null) {
            raid.stop();
            source.sendSuccess(() -> {
                return Component.literal("Stopped raid");
            }, false);
            return 1;
        }
        source.sendFailure(Component.literal("No raid here"));
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int check(final CommandSourceStack source) throws CommandSyntaxException {
        Raid raid = getRaid(source.getPlayerOrException());
        if (raid != null) {
            source.sendSuccess(() -> {
                return Component.literal("Found a started raid!");
            }, false);
            String status = "Num groups spawned: " + raid.getGroupsSpawned() + " Raid omen level: " + raid.getRaidOmenLevel() + " Num mobs: " + raid.getTotalRaidersAlive() + " Raid health: " + raid.getHealthOfLivingRaiders() + " / " + raid.getTotalHealth();
            source.sendSuccess(() -> {
                return Component.literal(status);
            }, false);
            return 1;
        }
        source.sendFailure(Component.literal("Found no started raids"));
        return 0;
    }

    private static Raid getRaid(final ServerPlayer player) {
        return player.level().getRaidAt(player.blockPosition());
    }
}
