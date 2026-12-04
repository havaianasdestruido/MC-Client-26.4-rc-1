package com.mojang.realmsclient.gui;

import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.util.RealmsTextureManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/RealmsWorldSlotButton.class */
public class RealmsWorldSlotButton extends Button {
    private static final Identifier SLOT_FRAME_SPRITE = Identifier.withDefaultNamespace("widget/slot_frame");
    public static final Identifier EMPTY_SLOT_LOCATION = Identifier.withDefaultNamespace("textures/gui/realms/empty_frame.png");
    public static final Identifier DEFAULT_WORLD_SLOT_1 = Identifier.withDefaultNamespace("textures/gui/title/background/panorama_0.png");
    public static final Identifier DEFAULT_WORLD_SLOT_2 = Identifier.withDefaultNamespace("textures/gui/title/background/panorama_2.png");
    public static final Identifier DEFAULT_WORLD_SLOT_3 = Identifier.withDefaultNamespace("textures/gui/title/background/panorama_3.png");
    private static final Component SWITCH_TO_MINIGAME_SLOT_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip.minigame");
    private static final Component SWITCH_TO_WORLD_SLOT_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip");
    private static final Component MINIGAME = Component.translatable("mco.worldSlot.minigame");
    private final RealmsConfigureWorldScreen configureWorldScreen;
    private final int slotIndex;
    private final StringWidget slotNameWidget;
    private State state;

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/RealmsWorldSlotButton$Action.class */
    public enum Action {
        NOTHING,
        SWITCH_SLOT
    }

