package net.minecraft.client.renderer.debug;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/LightDebugRenderer.class */
public class LightDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final boolean showBlockLight;
    private final boolean showSkyLight;
    private static final int MAX_RENDER_DIST = 10;

    public LightDebugRenderer(final Minecraft minecraft, final boolean showBlockLight, final boolean showSkyLight) {
        this.minecraft = minecraft;
        this.showBlockLight = showBlockLight;
        this.showSkyLight = showSkyLight;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        int blockBrightness;
        Level level = this.minecraft.level;
        BlockPos playerPos = BlockPos.containing(camX, camY, camZ);
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        for (BlockPos blockPos : BlockPos.betweenClosed(playerPos.offset(-10, -10, -10), playerPos.offset(10, 10, 10))) {
            int skyBrightness = level.getBrightness(LightLayer.SKY, blockPos);
            long sectionNode = SectionPos.blockToSection(blockPos.asLong());
            if (longOpenHashSet.add(sectionNode)) {
                Gizmos.billboardText(level.getChunkSource().getLightEngine().getDebugData(LightLayer.SKY, SectionPos.of(sectionNode)), new Vec3(SectionPos.sectionToBlockCoord(SectionPos.x(sectionNode), 8), SectionPos.sectionToBlockCoord(SectionPos.y(sectionNode), 8), SectionPos.sectionToBlockCoord(SectionPos.z(sectionNode), 8)), TextGizmo.Style.forColorAndCentered(CommonColors.RED).withScale(4.8f));
            }
            if (skyBrightness != 15 && this.showSkyLight) {
                int color = ARGB.srgbLerp(skyBrightness / 15.0f, (int) CommonColors.BLUE, -16711681);
                Gizmos.billboardText(String.valueOf(skyBrightness), Vec3.atLowerCornerWithOffset(blockPos, 0.5d, 0.25d, 0.5d), TextGizmo.Style.forColorAndCentered(color));
            }
            if (this.showBlockLight && (blockBrightness = level.getBrightness(LightLayer.BLOCK, blockPos)) != 0) {
                int color2 = ARGB.srgbLerp(blockBrightness / 15.0f, -5636096, (int) CommonColors.YELLOW);
                Gizmos.billboardText(String.valueOf(level.getBrightness(LightLayer.BLOCK, blockPos)), Vec3.atCenterOf(blockPos), TextGizmo.Style.forColorAndCentered(color2));
            }
        }
    }
}
