package net.minecraft.client.gui.components.debug;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RotatingSectionStorage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.SectionPos;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryChunkSectionStatus.class */
public class DebugEntryChunkSectionStatus implements DebugScreenEntry, DebugCustomRenderer {
    private final int CHUNK_SECTION_SIZE_PX = 3;
    private final int CHUNK_SECTION_MARGIN_PX = 2;

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        if (serverOrClientLevel != null) {
            displayer.addToGroup(DebugGroups.CHUNK_RENDERING, this);
        }
    }

    @Override // net.minecraft.client.gui.components.debug.DebugCustomRenderer
    public void extract(final GuiGraphicsExtractor graphics, final int left, final int top, final DebugColumn.Side side) {
        ViewArea viewArea = Minecraft.getInstance().levelRenderer.viewArea();
        if (viewArea == null) {
            return;
        }
        RotatingSectionStorage<SectionRenderDispatcher.RenderSection> sections = viewArea.getSections();
        int xo = sections.centerSectionPos().x();
        int zo = sections.centerSectionPos().z();
        int radius = sections.radius();
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        ObjectListIterator it = Minecraft.getInstance().levelRenderer.visibleSections().iterator();
        while (it.hasNext()) {
            SectionRenderDispatcher.RenderSection section = (SectionRenderDispatcher.RenderSection) it.next();
            longOpenHashSet.add(SectionPos.getZeroNode(section.getSectionNode()));
        }
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                int color = getColorForSection(sections, x + xo, z + zo);
                int x0 = left + ((radius + x) * 5);
                int y0 = top + ((radius + z) * 5);
                if (longOpenHashSet.contains(SectionPos.getZeroNode(x + xo, z + zo))) {
                    graphics.fill(x0 - 1, y0 - 1, x0 + 3 + 1, y0 + 3 + 1, -1);
                }
                graphics.fill(x0, y0, x0 + 3, y0 + 3, color);
            }
        }
    }

    private int getColorForSection(final RotatingSectionStorage<SectionRenderDispatcher.RenderSection> sections, final int x, final int z) {
        boolean hasPendingCompile = false;
        for (int y = sections.maxY(); y >= sections.minY(); y--) {
            SectionRenderDispatcher.RenderSection section = sections.getValue(x, y, z);
            if (section != null) {
                if (section.hasCompileTaskScheduled()) {
                    hasPendingCompile = true;
                }
                if (section.getSectionMesh().hasRenderableLayers()) {
                    return CommonColors.GREEN;
                }
            }
        }
        if (hasPendingCompile) {
            return CommonColors.YELLOW;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || level.getChunk(x, z).isEmpty()) {
            return CommonColors.RED;
        }
        if (!level.getLightEngine().lightOnInColumn(SectionPos.getZeroNode(x, z))) {
            return CommonColors.COSMOS_PINK;
        }
        return -16777216;
    }

    @Override // net.minecraft.client.gui.components.debug.DebugCustomRenderer
    public int height() {
        ViewArea viewArea = Minecraft.getInstance().levelRenderer.viewArea();
        if (viewArea == null) {
            return 0;
        }
        return (((viewArea.getSections().radius() * 2) + 1) * 5) - 2;
    }

    @Override // net.minecraft.client.gui.components.debug.DebugCustomRenderer
    public int width(final int groupWidth) {
        return height();
    }
}
