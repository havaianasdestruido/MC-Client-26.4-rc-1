package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/OminousItemSpawnerRenderer.class */
public class OminousItemSpawnerRenderer extends EntityRenderer<OminousItemSpawner, ItemClusterRenderState> {
    private static final float ROTATION_SPEED = 40.0f;
    private static final int TICKS_SCALING = 50;
    private final ItemModelResolver itemModelResolver;
    private final RandomSource random;

    /* JADX INFO: Access modifiers changed from: protected */
    public OminousItemSpawnerRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.random = RandomSource.create();
        this.itemModelResolver = context.getItemModelResolver();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ItemClusterRenderState createRenderState() {
        return new ItemClusterRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final OminousItemSpawner entity, final ItemClusterRenderState state, final float partialTicks) {
        super.extractRenderState((OminousItemSpawnerRenderer) entity, (OminousItemSpawner) state, partialTicks);
        ItemStack item = entity.getItem();
        state.extractItemGroupRenderState(entity, item, this.itemModelResolver);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final ItemClusterRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        if (state.item.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        if (state.ageInTicks <= 50.0f) {
            float scale = Math.min(state.ageInTicks, 50.0f) / 50.0f;
            poseStack.scale(scale, scale, scale);
        }
        float currentSpin = Mth.wrapDegrees(state.ageInTicks * ROTATION_SPEED);
        poseStack.rotateDegrees(Axis.YP, currentSpin);
        ItemEntityRenderer.submitMultipleFromCount(poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, state, this.random);
        poseStack.popPose();
    }
}
