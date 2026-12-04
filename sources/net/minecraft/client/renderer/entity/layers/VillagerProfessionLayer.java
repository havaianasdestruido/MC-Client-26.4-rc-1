package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.IOException;
import java.util.Optional;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerLikeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerDataHolderRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.VillagerMetadataSection;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;

/* JADX WARN: Incorrect field signature: TM; */
/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/VillagerProfessionLayer.class */
public class VillagerProfessionLayer<S extends LivingEntityRenderState & VillagerDataHolderRenderState, M extends EntityModel<S> & VillagerLikeModel<S>> extends RenderLayer<S, M> {
    private static final Int2ObjectMap<Identifier> LEVEL_LOCATIONS = (Int2ObjectMap) Util.make(new Int2ObjectOpenHashMap(), map -> {
        map.put(1, Identifier.withDefaultNamespace("stone"));
        map.put(2, Identifier.withDefaultNamespace("iron"));
        map.put(3, Identifier.withDefaultNamespace("gold"));
        map.put(4, Identifier.withDefaultNamespace("emerald"));
        map.put(5, Identifier.withDefaultNamespace("diamond"));
    });
    private final Object2ObjectMap<ResourceKey<VillagerType>, VillagerMetadataSection.Hat> typeHatCache;
    private final Object2ObjectMap<ResourceKey<VillagerProfession>, VillagerMetadataSection.Hat> professionHatCache;
    private final ResourceManager resourceManager;
    private final String path;
    private final EntityModel noHatModel;
    private final EntityModel noHatBabyModel;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public /* bridge */ /* synthetic */ void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final EntityRenderState state, final float yRot, final float xRot) {
        submit(poseStack, submitNodeCollector, lightCoords, (int) ((LivingEntityRenderState) state), yRot, xRot);
    }

    /* JADX WARN: Incorrect types in method signature: (Lnet/minecraft/client/renderer/entity/RenderLayerParent<TS;TM;>;Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/lang/String;TM;TM;)V */
    public VillagerProfessionLayer(final RenderLayerParent renderer, final ResourceManager resourceManager, final String path, final EntityModel noHatModel, final EntityModel noHatBabyModel) {
        super(renderer);
        this.typeHatCache = new Object2ObjectOpenHashMap();
        this.professionHatCache = new Object2ObjectOpenHashMap();
        this.resourceManager = resourceManager;
        this.path = path;
        this.noHatModel = noHatModel;
        this.noHatBabyModel = noHatBabyModel;
    }

    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final S state, final float yRot, final float xRot) {
        VillagerData villagerData;
        if (state.isInvisible || (villagerData = state.getVillagerData()) == null) {
            return;
        }
        Holder<VillagerType> type = villagerData.type();
        Holder<VillagerProfession> profession = villagerData.profession();
        VillagerMetadataSection.Hat typeHat = getHatData(this.typeHatCache, ChunkRegionIoEvent.Fields.TYPE, type);
        VillagerMetadataSection.Hat professionHat = getHatData(this.professionHatCache, "profession", profession);
        EntityModel parentModel = getParentModel();
        Identifier typeTexture = getIdentifier(state.isBaby ? "baby" : ChunkRegionIoEvent.Fields.TYPE, type);
        boolean typeHatVisible = professionHat == VillagerMetadataSection.Hat.NONE || (professionHat == VillagerMetadataSection.Hat.PARTIAL && typeHat != VillagerMetadataSection.Hat.FULL);
        renderColoredCutoutModel(typeHatVisible ? parentModel : state.isBaby ? this.noHatBabyModel : this.noHatModel, typeTexture, poseStack, submitNodeCollector, lightCoords, state, -1, 1);
        if (!profession.is(VillagerProfession.NONE) && !state.isBaby) {
            Identifier professionTexture = getIdentifier("profession", (Holder<?>) profession);
            renderColoredCutoutModel(parentModel, professionTexture, poseStack, submitNodeCollector, lightCoords, state, -1, 2);
            if (!profession.is(VillagerProfession.NITWIT)) {
                Identifier professionLevelTexture = getIdentifier("profession_level", (Identifier) LEVEL_LOCATIONS.get(Math.clamp(villagerData.level(), 1, LEVEL_LOCATIONS.size())));
                renderColoredCutoutModel(parentModel, professionLevelTexture, poseStack, submitNodeCollector, lightCoords, state, -1, 3);
            }
        }
    }

    private Identifier getIdentifier(final String type, final Identifier key) {
        return key.withPath(keyPath -> {
            return "textures/entity/" + this.path + "/" + type + "/" + keyPath + ".png";
        });
    }

    private Identifier getIdentifier(final String type, final Holder<?> holder) {
        return (Identifier) holder.unwrapKey().map(k -> {
            return getIdentifier(type, k.identifier());
        }).orElse(MissingTextureAtlasSprite.getLocation());
    }

    public <K> VillagerMetadataSection.Hat getHatData(final Object2ObjectMap<ResourceKey<K>, VillagerMetadataSection.Hat> cache, final String name, final Holder<K> holder) {
        ResourceKey<K> key = holder.unwrapKey().orElse(null);
        if (key == null) {
            return VillagerMetadataSection.Hat.NONE;
        }
        return (VillagerMetadataSection.Hat) cache.computeIfAbsent(key, k -> {
            return (VillagerMetadataSection.Hat) this.resourceManager.getResource(getIdentifier(name, key.identifier())).flatMap(resource -> {
                try {
                    return resource.metadata().getSection(VillagerMetadataSection.TYPE).map((v0) -> {
                        return v0.hat();
                    });
                } catch (IOException e) {
                    return Optional.empty();
                }
            }).orElse(VillagerMetadataSection.Hat.NONE);
        });
    }
}
