package net.minecraft.client.renderer.debug;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debug.DebugBeeInfo;
import net.minecraft.util.debug.DebugGoalInfo;
import net.minecraft.util.debug.DebugHiveInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/client/renderer/debug/BeeDebugRenderer.class */
public class BeeDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final boolean SHOW_GOAL_FOR_ALL_BEES = true;
    private static final boolean SHOW_NAME_FOR_ALL_BEES = true;
    private static final boolean SHOW_HIVE_FOR_ALL_BEES = true;
    private static final boolean SHOW_FLOWER_POS_FOR_ALL_BEES = true;
    private static final boolean SHOW_TRAVEL_TICKS_FOR_ALL_BEES = true;
    private static final boolean SHOW_GOAL_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_NAME_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_HIVE_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_FLOWER_POS_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_TRAVEL_TICKS_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_HIVE_MEMBERS = true;
    private static final boolean SHOW_BLACKLISTS = true;
    private static final int MAX_RENDER_DIST_FOR_HIVE_OVERLAY = 30;
    private static final int MAX_RENDER_DIST_FOR_BEE_OVERLAY = 30;
    private static final int MAX_TARGETING_DIST = 8;
    private static final float TEXT_SCALE = 0.32f;
    private static final int ORANGE = -23296;
    private static final int GRAY = -3355444;
    private static final int PINK = -98404;
    private final Minecraft minecraft;
    private UUID lastLookedAtUuid;

    public BeeDebugRenderer(final Minecraft minecraft) {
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
        BlockPos playerPos = getCamera().blockPosition();
        debugValues.forEachEntity(DebugSubscriptions.BEES, entity, beeInfo -> {
            if (this.minecraft.player.closerThan(entity, 30.0d)) {
                DebugGoalInfo goalInfo = (DebugGoalInfo) debugValues.getEntityValue(DebugSubscriptions.GOAL_SELECTORS, entity);
                renderBeeInfo(entity, beeInfo, goalInfo);
            }
        });
        renderFlowerInfos(debugValues);
        Map<BlockPos, Set<UUID>> hiveBlacklistMap = createHiveBlacklistMap(debugValues);
        debugValues.forEachBlock(DebugSubscriptions.BEE_HIVES, pos, hive -> {
            if (playerPos.closerThan(pos, 30.0d)) {
                highlightHive(pos);
                Set<UUID> beesWhoBlacklistThisHive = (Set) hiveBlacklistMap.getOrDefault(pos, Set.of());
                renderHiveInfo(pos, hive, beesWhoBlacklistThisHive, debugValues);
            }
        });
        getGhostHives(debugValues).forEach(ghostHivePos, value -> {
            if (playerPos.closerThan(ghostHivePos, 30.0d)) {
                renderGhostHive(ghostHivePos, value);
            }
        });
    }

    private Map<BlockPos, Set<UUID>> createHiveBlacklistMap(final DebugValueAccess debugValues) {
        Map<BlockPos, Set<UUID>> hiveBlacklistMap = new HashMap<>();
        debugValues.forEachEntity(DebugSubscriptions.BEES, entity, bee -> {
            for (BlockPos blacklistedFlowerPos : bee.blacklistedHives()) {
                ((Set) hiveBlacklistMap.computeIfAbsent(blacklistedFlowerPos, k -> {
                    return new HashSet();
                })).add(entity.getUUID());
            }
        });
        return hiveBlacklistMap;
    }

    private void renderFlowerInfos(final DebugValueAccess debugValues) {
        Map<BlockPos, Set<UUID>> beesPerFlower = new HashMap<>();
        debugValues.forEachEntity(DebugSubscriptions.BEES, entity, bee -> {
            if (bee.flowerPos().isPresent()) {
                ((Set) beesPerFlower.computeIfAbsent(bee.flowerPos().get(), k -> {
                    return new HashSet();
                })).add(entity.getUUID());
            }
        });
        beesPerFlower.forEach(flowerPos, beesWithThisFlower -> {
            Set<String> beeNames = (Set) beesWithThisFlower.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
            int row = 1 + 1;
            Gizmos.billboardTextOverBlock(beeNames.toString(), flowerPos, 1, CommonColors.YELLOW, 0.32f);
            int i = row + 1;
            Gizmos.billboardTextOverBlock("Flower", flowerPos, row, -1, 0.32f);
            Gizmos.cuboid(flowerPos, 0.05f, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.8f, 0.8f, 0.0f)));
        });
    }

    private static String getBeeUuidsAsString(final Collection<UUID> uuids) {
        if (uuids.isEmpty()) {
            return "-";
        }
        if (uuids.size() > 3) {
            return uuids.size() + " bees";
        }
        return ((Set) uuids.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet())).toString();
    }

    private static void highlightHive(final BlockPos hivePos) {
        Gizmos.cuboid(hivePos, 0.05f, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.2f, 0.2f, 1.0f)));
    }

    private void renderGhostHive(final BlockPos ghostHivePos, final List<String> hiveMemberNames) {
        Gizmos.cuboid(ghostHivePos, 0.05f, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.2f, 0.2f, 1.0f)));
        Gizmos.billboardTextOverBlock(hiveMemberNames.toString(), ghostHivePos, 0, CommonColors.YELLOW, 0.32f);
        Gizmos.billboardTextOverBlock("Ghost Hive", ghostHivePos, 1, CommonColors.RED, 0.32f);
    }

    private void renderHiveInfo(final BlockPos hivePos, final DebugHiveInfo hive, final Collection<UUID> beesWhoBlacklistThisHive, final DebugValueAccess debugValues) {
        int row;
        int row2 = 0;
        if (!beesWhoBlacklistThisHive.isEmpty()) {
            row2 = 0 + 1;
            renderTextOverHive("Blacklisted by " + getBeeUuidsAsString(beesWhoBlacklistThisHive), hivePos, 0, CommonColors.RED);
        }
        int i = row2;
        int row3 = row2 + 1;
        renderTextOverHive("Out: " + getBeeUuidsAsString(getHiveMembers(hivePos, debugValues)), hivePos, i, GRAY);
        if (hive.occupantCount() == 0) {
            row = row3 + 1;
            renderTextOverHive("In: -", hivePos, row3, CommonColors.YELLOW);
        } else if (hive.occupantCount() == 1) {
            row = row3 + 1;
            renderTextOverHive("In: 1 bee", hivePos, row3, CommonColors.YELLOW);
        } else {
            row = row3 + 1;
            renderTextOverHive("In: " + hive.occupantCount() + " bees", hivePos, row3, CommonColors.YELLOW);
        }
        int i2 = row;
        int row4 = row + 1;
        renderTextOverHive("Honey: " + hive.honeyLevel(), hivePos, i2, ORANGE);
        int i3 = row4 + 1;
        renderTextOverHive(hive.type().getName().getString() + (hive.sedated() ? " (sedated)" : LocalTime.ROOT_LOCALE), hivePos, row4, -1);
    }

    private void renderBeeInfo(final Entity entity, final DebugBeeInfo beeInfo, final DebugGoalInfo goalInfo) {
        int row;
        int row2;
        isBeeSelected(entity);
        int row3 = 0 + 1;
        Gizmos.billboardTextOverMob(entity, 0, beeInfo.toString(), -1, 0.48f);
        if (beeInfo.hivePos().isEmpty()) {
            row = row3 + 1;
            Gizmos.billboardTextOverMob(entity, row3, "No hive", PINK, 0.32f);
        } else {
            row = row3 + 1;
            Gizmos.billboardTextOverMob(entity, row3, "Hive: " + getPosDescription(entity, beeInfo.hivePos().get()), CommonColors.YELLOW, 0.32f);
        }
        if (beeInfo.flowerPos().isEmpty()) {
            int i = row;
            row2 = row + 1;
            Gizmos.billboardTextOverMob(entity, i, "No flower", PINK, 0.32f);
        } else {
            int i2 = row;
            row2 = row + 1;
            Gizmos.billboardTextOverMob(entity, i2, "Flower: " + getPosDescription(entity, beeInfo.flowerPos().get()), CommonColors.YELLOW, 0.32f);
        }
        if (goalInfo != null) {
            for (DebugGoalInfo.DebugGoal goal : goalInfo.goals()) {
                if (goal.isRunning()) {
                    int i3 = row2;
                    row2++;
                    Gizmos.billboardTextOverMob(entity, i3, goal.name(), CommonColors.GREEN, 0.32f);
                }
            }
        }
        if (beeInfo.travelTicks() > 0) {
            int color = beeInfo.travelTicks() < 2400 ? GRAY : ORANGE;
            int i4 = row2;
            int i5 = row2 + 1;
            Gizmos.billboardTextOverMob(entity, i4, "Travelling: " + beeInfo.travelTicks() + " ticks", color, 0.32f);
        }
    }

    private static void renderTextOverHive(final String text, final BlockPos hivePos, final int row, final int color) {
        Gizmos.billboardTextOverBlock(text, hivePos, row, color, 0.32f);
    }

    private Camera getCamera() {
        return this.minecraft.gameRenderer.mainCamera();
    }

    private String getPosDescription(final Entity entity, final BlockPos pos) {
        double dist = pos.distToCenterSqr(entity.position());
        double distRounded = Math.round(dist * 10.0d) / 10.0d;
        return pos.toShortString() + " (dist " + distRounded + ")";
    }

    private boolean isBeeSelected(final Entity entity) {
        return Objects.equals(this.lastLookedAtUuid, entity.getUUID());
    }

    private Collection<UUID> getHiveMembers(final BlockPos hivePos, final DebugValueAccess debugValues) {
        Set<UUID> hiveMembers = new HashSet<>();
        debugValues.forEachEntity(DebugSubscriptions.BEES, entity, beeInfo -> {
            if (beeInfo.hasHive(hivePos)) {
                hiveMembers.add(entity.getUUID());
            }
        });
        return hiveMembers;
    }

    private Map<BlockPos, List<String>> getGhostHives(final DebugValueAccess debugValues) {
        Map<BlockPos, List<String>> ghostHives = new HashMap<>();
        debugValues.forEachEntity(DebugSubscriptions.BEES, entity, beeInfo -> {
            if (beeInfo.hivePos().isPresent() && debugValues.getBlockValue(DebugSubscriptions.BEE_HIVES, beeInfo.hivePos().get()) == null) {
                ((List) ghostHives.computeIfAbsent(beeInfo.hivePos().get(), k -> {
                    return new ArrayList();
                })).add(DebugEntityNameGenerator.getEntityName(entity));
            }
        });
        return ghostHives;
    }

    private void updateLastLookedAtUuid() {
        DebugRenderer.getTargetedEntity(this.minecraft.getCameraEntity(), 8).ifPresent(entity -> {
            this.lastLookedAtUuid = entity.getUUID();
        });
    }
}
