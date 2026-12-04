package net.minecraft.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

/* loaded from: client (1).jar:net/minecraft/tags/BlockSoundSetTags.class */
public interface BlockSoundSetTags {
    public static final TagKey<BlockSoundSet> SOUNDS_WOODEN = create("sounds_wooden");

    private static TagKey<BlockSoundSet> create(final String name) {
        return TagKey.create(Registries.BLOCK_SOUND_SET, Identifier.withDefaultNamespace(name));
    }
}
