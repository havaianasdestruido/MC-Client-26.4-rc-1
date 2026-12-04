package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.animal.golem.IronGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.IronGolemCrackinessLayer;
import net.minecraft.client.renderer.entity.layers.IronGolemFlowerLayer;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.level.block.Blocks;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/IronGolemRenderer.class */
public class IronGolemRenderer extends MobRenderer<IronGolem, IronGolemRenderState, IronGolemModel> {
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
    private static final Identifier GOLEM_LOCATION = Identifier.withDefaultNamespace("textures/entity/iron_golem/iron_golem.png");
    private final BlockModelResolver blockModelResolver;

    public IronGolemRenderer(final EntityRendererProvider.Context context) {
        super(context, new IronGolemModel(context.bakeLayer(ModelLayers.IRON_GOLEM)), 0.7f);
        this.blockModelResolver = context.getBlockModelResolver();
        addLayer(new IronGolemCrackinessLayer(this));
        addLayer(new IronGolemFlowerLayer(this));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final IronGolemRenderState state) {
        return GOLEM_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public IronGolemRenderState createRenderState() {
        return new IronGolemRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final IronGolem entity, final IronGolemRenderState state, final float partialTicks) {
        super.extractRenderState((IronGolemRenderer) entity, (IronGolem) state, partialTicks);
        state.attackTicksRemaining = ((float) entity.getAttackAnimationTick()) > 0.0f ? entity.getAttackAnimationTick() - partialTicks : 0.0f;
        state.offerFlowerTick = entity.getOfferFlowerTick();
        if (state.offerFlowerTick > 0) {
            this.blockModelResolver.update(state.flowerBlock, Blocks.POPPY.defaultBlockState(), BLOCK_DISPLAY_CONTEXT);
        } else {
            state.flowerBlock.clear();
        }
        state.crackiness = entity.getCrackiness();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final IronGolemRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        super.setupRotations((IronGolemRenderer) state, poseStack, bodyRot, entityScale);
        if (state.walkAnimationSpeed < 0.01d) {
            return;
        }
        float wp = state.walkAnimationPos + 6.0f;
        float triangleWave = (Math.abs((wp % 13.0f) - 6.5f) - 3.25f) / 3.25f;
        poseStack.rotateDegrees(Axis.ZP, 6.5f * triangleWave);
    }
}
