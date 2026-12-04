package net.minecraft.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/SpriteSet.class */
public interface SpriteSet {
    TextureAtlasSprite get(final int index, final int max);

    TextureAtlasSprite get(RandomSource random);

    TextureAtlasSprite first();

    int size();
}
