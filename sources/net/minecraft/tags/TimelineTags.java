package net.minecraft.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.timeline.Timeline;

/* loaded from: client (1).jar:net/minecraft/tags/TimelineTags.class */
public interface TimelineTags {
    public static final TagKey<Timeline> UNIVERSAL = create("universal");
    public static final TagKey<Timeline> IN_OVERWORLD = create("in_overworld");
    public static final TagKey<Timeline> IN_NETHER = create("in_nether");
    public static final TagKey<Timeline> IN_END = create("in_end");

    private static TagKey<Timeline> create(final String name) {
        return TagKey.create(Registries.TIMELINE, Identifier.withDefaultNamespace(name));
    }
}
