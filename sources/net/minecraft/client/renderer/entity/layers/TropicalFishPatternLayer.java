package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.fish.TropicalFishLargeModel;
import net.minecraft.client.model.animal.fish.TropicalFishSmallModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.fish.TropicalFish;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/TropicalFishPatternLayer.class */
public class TropicalFishPatternLayer extends RenderLayer<TropicalFishRenderState, EntityModel<TropicalFishRenderState>> {
    private static final Identifier KOB_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_1.png");
    private static final Identifier SUNSTREAK_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_2.png");
    private static final Identifier SNOOPER_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_3.png");
    private static final Identifier DASHER_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_4.png");
    private static final Identifier BRINELY_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_5.png");
    private static final Identifier SPOTTY_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_6.png");
    private static final Identifier FLOPPER_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_1.png");
    private static final Identifier STRIPEY_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_2.png");
    private static final Identifier GLITTER_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_3.png");
    private static final Identifier BLOCKFISH_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_4.png");
    private static final Identifier BETTY_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_5.png");
    private static final Identifier CLAYFISH_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_6.png");
    private final TropicalFishSmallModel modelSmall;
    private final TropicalFishLargeModel modelLarge;

    public TropicalFishPatternLayer(final RenderLayerParent<TropicalFishRenderState, EntityModel<TropicalFishRenderState>> renderer, final EntityModelSet modelSet) {
        super(renderer);
        this.modelSmall = new TropicalFishSmallModel(modelSet.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL_PATTERN));
        this.modelLarge = new TropicalFishLargeModel(modelSet.bakeLayer(ModelLayers.TROPICAL_FISH_LARGE_PATTERN));
    }

    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final TropicalFishRenderState state, final float yRot, final float xRot) {
        EntityModel<TropicalFishRenderState> entityModel;
        Identifier identifier;
        TropicalFish.Pattern variant = state.pattern;
        switch (variant.base()) {
            case SMALL:
                entityModel = this.modelSmall;
                break;
            case LARGE:
                entityModel = this.modelLarge;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        EntityModel<TropicalFishRenderState> model = entityModel;
        switch (variant) {
            case KOB:
                identifier = KOB_TEXTURE;
                break;
            case SUNSTREAK:
                identifier = SUNSTREAK_TEXTURE;
                break;
            case SNOOPER:
                identifier = SNOOPER_TEXTURE;
                break;
            case DASHER:
                identifier = DASHER_TEXTURE;
                break;
            case BRINELY:
                identifier = BRINELY_TEXTURE;
                break;
            case SPOTTY:
                identifier = SPOTTY_TEXTURE;
                break;
            case FLOPPER:
                identifier = FLOPPER_TEXTURE;
                break;
            case STRIPEY:
                identifier = STRIPEY_TEXTURE;
                break;
            case GLITTER:
                identifier = GLITTER_TEXTURE;
                break;
            case BLOCKFISH:
                identifier = BLOCKFISH_TEXTURE;
                break;
            case BETTY:
                identifier = BETTY_TEXTURE;
                break;
            case CLAYFISH:
                identifier = CLAYFISH_TEXTURE;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        Identifier patternTexture = identifier;
        coloredCutoutModelCopyLayerRender(model, patternTexture, poseStack, submitNodeCollector, lightCoords, state, state.patternColor, 1);
    }
}
