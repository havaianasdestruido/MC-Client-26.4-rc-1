package net.minecraft.client.renderer.debug;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debug.DebugPoiInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/PoiDebugRenderer.class */
public class PoiDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final int MAX_RENDER_DIST_FOR_POI_INFO = 30;
    private static final float TEXT_SCALE = 0.32f;
    private static final int ORANGE = -23296;
    private final BrainDebugRenderer brainRenderer;

    public PoiDebugRenderer(final BrainDebugRenderer brainRenderer) {
        this.brainRenderer = brainRenderer;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        BlockPos playerPos = BlockPos.containing(camX, camY, camZ);
        debugValues.forEachBlock(DebugSubscriptions.POIS, pos, poi -> {
            if (playerPos.closerThan(pos, 30.0d)) {
                highlightPoi(pos);
                renderPoiInfo(poi, debugValues);
            }
        });
        this.brainRenderer.getGhostPois(debugValues).forEach(poiPos, value -> {
            if (debugValues.getBlockValue(DebugSubscriptions.POIS, poiPos) == null && playerPos.closerThan(poiPos, 30.0d)) {
                renderGhostPoi(poiPos, value);
            }
        });
    }

    private static void highlightPoi(final BlockPos poiPos) {
        Gizmos.cuboid(poiPos, 0.05f, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.2f, 0.2f, 1.0f)));
    }

    private void renderGhostPoi(final BlockPos poiPos, final List<String> names) {
        Gizmos.cuboid(poiPos, 0.05f, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.2f, 0.2f, 1.0f)));
        Gizmos.billboardTextOverBlock(names.toString(), poiPos, 0, CommonColors.YELLOW, 0.32f);
        Gizmos.billboardTextOverBlock("Ghost POI", poiPos, 1, CommonColors.RED, 0.32f);
    }

    private void renderPoiInfo(final DebugPoiInfo poi, final DebugValueAccess debugValues) {
        int row = 0;
        if (SharedConstants.DEBUG_BRAIN) {
            List<String> ticketHolderNames = getTicketHolderNames(poi, false, debugValues);
            if (ticketHolderNames.size() < 4) {
                renderTextOverPoi("Owners: " + String.valueOf(ticketHolderNames), poi, 0, CommonColors.YELLOW);
            } else {
                renderTextOverPoi(ticketHolderNames.size() + " ticket holders", poi, 0, CommonColors.YELLOW);
            }
            int row2 = 0 + 1;
            List<String> potentialTicketHolderNames = getTicketHolderNames(poi, true, debugValues);
            if (potentialTicketHolderNames.size() < 4) {
                renderTextOverPoi("Candidates: " + String.valueOf(potentialTicketHolderNames), poi, row2, ORANGE);
            } else {
                renderTextOverPoi(potentialTicketHolderNames.size() + " potential owners", poi, row2, ORANGE);
            }
            row = row2 + 1;
        }
        renderTextOverPoi("Free tickets: " + poi.freeTicketCount(), poi, row, CommonColors.YELLOW);
        renderTextOverPoi(poi.poiType().getRegisteredName(), poi, row + 1, -1);
    }

    private static void renderTextOverPoi(final String text, final DebugPoiInfo poi, final int row, final int color) {
        Gizmos.billboardTextOverBlock(text, poi.pos(), row, color, 0.32f);
    }

    private List<String> getTicketHolderNames(final DebugPoiInfo poi, final boolean potential, final DebugValueAccess debugValues) {
        List<String> names = new ArrayList<>();
        debugValues.forEachEntity(DebugSubscriptions.BRAINS, entity, brainDump -> {
            boolean include = potential ? brainDump.hasPotentialPoi(poi.pos()) : brainDump.hasPoi(poi.pos());
            if (include) {
                names.add(DebugEntityNameGenerator.getEntityName(entity.getUUID()));
            }
        });
        return names;
    }
}
