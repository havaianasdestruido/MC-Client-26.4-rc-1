package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.SlimeOuterLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.cubemob.Slime;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/SlimeRenderer.class */
public class SlimeRenderer extends AbstractCubeMobRenderer<Slime, SlimeRenderState, SlimeModel> {
    public static final Identifier SLIME_LOCATION = Identifier.withDefaultNamespace("textures/entity/slime/slime.png");

    public SlimeRenderer(final EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)));
        addLayer(new SlimeOuterLayer(this, context.getModelSet()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.AbstractCubeMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void scale(final SlimeRenderState state, final PoseStack poseStack) {
        downscaleSlightly(poseStack);
        super.scale((SlimeRenderer) state, poseStack);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final SlimeRenderState state) {
        return SLIME_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public SlimeRenderState createRenderState() {
        return new SlimeRenderState();
    }
}
