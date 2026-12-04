package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/numeric/CompassAngleState.class */
public class CompassAngleState extends NeedleDirectionHelper {
    public static final MapCodec<CompassAngleState> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.BOOL.optionalFieldOf("wobble", true).forGetter((v0) -> {
            return v0.wobble();
        }), CompassTarget.CODEC.fieldOf(JigsawBlockEntity.TARGET).forGetter((v0) -> {
            return v0.target();
        })).apply(i, (v1, v2) -> {
            return new CompassAngleState(v1, v2);
        });
    });
    private final NeedleDirectionHelper.Wobbler wobbler;
    private final NeedleDirectionHelper.Wobbler noTargetWobbler;
    private final CompassTarget compassTarget;
    private final RandomSource random;

    public CompassAngleState(final boolean wobble, final CompassTarget compassTarget) {
        super(wobble);
        this.random = RandomSource.create();
        this.wobbler = newWobbler(0.8f);
        this.noTargetWobbler = newWobbler(0.8f);
        this.compassTarget = compassTarget;
    }

    @Override // net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper
    protected float calculate(final ItemStack itemStack, final ClientLevel level, final int seed, final ItemOwner owner) {
        GlobalPos compassTargetPos = this.compassTarget.get(level, itemStack, owner);
        long gameTime = level.getGameTime();
        if (!isValidCompassTargetPos(owner, compassTargetPos)) {
            return getRandomlySpinningRotation(seed, gameTime);
        }
        return getRotationTowardsCompassTarget(owner, gameTime, compassTargetPos.pos());
    }

    private float getRandomlySpinningRotation(final int seed, final long gameTime) {
        if (this.noTargetWobbler.shouldUpdate(gameTime)) {
            this.noTargetWobbler.update(gameTime, this.random.nextFloat());
        }
        float targetRotation = this.noTargetWobbler.rotation() + (hash(seed) / 2.14748365E9f);
        return Mth.positiveModulo(targetRotation, 1.0f);
    }

    private float getRotationTowardsCompassTarget(final ItemOwner owner, final long gameTime, final BlockPos compassTargetPos) {
        float targetRotation;
        float angleToTarget = (float) getAngleFromEntityToPos(owner, compassTargetPos);
        float ownerYRotation = getWrappedVisualRotationY(owner);
        LivingEntity entity = owner.asLivingEntity();
        if (entity instanceof Player) {
            Player player = (Player) entity;
            if (player.isLocalPlayer() && player.level().tickRateManager().runsNormally()) {
                if (this.wobbler.shouldUpdate(gameTime)) {
                    this.wobbler.update(gameTime, 0.5f - (ownerYRotation - 0.25f));
                }
                targetRotation = angleToTarget + this.wobbler.rotation();
                return Mth.positiveModulo(targetRotation, 1.0f);
            }
        }
        targetRotation = 0.5f - ((ownerYRotation - 0.25f) - angleToTarget);
        return Mth.positiveModulo(targetRotation, 1.0f);
    }

    private static boolean isValidCompassTargetPos(final ItemOwner owner, final GlobalPos positionToPointTo) {
        return positionToPointTo != null && positionToPointTo.dimension() == owner.level().dimension() && positionToPointTo.pos().distToCenterSqr(owner.position()) >= 9.999999747378752E-6d;
    }

    private static double getAngleFromEntityToPos(final ItemOwner owner, final BlockPos position) {
        Vec3 target = Vec3.atCenterOf(position);
        Vec3 ownerPosition = owner.position();
        return Math.atan2(target.z() - ownerPosition.z(), target.x() - ownerPosition.x()) / 6.2831854820251465d;
    }

    private static float getWrappedVisualRotationY(final ItemOwner owner) {
        return Mth.positiveModulo(owner.getVisualRotationYInDegrees() / 360.0f, 1.0f);
    }

    private static int hash(final int input) {
        return input * 1327217883;
    }

    protected CompassTarget target() {
        return this.compassTarget;
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/numeric/CompassAngleState$CompassTarget.class */
    public enum CompassTarget implements StringRepresentable {
        NONE("none") { // from class: net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget.1
            @Override // net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget
            public GlobalPos get(final ClientLevel level, final ItemStack itemStack, final ItemOwner owner) {
                return null;
            }
        },
        LODESTONE("lodestone") { // from class: net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget.2
            @Override // net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget
            public GlobalPos get(final ClientLevel level, final ItemStack itemStack, final ItemOwner owner) {
                LodestoneTracker tracker = (LodestoneTracker) itemStack.get(DataComponents.LODESTONE_TRACKER);
                if (tracker != null) {
                    return tracker.target().orElse(null);
                }
                return null;
            }
        },
        SPAWN("spawn") { // from class: net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget.3
            @Override // net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget
            public GlobalPos get(final ClientLevel level, final ItemStack itemStack, final ItemOwner owner) {
                return level.getRespawnData().globalPos();
            }
        },
        RECOVERY("recovery") { // from class: net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget.4
            @Override // net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget
            public GlobalPos get(final ClientLevel level, final ItemStack itemStack, final ItemOwner owner) {
                LivingEntity entity = owner == null ? null : owner.asLivingEntity();
                if (entity instanceof Player) {
                    Player player = (Player) entity;
                    return player.getLastDeathLocation().orElse(null);
                }
                return null;
            }
        };
        
        public static final Codec<CompassTarget> CODEC = StringRepresentable.fromEnum(CompassTarget::values);
        private final String name;

        public abstract GlobalPos get(final ClientLevel level, final ItemStack itemStack, final ItemOwner entity);

        CompassTarget(final String name) {
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}
