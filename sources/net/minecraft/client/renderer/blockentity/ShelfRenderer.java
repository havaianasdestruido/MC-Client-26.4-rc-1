package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.ShelfRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/ShelfRenderer.class */
public class ShelfRenderer implements BlockEntityRenderer<ShelfBlockEntity, ShelfRenderState> {
    private static final float ITEM_SIZE = 0.25f;
    private static final float ALIGN_ITEMS_TO_BOTTOM = -0.25f;
    private final ItemModelResolver itemModelResolver;

    public ShelfRenderer(final BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public ShelfRenderState createRenderState() {
        return new ShelfRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void extractRenderState(final ShelfBlockEntity blockEntity, final ShelfRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((ShelfRenderer) blockEntity, (ShelfBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        state.alignToBottom = blockEntity.getAlignItemsToBottom();
        state.facing = (Direction) blockEntity.getBlockState().getValue(ShelfBlock.FACING);
        NonNullList<ItemStack> items = blockEntity.getItems();
        int seed = HashCommon.long2int(blockEntity.getBlockPos().asLong());
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack itemStack = items.get(slot);
            if (!itemStack.isEmpty()) {
                ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
                this.itemModelResolver.updateForTopItem(itemStackRenderState, itemStack, ItemDisplayContext.ON_SHELF, blockEntity.level(), blockEntity, seed + slot);
                state.items[slot] = itemStackRenderState;
            }
        }
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final ShelfRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        float yRot = state.facing.getAxis().isHorizontal() ? -state.facing.toYRot() : 180.0f;
        for (int slot = 0; slot < state.items.length; slot++) {
            ItemStackRenderState itemStackRenderState = state.items[slot];
            if (itemStackRenderState != null) {
                submitItem(state, itemStackRenderState, poseStack, submitNodeCollector, slot, yRot);
            }
        }
    }

    private static void submitItem(final ShelfRenderState state, final ItemStackRenderState itemStackRenderState, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int slot, final float yRot) {
        float itemSlotOffsetX = (slot - 1) * 0.3125f;
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.rotateDegrees(Axis.YP, yRot);
        poseStack.translate(itemSlotOffsetX, state.alignToBottom ? ALIGN_ITEMS_TO_BOTTOM : 0.0f, ALIGN_ITEMS_TO_BOTTOM);
        poseStack.scale(0.25f, 0.25f, 0.25f);
        AABB box = itemStackRenderState.getModelBoundingBox();
        double offsetY = -box.minY;
        if (!state.alignToBottom) {
            offsetY += (-(box.maxY - box.minY)) / 2.0d;
        }
        poseStack.translate(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, offsetY, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        itemStackRenderState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
