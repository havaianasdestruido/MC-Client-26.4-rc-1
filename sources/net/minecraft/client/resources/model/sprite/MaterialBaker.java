package net.minecraft.client.resources.model.sprite;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.crypto.SigningCryptoUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/resources/model/sprite/MaterialBaker.class */
public class MaterialBaker {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final SpriteLoader.Preparations blockAtlas;
    private final SpriteLoader.Preparations itemAtlas;
    private final Material.Baked missingSprite;
    private final Material.Baked missingSpriteForceTranslucent;
    private final Multimap<String, Identifier> missingSprites = Multimaps.synchronizedMultimap(HashMultimap.create());
    private final Multimap<String, String> missingReferences = Multimaps.synchronizedMultimap(HashMultimap.create());
    private final Map<Material, Material.Baked> bakedMaterials = new ConcurrentHashMap();
    private final Function<Material, Material.Baked> bakerFunction = this::bake;

    public MaterialBaker(final SpriteLoader.Preparations blockAtlas, final SpriteLoader.Preparations itemAtlas) {
        this.blockAtlas = blockAtlas;
        this.itemAtlas = itemAtlas;
        this.missingSprite = new Material.Baked(blockAtlas.missing(), false);
        this.missingSpriteForceTranslucent = new Material.Baked(blockAtlas.missing(), true);
    }

    private Material.Baked replacementForMissingMaterial(final Material material) {
        return material.forceTranslucent() ? this.missingSpriteForceTranslucent : this.missingSprite;
    }

    public Material.Baked get(final Material material, final ModelDebugName name) {
        if (material.sprite().equals(MissingTextureAtlasSprite.getLocation())) {
            return replacementForMissingMaterial(material);
        }
        Material.Baked baked = this.bakedMaterials.computeIfAbsent(material, this.bakerFunction);
        if (baked == null) {
            this.missingSprites.put(name.debugName(), material.sprite());
            return replacementForMissingMaterial(material);
        }
        return baked;
    }

    private Material.Baked bake(final Material material) {
        Material.Baked itemMaterial = bakeForAtlas(material, this.itemAtlas);
        if (itemMaterial != null) {
            return itemMaterial;
        }
        return bakeForAtlas(material, this.blockAtlas);
    }

    private static Material.Baked bakeForAtlas(final Material material, final SpriteLoader.Preparations atlas) {
        TextureAtlasSprite sprite = atlas.getSprite(material.sprite());
        if (sprite != null) {
            return new Material.Baked(sprite, material.forceTranslucent());
        }
        return null;
    }

    public Material.Baked resolveSlot(final TextureSlots slots, final String id, final ModelDebugName name) {
        Material resolvedMaterial = slots.getMaterial(id);
        return resolvedMaterial != null ? get(resolvedMaterial, name) : reportMissingReference(id, name);
    }

    public Material.Baked reportMissingReference(final String reference, final ModelDebugName responsibleModel) {
        this.missingReferences.put(responsibleModel.debugName(), reference);
        return this.missingSprite;
    }

    public void logMissingTextures() {
        this.missingSprites.asMap().forEach(location, sprites -> {
            LOGGER.warn("Missing textures in model {}:\n{}", location, sprites.stream().sorted().map(sprite -> {
                return "    " + String.valueOf(sprite);
            }).collect(Collectors.joining(SigningCryptoUtils.MIME_LINE_SEPARATOR)));
        });
        this.missingReferences.asMap().forEach(location2, references -> {
            LOGGER.warn("Missing texture references in model {}:\n{}", location2, references.stream().sorted().map(reference -> {
                return "    " + reference;
            }).collect(Collectors.joining(SigningCryptoUtils.MIME_LINE_SEPARATOR)));
        });
    }
}
