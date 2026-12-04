package net.minecraft.world.level.material;

import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;

/* loaded from: client (1).jar:net/minecraft/world/level/material/Fluids.class */
public class Fluids {
    public static final Fluid EMPTY = register(FluidIds.EMPTY, new EmptyFluid(Fluid.Properties.of()));
    public static final FlowingFluid WATER = (FlowingFluid) register(FluidIds.WATER, new WaterFluid(Fluid.Properties.of().bucketItem(ItemIds.WATER_BUCKET).soundEvent(SoundEvents.BUCKET_FILL).dripParticle(ParticleTypes.DRIPPING_WATER).explosionResistance(100.0f).drag(0.8f).fogType(FogType.WATER).useCameraPositionForFogDetection().fallDistanceMultiplier(0.0f).dripstoneTransferProbability(0.17578125d).pathfindable()));
    public static final FlowingFluid LAVA = (FlowingFluid) register(FluidIds.LAVA, new LavaFluid(Fluid.Properties.of().bucketItem(ItemIds.LAVA_BUCKET).soundEvent(SoundEvents.BUCKET_FILL_LAVA).dripParticle(ParticleTypes.DRIPPING_LAVA).explosionResistance(100.0f).randomTicking().drag(0.5f).fogType(FogType.LAVA).fallDistanceMultiplier(0.5f).dripstoneTransferProbability(0.05859375d)));

    static {
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            UnmodifiableIterator it = fluid.getStateDefinition().getPossibleStates().iterator();
            while (it.hasNext()) {
                FluidState state = (FluidState) it.next();
                Fluid.FLUID_STATE_REGISTRY.add(state);
            }
        }
    }

    private static <T extends Fluid> T register(final ResourceKey<Fluid> id, final T fluid) {
        return (T) Registry.register(BuiltInRegistries.FLUID, id, fluid);
    }
}
