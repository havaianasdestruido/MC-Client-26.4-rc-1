package net.minecraft.client.gui.contextualbar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.waypoints.PartialTickSupplier;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.Waypoint;

/* loaded from: client (1).jar:net/minecraft/client/gui/contextualbar/LocatorBar.class */
public class LocatorBar implements ContextualBar {
    private static final Identifier LOCATOR_BAR_BACKGROUND = Identifier.withDefaultNamespace("hud/locator_bar_background");
    private static final Identifier LOCATOR_BAR_ARROW_UP = Identifier.withDefaultNamespace("hud/locator_bar_arrow_up");
    private static final Identifier LOCATOR_BAR_ARROW_DOWN = Identifier.withDefaultNamespace("hud/locator_bar_arrow_down");
    private static final int DOT_SIZE = 9;
    private static final int VISIBLE_DEGREE_RANGE = 60;
    private static final int ARROW_WIDTH = 7;
    private static final int ARROW_HEIGHT = 5;
    private static final int ARROW_LEFT = 1;
    private static final int ARROW_PADDING = 1;
    private final Minecraft minecraft;

    public LocatorBar(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.gui.contextualbar.ContextualBar
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, LOCATOR_BAR_BACKGROUND, left(this.minecraft.getWindow()), top(this.minecraft.getWindow()), ContextualBar.WIDTH, 5);
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        int top = top(this.minecraft.getWindow());
        Entity cameraEntity = this.minecraft.getCameraEntity();
        if (cameraEntity == null) {
            return;
        }
        Level level = cameraEntity.level();
        TickRateManager tickRateManager = level.tickRateManager();
        PartialTickSupplier partialTickSupplier = entity -> {
            return graphics.deltaTracker().getGameTimeDeltaPartialTick(!tickRateManager.isEntityFrozen(entity));
        };
        this.minecraft.player.connection.getWaypointManager().forEachWaypoint(cameraEntity, waypoint -> {
            int arrowTop;
            Identifier arrowSprite;
            if (((Boolean) waypoint.id().left().map(uuid -> {
                return Boolean.valueOf(uuid.equals(cameraEntity.getUUID()));
            }).orElse(false)).booleanValue()) {
                return;
            }
            double angle = waypoint.yawAngleToCamera(level, this.minecraft.gameRenderer.mainCamera(), partialTickSupplier);
            if (angle <= -60.0d || angle > 60.0d) {
                return;
            }
            int screenMiddle = Mth.ceil((graphics.guiWidth() - 9) / 2.0f);
            Waypoint.Icon icon = waypoint.icon();
            WaypointStyle style = this.minecraft.gui.hud.getWaypointStyles().get(icon.style);
            float distance = Mth.sqrt((float) waypoint.distanceSquared(cameraEntity));
            Identifier sprite = style.sprite(distance);
            int color = icon.color.orElseGet(() -> {
                return (Integer) waypoint.id().map(uuid2 -> {
                    return Integer.valueOf(ARGB.setBrightness(ARGB.color(255, uuid2.hashCode()), 0.9f));
                }, name -> {
                    return Integer.valueOf(ARGB.setBrightness(ARGB.color(255, name.hashCode()), 0.9f));
                });
            }).intValue();
            int dotPosition = Mth.floor(((angle * 173.0d) / 2.0d) / 60.0d);
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, screenMiddle + dotPosition, top - 2, 9, 9, color);
            TrackedWaypoint.PitchDirection pitchDirection = waypoint.pitchDirectionToCamera(level, this.minecraft.gameRenderer, partialTickSupplier);
            if (pitchDirection != TrackedWaypoint.PitchDirection.NONE) {
                if (pitchDirection == TrackedWaypoint.PitchDirection.DOWN) {
                    arrowTop = 6;
                    arrowSprite = LOCATOR_BAR_ARROW_DOWN;
                } else {
                    arrowTop = -6;
                    arrowSprite = LOCATOR_BAR_ARROW_UP;
                }
                graphics.blitSprite(GuiPipeline.TEXTURED, arrowSprite, screenMiddle + dotPosition + 1, top + arrowTop, 7, 5);
            }
        });
    }
}
