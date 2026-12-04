package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/HeightMapRenderer.class */
public class HeightMapRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private static final int CHUNK_DIST = 2;
    private static final float BOX_HEIGHT = 0.09375f;

    public HeightMapRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        LevelAccessor level = this.minecraft.level;
        BlockPos playerPos = BlockPos.containing(camX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, camZ);
        for (int chunkX = -2; chunkX <= 2; chunkX++) {
            for (int chunkZ = -2; chunkZ <= 2; chunkZ++) {
                ChunkAccess chunk = level.getChunk(playerPos.offset(chunkX * 16, 0, chunkZ * 16));
                for (Map.Entry<Heightmap.Types, Heightmap> heightmapEntry : chunk.getHeightmaps()) {
                    Heightmap.Types type = heightmapEntry.getKey();
                    ChunkPos chunkPos = chunk.getPos();
                    Vector3f color = getColor(type);
                    for (int relativeX = 0; relativeX < 16; relativeX++) {
                        for (int relativeZ = 0; relativeZ < 16; relativeZ++) {
                            int xx = SectionPos.sectionToBlockCoord(chunkPos.x(), relativeX);
                            int zz = SectionPos.sectionToBlockCoord(chunkPos.z(), relativeZ);
                            float height = level.getHeight(type, xx, zz) + (type.ordinal() * BOX_HEIGHT);
                            Gizmos.cuboid(new AABB(xx + 0.25f, height, zz + 0.25f, xx + 0.75f, height + BOX_HEIGHT, zz + 0.75f), GizmoStyle.fill(ARGB.colorFromFloat(1.0f, color.x(), color.y(), color.z())));
                        }
                    }
                }
            }
        }
    }

    private Vector3f getColor(final Heightmap.Types type) {
        switch (type) {
            case WORLD_SURFACE_WG:
                return new Vector3f(1.0f, 1.0f, 0.0f);
            case OCEAN_FLOOR_WG:
                return new Vector3f(1.0f, 0.0f, 1.0f);
            case WORLD_SURFACE:
                return new Vector3f(0.0f, 0.7f, 0.0f);
            case OCEAN_FLOOR:
                return new Vector3f(0.0f, 0.0f, 0.5f);
            case MOTION_BLOCKING:
                return new Vector3f(0.0f, 0.3f, 0.3f);
            case MOTION_BLOCKING_NO_LEAVES:
                return new Vector3f(0.0f, 0.5f, 0.5f);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
