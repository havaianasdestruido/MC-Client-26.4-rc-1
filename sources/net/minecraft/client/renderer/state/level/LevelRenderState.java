package net.minecraft.client.renderer.state.level;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/level/LevelRenderState.class */
public class LevelRenderState {
    public BlockOutlineRenderState blockOutlineRenderState;
    public long gameTime;
    public float worldPartialTicks;
    public int lastEntityRenderStateCount;
    public int cloudColor;
    public float cloudHeight;
    public boolean render3dCrosshair;
    public boolean renderWireframeTerrain;
    public boolean shouldUseMultiDrawIndirectForTerrain;
    public Runnable playerCompiledSectionCallback;
    public boolean shouldResetChunkLayerSampler;
    public boolean shouldShowEntityOutlines;
    public boolean shouldResetSkyRenderer;
    public CameraRenderState cameraRenderState = new CameraRenderState();
    public final PlayerRenderState playerRenderState = new PlayerRenderState();
    public final List<SectionUpdateRenderState> sectionUpdateRenderStates = new ArrayList();
    public final List<EntityRenderState> entityRenderStates = new ArrayList();
    public final List<BlockEntityRenderState> blockEntityRenderStates = new ArrayList();
    public final List<BlockBreakingRenderState> blockBreakingRenderStates = new ArrayList();
    public final WeatherRenderState weatherRenderState = new WeatherRenderState();
    public final WorldBorderRenderState worldBorderRenderState = new WorldBorderRenderState();
    public final SkyRenderState skyRenderState = new SkyRenderState();
    public final ParticlesRenderState particlesRenderState = new ParticlesRenderState();
    public ChunkLoadingRenderState chunkLoadingRenderState = new ChunkLoadingRenderState();

    public void reset() {
        this.sectionUpdateRenderStates.clear();
        this.playerRenderState.reset();
        this.entityRenderStates.clear();
        this.blockEntityRenderStates.clear();
        this.blockBreakingRenderStates.clear();
        this.blockOutlineRenderState = null;
        this.weatherRenderState.reset();
        this.worldBorderRenderState.reset();
        this.skyRenderState.reset();
        this.particlesRenderState.reset();
        this.chunkLoadingRenderState.reset();
        this.gameTime = 0L;
    }
}
