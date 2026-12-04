package net.minecraft.client.gui.components.debug;

import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryPosition.class */
public class DebugEntryPosition implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        String str;
        LongSet longSet;
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (entity == null) {
            return;
        }
        BlockPos feetPos = minecraft.getCameraEntity().blockPosition();
        ChunkPos chunkPos = ChunkPos.containing(feetPos);
        Direction direction = entity.getDirection();
        switch (direction) {
            case NORTH:
                str = "Towards negative Z";
                break;
            case SOUTH:
                str = "Towards positive Z";
                break;
            case WEST:
                str = "Towards negative X";
                break;
            case EAST:
                str = "Towards positive X";
                break;
            default:
                str = "Invalid";
                break;
        }
        String faceString = str;
        if (serverOrClientLevel instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) serverOrClientLevel;
            longSet = serverLevel.getForceLoadedChunks();
        } else {
            longSet = LongSets.EMPTY_SET;
        }
        LongSet chunks = longSet;
        displayer.addFactToGroup(DebugGroups.POSITION, "XYZ", fact -> {
            fact.formattedValue("%.3f", Double.valueOf(minecraft.getCameraEntity().getX())).text(" / ").formattedValue("%.5f", Double.valueOf(minecraft.getCameraEntity().getY())).text(" / ").formattedValue("%.3f", Double.valueOf(minecraft.getCameraEntity().getZ()));
        });
        displayer.addFactToGroup(DebugGroups.POSITION, "Block", fact2 -> {
            fact2.value(feetPos.getX()).text(" ").value(feetPos.getY()).text(" ").value(feetPos.getZ());
        });
        displayer.addFactToGroup(DebugGroups.POSITION, "Chunk", fact3 -> {
            fact3.value(chunkPos.x()).text(" ").value(SectionPos.blockToSectionCoord(feetPos.getY())).text(" ").value(chunkPos.z()).text(" [").value(chunkPos.getRegionLocalX()).text(" ").value(chunkPos.getRegionLocalZ()).text(" in ").formattedValue("r.%d.%d.mca", Integer.valueOf(chunkPos.getRegionX()), Integer.valueOf(chunkPos.getRegionZ())).text("]");
        });
        displayer.addFactToGroup(DebugGroups.POSITION, "Facing", fact4 -> {
            fact4.value(direction.toString()).text(" (").value(faceString).text(") (").formattedValue("%.1f", Float.valueOf(Mth.wrapDegrees(entity.getYRot()))).text(" / ").formattedValue("%.1f", Float.valueOf(Mth.wrapDegrees(entity.getXRot()))).text(")");
        });
        displayer.addFactToGroup(DebugGroups.POSITION, ServerPlayer.TAG_DIMENSION, fact5 -> {
            fact5.value(minecraft.level.dimension().identifier().toString());
        });
        if (!chunks.isEmpty()) {
            displayer.addFactToGroup(DebugGroups.POSITION, "Forced Chunks", fact6 -> {
                fact6.value(chunks.size());
            });
        }
    }
}
