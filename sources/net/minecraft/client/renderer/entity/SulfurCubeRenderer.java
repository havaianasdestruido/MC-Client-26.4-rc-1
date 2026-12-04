package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.slime.SmallSulfurCubeModel;
import net.minecraft.client.model.monster.slime.SulfurCubeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.SulfurCubeRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/SulfurCubeRenderer.class */
public class SulfurCubeRenderer extends AbstractCubeMobRenderer<SulfurCube, SulfurCubeRenderState, SulfurCubeModel> {
    private static final Identifier SULFUR_CUBE_LOCATION = Identifier.withDefaultNamespace("textures/entity/sulfur_cube/sulfur_cube_outer.png");
    private static final Identifier SULFUR_CUBE_SMALL_LOCATION = Identifier.withDefaultNamespace("textures/entity/sulfur_cube/sulfur_cube_outer_small.png");
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
    private static final float COUNTER_SKULL_SCALE = 0.84210527f;
    public static final CustomHeadLayer.Transforms CUSTOM_HEAD_TRANSFORMS = new CustomHeadLayer.Transforms(0.0f, 0.625f, COUNTER_SKULL_SCALE, COUNTER_SKULL_SCALE, CustomHeadLayer.Transforms.CUTOUT_PLAYER_SKIN_RESOLVER);
    private final SulfurCubeModel normalModel;
    private final SmallSulfurCubeModel smallModel;
    private final BlockModelResolver blockModelResolver;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public SulfurCubeRenderer(final net.minecraft.client.renderer.entity.EntityRendererProvider.Context r9) {
        /*
            r8 = this;
            net.minecraft.client.model.monster.slime.SulfurCubeModel r0 = new net.minecraft.client.model.monster.slime.SulfurCubeModel
            r1 = r0
            r2 = r9
            net.minecraft.client.model.geom.ModelLayerLocation r3 = net.minecraft.client.model.geom.ModelLayers.SULFUR_CUBE
            net.minecraft.client.model.geom.ModelPart r2 = r2.bakeLayer(r3)
            r1.<init>(r2)
            r10 = r0
            r0 = r8
            r1 = r9
            r2 = r10
            r0.<init>(r1, r2)
            r0 = r8
            r1 = r10
            r0.normalModel = r1
            r0 = r8
            net.minecraft.client.model.monster.slime.SmallSulfurCubeModel r1 = new net.minecraft.client.model.monster.slime.SmallSulfurCubeModel
            r2 = r1
            r3 = r9
            net.minecraft.client.model.geom.ModelLayerLocation r4 = net.minecraft.client.model.geom.ModelLayers.SULFUR_CUBE_SMALL
            net.minecraft.client.model.geom.ModelPart r3 = r3.bakeLayer(r4)
            r2.<init>(r3)
            r0.smallModel = r1
            r0 = r8
            r1 = r9
            net.minecraft.client.renderer.block.BlockModelResolver r1 = r1.getBlockModelResolver()
            r0.blockModelResolver = r1
            r0 = r8
            net.minecraft.client.renderer.entity.layers.SulfurCubeInnerLayer r1 = new net.minecraft.client.renderer.entity.layers.SulfurCubeInnerLayer
            r2 = r1
            r3 = r8
            r4 = r9
            net.minecraft.client.model.geom.EntityModelSet r4 = r4.getModelSet()
            r2.<init>(r3, r4)
            boolean r0 = r0.addLayer(r1)
            r0 = r8
            net.minecraft.client.renderer.entity.layers.CustomHeadLayer r1 = new net.minecraft.client.renderer.entity.layers.CustomHeadLayer
            r2 = r1
            r3 = r8
            r4 = r9
            net.minecraft.client.model.geom.EntityModelSet r4 = r4.getModelSet()
            r5 = r9
            net.minecraft.client.renderer.PlayerSkinRenderCache r5 = r5.getPlayerSkinRenderCache()
            net.minecraft.client.renderer.entity.layers.CustomHeadLayer$Transforms r6 = net.minecraft.client.renderer.entity.SulfurCubeRenderer.CUSTOM_HEAD_TRANSFORMS
            r2.<init>(r3, r4, r5, r6)
            boolean r0 = r0.addLayer(r1)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.entity.SulfurCubeRenderer.<init>(net.minecraft.client.renderer.entity.EntityRendererProvider$Context):void");
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final SulfurCubeRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        this.model = state.isBaby ? this.smallModel : this.normalModel;
        super.submit((SulfurCubeRenderer) state, poseStack, submitNodeCollector, camera);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.AbstractCubeMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void scale(final SulfurCubeRenderState state, final PoseStack poseStack) {
        downscaleSlightly(poseStack);
        super.scale((SulfurCubeRenderer) state, poseStack);
        float fuse = state.fuseRemainingTicks;
        if (fuse < 10.0f && fuse > 0.0f) {
            float s = 1.0f + TntRenderer.getSwellAmount(fuse);
            poseStack.scale(s, s, s);
        }
        float vOffset = state.isBaby ? 1.24f : 0.98f;
        float extraDownscale = state.isBaby ? 1.0f : 0.5f;
        float onePixelUpIfVisible = (state.isInvisible ? 0.0f : 1.0f) / 16.0f;
        poseStack.scale(extraDownscale, extraDownscale, extraDownscale);
        poseStack.translate(-0.0f, vOffset - onePixelUpIfVisible, -0.0f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final SulfurCubeRenderState state) {
        return state.isBaby ? SULFUR_CUBE_SMALL_LOCATION : SULFUR_CUBE_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public SulfurCubeRenderState createRenderState() {
        return new SulfurCubeRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.AbstractCubeMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final SulfurCube entity, final SulfurCubeRenderState state, final float partialTicks) {
        super.extractRenderState((SulfurCubeRenderer) entity, (SulfurCube) state, partialTicks);
        state.fuseRemainingTicks = entity.isPrimed() ? (entity.getFuse() - partialTicks) + 1.0f : 0.0f;
        ItemStack containedBlock = entity.getBodyArmorItem();
        if (!containedBlock.isEmpty()) {
            Item item = containedBlock.getItem();
            if (item instanceof BlockItem) {
                BlockItem blockItem = (BlockItem) item;
                Block block = blockItem.getBlock();
                if (block instanceof AbstractSkullBlock) {
                    AbstractSkullBlock skullBlock = (AbstractSkullBlock) block;
                    state.wornHeadType = skullBlock.getType();
                    state.wornHeadProfile = (ResolvableProfile) containedBlock.get(DataComponents.PROFILE);
                    return;
                }
            }
            BlockItemStateProperties blockItemState = (BlockItemStateProperties) containedBlock.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
            BlockState blockState = blockItemState.apply(Block.byItem(containedBlock.getItem()).defaultBlockState());
            this.blockModelResolver.update(state.containedBlock, blockState, BLOCK_DISPLAY_CONTEXT);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.AbstractCubeMobRenderer
    public void applySizeAndSquish(final SulfurCubeRenderState state, final PoseStack poseStack) {
        float size = state.size;
        float ss = state.containedBlock.isEmpty() ? state.squish / ((size * 0.5f) + 1.0f) : 0.0f;
        float w = 1.0f / (ss + 1.0f);
        poseStack.scale(w * size, (1.0f / w) * size, w * size);
    }
}
