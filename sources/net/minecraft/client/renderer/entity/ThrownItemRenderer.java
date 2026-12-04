package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemDisplayContext;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ThrownItemRenderer.class */
public class ThrownItemRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T, ThrownItemRenderState> {
    private final ItemModelResolver itemModelResolver;
    private final float scale;
    private final boolean fullBright;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final ThrownItemRenderState state, final float partialTicks) {
        extractRenderState2((ThrownItemRenderer<T>) entity, state, partialTicks);
    }

    public ThrownItemRenderer(final EntityRendererProvider.Context context, final float scale, final boolean fullBright) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
        this.scale = scale;
        this.fullBright = fullBright;
    }

    public ThrownItemRenderer(final EntityRendererProvider.Context context) {
        this(context, 1.0f, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public int getBlockLightLevel(final T entity, final BlockPos blockPos) {
        if (this.fullBright) {
            return 15;
        }
        return super.getBlockLightLevel(entity, blockPos);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final ThrownItemRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(this.scale, this.scale, this.scale);
        poseStack.rotate(camera.orientation);
        state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit((ThrownItemRenderer<T>) state, poseStack, submitNodeCollector, camera);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ThrownItemRenderState createRenderState() {
        return new ThrownItemRenderState();
    }

    /* renamed from: extractRenderState  reason: avoid collision after fix types in other method */
    public void extractRenderState2(final T entity, final ThrownItemRenderState state, final float partialTicks) {
        super.extractRenderState((ThrownItemRenderer<T>) entity, (T) state, partialTicks);
        this.itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.GROUND, entity);
    }
}
