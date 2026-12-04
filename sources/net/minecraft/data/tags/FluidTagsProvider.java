package net.minecraft.data.tags;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;

/* loaded from: client (1).jar:net/minecraft/data/tags/FluidTagsProvider.class */
public class FluidTagsProvider extends TagsProvider<Fluid> {
    public FluidTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.FLUID, lookupProvider);
    }

    @Override // net.minecraft.data.tags.TagsProvider
    protected void addTags(final HolderLookup.Provider registries) {
        tag(FluidTags.WATER).add(FluidIds.WATER);
        tag(FluidTags.LAVA).add(FluidIds.LAVA);
        tag(FluidTags.SUPPORTS_SUGAR_CANE_ADJACENTLY).addTag(FluidTags.WATER);
        tag(FluidTags.SUPPORTS_LILY_PAD).add(FluidIds.WATER);
        tag(FluidTags.SUPPORTS_FROGSPAWN).add(FluidIds.WATER);
        tag(FluidTags.BUBBLE_COLUMN_CAN_OCCUPY).add(FluidIds.WATER);
        tag(FluidTags.AXOLOTL_TRIES_TO_FIND).add(FluidIds.WATER);
        tag(FluidTags.FROG_TRIES_TO_FIND_LAND_NEAR).add(FluidIds.WATER);
        tag(FluidTags.DOLPHIN_TRIES_TO_FIND).add(FluidIds.WATER);
        tag(FluidTags.ENTITY_FLOATABLE).addTag(FluidTags.WATER);
        tag(FluidTags.SWIMMABLE).add(FluidIds.WATER);
    }
}
