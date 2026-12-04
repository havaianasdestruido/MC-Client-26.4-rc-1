package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CarriedBlockLayer;
import net.minecraft.client.renderer.entity.layers.EnderEyesLayer;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/EndermanRenderer.class */
public class EndermanRenderer extends MobRenderer<Enderman, EndermanRenderState, EndermanModel<EndermanRenderState>> {
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
    private static final Identifier ENDERMAN_LOCATION = Identifier.withDefaultNamespace("textures/entity/enderman/enderman.png");
    private final RandomSource random;
    private final BlockModelResolver blockModelResolver;

    public EndermanRenderer(final EntityRendererProvider.Context context) {
        super(context, new EndermanModel(context.bakeLayer(ModelLayers.ENDERMAN)), 0.5f);
        this.random = RandomSource.create();
        this.blockModelResolver = context.getBlockModelResolver();
        addLayer(new EnderEyesLayer(this));
        addLayer(new CarriedBlockLayer(this));
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public Vec3 getRenderOffset(final EndermanRenderState state) {
        Vec3 offset = super.getRenderOffset((EndermanRenderer) state);
        if (state.isCreepy) {
            double d = 0.02d * state.scale;
            return offset.add(this.random.nextGaussian() * d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.random.nextGaussian() * d);
        }
        return offset;
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final EndermanRenderState state) {
        return ENDERMAN_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public EndermanRenderState createRenderState() {
        return new EndermanRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Enderman entity, final EndermanRenderState state, final float partialTicks) {
        super.extractRenderState((EndermanRenderer) entity, (Enderman) state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
        state.isCreepy = entity.isCreepy();
        BlockState carriedBlock = entity.getCarriedBlock();
        if (carriedBlock != null) {
            this.blockModelResolver.update(state.carriedBlock, carriedBlock, BLOCK_DISPLAY_CONTEXT);
        } else {
            state.carriedBlock.clear();
        }
    }
}
