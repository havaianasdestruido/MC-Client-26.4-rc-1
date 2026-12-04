package net.minecraft.world.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/EntityFluidInteraction.class */
public class EntityFluidInteraction {
    private final List<Tracker> fluidTrackers = new ArrayList();

    public boolean update(final Entity entity, final boolean ignoreCurrent) {
        this.fluidTrackers.removeIf((v0) -> {
            return v0.reset();
        });
        AABB box = entity.getFluidInteractionBox();
        if (box == null) {
            return false;
        }
        int x0 = Mth.floor(box.minX);
        int y0 = Mth.floor(box.minY);
        int z0 = Mth.floor(box.minZ);
        int x1 = Mth.ceil(box.maxX) - 1;
        int y1 = Mth.ceil(box.maxY) - 1;
        int z1 = Mth.ceil(box.maxZ) - 1;
        if (!hasFluidAndLoaded(entity.level(), x0 - 1, y0, z0 - 1, x1 + 1, y1, z1 + 1)) {
            return false;
        }
        double entityY = entity.getBoundingBox().minY;
        int eyeBlockX = entity.getBlockX();
        double eyeY = entity.getEyeY();
        int eyeBlockZ = entity.getBlockZ();
        Holder<Fluid> lastFluidType = null;
        Tracker tracker = null;
        CurrentAccumulator current = null;
        BlockGetter level = entity.level();
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    mutablePos.set(x, y, z);
                    FluidState fluidState = level.getFluidState(mutablePos);
                    if (!fluidState.isEmpty()) {
                        double fluidBottom = mutablePos.getY();
                        double fluidTop = fluidBottom + fluidState.getHeight(level, mutablePos);
                        if (fluidTop >= box.minY) {
                            Holder<Fluid> fluidType = fluidState.typeHolder();
                            if (fluidType != lastFluidType) {
                                lastFluidType = fluidType;
                                tracker = getOrCreateTrackerFor(fluidType);
                                if (!ignoreCurrent) {
                                    current = tracker.getOrCreateCurrentAccumulator();
                                }
                            }
                            tracker.pos = mutablePos.immutable();
                            if (x == eyeBlockX && z == eyeBlockZ && eyeY >= fluidBottom) {
                                double fluidTopForCamera = fluidBottom + fluidState.getHeightForCamera(level, mutablePos);
                                if (eyeY <= fluidTopForCamera) {
                                    tracker.eyesInside = true;
                                }
                            }
                            tracker.height = Math.max(fluidTop - entityY, tracker.height);
                            if (current != null) {
                                Vec3 flow = fluidState.getFlow(level, mutablePos);
                                current.height = Math.max(tracker.height, current.height);
                                if (current.height < 0.4d) {
                                    flow = flow.scale(current.height);
                                }
                                current.accumulate(flow);
                            }
                        }
                    }
                }
            }
        }
        return lastFluidType != null;
    }

    private static boolean hasFluidAndLoaded(final Level level, final int x0, final int y0, final int z0, final int x1, final int y1, final int z1) {
        int sectionX0 = SectionPos.blockToSectionCoord(x0);
        int sectionY0 = SectionPos.blockToSectionCoord(y0);
        int sectionZ0 = SectionPos.blockToSectionCoord(z0);
        int sectionX1 = SectionPos.blockToSectionCoord(x1);
        int sectionY1 = SectionPos.blockToSectionCoord(y1);
        int sectionZ1 = SectionPos.blockToSectionCoord(z1);
        boolean hasFluid = false;
        for (int chunkZ = sectionZ0; chunkZ <= sectionZ1; chunkZ++) {
            for (int chunkX = sectionX0; chunkX <= sectionX1; chunkX++) {
                ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
                if (chunk == null) {
                    return false;
                }
                LevelChunkSection[] sections = chunk.getSections();
                for (int sectionY = sectionY0; sectionY <= sectionY1; sectionY++) {
                    int sectionIndex = chunk.getSectionIndexFromSectionY(sectionY);
                    if (sectionIndex >= 0 && sectionIndex < sections.length) {
                        hasFluid |= sections[sectionIndex].hasFluid();
                    }
                }
            }
        }
        return hasFluid;
    }

    private Tracker getOrCreateTrackerFor(final Holder<Fluid> fluidType) {
        for (Tracker tracker : this.fluidTrackers) {
            if (tracker.fluidType.equals(fluidType)) {
                return tracker;
            }
        }
        Tracker tracker2 = new Tracker(fluidType);
        this.fluidTrackers.add(tracker2);
        return tracker2;
    }

    public void applyCurrentsTo(final Entity entity) {
        if (this.fluidTrackers.isEmpty()) {
            return;
        }
        Vec3 impulse = Vec3.ZERO;
        for (Tracker fluidTracker : this.fluidTrackers) {
            CurrentAccumulator current = fluidTracker.getCurrentAccumulator();
            if (current != null) {
                double flowScale = fluidTracker.fluidType.value().getFlowScale(entity.level());
                Vec3 impulseForFluid = current.getImpulse(entity, flowScale);
                impulse = impulse.add(impulseForFluid);
            }
        }
        Vec3 oldMovement = entity.getDeltaMovement();
        if (Mth.lengthSquared(oldMovement.x + impulse.x, oldMovement.z + impulse.z) < 9.0E-6d && impulse.length() > 9.999999747378752E-6d && impulse.length() < 0.0045000000000000005d) {
            impulse = impulse.normalize().scale(0.0045000000000000005d);
        }
        entity.addDeltaMovement(impulse);
    }

    public BlockPos getFluidPos(final TagKey<Fluid> fluid) {
        for (Tracker tracker : this.fluidTrackers) {
            if (tracker.fluidType.is(fluid)) {
                return tracker.pos;
            }
        }
        return null;
    }

    public double getFluidHeight(final TagKey<Fluid> fluid) {
        double height = 0.0d;
        for (Tracker tracker : this.fluidTrackers) {
            if (tracker.height > height && tracker.fluidType.is(fluid)) {
                height = tracker.height;
            }
        }
        return height;
    }

    public boolean isInFluid(final TagKey<Fluid> fluid) {
        for (Tracker tracker : this.fluidTrackers) {
            if (tracker.fluidType.is(fluid) && tracker.height > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                return true;
            }
        }
        return false;
    }

    @Deprecated
    public boolean isInFluid(final ResourceKey<Fluid> fluid) {
        for (Tracker tracker : this.fluidTrackers) {
            if (tracker.fluidType.is(fluid) && tracker.height > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                return true;
            }
        }
        return false;
    }

    public boolean isInFluid() {
        for (Tracker tracker : this.fluidTrackers) {
            if (tracker.height > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                return true;
            }
        }
        return false;
    }

    public boolean isEyeInFluid(final TagKey<Fluid> fluid) {
        for (Tracker tracker : this.fluidTrackers) {
            if (tracker.eyesInside && tracker.fluidType.is(fluid)) {
                return true;
            }
        }
        return false;
    }

    public boolean isEyeInFluid(final ResourceKey<Fluid> fluid) {
        for (Tracker tracker : this.fluidTrackers) {
            if (tracker.eyesInside && tracker.fluidType.is(fluid)) {
                return true;
            }
        }
        return false;
    }

    public void forEnteredFluids(final Consumer<Holder<Fluid>> onEnterFluid) {
        for (Tracker fluidTracker : this.fluidTrackers) {
            if (!fluidTracker.wasInFluid && fluidTracker.height > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                onEnterFluid.accept(fluidTracker.fluidType);
            }
        }
    }

    public List<Holder<Fluid>> getFluidsToJumpIn(final double fluidJumpThreshold) {
        List<Holder<Fluid>> fluidsToJumpIn = new ArrayList<>();
        for (Tracker fluidTracker : this.fluidTrackers) {
            if (fluidTracker.height > fluidJumpThreshold) {
                fluidsToJumpIn.add(fluidTracker.fluidType);
            }
        }
        return fluidsToJumpIn;
    }

    public OptionalDouble getDrag() {
        double maxDrag = Double.POSITIVE_INFINITY;
        for (Tracker fluidTracker : this.fluidTrackers) {
            if (fluidTracker.height > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                float drag = fluidTracker.fluidType.value().getDrag();
                if (drag < maxDrag) {
                    maxDrag = drag;
                }
            }
        }
        return maxDrag == Double.POSITIVE_INFINITY ? OptionalDouble.empty() : OptionalDouble.of(maxDrag);
    }

    public float getFallDistanceMultiplier() {
        float fallDistanceMultiplier = 1.0f;
        for (Tracker fluidTracker : this.fluidTrackers) {
            float fluidFallDistanceMultiplier = fluidTracker.fluidType.value().getFallDistanceMultiplier();
            if (fluidTracker.touchedWhileMoving && fluidFallDistanceMultiplier == 0.0f) {
                return 0.0f;
            }
            if (fluidTracker.height > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                fallDistanceMultiplier = Math.min(fallDistanceMultiplier, fluidFallDistanceMultiplier);
            }
        }
        return fallDistanceMultiplier;
    }

    public void visitedFluidDuringMovement(final Fluid type) {
        Tracker fluidTracker = getOrCreateTrackerFor(type.builtInRegistryHolder());
        fluidTracker.touchedWhileMoving = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/EntityFluidInteraction$Tracker.class */
    public static class Tracker {
        private final Holder<Fluid> fluidType;
        private boolean wasInFluid;
        private BlockPos pos;
        private double height;
        private boolean eyesInside;
        private boolean touchedWhileMoving;
        private CurrentAccumulator currentAccumulator;

        public Tracker(final Holder<Fluid> fluidType) {
            this.fluidType = fluidType;
        }

        public boolean reset() {
            if (this.height == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && !this.eyesInside) {
                return true;
            }
            this.wasInFluid = true;
            this.pos = null;
            this.height = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            this.eyesInside = false;
            this.touchedWhileMoving = false;
            if (this.currentAccumulator != null) {
                this.currentAccumulator.reset();
                return false;
            }
            return false;
        }

        public CurrentAccumulator getOrCreateCurrentAccumulator() {
            if (this.currentAccumulator == null) {
                this.currentAccumulator = new CurrentAccumulator();
            }
            return this.currentAccumulator;
        }

        public CurrentAccumulator getCurrentAccumulator() {
            return this.currentAccumulator;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/EntityFluidInteraction$CurrentAccumulator.class */
    public static class CurrentAccumulator {
        private double height;
        private Vec3 accumulatedCurrent = Vec3.ZERO;
        private int currentCount;

        private CurrentAccumulator() {
        }

        public void reset() {
            this.height = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            this.accumulatedCurrent = Vec3.ZERO;
            this.currentCount = 0;
        }

        public void accumulate(final Vec3 flow) {
            this.accumulatedCurrent = this.accumulatedCurrent.add(flow);
            this.currentCount++;
        }

        public Vec3 getImpulse(final Entity entity, final double scale) {
            Vec3 impulse;
            if (this.currentCount == 0 || this.accumulatedCurrent.lengthSqr() < 9.999999747378752E-6d) {
                return Vec3.ZERO;
            }
            if (!(entity instanceof Player)) {
                impulse = this.accumulatedCurrent.normalize();
            } else {
                impulse = this.accumulatedCurrent.scale(1.0d / this.currentCount);
            }
            return impulse.scale(scale);
        }
    }
}
