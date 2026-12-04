package net.minecraft.client.gui.components.debug;

import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryChunkGeneration.class */
public class DebugEntryChunkGeneration implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        ServerLevel serverLevel;
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (serverOrClientLevel instanceof ServerLevel) {
            ServerLevel level = (ServerLevel) serverOrClientLevel;
            serverLevel = level;
        } else {
            serverLevel = null;
        }
        ServerLevel serverLevel2 = serverLevel;
        if (entity == null || serverLevel2 == null) {
            return;
        }
        BlockPos feetPos = entity.blockPosition();
        update(serverChunk, feetPos, serverLevel2, displayer);
    }

    private void update(final LevelChunk serverChunk, final BlockPos feetPos, final ServerLevel serverLevel, final DebugScreenDisplayer displayer) {
        ServerChunkCache chunkSource = serverLevel.getChunkSource();
        SamplerContext samplerContext = SamplerContext.builder().enableCaches().build();
        ChunkGenerator generator = chunkSource.getGenerator();
        RandomState randomState = chunkSource.randomState();
        BiConsumer<String, String> addFact = key, value -> {
            displayer.addFactToGroup(DebugGroups.CHUNK_GENERATION, key, fact -> {
                fact.value(value);
            });
        };
        generator.addDebugScreenInfo(addFact, randomState, feetPos, samplerContext);
        Climate.Sampler sampler = randomState.createClimateSampler(samplerContext);
        BiomeSource biomeSource = generator.getBiomeSource();
        biomeSource.addDebugInfo(addFact, feetPos, sampler);
        if (serverChunk != null && serverChunk.isOldNoiseGeneration()) {
            addFact.accept("Blending", "Old");
        }
    }
}
