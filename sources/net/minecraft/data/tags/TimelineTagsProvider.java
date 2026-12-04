package net.minecraft.data.tags;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TimelineTags;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.world.timeline.Timelines;

/* loaded from: client (1).jar:net/minecraft/data/tags/TimelineTagsProvider.class */
public class TimelineTagsProvider extends TagsProvider<Timeline> {
    public TimelineTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.TIMELINE, lookupProvider);
    }

    @Override // net.minecraft.data.tags.TagsProvider
    protected void addTags(final HolderLookup.Provider registries) {
        tag(TimelineTags.UNIVERSAL).add(Timelines.VILLAGER_SCHEDULE);
        tag(TimelineTags.IN_OVERWORLD).addTag(TimelineTags.UNIVERSAL).add(Timelines.OVERWORLD_DAY, Timelines.MOON, Timelines.EARLY_GAME);
        tag(TimelineTags.IN_NETHER).addTag(TimelineTags.UNIVERSAL);
        tag(TimelineTags.IN_END).addTag(TimelineTags.UNIVERSAL);
    }
}
