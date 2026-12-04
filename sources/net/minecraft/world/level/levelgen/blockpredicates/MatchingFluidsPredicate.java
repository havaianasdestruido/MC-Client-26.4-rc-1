package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/MatchingFluidsPredicate.class */
public class MatchingFluidsPredicate extends StateTestingPredicate {
    public static final MapCodec<MatchingFluidsPredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return stateTestingCodec(i).and(i.group(RegistryCodecs.holderSet(Registries.FLUID).fieldOf("fluids").forGetter(c -> {
            return c.fluids;
        }), StatePropertiesPredicate.CODEC.optionalFieldOf(StructureTemplate.BLOCK_TAG_STATE, StatePropertiesPredicate.EMPTY).forGetter(c2 -> {
            return c2.statePredicate;
        }))).apply(i, MatchingFluidsPredicate::new);
    });
    private final HolderSet<Fluid> fluids;
    private final StatePropertiesPredicate statePredicate;

    public MatchingFluidsPredicate(final Vec3i offset, final HolderSet<Fluid> fluids, final StatePropertiesPredicate statePredicate) {
        super(offset);
        this.fluids = fluids;
        this.statePredicate = statePredicate;
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.StateTestingPredicate
    protected boolean test(final BlockState state) {
        FluidState fluidState = state.getFluidState();
        if (!fluidState.is((HolderSet) this.fluids)) {
            return false;
        }
        return this.statePredicate.matches(fluidState);
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_FLUIDS;
    }
}
