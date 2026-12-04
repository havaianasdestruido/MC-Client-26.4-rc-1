package net.minecraft.client.renderer.debug;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debug.DebugBrainDump;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/BrainDebugRenderer.class */
public class BrainDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final boolean SHOW_NAME_FOR_ALL = true;
    private static final boolean SHOW_PROFESSION_FOR_ALL = false;
    private static final boolean SHOW_BEHAVIORS_FOR_ALL = false;
    private static final boolean SHOW_ACTIVITIES_FOR_ALL = false;
    private static final boolean SHOW_INVENTORY_FOR_ALL = false;
    private static final boolean SHOW_GOSSIPS_FOR_ALL = false;
    private static final boolean SHOW_HEALTH_FOR_ALL = false;
    private static final boolean SHOW_WANTS_GOLEM_FOR_ALL = true;
    private static final boolean SHOW_ANGER_LEVEL_FOR_ALL = false;
    private static final boolean SHOW_NAME_FOR_SELECTED = true;
    private static final boolean SHOW_PROFESSION_FOR_SELECTED = true;
    private static final boolean SHOW_BEHAVIORS_FOR_SELECTED = true;
    private static final boolean SHOW_ACTIVITIES_FOR_SELECTED = true;
    private static final boolean SHOW_MEMORIES_FOR_SELECTED = true;
    private static final boolean SHOW_INVENTORY_FOR_SELECTED = true;
    private static final boolean SHOW_GOSSIPS_FOR_SELECTED = true;
    private static final boolean SHOW_HEALTH_FOR_SELECTED = true;
    private static final boolean SHOW_WANTS_GOLEM_FOR_SELECTED = true;
    private static final boolean SHOW_ANGER_LEVEL_FOR_SELECTED = true;
    private static final int MAX_RENDER_DIST_FOR_BRAIN_INFO = 30;
    private static final int MAX_TARGETING_DIST = 8;
    private static final float TEXT_SCALE = 0.32f;
    private static final int CYAN = -16711681;
    private static final int GRAY = -3355444;
    private static final int PINK = -98404;
    private static final int ORANGE = -23296;
    private final Minecraft minecraft;
    private UUID lastLookedAtUuid;

    public BrainDebugRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        doRender(debugValues);
        if (!this.minecraft.player.isSpectator()) {
            updateLastLookedAtUuid();
        }
    }

    private void doRender(final DebugValueAccess debugValues) {
        debugValues.forEachEntity(DebugSubscriptions.BRAINS, entity, brainDump -> {
            if (this.minecraft.player.closerThan(entity, 30.0d)) {
                renderBrainInfo(entity, brainDump);
            }
        });
    }

    private void renderBrainInfo(final Entity entity, final DebugBrainDump brainDump) {
        boolean selected = isMobSelected(entity);
        Gizmos.billboardTextOverMob(entity, 0, brainDump.name(), -1, 0.48f);
        int row = 0 + 1;
        if (selected) {
            Gizmos.billboardTextOverMob(entity, row, brainDump.profession() + " " + brainDump.xp() + " xp", -1, 0.32f);
            row++;
        }
        if (selected) {
            int color = brainDump.health() < brainDump.maxHealth() ? ORANGE : -1;
            Gizmos.billboardTextOverMob(entity, row, "health: " + String.format(Locale.ROOT, "%.1f", Float.valueOf(brainDump.health())) + " / " + String.format(Locale.ROOT, "%.1f", Float.valueOf(brainDump.maxHealth())), color, 0.32f);
            row++;
        }
        if (selected && !brainDump.inventory().equals(LocalTime.ROOT_LOCALE)) {
            Gizmos.billboardTextOverMob(entity, row, brainDump.inventory(), PINK, 0.32f);
            row++;
        }
        if (selected) {
            for (String goal : brainDump.behaviors()) {
                Gizmos.billboardTextOverMob(entity, row, goal, CYAN, 0.32f);
                row++;
            }
        }
        if (selected) {
            for (String activity : brainDump.activities()) {
                Gizmos.billboardTextOverMob(entity, row, activity, CommonColors.GREEN, 0.32f);
                row++;
            }
        }
        if (brainDump.wantsGolem()) {
            Gizmos.billboardTextOverMob(entity, row, "Wants Golem", ORANGE, 0.32f);
            row++;
        }
        if (selected && brainDump.angerLevel() != -1) {
            Gizmos.billboardTextOverMob(entity, row, "Anger Level: " + brainDump.angerLevel(), PINK, 0.32f);
            row++;
        }
        if (selected) {
            for (String gossip : brainDump.gossips()) {
                if (gossip.startsWith(brainDump.name())) {
                    Gizmos.billboardTextOverMob(entity, row, gossip, -1, 0.32f);
                } else {
                    Gizmos.billboardTextOverMob(entity, row, gossip, ORANGE, 0.32f);
                }
                row++;
            }
        }
        if (selected) {
            for (String memory : Lists.reverse(brainDump.memories())) {
                Gizmos.billboardTextOverMob(entity, row, memory, GRAY, 0.32f);
                row++;
            }
        }
    }

    private boolean isMobSelected(final Entity entity) {
        return Objects.equals(this.lastLookedAtUuid, entity.getUUID());
    }

    public Map<BlockPos, List<String>> getGhostPois(final DebugValueAccess debugValues) {
        Map<BlockPos, List<String>> ghostPois = new HashMap<>();
        debugValues.forEachEntity(DebugSubscriptions.BRAINS, entity, brainDump -> {
            for (BlockPos poiPos : Iterables.concat(brainDump.pois(), brainDump.potentialPois())) {
                ((List) ghostPois.computeIfAbsent(poiPos, k -> {
                    return new ArrayList();
                })).add(brainDump.name());
            }
        });
        return ghostPois;
    }

    private void updateLastLookedAtUuid() {
        DebugRenderer.getTargetedEntity(this.minecraft.getCameraEntity(), 8).ifPresent(entity -> {
            this.lastLookedAtUuid = entity.getUUID();
        });
    }
}
