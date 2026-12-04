package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/core/particles/ParticleType.class */
public abstract class ParticleType<T extends ParticleOptions> {
    private final boolean overrideLimiter;

    public abstract MapCodec<T> codec();

    public abstract StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec();

    /* JADX INFO: Access modifiers changed from: protected */
    public ParticleType(final boolean overrideLimiter) {
        this.overrideLimiter = overrideLimiter;
    }

    public boolean getOverrideLimiter() {
        return this.overrideLimiter;
    }
}
