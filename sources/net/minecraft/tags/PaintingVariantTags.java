package net.minecraft.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;

/* loaded from: client (1).jar:net/minecraft/tags/PaintingVariantTags.class */
public class PaintingVariantTags {
    public static final TagKey<PaintingVariant> PLACEABLE = create("placeable");

    private PaintingVariantTags() {
    }

    private static TagKey<PaintingVariant> create(final String name) {
        return TagKey.create(Registries.PAINTING_VARIANT, Identifier.withDefaultNamespace(name));
    }
}
