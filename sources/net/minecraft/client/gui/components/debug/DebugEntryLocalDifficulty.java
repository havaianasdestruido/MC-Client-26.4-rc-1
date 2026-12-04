package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLocalDifficulty.class */
public class DebugEntryLocalDifficulty implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (entity == null || serverChunk == null || !(serverOrClientLevel instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) serverOrClientLevel;
        BlockPos feetPos = entity.blockPosition();
        if (serverLevel.isInsideBuildHeight(feetPos.getY())) {
            float moonBrightness = serverLevel.getMoonBrightness(feetPos);
            long localTime = serverChunk.getInhabitedTime();
            DifficultyInstance localDifficulty = new DifficultyInstance(serverLevel.getDifficulty(), serverLevel.getOverworldClockTime(), localTime, moonBrightness);
            displayer.addFactToGroup(DebugGroups.MISC, "Local Difficulty", fact -> {
                fact.formattedValue("%.2f", Float.valueOf(localDifficulty.getEffectiveDifficulty())).text(" // ").formattedValue("%.2f", Float.valueOf(localDifficulty.getSpecialMultiplier()));
            });
        }
    }
}
