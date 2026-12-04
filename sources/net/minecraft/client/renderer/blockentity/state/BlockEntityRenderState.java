package net.minecraft.client.renderer.blockentity.state;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.Objects;
import net.minecraft.CrashReportCategory;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/state/BlockEntityRenderState.class */
public class BlockEntityRenderState {
    public BlockPos blockPos = BlockPos.ZERO;
    private BlockState blockState = Blocks.AIR.defaultBlockState();
    public BlockEntityType<?> blockEntityType = BlockEntityTypes.TEST_BLOCK;
    public int lightCoords;
    public ModelFeatureRenderer.CrumblingOverlay breakProgress;

    public static void extractBase(final BlockEntity blockEntity, final BlockEntityRenderState state, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        state.blockPos = blockEntity.getBlockPos();
        state.blockState = blockEntity.getBlockState();
        state.blockEntityType = blockEntity.getType();
        state.lightCoords = blockEntity.getLevel() != null ? LightCoordsUtil.getLightCoords(blockEntity.getLevel(), blockEntity.getBlockPos()) : LightCoordsUtil.FULL_BRIGHT;
        state.breakProgress = breakProgress;
    }

    public void fillCrashReportCategory(final CrashReportCategory category) {
        category.setDetail("BlockEntityRenderState", getClass().getCanonicalName());
        category.setDetail(DefaultVertexFormat.POSITION_SEMANTIC_NAME, this.blockPos);
        BlockState blockState = this.blockState;
        Objects.requireNonNull(blockState);
        category.setDetail("Block state", this::toString);
    }
}