    public RealmsWorldSlotButton(final RealmsConfigureWorldScreen configureWorldScreen, final int x, final int y, final int width, final int height, final int slotIndex, final RealmsServer serverData, final Button.OnPress onPress) {
        super(x, y, width, height, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
        this.configureWorldScreen = configureWorldScreen;
        this.slotIndex = slotIndex;
        this.state = setServerData(serverData);
        this.slotNameWidget = new StringWidget(Component.literal(this.state.slotName), Minecraft.getInstance().font);
    }

    public State getState() {
        return this.state;
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/RealmsWorldSlotButton$State.class */
    public static class State {
        private final String slotName;
        private final String slotVersion;
        private final RealmsServer.Compatibility compatibility;
        private final long imageId;
        private final String image;
        public final boolean empty;
        public final boolean minigame;
        public final Action action;
        public final boolean hardcore;
        public final boolean activeSlot;

        public State(final RealmsServer serverData, final int slotIndex) {
            this.minigame = slotIndex == 4;
            if (this.minigame) {
                this.slotName = RealmsWorldSlotButton.MINIGAME.getString();
                this.imageId = serverData.minigameId;
                this.image = serverData.minigameImage;
                this.empty = serverData.minigameId == -1;
                this.slotVersion = LocalTime.ROOT_LOCALE;
                this.compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
                this.hardcore = false;
                this.activeSlot = serverData.isMinigameActive();
            } else {
                RealmsSlot slot = serverData.slots.get(Integer.valueOf(slotIndex));
                this.slotName = slot.options.getSlotName(slotIndex);
                this.imageId = slot.options.templateId;
                this.image = slot.options.templateImage;
                this.empty = slot.options.empty;
                this.slotVersion = slot.options.version;
                this.compatibility = slot.options.compatibility;
                this.hardcore = slot.isHardcore();
                this.activeSlot = serverData.activeSlot == slotIndex && !serverData.isMinigameActive();
            }
            this.action = RealmsWorldSlotButton.getAction(this.activeSlot, this.empty, serverData.expired);
        }
    }

    public State setServerData(final RealmsServer serverData) {
        this.state = new State(serverData, this.slotIndex);
        setTooltipAndNarration(this.state, serverData.minigameName);
        return this.state;
    }

    private void setTooltipAndNarration(final State state, final String minigameName) {
        Component component;
        switch (state.action.ordinal()) {
            case 1:
                if (!state.minigame) {
                    component = SWITCH_TO_WORLD_SLOT_TOOLTIP;
                    break;
                } else {
                    component = SWITCH_TO_MINIGAME_SLOT_TOOLTIP;
                    break;
                }
            default:
                component = null;
                break;
        }
        Component tooltipComponent = component;
        if (tooltipComponent != null) {
            setTooltip(Tooltip.create(tooltipComponent));
        }
        MutableComponent slotContents = Component.literal(state.slotName);
        if (state.minigame && minigameName != null) {
            slotContents = slotContents.append(CommonComponents.SPACE).append(minigameName);
        }
        setMessage(slotContents);
    }

    private static Action getAction(final boolean activeSlot, final boolean empty, final boolean expired) {
        if (!activeSlot && (!empty || !expired)) {
            return Action.SWITCH_SLOT;
        }
        return Action.NOTHING;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public boolean isActive() {
        return this.state.action != Action.NOTHING && super.isActive();
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    public void extractContents(final GuiGraphicsExtractor graphics) {
        Identifier texture;
        int x = getX();
        int y = getY();
        if (this.state.minigame) {
            texture = RealmsTextureManager.worldTemplate(String.valueOf(this.state.imageId), this.state.image);
        } else if (this.state.empty) {
            texture = EMPTY_SLOT_LOCATION;
        } else if (this.state.image != null && this.state.imageId != -1) {
            texture = RealmsTextureManager.worldTemplate(String.valueOf(this.state.imageId), this.state.image);
        } else if (this.slotIndex == 1) {
            texture = DEFAULT_WORLD_SLOT_1;
        } else if (this.slotIndex == 2) {
            texture = DEFAULT_WORLD_SLOT_2;
        } else if (this.slotIndex == 3) {
            texture = DEFAULT_WORLD_SLOT_3;
        } else {
            texture = EMPTY_SLOT_LOCATION;
        }
        int color = -1;
        if (!this.state.activeSlot) {
            color = ARGB.colorFromFloat(1.0f, 0.56f, 0.56f, 0.56f);
        }
        graphics.blit(GuiPipeline.TEXTURED, texture, x + 1, y + 1, 0.0f, 0.0f, this.width - 2, this.height - 2, 74, 74, 74, 74, color);
        if (isHighlighted() && this.state.action != Action.NOTHING) {
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_FRAME_SPRITE, x, y, this.width, this.height);
        } else if (this.state.activeSlot) {
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_FRAME_SPRITE, x, y, this.width, this.height, ARGB.colorFromFloat(1.0f, 0.8f, 0.8f, 0.8f));
        } else {
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_FRAME_SPRITE, x, y, this.width, this.height, ARGB.colorFromFloat(1.0f, 0.56f, 0.56f, 0.56f));
        }
        if (this.state.hardcore) {
            graphics.blitSprite(GuiPipeline.TEXTURED, RealmsMainScreen.HARDCORE_MODE_SPRITE, x + 3, y + 4, 9, 8);
        }
        this.slotNameWidget.setMaxWidth(getWidth() - (this.state.activeSlot ? 2 : 0), StringWidget.TextOverflow.SCROLLING);
        this.slotNameWidget.setPosition((getX() + (getWidth() / 2)) - (this.slotNameWidget.getWidth() / 2), (y + this.height) - 14);
        this.slotNameWidget.extractRenderState(graphics);
        if (this.state.activeSlot) {
            graphics.centeredText(Minecraft.getInstance().font, RealmsMainScreen.getVersionComponent(this.state.slotVersion, this.state.compatibility.isCompatible()), x + (this.width / 2), y + this.height + 2, -1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics) {
        if (Minecraft.getInstance().gui.screen() == this.configureWorldScreen) {
            super.extractTooltipForNextRenderPass(graphics);
        }
    }

    public void updateSlotState(final RealmsServer serverData) {
        this.state = setServerData(serverData);
        this.slotNameWidget.setMessage(Component.literal(this.state.slotName));
    }
}
