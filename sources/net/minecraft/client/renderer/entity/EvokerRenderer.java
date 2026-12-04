package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/EvokerRenderer.class */
public class EvokerRenderer<T extends SpellcasterIllager> extends IllagerRenderer<T, EvokerRenderState> {
    private static final Identifier EVOKER_ILLAGER = Identifier.withDefaultNamespace("textures/entity/illager/evoker.png");

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.IllagerRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final AbstractIllager entity, final EvokerRenderState state, final float partialTicks) {
        extractRenderState((EvokerRenderer<T>) ((SpellcasterIllager) entity), state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.IllagerRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((EvokerRenderer<T>) ((SpellcasterIllager) entity), (EvokerRenderState) state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.IllagerRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((EvokerRenderer<T>) ((SpellcasterIllager) entity), (EvokerRenderState) state, partialTicks);
    }

    public EvokerRenderer(final EntityRendererProvider.Context context) {
        super(context, new IllagerModel(context.bakeLayer(ModelLayers.EVOKER)), 0.5f);
        addLayer(new ItemInHandLayer<EvokerRenderState, IllagerModel<EvokerRenderState>>(this, this) { // from class: net.minecraft.client.renderer.entity.EvokerRenderer.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.client.renderer.entity.layers.ItemInHandLayer, net.minecraft.client.renderer.entity.layers.RenderLayer
            public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final EvokerRenderState state, final float yRot, final float xRot) {
                if (state.isCastingSpell) {
                    super.submit(poseStack, submitNodeCollector, lightCoords, (int) state, yRot, xRot);
                }
            }
        });
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final EvokerRenderState state) {
        return EVOKER_ILLAGER;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public EvokerRenderState createRenderState() {
        return new EvokerRenderState();
    }

    public void extractRenderState(final T entity, final EvokerRenderState state, final float partialTicks) {
        super.extractRenderState((EvokerRenderer<T>) entity, (T) state, partialTicks);
        state.isCastingSpell = entity.isCastingSpell();
    }
}
