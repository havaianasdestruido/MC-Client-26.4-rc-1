package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/FluidRenderer.class */
public class FluidRenderer {
    private static final float MAX_FLUID_HEIGHT = 0.8888889f;
    private final FluidStateModelSet fluidModels;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/FluidRenderer$Output.class */
    public interface Output {
        void put(ChunkSectionLayer layer, float x, float y, float z, BakedQuad quad, int tintColor, int brightness, int lightCoords);
    }

    public FluidRenderer(final FluidStateModelSet fluidModels) {
        this.fluidModels = fluidModels;
    }

    private static boolean isNeighborSameFluid(final FluidState fluidState, final FluidState neighborFluidState) {
        return neighborFluidState.is((FluidState) fluidState.getType());
    }

    private static boolean isFaceOccludedByState(final Direction direction, final float height, final BlockState state) {
        VoxelShape occluder = state.getFaceOcclusionShape(direction.getOpposite());
        if (occluder == Shapes.empty()) {
            return false;
        }
        if (occluder == Shapes.block()) {
            boolean fullBlock = height == 1.0f;
            return direction != Direction.UP || fullBlock;
        }
        VoxelShape shape = Shapes.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, height, 1.0d);
        return Shapes.blockOccludes(shape, occluder, direction);
    }

    private static boolean isFaceOccludedByNeighbor(final Direction direction, final float height, final BlockState neighborState) {
        return isFaceOccludedByState(direction, height, neighborState);
    }

    private static boolean isFaceOccludedBySelf(final BlockState state, final Direction direction) {
        return isFaceOccludedByState(direction.getOpposite(), 1.0f, state);
    }

    public static boolean shouldRenderFace(final FluidState fluidState, final BlockState blockState, final Direction direction, final FluidState neighborFluidState) {
        return (isNeighborSameFluid(fluidState, neighborFluidState) || isFaceOccludedBySelf(blockState, direction)) ? false : true;
    }

    public void tesselate(final BlockAndTintGetter level, final BlockPos pos, final Output output, final BlockState blockState, final FluidState fluidState) {
        float heightNorthEast;
        float heightNorthWest;
        float heightSouthEast;
        float heightSouthWest;
        float hh0;
        float hh1;
        float x0;
        float x1;
        float z0;
        float z1;
        boolean renderCondition;
        BlockState faceState;
        float u00;
        float v00;
        float u01;
        float v01;
        float u10;
        float v10;
        float u11;
        float v11;
        BlockState blockStateDown = level.getBlockState(pos.relative(Direction.DOWN));
        FluidState fluidStateDown = blockStateDown.getFluidState();
        BlockState blockStateUp = level.getBlockState(pos.relative(Direction.UP));
        FluidState fluidStateUp = blockStateUp.getFluidState();
        BlockState blockStateNorth = level.getBlockState(pos.relative(Direction.NORTH));
        FluidState fluidStateNorth = blockStateNorth.getFluidState();
        BlockState blockStateSouth = level.getBlockState(pos.relative(Direction.SOUTH));
        FluidState fluidStateSouth = blockStateSouth.getFluidState();
        BlockState blockStateWest = level.getBlockState(pos.relative(Direction.WEST));
        FluidState fluidStateWest = blockStateWest.getFluidState();
        BlockState blockStateEast = level.getBlockState(pos.relative(Direction.EAST));
        FluidState fluidStateEast = blockStateEast.getFluidState();
        boolean renderUp = !isNeighborSameFluid(fluidState, fluidStateUp);
        boolean renderDown = shouldRenderFace(fluidState, blockState, Direction.DOWN, fluidStateDown) && !isFaceOccludedByNeighbor(Direction.DOWN, MAX_FLUID_HEIGHT, blockStateDown);
        boolean renderNorth = shouldRenderFace(fluidState, blockState, Direction.NORTH, fluidStateNorth);
        boolean renderSouth = shouldRenderFace(fluidState, blockState, Direction.SOUTH, fluidStateSouth);
        boolean renderWest = shouldRenderFace(fluidState, blockState, Direction.WEST, fluidStateWest);
        boolean renderEast = shouldRenderFace(fluidState, blockState, Direction.EAST, fluidStateEast);
        if (!renderUp && !renderDown && !renderEast && !renderWest && !renderNorth && !renderSouth) {
            return;
        }
        FluidModel model = this.fluidModels.get(fluidState);
        ChunkSectionLayer layer = model.layer();
        int tintColor = model.tintSource() != null ? model.tintSource().colorInWorld(blockState, level, pos) : -1;
        CardinalLighting cardinalLighting = level.cardinalLighting();
        Fluid type = fluidState.getType();
        float heightSelf = getHeight(level, type, pos, blockState, fluidState);
        if (heightSelf >= 1.0f) {
            heightNorthEast = 1.0f;
            heightNorthWest = 1.0f;
            heightSouthEast = 1.0f;
            heightSouthWest = 1.0f;
        } else {
            float heightNorth = getHeight(level, type, pos.north(), blockStateNorth, fluidStateNorth);
            float heightSouth = getHeight(level, type, pos.south(), blockStateSouth, fluidStateSouth);
            float heightEast = getHeight(level, type, pos.east(), blockStateEast, fluidStateEast);
            float heightWest = getHeight(level, type, pos.west(), blockStateWest, fluidStateWest);
            heightNorthEast = calculateAverageHeight(level, type, heightSelf, heightNorth, heightEast, pos.relative(Direction.NORTH).relative(Direction.EAST));
            heightNorthWest = calculateAverageHeight(level, type, heightSelf, heightNorth, heightWest, pos.relative(Direction.NORTH).relative(Direction.WEST));
            heightSouthEast = calculateAverageHeight(level, type, heightSelf, heightSouth, heightEast, pos.relative(Direction.SOUTH).relative(Direction.EAST));
            heightSouthWest = calculateAverageHeight(level, type, heightSelf, heightSouth, heightWest, pos.relative(Direction.SOUTH).relative(Direction.WEST));
        }
        float x = pos.getX() & 15;
        float y = pos.getY() & 15;
        float z = pos.getZ() & 15;
        float bottomOffs = renderDown ? 0.001f : 0.0f;
        if (renderUp && !isFaceOccludedByNeighbor(Direction.UP, Math.min(Math.min(heightNorthWest, heightSouthWest), Math.min(heightSouthEast, heightNorthEast)), blockStateUp)) {
            heightNorthWest -= 0.001f;
            heightSouthWest -= 0.001f;
            heightSouthEast -= 0.001f;
            heightNorthEast -= 0.001f;
            Vec3 flow = fluidState.getFlow(level, pos);
            if (flow.x == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && flow.z == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                TextureAtlasSprite stillSprite = model.stillMaterial().sprite();
                u00 = stillSprite.getU0();
                v00 = stillSprite.getV0();
                u01 = u00;
                v01 = stillSprite.getV1();
                u10 = stillSprite.getU1();
                v10 = v01;
                u11 = u10;
                v11 = v00;
            } else {
                float angle = ((float) Mth.atan2(flow.z, flow.x)) - 1.5707964f;
                float s = Mth.sin(angle) * 0.25f;
                float c = Mth.cos(angle) * 0.25f;
                TextureAtlasSprite flowingSprite = model.flowingMaterial().sprite();
                u00 = flowingSprite.getU(0.5f + ((-c) - s));
                v00 = flowingSprite.getV(0.5f + (-c) + s);
                u01 = flowingSprite.getU(0.5f + (-c) + s);
                v01 = flowingSprite.getV(0.5f + c + s);
                u10 = flowingSprite.getU(0.5f + c + s);
                v10 = flowingSprite.getV(0.5f + (c - s));
                u11 = flowingSprite.getU(0.5f + (c - s));
                v11 = flowingSprite.getV(0.5f + ((-c) - s));
            }
            int brightness = Math.round(cardinalLighting.up() * 255.0f) & 255;
            int topLightCoords = getLightCoords(level, pos);
            addFace(layer, output, x, y, z, new Vector3f(0.0f, heightNorthWest, 0.0f), u00, v00, new Vector3f(0.0f, heightSouthWest, 1.0f), u01, v01, new Vector3f(1.0f, heightSouthEast, 1.0f), u10, v10, new Vector3f(1.0f, heightNorthEast, 0.0f), u11, v11, tintColor, brightness, topLightCoords, Direction.UP, fluidState.shouldRenderBackwardUpFace(level, pos.above()));
        }
        if (renderDown) {
            TextureAtlasSprite stillSprite2 = model.stillMaterial().sprite();
            float u0 = stillSprite2.getU0();
            float u1 = stillSprite2.getU1();
            float v0 = stillSprite2.getV0();
            float v1 = stillSprite2.getV1();
            int brightness2 = Math.round(cardinalLighting.down() * 255.0f) & 255;
            int belowLightCoords = getLightCoords(level, pos.below());
            addFace(layer, output, x, y, z, new Vector3f(0.0f, bottomOffs, 0.0f), u0, v0, new Vector3f(1.0f, bottomOffs, 0.0f), u1, v0, new Vector3f(1.0f, bottomOffs, 1.0f), u1, v1, new Vector3f(0.0f, bottomOffs, 1.0f), u0, v1, tintColor, brightness2, belowLightCoords, Direction.DOWN, false);
        }
        int sideLightCoords = getLightCoords(level, pos);
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction faceDir = it.next();
            switch (faceDir) {
                case NORTH:
                    hh0 = heightNorthWest;
                    hh1 = heightNorthEast;
                    x0 = x;
                    x1 = x + 1.0f;
                    z0 = z + 0.001f;
                    z1 = z + 0.001f;
                    renderCondition = renderNorth;
                    faceState = blockStateNorth;
                    break;
                case SOUTH:
                    hh0 = heightSouthEast;
                    hh1 = heightSouthWest;
                    x0 = x + 1.0f;
                    x1 = x;
                    z0 = (z + 1.0f) - 0.001f;
                    z1 = (z + 1.0f) - 0.001f;
                    renderCondition = renderSouth;
                    faceState = blockStateSouth;
                    break;
                case WEST:
                    hh0 = heightSouthWest;
                    hh1 = heightNorthWest;
                    x0 = x + 0.001f;
                    x1 = x + 0.001f;
                    z0 = z + 1.0f;
                    z1 = z;
                    renderCondition = renderWest;
                    faceState = blockStateWest;
                    break;
                case EAST:
                    hh0 = heightNorthEast;
                    hh1 = heightSouthEast;
                    x0 = (x + 1.0f) - 0.001f;
                    x1 = (x + 1.0f) - 0.001f;
                    z0 = z;
                    z1 = z + 1.0f;
                    renderCondition = renderEast;
                    faceState = blockStateEast;
                    break;
                default:
                    throw new UnsupportedOperationException();
            }
            if (renderCondition && !isFaceOccludedByNeighbor(faceDir, Math.max(hh0, hh1), faceState)) {
                TextureAtlasSprite sprite = model.flowingMaterial().sprite();
                boolean isOverlay = false;
                if (model.overlayMaterial() != null) {
                    Block relativeBlock = faceState.getBlock();
                    if ((relativeBlock instanceof HalfTransparentBlock) || (relativeBlock instanceof LeavesBlock)) {
                        sprite = model.overlayMaterial().sprite();
                        isOverlay = true;
                    }
                }
                float u02 = sprite.getU(0.0f);
                float u12 = sprite.getU(0.5f);
                float v012 = sprite.getV((1.0f - hh0) * 0.5f);
                float v02 = sprite.getV((1.0f - hh1) * 0.5f);
                float v12 = sprite.getV(0.5f);
                float shadeSide = faceDir.getAxis() == Direction.Axis.Z ? cardinalLighting.north() : cardinalLighting.west();
                int brightness3 = Math.round(cardinalLighting.up() * shadeSide * 255.0f) & 255;
                addFace(layer, output, x, y, z, new Vector3f(x0 - x, hh0, z0 - z), u02, v012, new Vector3f(x1 - x, hh1, z1 - z), u12, v02, new Vector3f(x1 - x, bottomOffs, z1 - z), u12, v12, new Vector3f(x0 - x, bottomOffs, z0 - z), u02, v12, tintColor, brightness3, sideLightCoords, faceDir, !isOverlay);
            }
        }
    }

    private void addFace(final ChunkSectionLayer layer, final Output output, final float fx, final float fy, final float fz, final Vector3fc x0, final float u0, final float v0, final Vector3fc x1, final float u1, final float v1, final Vector3fc x2, final float u2, final float v2, final Vector3fc x3, final float u3, final float v3, final int color, final int brightness, final int lightCoords, final Direction faceDir, final boolean addBackFace) {
        long packedUV0 = UVPair.pack(u0, v0);
        long packedUV1 = UVPair.pack(u1, v1);
        long packedUV2 = UVPair.pack(u2, v2);
        long packedUV3 = UVPair.pack(u3, v3);
        BakedQuad bakedQuad = new BakedQuad(x0, x1, x2, x3, packedUV0, packedUV1, packedUV2, packedUV3, faceDir, null);
        output.put(layer, fx, fy, fz, bakedQuad, color, brightness, lightCoords);
        if (addBackFace) {
            BakedQuad backFaceBakedQuad = new BakedQuad(x0, x3, x2, x1, packedUV0, packedUV3, packedUV2, packedUV1, faceDir.getOpposite(), null);
            output.put(layer, fx, fy, fz, backFaceBakedQuad, color, brightness, lightCoords);
        }
    }

    private float calculateAverageHeight(final BlockAndTintGetter level, final Fluid type, final float heightSelf, final float height2, final float height1, final BlockPos cornerPos) {
        if (height1 >= 1.0f || height2 >= 1.0f) {
            return 1.0f;
        }
        float[] weightedHeight = new float[2];
        if (height1 > 0.0f || height2 > 0.0f) {
            float heightCorner = getHeight(level, type, cornerPos);
            if (heightCorner >= 1.0f) {
                return 1.0f;
            }
            addWeightedHeight(weightedHeight, heightCorner);
        }
        addWeightedHeight(weightedHeight, heightSelf);
        addWeightedHeight(weightedHeight, height1);
        addWeightedHeight(weightedHeight, height2);
        return weightedHeight[0] / weightedHeight[1];
    }

    private void addWeightedHeight(final float[] weightedHeight, final float height) {
        if (height >= 0.8f) {
            weightedHeight[0] = weightedHeight[0] + (height * 10.0f);
            weightedHeight[1] = weightedHeight[1] + 10.0f;
        } else if (height >= 0.0f) {
            weightedHeight[0] = weightedHeight[0] + height;
            weightedHeight[1] = weightedHeight[1] + 1.0f;
        }
    }

    private float getHeight(final BlockAndTintGetter level, final Fluid fluidType, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return getHeight(level, fluidType, pos, state, state.getFluidState());
    }

    private float getHeight(final BlockAndTintGetter level, final Fluid fluidType, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (fluidState.is((FluidState) fluidType)) {
            BlockState aboveState = level.getBlockState(pos.above());
            if (aboveState.getFluidState().is((FluidState) fluidType)) {
                return 1.0f;
            }
            return fluidState.getOwnHeight();
        } else if (!state.isSolid()) {
            return 0.0f;
        } else {
            return -1.0f;
        }
    }

    private void vertex(final VertexConsumer builder, final float x, final float y, final float z, final int color, final float u, final float v, final int lightCoords) {
        builder.addVertex(x, y, z, color, u, v, OverlayTexture.NO_OVERLAY, lightCoords, 0.0f, 1.0f, 0.0f);
    }

    private int getLightCoords(final BlockAndTintGetter level, final BlockPos pos) {
        return LightCoordsUtil.max(LightCoordsUtil.getLightCoords(level, pos), LightCoordsUtil.getLightCoords(level, pos.above()));
    }
}
