package net.minecraft.client.renderer.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.special.BannerSpecialRenderer;
import net.minecraft.client.renderer.special.BellSpecialRenderer;
import net.minecraft.client.renderer.special.BookSpecialRenderer;
import net.minecraft.client.renderer.special.ChestSpecialRenderer;
import net.minecraft.client.renderer.special.ConduitSpecialRenderer;
import net.minecraft.client.renderer.special.CopperGolemStatueSpecialRenderer;
import net.minecraft.client.renderer.special.DecoratedPotSpecialRenderer;
import net.minecraft.client.renderer.special.EndCubeSpecialRenderer;
import net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.special.ShulkerBoxSpecialRenderer;
import net.minecraft.client.renderer.special.SkullSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.TridentSpecialRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/client/renderer/special/SpecialModelRenderers.class */
public class SpecialModelRenderers {
    public static final Codec<SpecialModelRenderer.Unbaked<?>> CODEC = BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, c -> {
        return c;
    });

    public static void bootstrap(final WritableRegistry<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<BellSpecialRenderer.Unbaked>>) registry, "bell", BellSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BannerSpecialRenderer.Unbaked>>) registry, "banner", BannerSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BookSpecialRenderer.Unbaked>>) registry, "book", BookSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ConduitSpecialRenderer.Unbaked>>) registry, "conduit", ConduitSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ChestSpecialRenderer.Unbaked>>) registry, "chest", ChestSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CopperGolemStatueSpecialRenderer.Unbaked>>) registry, "copper_golem_statue", CopperGolemStatueSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SkullSpecialRenderer.Unbaked>>) registry, PartNames.HEAD, SkullSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<PlayerHeadSpecialRenderer.Unbaked>>) registry, "player_head", PlayerHeadSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ShulkerBoxSpecialRenderer.Unbaked>>) registry, "shulker_box", ShulkerBoxSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ShieldSpecialRenderer.Unbaked>>) registry, "shield", ShieldSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TridentSpecialRenderer.Unbaked>>) registry, "trident", TridentSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DecoratedPotSpecialRenderer.Unbaked>>) registry, "decorated_pot", DecoratedPotSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EndCubeSpecialRenderer.Unbaked>>) registry, "end_cube", EndCubeSpecialRenderer.Unbaked.MAP_CODEC);
    }
}
