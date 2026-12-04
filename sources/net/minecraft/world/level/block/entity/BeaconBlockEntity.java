package net.minecraft.world.level.block.entity;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BeaconBlockEntity.class */
public class BeaconBlockEntity extends BlockEntity implements MenuProvider, Nameable, BeaconBeamOwner {
    private static final int MAX_LEVELS = 4;
    private static final int LEVELS_NEEDED_FOR_SECONDARY = 4;
    public static final int DATA_LEVELS = 0;
    public static final int DATA_PRIMARY = 1;
    public static final int DATA_SECONDARY = 2;
    public static final int NUM_DATA_VALUES = 3;
    private static final int BLOCKS_CHECK_PER_TICK = 10;
    private static final String TAG_PRIMARY = "primary_effect";
    private static final String TAG_SECONDARY = "secondary_effect";
    private List<BeaconBeamOwner.Section> beamSections;
    private List<BeaconBeamOwner.Section> checkingBeamSections;
    private int levels;
    private int lastCheckY;
    private Holder<MobEffect> primaryPower;
    private Holder<MobEffect> secondaryPower;
    private Component name;
    private LockCode lockKey;
    private final ContainerData dataAccess;
    public static final List<List<Holder<MobEffect>>> BEACON_EFFECTS = List.of(List.of(MobEffects.SPEED, MobEffects.HASTE), List.of(MobEffects.RESISTANCE, MobEffects.JUMP_BOOST), List.of(MobEffects.STRENGTH), List.of(MobEffects.REGENERATION));
    private static final Set<Holder<MobEffect>> VALID_EFFECTS = (Set) BEACON_EFFECTS.stream().flatMap((v0) -> {
        return v0.stream();
    }).collect(Collectors.toSet());
    private static final Component DEFAULT_NAME = Component.translatable("container.beacon");

    private static Holder<MobEffect> filterEffect(final Holder<MobEffect> effect) {
        if (VALID_EFFECTS.contains(effect)) {
            return effect;
        }
        return null;
    }

