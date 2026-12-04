package net.minecraft.client.renderer.debug;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/ChunkDebugRenderer.class */
public class ChunkDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private double lastUpdateTime = Double.NEGATIVE_INFINITY;
    private final int radius = 12;
    private ChunkData data;

    public ChunkDebugRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        double time = Util.getNanos();
        if (time - this.lastUpdateTime > 3.0E9d) {
            this.lastUpdateTime = time;
            IntegratedServer server = this.minecraft.getSingleplayerServer();
            if (server != null) {
                this.data = new ChunkData(this, server, camX, camZ);
            } else {
                this.data = null;
            }
        }
        if (this.data != null) {
            Map<ChunkPos, String> serverData = this.data.serverData.getNow(null);
            double y = this.minecraft.gameRenderer.mainCamera().position().y * 0.85d;
            for (Map.Entry<ChunkPos, String> entry : this.data.clientData.entrySet()) {
                ChunkPos pos = entry.getKey();
                String value = entry.getValue();
                if (serverData != null) {
                    value = value + serverData.get(pos);
                }
                String[] parts = value.split(SigningCryptoUtils.MIME_LINE_SEPARATOR);
                int yOffset = 0;
                for (String part : parts) {
                    Gizmos.billboardText(part, new Vec3(SectionPos.sectionToBlockCoord(pos.x(), 8), y + yOffset, SectionPos.sectionToBlockCoord(pos.z(), 8)), TextGizmo.Style.whiteAndCentered().withScale(2.4f)).setAlwaysOnTop();
                    yOffset -= 2;
                }
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/debug/ChunkDebugRenderer$ChunkData.class */
    private final class ChunkData {
        private final Map<ChunkPos, String> clientData;
        private final CompletableFuture<Map<ChunkPos, String>> serverData;

        private ChunkData(final ChunkDebugRenderer this$0, final IntegratedServer server, final double camX, final double camZ) {
            String result;
            Objects.requireNonNull(this$0);
            ClientLevel clientLevel = this$0.minecraft.level;
            ResourceKey<Level> dimension = clientLevel.dimension();
            int cx = SectionPos.posToSectionCoord(camX);
            int cz = SectionPos.posToSectionCoord(camZ);
            ImmutableMap.Builder<ChunkPos, String> builder = ImmutableMap.builder();
            ClientChunkCache clientChunkSource = clientLevel.getChunkSource();
            for (int x = cx - 12; x <= cx + 12; x++) {
                for (int z = cz - 12; z <= cz + 12; z++) {
                    ChunkPos pos = new ChunkPos(x, z);
                    LevelChunk clientChunk = clientChunkSource.getChunk(x, z, false);
                    String result2 = LocalTime.ROOT_LOCALE + "Client: ";
                    if (clientChunk == null) {
                        result = result2 + "0n/a\n";
                    } else {
                        result = (result2 + (clientChunk.isEmpty() ? " E" : LocalTime.ROOT_LOCALE)) + "\n";
                    }
                    builder.put(pos, result);
                }
            }
            this.clientData = builder.build();
            this.serverData = server.submit(() -> {
                ServerLevel serverLevel = server.getLevel(dimension);
                if (serverLevel == null) {
                    return ImmutableMap.of();
                }
                ImmutableMap.Builder<ChunkPos, String> serverBuilder = ImmutableMap.builder();
                ServerChunkCache serverChunkSource = serverLevel.getChunkSource();
                for (int x2 = cx - 12; x2 <= cx + 12; x2++) {
                    for (int z2 = cz - 12; z2 <= cz + 12; z2++) {
                        ChunkPos pos2 = new ChunkPos(x2, z2);
                        serverBuilder.put(pos2, "Server: " + serverChunkSource.getChunkDebugData(pos2));
                    }
                }
                return serverBuilder.build();
            });
        }
    }
}
