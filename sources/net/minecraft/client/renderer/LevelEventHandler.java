package net.minecraft.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.particles.SculkChargeParticleOptions;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/LevelEventHandler.class */
public class LevelEventHandler {
    private final Minecraft minecraft;
    private final ClientLevel level;
    private final Map<BlockPos, SoundInstance> playingJukeboxSongs = new HashMap();

    public LevelEventHandler(final Minecraft minecraft, final ClientLevel level) {
        this.minecraft = minecraft;
        this.level = level;
    }

    public void globalLevelEvent(final int type, final BlockPos pos, final int data) {
        switch (type) {
            case LevelEvent.SOUND_WITHER_BOSS_SPAWN /* 1023 */:
            case 1028:
            case LevelEvent.SOUND_END_PORTAL_SPAWN /* 1038 */:
                Camera camera = this.minecraft.gameRenderer.mainCamera();
                if (camera.isInitialized()) {
                    Vec3 directionToEvent = Vec3.atCenterOf(pos).subtract(camera.position()).normalize();
                    Vec3 soundPos = camera.position().add(directionToEvent.scale(2.0d));
                    if (type == 1023) {
                        this.level.playLocalSound(soundPos.x, soundPos.y, soundPos.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0f, 1.0f, false);
                        return;
                    } else if (type == 1038) {
                        this.level.playLocalSound(soundPos.x, soundPos.y, soundPos.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.0f, 1.0f, false);
                        return;
                    } else {
                        this.level.playLocalSound(soundPos.x, soundPos.y, soundPos.z, SoundEvents.ENDER_DRAGON_DEATH, SoundSource.HOSTILE, 5.0f, 1.0f, false);
                        return;
                    }
                }
                return;
            default:
                return;
        }
    }