    public BeaconBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.BEACON, worldPosition, blockState);
        this.beamSections = new ArrayList();
        this.checkingBeamSections = new ArrayList();
        this.lockKey = LockCode.NO_LOCK;
        this.dataAccess = new ContainerData(this) { // from class: net.minecraft.world.level.block.entity.BeaconBlockEntity.1
            final /* synthetic */ BeaconBlockEntity this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int get(final int dataId) {
                switch (dataId) {
                    case 0:
                        return this.this$0.levels;
                    case 1:
                        return BeaconMenu.encodeEffect(this.this$0.primaryPower);
                    case 2:
                        return BeaconMenu.encodeEffect(this.this$0.secondaryPower);
                    default:
                        return 0;
                }
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public void set(final int dataId, final int value) {
                switch (dataId) {
                    case 0:
                        this.this$0.levels = value;
                        return;
                    case 1:
                        if (!this.this$0.level.isClientSide() && !this.this$0.beamSections.isEmpty()) {
                            BeaconBlockEntity.playSound(this.this$0.level, this.this$0.worldPosition, SoundEvents.BEACON_POWER_SELECT);
                        }
                        this.this$0.primaryPower = BeaconBlockEntity.filterEffect(BeaconMenu.decodeEffect(value));
                        return;
                    case 2:
                        this.this$0.secondaryPower = BeaconBlockEntity.filterEffect(BeaconMenu.decodeEffect(value));
                        return;
                    default:
                        return;
                }
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int getCount() {
                return 3;
            }
        };
    }

    public static void tick(final Level level, final BlockPos pos, final BlockState selfState, final BeaconBlockEntity entity) {
        BlockPos checkPos;
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (entity.lastCheckY < y) {
            checkPos = pos;
            entity.checkingBeamSections = new ArrayList();
            entity.lastCheckY = checkPos.getY() - 1;
        } else {
            checkPos = new BlockPos(x, entity.lastCheckY + 1, z);
        }
        BeaconBeamOwner.Section lastBeamSection = entity.checkingBeamSections.isEmpty() ? null : entity.checkingBeamSections.get(entity.checkingBeamSections.size() - 1);
        int lastSetBlock = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        for (int i = 0; i < 10 && checkPos.getY() <= lastSetBlock; i++) {
            BlockState state = level.getBlockState(checkPos);
            Block block = state.getBlock();
            if (!(block instanceof BeaconBeamBlock)) {
                if (lastBeamSection != null && (state.getLightDampening() < 15 || state.is((BlockState) Blocks.BEDROCK))) {
                    lastBeamSection.increaseHeight();
                } else {
                    entity.checkingBeamSections.clear();
                    entity.lastCheckY = lastSetBlock;
                    break;
                }
            } else {
                BeaconBeamBlock beaconBeamBlock = (BeaconBeamBlock) block;
                int color = beaconBeamBlock.getColor();
                if (entity.checkingBeamSections.size() <= 1) {
                    lastBeamSection = new BeaconBeamOwner.Section(color);
                    entity.checkingBeamSections.add(lastBeamSection);
                } else if (lastBeamSection != null) {
                    if (color == lastBeamSection.getColor()) {
                        lastBeamSection.increaseHeight();
                    } else {
                        lastBeamSection = new BeaconBeamOwner.Section(ARGB.average(lastBeamSection.getColor(), color));
                        entity.checkingBeamSections.add(lastBeamSection);
                    }
                }
            }
            checkPos = checkPos.above();
            entity.lastCheckY++;
        }
        int previousLevels = entity.levels;
        if (level.getGameTime() % 80 == 0) {
            if (!entity.beamSections.isEmpty()) {
                entity.levels = updateBase(level, x, y, z);
            }
            if (entity.levels > 0 && !entity.beamSections.isEmpty()) {
                applyEffects(level, pos, entity.levels, entity.primaryPower, entity.secondaryPower);
                playSound(level, pos, SoundEvents.BEACON_AMBIENT);
            }
        }
        if (entity.lastCheckY >= lastSetBlock) {
            entity.lastCheckY = level.getMinY() - 1;
            boolean wasActive = previousLevels > 0;
            entity.beamSections = entity.checkingBeamSections;
            if (!level.isClientSide()) {
                boolean isActive = entity.levels > 0;
                if (!wasActive && isActive) {
                    playSound(level, pos, SoundEvents.BEACON_ACTIVATE);
                    for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(x, y, z, x, y - 4, z).inflate(10.0d, 5.0d, 10.0d))) {
                        CriteriaTriggers.CONSTRUCT_BEACON.trigger(player, entity.levels);
                    }
                } else if (wasActive && !isActive) {
                    playSound(level, pos, SoundEvents.BEACON_DEACTIVATE);
                }
            }
        }
    }

    private static int updateBase(final Level level, final int x, final int y, final int z) {
        int ly;
        int levels = 0;
        for (int step = 1; step <= 4 && (ly = y - step) >= level.getMinY(); step++) {
            boolean isOk = true;
            for (int lx = x - step; lx <= x + step && isOk; lx++) {
                int lz = z - step;
                while (true) {
                    if (lz <= z + step) {
                        if (level.getBlockState(new BlockPos(lx, ly, lz)).is((TagKey) BlockTags.BEACON_BASE_BLOCKS)) {
                            lz++;
                        } else {
                            isOk = false;
                            break;
                        }
                    } else {
                        break;
                    }
                }
            }
            if (!isOk) {
                break;
            }
            levels = step;
        }
        return levels;
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void setRemoved() {
        playSound(this.level, this.worldPosition, SoundEvents.BEACON_DEACTIVATE);
        super.setRemoved();
    }

    public static boolean validateEffects(final Holder<MobEffect> primary, final Holder<MobEffect> secondary, final int levels) {
        if (secondary != null && levels < 4) {
            return false;
        }
        int primaryLevel = getRequiredLevelsFor(primary);
        int secondaryLevel = getRequiredLevelsFor(secondary);
        if (primaryLevel > levels || secondaryLevel > levels || primaryLevel >= 4) {
            return false;
        }
        if (secondaryLevel != 0 && secondaryLevel < 4 && !primary.equals(secondary)) {
            return false;
        }
        return true;
    }

    private static int getRequiredLevelsFor(final Holder<MobEffect> effect) {
        if (effect == null) {
            return 0;
        }
        for (int i = 0; i < BEACON_EFFECTS.size(); i++) {
            List<Holder<MobEffect>> effectsForLevel = BEACON_EFFECTS.get(i);
            if (effectsForLevel.contains(effect)) {
                return i + 1;
            }
        }
        return Integer.MAX_VALUE;
    }

    private static void applyEffects(final Level level, final BlockPos worldPosition, final int levels, final Holder<MobEffect> primaryPower, final Holder<MobEffect> secondaryPower) {
        if (level.isClientSide() || primaryPower == null) {
            return;
        }
        double range = (levels * 10) + 10;
        int baseAmp = 0;
        if (levels >= 4 && Objects.equals(primaryPower, secondaryPower)) {
            baseAmp = 1;
        }
        int durationTicks = (9 + (levels * 2)) * 20;
        AABB bb = new AABB(worldPosition).inflate(range).expandTowards(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, level.getHeight(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        List<Player> players = level.getEntitiesOfClass(Player.class, bb);
        for (Player player : players) {
            player.addEffect(new MobEffectInstance(primaryPower, durationTicks, baseAmp, true, true));
        }
        if (levels >= 4 && !Objects.equals(primaryPower, secondaryPower) && secondaryPower != null) {
            for (Player player2 : players) {
                player2.addEffect(new MobEffectInstance(secondaryPower, durationTicks, 0, true, true));
            }
        }
    }

    public static void playSound(final Level level, final BlockPos worldPosition, final SoundEvent event) {
        level.playSound((Entity) null, worldPosition, event, SoundSource.BLOCKS);
    }

    @Override // net.minecraft.world.level.block.entity.BeaconBeamOwner
    public List<BeaconBeamOwner.Section> getBeamSections() {
        return this.levels == 0 ? ImmutableList.of() : this.beamSections;
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    private static void storeEffect(final ValueOutput output, final String field, final Holder<MobEffect> effect) {
        if (effect != null) {
            effect.unwrapKey().ifPresent(key -> {
                output.putString(field, key.identifier().toString());
            });
        }
    }

    private static Holder<MobEffect> loadEffect(final ValueInput input, final String field) {
        Optional read = input.read(field, BuiltInRegistries.MOB_EFFECT.holderByNameCodec());
        Set<Holder<MobEffect>> set = VALID_EFFECTS;
        Objects.requireNonNull(set);
        return (Holder) read.filter((v1) -> {
            return r1.contains(v1);
        }).orElse(null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.primaryPower = loadEffect(input, TAG_PRIMARY);
        this.secondaryPower = loadEffect(input, TAG_SECONDARY);
        this.name = parseCustomNameSafe(input, Entity.TAG_CUSTOM_NAME);
        this.lockKey = LockCode.fromTag(input);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        storeEffect(output, TAG_PRIMARY, this.primaryPower);
        storeEffect(output, TAG_SECONDARY, this.secondaryPower);
        output.putInt("Levels", this.levels);
        output.storeNullable(Entity.TAG_CUSTOM_NAME, ComponentSerialization.CODEC, this.name);
        this.lockKey.addToTag(output);
    }

    public void setCustomName(final Component name) {
        this.name = name;
    }

    @Override // net.minecraft.world.Nameable
    public Component getCustomName() {
        return this.name;
    }

    @Override // net.minecraft.world.inventory.MenuConstructor
    public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory, final Player player) {
        if (this.lockKey.canUnlock(player)) {
            return new BeaconMenu(containerId, inventory, this.dataAccess, ContainerLevelAccess.create(this.level, getBlockPos()));
        }
        BaseContainerBlockEntity.sendChestLockedNotifications(Vec3.atCenterOf(getBlockPos()), player, getDisplayName());
        return null;
    }

    @Override // net.minecraft.world.MenuProvider
    public Component getDisplayName() {
        return getName();
    }

    @Override // net.minecraft.world.Nameable
    public Component getName() {
        if (this.name != null) {
            return this.name;
        }
        return DEFAULT_NAME;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void applyImplicitComponents(final DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.name = (Component) components.get(DataComponents.CUSTOM_NAME);
        this.lockKey = (LockCode) components.getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.name);
        if (!this.lockKey.equals(LockCode.NO_LOCK)) {
            components.set(DataComponents.LOCK, this.lockKey);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard(Entity.TAG_CUSTOM_NAME);
        output.discard(LockCode.TAG_LOCK);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void setLevel(final Level level) {
        super.setLevel(level);
        this.lastCheckY = level.getMinY() - 1;
    }
}
