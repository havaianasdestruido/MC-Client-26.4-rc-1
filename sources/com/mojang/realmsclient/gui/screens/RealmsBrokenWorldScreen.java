package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsWorldSlotButton;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.OpenServerTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsBrokenWorldScreen.class */
public class RealmsBrokenWorldScreen extends RealmsScreen {
    private static final Identifier SLOT_FRAME_SPRITE = Identifier.withDefaultNamespace("widget/slot_frame");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int DEFAULT_BUTTON_WIDTH = 80;
    private final Screen lastScreen;
    private RealmsServer serverData;
    private final long serverId;
    private final Component[] message;
    private int leftX;
    private final List<Integer> slotsThatHasBeenDownloaded;
    private int animTick;

    public RealmsBrokenWorldScreen(final Screen lastScreen, final long serverId, final boolean isMinigame) {
        super(isMinigame ? Component.translatable("mco.brokenworld.minigame.title") : Component.translatable("mco.brokenworld.title"));
        this.message = new Component[]{Component.translatable("mco.brokenworld.message.line1"), Component.translatable("mco.brokenworld.message.line2")};
        this.slotsThatHasBeenDownloaded = new ArrayList();
        this.lastScreen = lastScreen;
        this.serverId = serverId;
    }

    /* JADX WARN: Type inference failed for: r1v6, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.leftX = (this.width / 2) - 150;
        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, button -> {
            onClose();
        }).bounds((this.width - 150) / 2, row(13) - 5, 150, 20).build());
        if (this.serverData == null) {
            fetchServerData(this.serverId);
        } else {
            addButtons();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return ComponentUtils.formatList((Collection) Stream.concat(Stream.of(this.title), Stream.of((Object[]) this.message)).collect(Collectors.toList()), CommonComponents.SPACE);
    }

    /* JADX WARN: Type inference failed for: r0v21, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r0v33, types: [net.minecraft.client.gui.components.Button$Builder] */
    private void addButtons() {
        Button playOrDownloadButton;
        for (Map.Entry<Integer, RealmsSlot> entry : this.serverData.slots.entrySet()) {
            int slot = entry.getKey().intValue();
            boolean canPlay = slot != this.serverData.activeSlot || this.serverData.isMinigameActive();
            if (canPlay) {
                playOrDownloadButton = Button.builder(Component.translatable("mco.brokenworld.play"), button -> {
                    this.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, new SwitchSlotTask(this.serverData.id, slot, this::doSwitchOrReset)));
                }).bounds(getFramePositionX(slot), row(8), 80, 20).build();
                playOrDownloadButton.active = !this.serverData.slots.get(Integer.valueOf(slot)).options.empty;
            } else {
                playOrDownloadButton = Button.builder(Component.translatable("mco.brokenworld.download"), button2 -> {
                    this.minecraft.gui.setScreen(RealmsPopups.infoPopupScreen(this, Component.translatable("mco.configure.world.restore.download.question.line1"), popupScreen -> {
                        downloadWorld(slot);
                    }));
                }).bounds(getFramePositionX(slot), row(8), 80, 20).build();
            }
            if (this.slotsThatHasBeenDownloaded.contains(Integer.valueOf(slot))) {
                playOrDownloadButton.active = false;
                playOrDownloadButton.setMessage(Component.translatable("mco.brokenworld.downloaded"));
            }
            addRenderableWidget(playOrDownloadButton);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        this.animTick++;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 17, -1);
        for (int i = 0; i < this.message.length; i++) {
            graphics.centeredText(this.font, this.message[i], this.width / 2, row(-1) + 3 + (i * 12), CommonColors.LIGHT_GRAY);
        }
        if (this.serverData == null) {
            return;
        }
        for (Map.Entry<Integer, RealmsSlot> entry : this.serverData.slots.entrySet()) {
            if (entry.getValue().options.templateImage != null && entry.getValue().options.templateId != -1) {
                extractSlotFrame(graphics, getFramePositionX(entry.getKey().intValue()), row(1) + 5, this.serverData.activeSlot == entry.getKey().intValue() && !isMinigame(), entry.getValue().options.getSlotName(entry.getKey().intValue()), entry.getKey().intValue(), entry.getValue().options.templateId, entry.getValue().options.templateImage, entry.getValue().options.empty);
            } else {
                extractSlotFrame(graphics, getFramePositionX(entry.getKey().intValue()), row(1) + 5, this.serverData.activeSlot == entry.getKey().intValue() && !isMinigame(), entry.getValue().options.getSlotName(entry.getKey().intValue()), entry.getKey().intValue(), -1L, null, entry.getValue().options.empty);
            }
        }
    }

    private int getFramePositionX(final int i) {
        return this.leftX + ((i - 1) * 110);
    }

    public Screen createErrorScreen(final RealmsServiceException exception) {
        return new RealmsGenericErrorScreen(exception, this.lastScreen);
    }

    private void fetchServerData(final long realmId) {
        RealmsUtil.supplyAsync(client -> {
            return client.getOwnRealm(realmId);
        }, RealmsUtil.openScreenAndLogOnFailure(this::createErrorScreen, "Couldn't get own world")).thenAcceptAsync(serverData -> {
            this.serverData = serverData;
            addButtons();
        }, (Executor) this.minecraft);
    }

    public void doSwitchOrReset() {
        new Thread(() -> {
            RealmsClient client = RealmsClient.getOrCreate();
            if (this.serverData.state == RealmsServer.State.CLOSED) {
                this.minecraft.execute(() -> {
                    this.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(this, new OpenServerTask(this.serverData, this, true, this.minecraft)));
                });
                return;
            }
            try {
                RealmsServer ownRealm = client.getOwnRealm(this.serverId);
                this.minecraft.execute(() -> {
                    RealmsMainScreen.play(ownRealm, this);
                });
            } catch (RealmsServiceException e) {
                LOGGER.error("Couldn't get own world", e);
                this.minecraft.execute(() -> {
                    this.minecraft.gui.setScreen(createErrorScreen(e));
                });
            }
        }, "Realms open server").start();
    }

    private void downloadWorld(final int slotId) {
        RealmsClient client = RealmsClient.getOrCreate();
        try {
            WorldDownload worldDownload = client.requestDownloadInfo(this.serverData.id, slotId);
            RealmsDownloadLatestWorldScreen downloadScreen = new RealmsDownloadLatestWorldScreen(this, worldDownload, this.serverData.getWorldName(slotId), result -> {
                if (result) {
                    this.slotsThatHasBeenDownloaded.add(Integer.valueOf(slotId));
                    clearWidgets();
                    addButtons();
                    return;
                }
                this.minecraft.gui.setScreen(this);
            });
            this.minecraft.gui.setScreen(downloadScreen);
        } catch (RealmsServiceException e) {
            LOGGER.error("Couldn't download world data", e);
            this.minecraft.gui.setScreen(new RealmsGenericErrorScreen(e, this));
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    private boolean isMinigame() {
        return this.serverData != null && this.serverData.isMinigameActive();
    }

    private void extractSlotFrame(final GuiGraphicsExtractor graphics, final int x, final int y, final boolean active, final String text, final int i, final long imageId, final String image, final boolean empty) {
        Identifier texture;
        if (empty) {
            texture = RealmsWorldSlotButton.EMPTY_SLOT_LOCATION;
        } else if (image != null && imageId != -1) {
            texture = RealmsTextureManager.worldTemplate(String.valueOf(imageId), image);
        } else if (i == 1) {
            texture = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_1;
        } else if (i == 2) {
            texture = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_2;
        } else if (i == 3) {
            texture = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_3;
        } else {
            texture = RealmsTextureManager.worldTemplate(String.valueOf(this.serverData.minigameId), this.serverData.minigameImage);
        }
        if (active) {
            float c = 0.9f + (0.1f * Mth.cos(this.animTick * 0.2f));
            graphics.blit(GuiPipeline.TEXTURED, texture, x + 3, y + 3, 0.0f, 0.0f, 74, 74, 74, 74, 74, 74, ARGB.colorFromFloat(1.0f, c, c, c));
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_FRAME_SPRITE, x, y, 80, 80);
        } else {
            int color = ARGB.colorFromFloat(1.0f, 0.56f, 0.56f, 0.56f);
            graphics.blit(GuiPipeline.TEXTURED, texture, x + 3, y + 3, 0.0f, 0.0f, 74, 74, 74, 74, 74, 74, color);
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_FRAME_SPRITE, x, y, 80, 80, color);
        }
        graphics.centeredText(this.font, text, x + 40, y + 66, -1);
    }
}
