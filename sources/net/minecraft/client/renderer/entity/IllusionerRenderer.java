package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllusionerRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/IllusionerRenderer.class */
public class IllusionerRenderer extends IllagerRenderer<Illusioner, IllusionerRenderState> {
    private static final Identifier ILLUSIONER = Identifier.withDefaultNamespace("textures/entity/illager/illusioner.png");

    public IllusionerRenderer(final EntityRendererProvider.Context context) {
        super(context, new IllagerModel(context.bakeLayer(ModelLayers.ILLUSIONER)), 0.5f);
        addLayer(new ItemInHandLayer<IllusionerRenderState, IllagerModel<IllusionerRenderState>>(this, this) { // from class: net.minecraft.client.renderer.entity.IllusionerRenderer.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.client.renderer.entity.layers.ItemInHandLayer, net.minecraft.client.renderer.entity.layers.RenderLayer
            public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final IllusionerRenderState state, final float yRot, final float xRot) {
                if (state.isCastingSpell || state.isAggressive) {
                    super.submit(poseStack, submitNodeCollector, lightCoords, (int) state, yRot, xRot);
                }
            }
        });
        ((IllagerModel) this.model).getHat().visible = true;
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final IllusionerRenderState state) {
        return ILLUSIONER;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public IllusionerRenderState createRenderState() {
        return new IllusionerRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.IllagerRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Illusioner entity, final IllusionerRenderState state, final float partialTicks) {
        super.extractRenderState((IllusionerRenderer) entity, (Illusioner) state, partialTicks);
        Vec3[] illusionOffsets = entity.getIllusionOffsets(partialTicks);
        state.illusionOffsets = (Vec3[]) Arrays.copyOf(illusionOffsets, illusionOffsets.length);
        state.isCastingSpell = entity.isCastingSpell();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final IllusionerRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        if (state.isInvisible) {
            Vec3[] offsets = state.illusionOffsets;
            for (int i = 0; i < offsets.length; i++) {
                poseStack.pushPose();
                poseStack.translate(offsets[i].x + (Mth.cos(i + (state.ageInTicks * 0.5f)) * 0.025d), offsets[i].y + (Mth.cos(i + (state.ageInTicks * 0.75f)) * 0.0125d), offsets[i].z + (Mth.cos(i + (state.ageInTicks * 0.7f)) * 0.025d));
                super.submit((IllusionerRenderer) state, poseStack, submitNodeCollector, camera);
                poseStack.popPose();
            }
            return;
        }
        super.submit((IllusionerRenderer) state, poseStack, submitNodeCollector, camera);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public boolean isBodyVisible(final IllusionerRenderState state) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public AABB getBoundingBoxForCulling(final Illusioner entity, final float partialTicks) {
        return super.getBoundingBoxForCulling((IllusionerRenderer) entity, partialTicks).inflate(3.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 3.0d);
    }
}
