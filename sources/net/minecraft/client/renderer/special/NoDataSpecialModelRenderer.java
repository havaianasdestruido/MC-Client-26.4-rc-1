package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/special/NoDataSpecialModelRenderer.class */
public interface NoDataSpecialModelRenderer extends SpecialModelRenderer<Void> {

    /* loaded from: client (1).jar:net/minecraft/client/renderer/special/NoDataSpecialModelRenderer$Unbaked.class */
    public interface Unbaked extends SpecialModelRenderer.Unbaked<Void> {
        @Override // net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked
        MapCodec<? extends SpecialModelRenderer.Unbaked<Void>> type();
    }

    void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, final int outlineColor);

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.special.SpecialModelRenderer
    default Void extractArgument(final ItemStack stack) {
        return null;
    }

    @Override // net.minecraft.client.renderer.special.SpecialModelRenderer
    default void submit(final Void argument, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final int overlayCoords, final boolean hasFoil, final int outlineColor) {
        submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, hasFoil, outlineColor);
    }
}
