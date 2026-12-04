package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.state.PistonHeadRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/PistonHeadRenderer.class */
public class PistonHeadRenderer implements BlockEntityRenderer<PistonMovingBlockEntity, PistonHeadRenderState> {
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public PistonHeadRenderState createRenderState() {
        return new PistonHeadRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void extractRenderState(final PistonMovingBlockEntity blockEntity, final PistonHeadRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((PistonHeadRenderer) blockEntity, (PistonMovingBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        state.xOffset = blockEntity.getXOff(partialTicks);
        state.yOffset = blockEntity.getYOff(partialTicks);
        state.zOffset = blockEntity.getZOff(partialTicks);
        state.block = null;
        state.base = null;
        BlockState blockState = blockEntity.getMovedState();
        Level level = blockEntity.getLevel();
        if (level instanceof ClientLevel) {
            ClientLevel level2 = (ClientLevel) level;
            if (!blockState.isAir()) {
                BlockPos pos = blockEntity.getBlockPos().relative(blockEntity.getMovementDirection().getOpposite());
                Holder<Biome> biome = level2.getBiome(pos);
                if (blockState.is((BlockState) Blocks.PISTON_HEAD) && blockEntity.getProgress(partialTicks) <= 4.0f) {
                    state.block = createMovingBlock(pos, blockState.setValue(PistonHeadBlock.SHORT, Boolean.valueOf(blockEntity.getProgress(partialTicks) <= 0.5f)), biome, level2);
                } else if (blockEntity.isSourcePiston() && !blockEntity.isExtending()) {
                    PistonType value = blockState.is((BlockState) Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT;
                    BlockState pistonHeadState = Blocks.PISTON_HEAD.defaultBlockState().setValue(PistonHeadBlock.TYPE, value).setValue(PistonHeadBlock.FACING, (Direction) blockState.getValue(PistonBaseBlock.FACING));
                    state.block = createMovingBlock(pos, pistonHeadState.setValue(PistonHeadBlock.SHORT, Boolean.valueOf(blockEntity.getProgress(partialTicks) >= 0.5f)), biome, level2);
                    BlockPos basePos = pos.relative(blockEntity.getMovementDirection());
                    state.base = createMovingBlock(basePos, blockState.setValue(PistonBaseBlock.EXTENDED, true), biome, level2);
                } else {
                    state.block = createMovingBlock(pos, blockState, biome, level2);
                }
            }
        }
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final PistonHeadRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        if (state.block == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(state.xOffset, state.yOffset, state.zOffset);
        submitNodeCollector.submitMovingBlock(poseStack, state.block, 0);
        poseStack.popPose();
        if (state.base != null) {
            submitNodeCollector.submitMovingBlock(poseStack, state.base, 0);
        }
    }

    private static MovingBlockRenderState createMovingBlock(final BlockPos pos, final BlockState blockState, final Holder<Biome> biome, final ClientLevel level) {
        MovingBlockRenderState movingBlockRenderState = new MovingBlockRenderState();
        movingBlockRenderState.randomSeedPos = pos;
        movingBlockRenderState.blockPos = pos;
        movingBlockRenderState.blockState = blockState;
        movingBlockRenderState.biome = biome;
        movingBlockRenderState.cardinalLighting = level.cardinalLighting();
        movingBlockRenderState.lightEngine = level.getLightEngine();
        return movingBlockRenderState;
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public int getViewDistance() {
        return 68;
    }
}
