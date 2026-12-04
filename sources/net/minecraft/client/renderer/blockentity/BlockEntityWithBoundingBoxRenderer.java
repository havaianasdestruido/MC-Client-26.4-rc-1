package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityWithBoundingBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BoundingBoxRenderable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/BlockEntityWithBoundingBoxRenderer.class */
public class BlockEntityWithBoundingBoxRenderer<T extends BlockEntity & BoundingBoxRenderable> implements BlockEntityRenderer<T, BlockEntityWithBoundingBoxRenderState> {
    public static final int STRUCTURE_VOIDS_COLOR = ARGB.colorFromFloat(0.2f, 0.75f, 0.75f, 1.0f);

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final BlockEntity blockEntity, final BlockEntityWithBoundingBoxRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        extractRenderState2((BlockEntityWithBoundingBoxRenderer<T>) blockEntity, state, partialTicks, cameraPosition, breakProgress);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public BlockEntityWithBoundingBoxRenderState createRenderState() {
        return new BlockEntityWithBoundingBoxRenderState();
    }

    /* renamed from: extractRenderState  reason: avoid collision after fix types in other method */
    public void extractRenderState2(final T blockEntity, final BlockEntityWithBoundingBoxRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((BlockEntityWithBoundingBoxRenderer<T>) blockEntity, (T) state, partialTicks, cameraPosition, breakProgress);
        extract(blockEntity, state);
    }

    public static <T extends BlockEntity & BoundingBoxRenderable> void extract(final T blockEntity, final BlockEntityWithBoundingBoxRenderState state) {
        LocalPlayer player = Minecraft.getInstance().player;
        state.isVisible = player.canUseGameMasterBlocks() || player.isSpectator();
        state.box = blockEntity.getRenderableBox();
        state.mode = blockEntity.renderMode();
        BlockPos pos = state.box.localPos();
        Vec3i size = state.box.size();
        BlockPos entityPos = state.blockPos;
        BlockPos startingPos = entityPos.offset((Vec3i) pos);
        if (state.isVisible && blockEntity.getLevel() != null && state.mode == BoundingBoxRenderable.Mode.BOX_AND_INVISIBLE_BLOCKS) {
            state.invisibleBlocks = new BlockEntityWithBoundingBoxRenderState.InvisibleBlockType[size.getX() * size.getY() * size.getZ()];
            for (int x = 0; x < size.getX(); x++) {
                for (int y = 0; y < size.getY(); y++) {
                    for (int z = 0; z < size.getZ(); z++) {
                        int index = (z * size.getX() * size.getY()) + (y * size.getX()) + x;
                        BlockState blockState = blockEntity.getLevel().getBlockState(startingPos.offset(x, y, z));
                        if (blockState.isAir()) {
                            state.invisibleBlocks[index] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR;
                        } else if (blockState.is((BlockState) Blocks.STRUCTURE_VOID)) {
                            state.invisibleBlocks[index] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.STRUCTURE_VOID;
                        } else if (blockState.is((BlockState) Blocks.BARRIER)) {
                            state.invisibleBlocks[index] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.BARRIER;
                        } else if (blockState.is((BlockState) Blocks.LIGHT)) {
                            state.invisibleBlocks[index] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.LIGHT;
                        }
                    }
                }
            }
        } else {
            state.invisibleBlocks = null;
        }
        if (state.isVisible) {
        }
        state.structureVoids = null;
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final BlockEntityWithBoundingBoxRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        if (!state.isVisible) {
            return;
        }
        BoundingBoxRenderable.Mode mode = state.mode;
        if (mode == BoundingBoxRenderable.Mode.NONE) {
            return;
        }
        BoundingBoxRenderable.RenderableBox box = state.box;
        BlockPos pos = box.localPos();
        Vec3i size = box.size();
        if (size.getX() < 1 || size.getY() < 1 || size.getZ() < 1) {
            return;
        }
        BlockPos far = pos.offset(size);
        Gizmos.cuboid(new AABB(pos.getX(), pos.getY(), pos.getZ(), far.getX(), far.getY(), far.getZ()).move(state.blockPos), GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 0.9f, 0.9f, 0.9f)), true);
        renderInvisibleBlocks(state, pos, size);
    }

    private void renderInvisibleBlocks(final BlockEntityWithBoundingBoxRenderState state, final BlockPos localPos, final Vec3i size) {
        if (state.invisibleBlocks == null) {
            return;
        }
        BlockPos entityPos = state.blockPos;
        BlockPos startingPos = entityPos.offset((Vec3i) localPos);
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    int index = (z * size.getX() * size.getY()) + (y * size.getX()) + x;
                    BlockEntityWithBoundingBoxRenderState.InvisibleBlockType invisibleBlockType = state.invisibleBlocks[index];
                    if (invisibleBlockType != null) {
                        float scale = invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR ? 0.05f : 0.0f;
                        double renderX0 = ((startingPos.getX() + x) + 0.45f) - scale;
                        double renderY0 = ((startingPos.getY() + y) + 0.45f) - scale;
                        double renderZ0 = ((startingPos.getZ() + z) + 0.45f) - scale;
                        double renderX1 = startingPos.getX() + x + 0.55f + scale;
                        double renderY1 = startingPos.getY() + y + 0.55f + scale;
                        double renderZ1 = startingPos.getZ() + z + 0.55f + scale;
                        AABB aabb = new AABB(renderX0, renderY0, renderZ0, renderX1, renderY1, renderZ1);
                        if (invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR) {
                            Gizmos.cuboid(aabb, GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 0.5f, 0.5f, 1.0f)));
                        } else if (invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.STRUCTURE_VOID) {
                            Gizmos.cuboid(aabb, GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 1.0f, 0.75f, 0.75f)));
                        } else if (invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.BARRIER) {
                            Gizmos.cuboid(aabb, GizmoStyle.stroke(CommonColors.RED));
                        } else if (invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.LIGHT) {
                            Gizmos.cuboid(aabb, GizmoStyle.stroke(CommonColors.YELLOW));
                        }
                    }
                }
            }
        }
    }

    private void renderStructureVoids(final BlockEntityWithBoundingBoxRenderState state, final BlockPos startingPosition, final Vec3i size) {
        if (state.structureVoids == null) {
            return;
        }
        DiscreteVoxelShape shape = new BitSetDiscreteVoxelShape(size.getX(), size.getY(), size.getZ());
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    int index = (z * size.getX() * size.getY()) + (y * size.getX()) + x;
                    if (state.structureVoids[index]) {
                        shape.fill(x, y, z);
                    }
                }
            }
        }
        shape.forAllFaces(direction, x2, y2, z2 -> {
            float x0 = ((x2 + startingPosition.getX()) + 0.5f) - 0.48f;
            float y0 = ((y2 + startingPosition.getY()) + 0.5f) - 0.48f;
            float z0 = ((z2 + startingPosition.getZ()) + 0.5f) - 0.48f;
            float x1 = x2 + startingPosition.getX() + 0.5f + 0.48f;
            float y1 = y2 + startingPosition.getY() + 0.5f + 0.48f;
            float z1 = z2 + startingPosition.getZ() + 0.5f + 0.48f;
            Gizmos.rect(new Vec3(x0, y0, z0), new Vec3(x1, y1, z1), direction, GizmoStyle.fill(STRUCTURE_VOIDS_COLOR));
        });
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public int getViewDistance() {
        return 96;
    }
}
