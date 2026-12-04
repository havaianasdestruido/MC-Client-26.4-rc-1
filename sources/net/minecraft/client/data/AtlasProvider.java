package net.minecraft.client.data;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SpriteMapper;
import net.minecraft.client.renderer.blockentity.BellRenderer;
import net.minecraft.client.renderer.blockentity.ConduitRenderer;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.equipment.trim.TrimMaterials;

/* loaded from: client (1).jar:net/minecraft/client/data/AtlasProvider.class */
public class AtlasProvider implements DataProvider {
    private static final Identifier TRIM_PALETTE_KEY = Identifier.withDefaultNamespace("trim_base");
    private final PackOutput.PathProvider pathProvider;

    public AtlasProvider(final PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "atlases");
    }

    private static SpriteSource forMaterial(final SpriteId sprite) {
        return new SingleFile(sprite.texture());
    }

    private static SpriteSource forMapper(final SpriteMapper mapper) {
        return new DirectoryLister(mapper.prefix(), mapper.prefix() + "/");
    }

    private static List<SpriteSource> simpleMapper(final SpriteMapper mapper) {
        return List.of(forMapper(mapper));
    }

    private static List<SpriteSource> noPrefixMapper(final String directory) {
        return List.of(new DirectoryLister(directory, LocalTime.ROOT_LOCALE));
    }

    private static List<SpriteSource> blocksList() {
        return List.of(forMapper(Sheets.BLOCKS_MAPPER), forMapper(ConduitRenderer.MAPPER), forMaterial(BellRenderer.BELL_TEXTURE), forMaterial(EnchantTableRenderer.BOOK_TEXTURE));
    }

    private static List<SpriteSource> itemsList() {
        return List.of(forMapper(Sheets.ITEMS_MAPPER), new PalettedPermutations(List.of(ItemModelGenerators.TRIM_PREFIX_HELMET, ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, ItemModelGenerators.TRIM_PREFIX_LEGGINGS, ItemModelGenerators.TRIM_PREFIX_BOOTS), TRIM_PALETTE_KEY, (Map) Arrays.stream(TrimMaterials.Palette.values()).collect(Collectors.toMap((v0) -> {
            return v0.suffix();
        }, (v0) -> {
            return v0.id();
        }))));
    }

    private static List<SpriteSource> bannerPatterns() {
        return List.of(forMapper(Sheets.BANNER_MAPPER));
    }

    private static List<SpriteSource> shieldPatterns() {
        return List.of(forMapper(Sheets.SHIELD_MAPPER));
    }

    private static List<SpriteSource> guiSprites() {
        return List.of(new DirectoryLister("gui/sprites", LocalTime.ROOT_LOCALE), new DirectoryLister("mob_effect", "mob_effect/"));
    }

    @Override // net.minecraft.data.DataProvider
    public CompletableFuture<?> run(final CachedOutput cache) {
        return CompletableFuture.allOf(storeAtlas(cache, AtlasIds.BANNER_PATTERNS, bannerPatterns()), storeAtlas(cache, AtlasIds.BLOCKS, blocksList()), storeAtlas(cache, AtlasIds.ITEMS, itemsList()), storeAtlas(cache, AtlasIds.CHESTS, simpleMapper(Sheets.CHEST_MAPPER)), storeAtlas(cache, AtlasIds.DECORATED_POT, simpleMapper(Sheets.DECORATED_POT_MAPPER)), storeAtlas(cache, AtlasIds.GUI, guiSprites()), storeAtlas(cache, AtlasIds.MAP_DECORATIONS, noPrefixMapper("map/decorations")), storeAtlas(cache, AtlasIds.PAINTINGS, noPrefixMapper("painting")), storeAtlas(cache, AtlasIds.PARTICLES, noPrefixMapper(UnbakedModel.PARTICLE_TEXTURE_REFERENCE)), storeAtlas(cache, AtlasIds.SHIELD_PATTERNS, shieldPatterns()), storeAtlas(cache, AtlasIds.SHULKER_BOXES, simpleMapper(Sheets.SHULKER_MAPPER)), storeAtlas(cache, AtlasIds.CELESTIALS, noPrefixMapper("environment/celestial")));
    }

    private CompletableFuture<?> storeAtlas(final CachedOutput cache, final Identifier atlasId, final List<SpriteSource> contents) {
        return DataProvider.saveStable(cache, SpriteSources.FILE_CODEC, contents, this.pathProvider.json(atlasId));
    }

    @Override // net.minecraft.data.DataProvider
    public String getName() {
        return "Atlas Definitions";
    }
}