    public void levelEvent(final int eventType, final BlockPos pos, final int data) {
        RandomSource random = this.level.getRandom();
        switch (eventType) {
            case 1000:
                this.level.playLocalSound(pos, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                return;
            case LevelEvent.SOUND_DISPENSER_FAIL /* 1001 */:
                this.level.playLocalSound(pos, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0f, 1.2f, false);
                return;
            case LevelEvent.SOUND_EXTINGUISH_FIRE /* 1009 */:
                this.level.playLocalSound(pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 2.6f + ((random.nextFloat() - random.nextFloat()) * 0.8f), false);
                return;
            case LevelEvent.SOUND_PLAY_JUKEBOX_SONG /* 1010 */:
                this.level.registryAccess().lookupOrThrow((ResourceKey) Registries.JUKEBOX_SONG).get(data).ifPresent(song -> {
                    playJukeboxSong(song, pos);
                });
                return;
            case LevelEvent.SOUND_STOP_JUKEBOX_SONG /* 1011 */:
                stopJukeboxSongAndNotifyNearby(pos);
                return;
            case LevelEvent.SOUND_GHAST_WARNING /* 1015 */:
                this.level.playLocalSound(pos, SoundEvents.GHAST_WARN, SoundSource.HOSTILE, 10.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_GHAST_FIREBALL /* 1016 */:
                this.level.playLocalSound(pos, SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 10.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_DRAGON_FIREBALL /* 1017 */:
                this.level.playLocalSound(pos, SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.HOSTILE, 10.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_BLAZE_FIREBALL /* 1018 */:
                this.level.playLocalSound(pos, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_ZOMBIE_WOODEN_DOOR /* 1019 */:
                this.level.playLocalSound(pos, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_ZOMBIE_IRON_DOOR /* 1020 */:
                this.level.playLocalSound(pos, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_ZOMBIE_DOOR_CRASH /* 1021 */:
                this.level.playLocalSound(pos, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_WITHER_BLOCK_BREAK /* 1022 */:
                this.level.playLocalSound(pos, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case 1024:
                this.level.playLocalSound(pos, SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_BAT_LIFTOFF /* 1025 */:
                this.level.playLocalSound(pos, SoundEvents.BAT_TAKEOFF, SoundSource.NEUTRAL, 0.05f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_ZOMBIE_INFECTED /* 1026 */:
                this.level.playLocalSound(pos, SoundEvents.ZOMBIE_INFECT, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_ZOMBIE_CONVERTED /* 1027 */:
                this.level.playLocalSound(pos, SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_ANVIL_BROKEN /* 1029 */:
                this.level.playLocalSound(pos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 1.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_ANVIL_USED /* 1030 */:
                this.level.playLocalSound(pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_ANVIL_LAND /* 1031 */:
                this.level.playLocalSound(pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case 1032:
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.PORTAL_TRAVEL, (random.nextFloat() * 0.4f) + 0.8f, 0.25f));
                return;
            case LevelEvent.SOUND_CHORUS_GROW /* 1033 */:
                this.level.playLocalSound(pos, SoundEvents.CHORUS_FLOWER_GROW, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                return;
            case LevelEvent.SOUND_CHORUS_DEATH /* 1034 */:
                this.level.playLocalSound(pos, SoundEvents.CHORUS_FLOWER_DEATH, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                return;
            case LevelEvent.SOUND_BREWING_STAND_BREW /* 1035 */:
                this.level.playLocalSound(pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                return;
            case LevelEvent.SOUND_PHANTOM_BITE /* 1039 */:
                this.level.playLocalSound(pos, SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 0.3f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_ZOMBIE_TO_DROWNED /* 1040 */:
                this.level.playLocalSound(pos, SoundEvents.ZOMBIE_CONVERTED_TO_DROWNED, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_HUSK_TO_ZOMBIE /* 1041 */:
                this.level.playLocalSound(pos, SoundEvents.HUSK_CONVERTED_TO_ZOMBIE, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_GRINDSTONE_USED /* 1042 */:
                this.level.playLocalSound(pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_PAGE_TURN /* 1043 */:
                this.level.playLocalSound(pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_SMITHING_TABLE_USED /* 1044 */:
                this.level.playLocalSound(pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_POINTED_DRIPSTONE_LAND /* 1045 */:
                this.level.playLocalSound(pos, SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.BLOCKS, 2.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_DRIP_LAVA_INTO_CAULDRON /* 1046 */:
                this.level.playLocalSound(pos, SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA_INTO_CAULDRON, SoundSource.BLOCKS, 2.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_DRIP_WATER_INTO_CAULDRON /* 1047 */:
                this.level.playLocalSound(pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, SoundSource.BLOCKS, 2.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_SKELETON_TO_STRAY /* 1048 */:
                this.level.playLocalSound(pos, SoundEvents.SKELETON_CONVERTED_TO_STRAY, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.SOUND_CRAFTER_CRAFT /* 1049 */:
                this.level.playLocalSound(pos, SoundEvents.CRAFTER_CRAFT, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                return;
            case LevelEvent.SOUND_CRAFTER_FAIL /* 1050 */:
                this.level.playLocalSound(pos, SoundEvents.CRAFTER_FAIL, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                return;
            case LevelEvent.SOUND_SULFUR_SPIKE_LAND /* 1052 */:
                this.level.playLocalSound(pos, SoundEvents.SULFUR_SPIKE_LAND, SoundSource.BLOCKS, 2.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_SPELL_POTION_SPLASH /* 1053 */:
            case LevelEvent.SOUND_INSTANT_POTION_SPLASH /* 1054 */:
                this.level.playLocalSound(pos, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_ICICLE_LAND /* 1055 */:
                this.level.playLocalSound(pos, SoundEvents.ICICLE_LAND, SoundSource.BLOCKS, 2.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_ZOMBIE_TO_FROSTBITE /* 1056 */:
                this.level.playLocalSound(pos, SoundEvents.ZOMBIE_CONVERTED_TO_FROSTBITE, SoundSource.HOSTILE, 2.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_FROSTBITE_TO_ZOMBIE /* 1057 */:
                this.level.playLocalSound(pos, SoundEvents.FROSTBITE_CONVERTED_TO_ZOMBIE, SoundSource.HOSTILE, 2.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                return;
            case LevelEvent.SOUND_DROWNED_TO_ZOMBIE /* 1058 */:
                this.level.playLocalSound(pos, SoundEvents.DROWNED_CONVERTED_TO_ZOMBIE, SoundSource.HOSTILE, 2.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, false);
                return;
            case LevelEvent.COMPOSTER_FILL /* 1500 */:
                ComposterBlock.handleFill(this.level, pos, data > 0);
                return;
            case LevelEvent.LAVA_FIZZ /* 1501 */:
                this.level.playLocalSound(pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 2.6f + ((random.nextFloat() - random.nextFloat()) * 0.8f), false);
                for (int i = 0; i < 8; i++) {
                    this.level.addParticle(ParticleTypes.LARGE_SMOKE, pos.getX() + random.nextDouble(), pos.getY() + 1.2d, pos.getZ() + random.nextDouble(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                return;
            case LevelEvent.REDSTONE_TORCH_BURNOUT /* 1502 */:
                this.level.playLocalSound(pos, SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.BLOCKS, 0.5f, 2.6f + ((random.nextFloat() - random.nextFloat()) * 0.8f), false);
                for (int i2 = 0; i2 < 5; i2++) {
                    double x = pos.getX() + (random.nextDouble() * 0.6d) + 0.2d;
                    double y = pos.getY() + (random.nextDouble() * 0.6d) + 0.2d;
                    double z = pos.getZ() + (random.nextDouble() * 0.6d) + 0.2d;
                    this.level.addParticle(ParticleTypes.SMOKE, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                return;
            case LevelEvent.END_PORTAL_FRAME_FILL /* 1503 */:
                this.level.playLocalSound(pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                for (int i3 = 0; i3 < 16; i3++) {
                    double x2 = pos.getX() + ((5.0d + (random.nextDouble() * 6.0d)) / 16.0d);
                    double y2 = pos.getY() + 0.8125d;
                    double z2 = pos.getZ() + ((5.0d + (random.nextDouble() * 6.0d)) / 16.0d);
                    this.level.addParticle(ParticleTypes.SMOKE, x2, y2, z2, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                return;
            case LevelEvent.DRIPSTONE_DRIP /* 1504 */:
                PointedDripstoneBlock.spawnDripParticle(this.level, pos, this.level.getBlockState(pos));
                return;
            case LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH /* 1505 */:
                BoneMealItem.addGrowthParticles(this.level, pos, data);
                this.level.playLocalSound(pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                return;
            case LevelEvent.PARTICLES_SHOOT_SMOKE /* 2000 */:
                shootParticles(data, pos, random, ParticleTypes.SMOKE);
                return;
            case LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK /* 2001 */:
                BlockState blockState = Block.stateById(data);
                if (!blockState.isAir()) {
                    BlockSoundSet blockSoundSet = blockState.getSounds(this.level);
                    blockSoundSet.breakSound().ifPresent(breakSound -> {
                        this.level.playLocalSound(pos, (Holder<SoundEvent>) breakSound, SoundSource.BLOCKS, (blockSoundSet.volume() + 1.0f) / 2.0f, blockSoundSet.pitch() * 0.8f, false);
                    });
                }
                this.level.addDestroyBlockEffect(pos, blockState);
                return;
            case LevelEvent.PARTICLES_SPELL_POTION_SPLASH /* 2002 */:
                potionSplashParticles(ParticleTypes.EFFECT, pos, data, random);
                return;
            case LevelEvent.PARTICLES_EYE_OF_ENDER_DEATH /* 2003 */:
                double x3 = pos.getX() + 0.5d;
                double y3 = pos.getY();
                double z3 = pos.getZ() + 0.5d;
                ItemParticleOption breakParticle = new ItemParticleOption(ParticleTypes.ITEM, Items.ENDER_EYE);
                for (int i4 = 0; i4 < 8; i4++) {
                    this.level.addParticle(breakParticle, x3, y3, z3, random.nextGaussian() * 0.15d, random.nextDouble() * 0.2d, random.nextGaussian() * 0.15d);
                }
                double d = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                while (true) {
                    double angle = d;
                    if (angle < 6.283185307179586d) {
                        this.level.addParticle(ParticleTypes.PORTAL, x3 + (Math.cos(angle) * 5.0d), y3 - 0.4d, z3 + (Math.sin(angle) * 5.0d), Math.cos(angle) * (-5.0d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Math.sin(angle) * (-5.0d));
                        this.level.addParticle(ParticleTypes.PORTAL, x3 + (Math.cos(angle) * 5.0d), y3 - 0.4d, z3 + (Math.sin(angle) * 5.0d), Math.cos(angle) * (-7.0d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Math.sin(angle) * (-7.0d));
                        d = angle + 0.15707963267948966d;
                    } else {
                        return;
                    }
                }
            case LevelEvent.PARTICLES_MOBBLOCK_SPAWN /* 2004 */:
                for (int i5 = 0; i5 < 20; i5++) {
                    double x4 = pos.getX() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
                    double y4 = pos.getY() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
                    double z4 = pos.getZ() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
                    this.level.addParticle(ParticleTypes.SMOKE, x4, y4, z4, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                    this.level.addParticle(ParticleTypes.FLAME, x4, y4, z4, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                return;
            case LevelEvent.PARTICLES_DRAGON_FIREBALL_SPLASH /* 2006 */:
                for (int i6 = 0; i6 < 200; i6++) {
                    float dist = random.nextFloat() * 4.0f;
                    float angle2 = random.nextFloat() * 6.2831855f;
                    double velocityX = Mth.cos(angle2) * dist;
                    double velocityY = 0.01d + (random.nextDouble() * 0.5d);
                    double velocityZ = Mth.sin(angle2) * dist;
                    this.level.addParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, dist), pos.getX() + (velocityX * 0.1d), pos.getY() + 0.3d, pos.getZ() + (velocityZ * 0.1d), velocityX, velocityY, velocityZ);
                }
                if (data == 1) {
                    this.level.playLocalSound(pos, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 1.0f, (random.nextFloat() * 0.1f) + 0.9f, false);
                    return;
                }
                return;
            case LevelEvent.PARTICLES_INSTANT_POTION_SPLASH /* 2007 */:
                potionSplashParticles(ParticleTypes.INSTANT_EFFECT, pos, data, random);
                return;
            case LevelEvent.PARTICLES_DRAGON_BLOCK_BREAK /* 2008 */:
                this.level.addParticle(ParticleTypes.EXPLOSION, pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                return;
            case LevelEvent.PARTICLES_WATER_EVAPORATING /* 2009 */:
                for (int i7 = 0; i7 < 8; i7++) {
                    this.level.addParticle(ParticleTypes.CLOUD, pos.getX() + random.nextDouble(), pos.getY() + 1.2d, pos.getZ() + random.nextDouble(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                return;
            case LevelEvent.PARTICLES_SHOOT_WHITE_SMOKE /* 2010 */:
                shootParticles(data, pos, random, ParticleTypes.WHITE_SMOKE);
                return;
            case LevelEvent.PARTICLES_BEE_GROWTH /* 2011 */:
                ParticleUtils.spawnParticleInBlock(this.level, pos, data, ParticleTypes.HAPPY_VILLAGER);
                return;
            case LevelEvent.PARTICLES_TURTLE_EGG_PLACEMENT /* 2012 */:
                ParticleUtils.spawnParticleInBlock(this.level, pos, data, ParticleTypes.HAPPY_VILLAGER);
                return;
            case LevelEvent.PARTICLES_SMASH_ATTACK /* 2013 */:
                ParticleUtils.spawnSmashAttackParticles(this.level, pos, data);
                return;
            case LevelEvent.PARTICLES_DESTROY_BLOCK /* 2014 */:
                this.level.addDestroyBlockEffect(pos, Block.stateById(data));
                return;
            case LevelEvent.PARTICLES_DRAGON_EGG_TELEPORT /* 2015 */:
                singleBlockTeleportationParticles(pos, random, BlockUtil.unpackDifferenceInPosition(pos, data, 16, 8, 16));
                return;
            case LevelEvent.PARTICLES_SHULKER_TELEPORT /* 2016 */:
                singleBlockTeleportationParticles(pos, random, BlockUtil.unpackDifferenceInPosition(pos, data, 8, 8, 8));
                return;
            case LevelEvent.PARTICLES_CONSUME_EFFECT_TELEPORT /* 2017 */:
                singleBlockTeleportationParticles(pos, random, BlockUtil.unpackDifferenceInPosition(pos, data, 127, 127, 127));
                return;
            case LevelEvent.PARTICLES_ENDERMAN_TELEPORT /* 2018 */:
                float bbWidth = EntityTypes.ENDERMAN.getWidth();
                float bbHeight = EntityTypes.ENDERMAN.getHeight();
                BlockPos toPos = BlockUtil.unpackDifferenceInPosition(pos, data, 127, 127, 127);
                for (int particle = 0; particle < 128; particle++) {
                    double randomDistance = random.nextDouble();
                    float velocityX2 = (random.nextFloat() - 0.5f) * 0.2f;
                    float velocityY2 = (random.nextFloat() - 0.5f) * 0.2f;
                    float velocityZ2 = (random.nextFloat() - 0.5f) * 0.2f;
                    double x5 = Mth.lerp(randomDistance, toPos.getX(), pos.getX()) + ((random.nextDouble() - 0.5d) * bbWidth * 2.0d);
                    double y5 = Mth.lerp(randomDistance, toPos.getY(), pos.getY()) + (random.nextDouble() * bbHeight);
                    double z5 = Mth.lerp(randomDistance, toPos.getZ(), pos.getZ()) + ((random.nextDouble() - 0.5d) * bbWidth * 2.0d);
                    this.level.addParticle(ParticleTypes.PORTAL, x5, y5, z5, velocityX2, velocityY2, velocityZ2);
                }
                return;
            case LevelEvent.PARTICLES_DESTROY_PROGRESS /* 2019 */:
            case LevelEvent.PARTICLES_AND_SOUND_DESTROY_PROGRESS /* 2020 */:
                Direction[] directions = Direction.values();
                int ordinal = Math.clamp(data, 0, directions.length - 1);
                this.level.addBreakingBlockEffects(pos, directions[ordinal], eventType == 2020);
                return;
            case LevelEvent.ANIMATION_END_GATEWAY_SPAWN /* 3000 */:
                this.level.addAlwaysVisibleParticle(ParticleTypes.EXPLOSION_EMITTER, true, pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                this.level.playLocalSound(pos, SoundEvents.END_GATEWAY_SPAWN, SoundSource.BLOCKS, 10.0f, (1.0f + ((random.nextFloat() - random.nextFloat()) * 0.2f)) * 0.7f, false);
                return;
            case LevelEvent.ANIMATION_DRAGON_SUMMON_ROAR /* 3001 */:
                this.level.playLocalSound(pos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 64.0f, 0.8f + (random.nextFloat() * 0.3f), false);
                return;
            case LevelEvent.PARTICLES_ELECTRIC_SPARK /* 3002 */:
                if (data >= 0 && data < Direction.Axis.VALUES.length) {
                    ParticleUtils.spawnParticlesAlongAxis(Direction.Axis.VALUES[data], this.level, pos, 0.125d, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(10, 19));
                    return;
                } else {
                    ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(3, 5));
                    return;
                }
            case LevelEvent.PARTICLES_WAX_ON /* 3003 */:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.WAX_ON, UniformInt.of(3, 5));
                return;
            case LevelEvent.PARTICLES_WAX_OFF /* 3004 */:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.WAX_OFF, UniformInt.of(3, 5));
                return;
            case LevelEvent.PARTICLES_SCRAPE /* 3005 */:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.SCRAPE, UniformInt.of(3, 5));
                return;
            case LevelEvent.PARTICLES_SCULK_CHARGE /* 3006 */:
                int count = data >> 6;
                if (count > 0) {
                    if (random.nextFloat() < 0.3f + (count * 0.1f)) {
                        float volume = 0.15f + (0.02f * count * count * random.nextFloat());
                        float pitch = 0.4f + (0.3f * count * random.nextFloat());
                        this.level.playLocalSound(pos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, volume, pitch, false);
                    }
                    byte particleData = (byte) (data & 63);
                    IntProvider repetition = UniformInt.of(0, count);
                    Supplier<Vec3> speedSupplier = () -> {
                        return new Vec3(Mth.nextDouble(random, -0.004999999888241291d, 0.004999999888241291d), Mth.nextDouble(random, -0.004999999888241291d, 0.004999999888241291d), Mth.nextDouble(random, -0.004999999888241291d, 0.004999999888241291d));
                    };
                    if (particleData == 0) {
                        Direction[] values = Direction.values();
                        int length = values.length;
                        for (int i8 = 0; i8 < length; i8++) {
                            Direction direction = values[i8];
                            float fullBlockRotation = direction == Direction.DOWN ? 3.1415927f : 0.0f;
                            double fullBlockFactor = direction.getAxis() == Direction.Axis.Y ? 0.65d : 0.57d;
                            ParticleUtils.spawnParticlesOnBlockFace(this.level, pos, new SculkChargeParticleOptions(fullBlockRotation), repetition, direction, speedSupplier, fullBlockFactor);
                        }
                        return;
                    }
                    Iterator<Direction> it = MultifaceBlock.unpack(particleData).iterator();
                    while (it.hasNext()) {
                        Direction direction2 = it.next();
                        float facesBlockRotation = direction2 == Direction.UP ? 3.1415927f : 0.0f;
                        ParticleUtils.spawnParticlesOnBlockFace(this.level, pos, new SculkChargeParticleOptions(facesBlockRotation), repetition, direction2, speedSupplier, 0.35d);
                    }
                    return;
                }
                this.level.playLocalSound(pos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                boolean isSolid = this.level.getBlockState(pos).isCollisionShapeFullBlock(this.level, pos);
                int particleCount = isSolid ? 40 : 20;
                float spread = isSolid ? 0.45f : 0.25f;
                for (int i9 = 0; i9 < particleCount; i9++) {
                    float velocityX3 = (2.0f * random.nextFloat()) - 1.0f;
                    float velocityY3 = (2.0f * random.nextFloat()) - 1.0f;
                    float velocityZ3 = (2.0f * random.nextFloat()) - 1.0f;
                    this.level.addParticle(ParticleTypes.SCULK_CHARGE_POP, pos.getX() + 0.5d + (velocityX3 * spread), pos.getY() + 0.5d + (velocityY3 * spread), pos.getZ() + 0.5d + (velocityZ3 * spread), velocityX3 * 0.07f, velocityY3 * 0.07f, velocityZ3 * 0.07f);
                }
                return;
            case LevelEvent.PARTICLES_SCULK_SHRIEK /* 3007 */:
                for (int i10 = 0; i10 < 10; i10++) {
                    this.level.addParticle(new ShriekParticleOption(i10 * 5), pos.getX() + 0.5d, pos.getY() + SculkShriekerBlock.TOP_Y, pos.getZ() + 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                BlockState state = this.level.getBlockState(pos);
                boolean isWaterlogged = ((Boolean) state.getValueOrElse(BlockStateProperties.WATERLOGGED, false)).booleanValue();
                if (!isWaterlogged) {
                    this.level.playLocalSound(pos.getX() + 0.5d, pos.getY() + SculkShriekerBlock.TOP_Y, pos.getZ() + 0.5d, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 2.0f, 0.6f + (random.nextFloat() * 0.4f), false);
                    return;
                }
                return;
            case LevelEvent.PARTICLES_AND_SOUND_BRUSH_BLOCK_COMPLETE /* 3008 */:
                BlockState blockStateForBrushing = Block.stateById(data);
                Block block = blockStateForBrushing.getBlock();
                if (block instanceof BrushableBlock) {
                    BrushableBlock brushableBlock = (BrushableBlock) block;
                    this.level.playLocalSound(pos, brushableBlock.getBrushCompletedSound(), SoundSource.PLAYERS, 1.0f, 1.0f, false);
                }
                this.level.addDestroyBlockEffect(pos, blockStateForBrushing);
                return;
            case LevelEvent.PARTICLES_EGG_CRACK /* 3009 */:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.EGG_CRACK, UniformInt.of(3, 6));
                return;
            case LevelEvent.PARTICLES_TRIAL_SPAWNER_SPAWN /* 3011 */:
                TrialSpawner.addSpawnParticles(this.level, pos, random, TrialSpawner.FlameParticle.decode(data).particleType);
                return;
            case LevelEvent.PARTICLES_TRIAL_SPAWNER_SPAWN_MOB_AT /* 3012 */:
                this.level.playLocalSound(pos, SoundEvents.TRIAL_SPAWNER_SPAWN_MOB, SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                TrialSpawner.addSpawnParticles(this.level, pos, random, TrialSpawner.FlameParticle.decode(data).particleType);
                return;
            case LevelEvent.PARTICLES_TRIAL_SPAWNER_DETECT_PLAYER /* 3013 */:
                this.level.playLocalSound(pos, SoundEvents.TRIAL_SPAWNER_DETECT_PLAYER, SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                TrialSpawner.addDetectPlayerParticles(this.level, pos, random, data, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER);
                return;
            case LevelEvent.ANIMATION_TRIAL_SPAWNER_EJECT_ITEM /* 3014 */:
                this.level.playLocalSound(pos, SoundEvents.TRIAL_SPAWNER_EJECT_ITEM, SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                TrialSpawner.addEjectItemParticles(this.level, pos, random);
                return;
            case LevelEvent.ANIMATION_VAULT_ACTIVATE /* 3015 */:
                BlockEntity blockEntity = this.level.getBlockEntity(pos);
                if (blockEntity instanceof VaultBlockEntity) {
                    VaultBlockEntity entity = (VaultBlockEntity) blockEntity;
                    VaultBlockEntity.Client.emitActivationParticles(this.level, entity.getBlockPos(), entity.getBlockState(), entity.getSharedData(), data == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SOUL_FIRE_FLAME);
                    this.level.playLocalSound(pos, SoundEvents.VAULT_ACTIVATE, SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                    return;
                }
                return;
            case LevelEvent.ANIMATION_VAULT_DEACTIVATE /* 3016 */:
                VaultBlockEntity.Client.emitDeactivationParticles(this.level, pos, data == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SOUL_FIRE_FLAME);
                this.level.playLocalSound(pos, SoundEvents.VAULT_DEACTIVATE, SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                return;
            case LevelEvent.ANIMATION_VAULT_EJECT_ITEM /* 3017 */:
                TrialSpawner.addEjectItemParticles(this.level, pos, random);
                return;
            case LevelEvent.ANIMATION_SPAWN_COBWEB /* 3018 */:
                for (int i11 = 0; i11 < 10; i11++) {
                    double velocityX4 = random.nextGaussian() * 0.02d;
                    double velocityY4 = random.nextGaussian() * 0.02d;
                    this.level.addParticle(ParticleTypes.POOF, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), velocityX4, velocityY4, random.nextGaussian() * 0.02d);
                }
                this.level.playLocalSound(pos, (Holder) SoundEvents.COBWEB.placeSound().orElseThrow(), SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                return;
            case LevelEvent.PARTICLES_TRIAL_SPAWNER_DETECT_PLAYER_OMINOUS /* 3019 */:
                this.level.playLocalSound(pos, SoundEvents.TRIAL_SPAWNER_DETECT_PLAYER, SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                TrialSpawner.addDetectPlayerParticles(this.level, pos, random, data, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS);
                return;
            case LevelEvent.PARTICLES_TRIAL_SPAWNER_BECOME_OMINOUS /* 3020 */:
                this.level.playLocalSound(pos, SoundEvents.TRIAL_SPAWNER_OMINOUS_ACTIVATE, SoundSource.BLOCKS, data == 0 ? 0.3f : 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                TrialSpawner.addDetectPlayerParticles(this.level, pos, random, 0, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS);
                TrialSpawner.addBecomeOminousParticles(this.level, pos, random);
                return;
            case LevelEvent.PARTICLES_TRIAL_SPAWNER_SPAWN_ITEM /* 3021 */:
                this.level.playLocalSound(pos, SoundEvents.TRIAL_SPAWNER_SPAWN_ITEM, SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f, true);
                TrialSpawner.addSpawnParticles(this.level, pos, random, TrialSpawner.FlameParticle.decode(data).particleType);
                return;
            default:
                return;
        }
    }

    private void singleBlockTeleportationParticles(final BlockPos pos, final RandomSource random, final BlockPos toPos) {
        for (int particle = 0; particle < 128; particle++) {
            double randomDistance = random.nextDouble();
            float velocityX = (random.nextFloat() - 0.5f) * 0.2f;
            float velocityY = (random.nextFloat() - 0.5f) * 0.2f;
            float velocityZ = (random.nextFloat() - 0.5f) * 0.2f;
            double x = Mth.lerp(randomDistance, toPos.getX(), pos.getX()) + (random.nextDouble() - 0.5d) + 0.5d;
            double y = (Mth.lerp(randomDistance, toPos.getY(), pos.getY()) + random.nextDouble()) - 0.5d;
            double z = Mth.lerp(randomDistance, toPos.getZ(), pos.getZ()) + (random.nextDouble() - 0.5d) + 0.5d;
            this.level.addParticle(ParticleTypes.PORTAL, x, y, z, velocityX, velocityY, velocityZ);
        }
    }

    private void shootParticles(final int data, final BlockPos pos, final RandomSource random, final SimpleParticleType particle) {
        Direction direction = Direction.from3DDataValue(data);
        int normalX = direction.getStepX();
        int normalY = direction.getStepY();
        int normalZ = direction.getStepZ();
        for (int i = 0; i < 10; i++) {
            double pow = (random.nextDouble() * 0.2d) + 0.01d;
            double x = pos.getX() + (normalX * 0.6d) + 0.5d + (normalX * 0.01d) + ((random.nextDouble() - 0.5d) * normalZ * 0.5d);
            double y = pos.getY() + (normalY * 0.6d) + 0.5d + (normalY * 0.01d) + ((random.nextDouble() - 0.5d) * normalY * 0.5d);
            double z = pos.getZ() + (normalZ * 0.6d) + 0.5d + (normalZ * 0.01d) + ((random.nextDouble() - 0.5d) * normalX * 0.5d);
            double velocityX = (normalX * pow) + (random.nextGaussian() * 0.01d);
            double velocityY = (normalY * pow) + (random.nextGaussian() * 0.01d);
            double velocityZ = (normalZ * pow) + (random.nextGaussian() * 0.01d);
            this.level.addParticle(particle, x, y, z, velocityX, velocityY, velocityZ);
        }
    }

    private void playJukeboxSong(final Holder<JukeboxSong> songHolder, final BlockPos pos) {
        stopJukeboxSong(pos);
        JukeboxSong song = songHolder.value();
        SoundEvent sound = song.soundEvent().value();
        SoundInstance instance = SimpleSoundInstance.forJukeboxSong(sound, Vec3.atCenterOf(pos));
        this.playingJukeboxSongs.put(pos, instance);
        this.minecraft.getSoundManager().play(instance);
        this.minecraft.gui.hud.setNowPlaying(song.description());
        notifyNearbyEntities(this.level, pos, true);
    }

    private void stopJukeboxSong(final BlockPos pos) {
        SoundInstance removedInstance = this.playingJukeboxSongs.remove(pos);
        if (removedInstance != null) {
            this.minecraft.getSoundManager().stop(removedInstance);
        }
    }

    private void stopJukeboxSongAndNotifyNearby(final BlockPos pos) {
        stopJukeboxSong(pos);
        notifyNearbyEntities(this.level, pos, false);
    }

    private void notifyNearbyEntities(final Level level, final BlockPos pos, final boolean isPlaying) {
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0d));
        for (LivingEntity entity : entities) {
            entity.setRecordPlayingNearby(pos, isPlaying);
        }
    }

    private void potionSplashParticles(final ParticleType<SpellParticleOption> particleType, final BlockPos pos, final int data, final RandomSource random) {
        Vec3 particlePos = Vec3.atBottomCenterOf(pos);
        ItemParticleOption breakParticle = new ItemParticleOption(ParticleTypes.ITEM, Items.SPLASH_POTION);
        for (int i = 0; i < 8; i++) {
            this.level.addParticle(breakParticle, particlePos.x, particlePos.y, particlePos.z, random.nextGaussian() * 0.15d, random.nextDouble() * 0.2d, random.nextGaussian() * 0.15d);
        }
        float red = ((data >> 16) & 255) / 255.0f;
        float green = ((data >> 8) & 255) / 255.0f;
        float blue = ((data >> 0) & 255) / 255.0f;
        for (int i2 = 0; i2 < 100; i2++) {
            double dist = random.nextDouble() * 4.0d;
            double angle = random.nextDouble() * 3.141592653589793d * 2.0d;
            double velocityX = Math.cos(angle) * dist;
            double velocityY = 0.01d + (random.nextDouble() * 0.5d);
            double velocityZ = Math.sin(angle) * dist;
            float randomBrightness = 0.75f + (random.nextFloat() * 0.25f);
            SpellParticleOption particle = SpellParticleOption.create(particleType, red * randomBrightness, green * randomBrightness, blue * randomBrightness, (float) dist);
            this.level.addParticle(particle, particlePos.x + (velocityX * 0.1d), particlePos.y + 0.3d, particlePos.z + (velocityZ * 0.1d), velocityX, velocityY, velocityZ);
        }
    }
}
