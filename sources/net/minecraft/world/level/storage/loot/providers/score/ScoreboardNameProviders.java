package net.minecraft.world.level.storage.loot.providers.score;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/score/ScoreboardNameProviders.class */
public class ScoreboardNameProviders {
    private static final Codec<ScoreboardNameProvider> TYPED_CODEC = BuiltInRegistries.LOOT_SCORE_PROVIDER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });
    public static final Codec<ScoreboardNameProvider> CODEC = Codec.lazyInitialized(() -> {
        return Codec.either(ContextScoreboardNameProvider.INLINE_CODEC, TYPED_CODEC).xmap(Either::unwrap, provider -> {
            if (provider instanceof ContextScoreboardNameProvider) {
                ContextScoreboardNameProvider context = (ContextScoreboardNameProvider) provider;
                return Either.left(context);
            }
            return Either.right(provider);
        });
    });

    public static void bootstrap(final WritableRegistry<MapCodec<? extends ScoreboardNameProvider>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<FixedScoreboardNameProvider>>) registry, "fixed", FixedScoreboardNameProvider.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ContextScoreboardNameProvider>>) registry, "context", ContextScoreboardNameProvider.MAP_CODEC);
    }
}
