package net.minecraft.client.gui.components;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.BossEvent;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/BossHealthOverlay.class */
public class BossHealthOverlay implements Renderable {
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final Identifier[] BAR_BACKGROUND_SPRITES = {Identifier.withDefaultNamespace("boss_bar/pink_background"), Identifier.withDefaultNamespace("boss_bar/blue_background"), Identifier.withDefaultNamespace("boss_bar/red_background"), Identifier.withDefaultNamespace("boss_bar/green_background"), Identifier.withDefaultNamespace("boss_bar/yellow_background"), Identifier.withDefaultNamespace("boss_bar/purple_background"), Identifier.withDefaultNamespace("boss_bar/white_background")};
    private static final Identifier[] BAR_PROGRESS_SPRITES = {Identifier.withDefaultNamespace("boss_bar/pink_progress"), Identifier.withDefaultNamespace("boss_bar/blue_progress"), Identifier.withDefaultNamespace("boss_bar/red_progress"), Identifier.withDefaultNamespace("boss_bar/green_progress"), Identifier.withDefaultNamespace("boss_bar/yellow_progress"), Identifier.withDefaultNamespace("boss_bar/purple_progress"), Identifier.withDefaultNamespace("boss_bar/white_progress")};
    private static final Identifier[] OVERLAY_BACKGROUND_SPRITES = {Identifier.withDefaultNamespace("boss_bar/notched_6_background"), Identifier.withDefaultNamespace("boss_bar/notched_10_background"), Identifier.withDefaultNamespace("boss_bar/notched_12_background"), Identifier.withDefaultNamespace("boss_bar/notched_20_background")};
    private static final Identifier[] OVERLAY_PROGRESS_SPRITES = {Identifier.withDefaultNamespace("boss_bar/notched_6_progress"), Identifier.withDefaultNamespace("boss_bar/notched_10_progress"), Identifier.withDefaultNamespace("boss_bar/notched_12_progress"), Identifier.withDefaultNamespace("boss_bar/notched_20_progress")};
    private final Minecraft minecraft;
    private final Map<UUID, LerpingBossEvent> events = new LinkedHashMap();

    public BossHealthOverlay(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        if (this.events.isEmpty()) {
            return;
        }
        graphics.nextStratum();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("bossHealth");
        int screenWidth = graphics.guiWidth();
        int yOffset = 12;
        for (LerpingBossEvent event : this.events.values()) {
            int xLeft = (screenWidth / 2) - 91;
            int yo = yOffset;
            extractBar(graphics, xLeft, yo, event);
            Component msg = event.getName();
            int width = this.minecraft.font.width(msg);
            int x = (screenWidth / 2) - (width / 2);
            int y = yo - 9;
            graphics.text(this.minecraft.font, msg, x, y, -1);
            Objects.requireNonNull(this.minecraft.font);
            yOffset += 10 + 9;
            if (yOffset >= graphics.guiHeight() / 3) {
                break;
            }
        }
        profiler.pop();
    }

    private void extractBar(final GuiGraphicsExtractor graphics, final int x, final int y, final BossEvent event) {
        extractBar(graphics, x, y, event, 182, BAR_BACKGROUND_SPRITES, OVERLAY_BACKGROUND_SPRITES);
        int width = Mth.lerpDiscrete(event.getProgress(), 0, 182);
        if (width > 0) {
            extractBar(graphics, x, y, event, width, BAR_PROGRESS_SPRITES, OVERLAY_PROGRESS_SPRITES);
        }
    }

    private void extractBar(final GuiGraphicsExtractor graphics, final int x, final int y, final BossEvent event, final int width, final Identifier[] sprites, final Identifier[] overlaySprites) {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprites[event.getColor().ordinal()], 182, 5, 0, 0, x, y, width, 5);
        if (event.getOverlay() != BossEvent.BossBarOverlay.PROGRESS) {
            graphics.blitSprite(GuiPipeline.TEXTURED, overlaySprites[event.getOverlay().ordinal() - 1], 182, 5, 0, 0, x, y, width, 5);
        }
    }

    public void update(final ClientboundBossEventPacket packet) {
        packet.dispatch(new ClientboundBossEventPacket.Handler(this) { // from class: net.minecraft.client.gui.components.BossHealthOverlay.1
            final /* synthetic */ BossHealthOverlay this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler
            public void add(final UUID id, final Component name, final float progress, final BossEvent.BossBarColor color, final BossEvent.BossBarOverlay overlay, final boolean darkenScreen, final boolean playMusic, final boolean createWorldFog) {
                this.this$0.events.put(id, new LerpingBossEvent(id, name, progress, color, overlay, darkenScreen, playMusic, createWorldFog));
            }

            @Override // net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler
            public void remove(final UUID id) {
                this.this$0.events.remove(id);
            }

            @Override // net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler
            public void updateProgress(final UUID id, final float progress) {
                this.this$0.events.get(id).setProgress(progress);
            }

            @Override // net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler
            public void updateName(final UUID id, final Component name) {
                this.this$0.events.get(id).setName(name);
            }

            @Override // net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler
            public void updateStyle(final UUID id, final BossEvent.BossBarColor color, final BossEvent.BossBarOverlay overlay) {
                LerpingBossEvent event = this.this$0.events.get(id);
                event.setColor(color);
                event.setOverlay(overlay);
            }

            @Override // net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler
            public void updateProperties(final UUID id, final boolean darkenScreen, final boolean playMusic, final boolean createWorldFog) {
                LerpingBossEvent event = this.this$0.events.get(id);
                event.setDarkenScreen(darkenScreen);
                event.setPlayBossMusic(playMusic);
                event.setCreateWorldFog(createWorldFog);
            }
        });
    }

    public void reset() {
        this.events.clear();
    }

    public boolean shouldPlayMusic() {
        if (!this.events.isEmpty()) {
            for (BossEvent event : this.events.values()) {
                if (event.shouldPlayBossMusic()) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    public boolean shouldDarkenScreen() {
        if (!this.events.isEmpty()) {
            for (BossEvent event : this.events.values()) {
                if (event.shouldDarkenScreen()) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    public boolean shouldCreateWorldFog() {
        if (!this.events.isEmpty()) {
            for (BossEvent event : this.events.values()) {
                if (event.shouldCreateWorldFog()) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }
}
