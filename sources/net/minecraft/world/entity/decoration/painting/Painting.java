package net.minecraft.world.entity.decoration.painting;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/painting/Painting.class */
public class Painting extends HangingEntity {
    private static final EntityDataAccessor<Holder<PaintingVariant>> DATA_PAINTING_VARIANT_ID = SynchedEntityData.defineId(Painting.class, EntityDataSerializers.PAINTING_VARIANT);
    public static final float DEPTH = 0.0625f;

    public Painting(final EntityType<? extends Painting> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity, net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_PAINTING_VARIANT_ID, VariantUtils.getAny(registryAccess(), Registries.PAINTING_VARIANT));
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_PAINTING_VARIANT_ID.equals(accessor)) {
            recalculateBoundingBox();
            setOldPos();
        }
    }

    private void setVariant(final Holder<PaintingVariant> variant) {
        this.entityData.set(DATA_PAINTING_VARIANT_ID, variant);
    }

    public Holder<PaintingVariant> getVariant() {
        return (Holder) this.entityData.get(DATA_PAINTING_VARIANT_ID);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.PAINTING_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.PAINTING_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.PAINTING_VARIANT) {
            setVariant((Holder) castComponentValue(DataComponents.PAINTING_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    public static Optional<Painting> create(final Level level, final BlockPos pos, final Direction direction) {
        Painting candidate = new Painting(level, pos);
        List<Holder<PaintingVariant>> potentialVariants = new ArrayList<>();
        Iterable<Holder<T>> tagOrEmpty = level.registryAccess().lookupOrThrow((ResourceKey) Registries.PAINTING_VARIANT).getTagOrEmpty(PaintingVariantTags.PLACEABLE);
        Objects.requireNonNull(potentialVariants);
        tagOrEmpty.forEach((v1) -> {
            r1.add(v1);
        });
        if (potentialVariants.isEmpty()) {
            return Optional.empty();
        }
        candidate.setDirection(direction);
        potentialVariants.removeIf(variant -> {
            candidate.setVariant(variant);
            return !candidate.canBePlaced();
        });
        if (potentialVariants.isEmpty()) {
            return Optional.empty();
        }
        int largestPaintingAreaSize = potentialVariants.stream().mapToInt(Painting::variantArea).max().orElse(0);
        potentialVariants.removeIf(variant2 -> {
            return variantArea(variant2) < largestPaintingAreaSize;
        });
        Optional<Holder<PaintingVariant>> selectedVariant = Util.getRandomSafe(potentialVariants, candidate.random);
        if (selectedVariant.isEmpty()) {
            return Optional.empty();
        }
        candidate.setVariant(selectedVariant.get());
        candidate.setDirection(direction);
        return Optional.of(candidate);
    }

    private static int variantArea(final Holder<PaintingVariant> variant) {
        return variant.value().area();
    }

    private Painting(final Level level, final BlockPos blockPos) {
        super(EntityTypes.PAINTING, level, blockPos);
    }

    public Painting(final Level level, final BlockPos blockPos, final Direction direction, final Holder<PaintingVariant> variant) {
        this(level, blockPos);
        setVariant(variant);
        setDirection(direction);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        output.store("facing", Direction.LEGACY_ID_CODEC_2D, getDirection());
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, getVariant());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        Direction direction = (Direction) input.read("facing", Direction.LEGACY_ID_CODEC_2D).orElse(Direction.SOUTH);
        super.readAdditionalSaveData(input);
        setDirection(direction);
        VariantUtils.readVariant(input, Registries.PAINTING_VARIANT).ifPresent(this::setVariant);
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity
    protected AABB calculateBoundingBox(final BlockPos pos, final Direction direction) {
        Vec3 attachedToWall = Vec3.atCenterOf(pos).relative(direction, -0.46875d);
        PaintingVariant variant = getVariant().value();
        double horizontalOffset = offsetForPaintingSize(variant.width());
        double verticalOffset = offsetForPaintingSize(variant.height());
        Direction left = direction.getCounterClockWise();
        Vec3 position = attachedToWall.relative(left, horizontalOffset).relative(Direction.UP, verticalOffset);
        Direction.Axis axis = direction.getAxis();
        double xSize = axis == Direction.Axis.X ? 0.0625d : variant.width();
        double ySize = variant.height();
        double zSize = axis == Direction.Axis.Z ? 0.0625d : variant.width();
        return AABB.ofSize(position, xSize, ySize, zSize);
    }

    private double offsetForPaintingSize(final int size) {
        if (size % 2 == 0) {
            return 0.5d;
        }
        return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    public void dropItem(final ServerLevel level, final Entity causedBy) {
        if (!((Boolean) level.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
            return;
        }
        playSound(SoundEvents.PAINTING_BREAK);
        if (causedBy instanceof Player) {
            Player player = (Player) causedBy;
            if (player.hasInfiniteMaterials()) {
                return;
            }
        }
        ItemStack itemStack = new ItemStack(Items.PAINTING);
        itemStack.set(DataComponents.CUSTOM_NAME, getCustomName());
        spawnAtLocation(level, itemStack);
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity
    public void playPlacementSound() {
        playSound(SoundEvents.PAINTING_PLACE);
    }

    @Override // net.minecraft.world.entity.Entity
    public void snapTo(final double x, final double y, final double z, final float yRot, final float xRot) {
        setPos(x, y, z);
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.PAINTING);
    }
}
