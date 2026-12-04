package net.minecraft.client.gui.components.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.CrafterSlot;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/inventory/CrafterSlotWidget.class */
public class CrafterSlotWidget extends SlotWidget {
    private static final Identifier SLOT_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/crafter/disabled_slot");
    private static final Tooltip TOGGLABLE_SLOT_TOOLTIP = Tooltip.create(Component.translatable("gui.togglable_slot"));
    private final CrafterSlot slot;

    public CrafterSlotWidget(final CrafterSlot slot, final Minecraft minecraft, final int containerWidth, final int leftPos, final int topPos) {
        super(slot, minecraft, containerWidth, leftPos, topPos, defaultTooltipWithCustomEmpty(minecraft, TOGGLABLE_SLOT_TOOLTIP));
        this.slot = slot;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.inventory.SlotWidget, net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        if (this.slot.isDisabled()) {
            extractSlotHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_DISABLED_SPRITE, getX(), getY(), getWidth(), getHeight());
            extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
        } else {
            super.extractWidgetRenderState(graphics);
        }
        handleCursor(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.inventory.SlotWidget, net.minecraft.client.gui.components.AbstractWidget
    public void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics) {
        if (this.slot.isDisabled()) {
            return;
        }
        if (!this.slot.hasItem() && (this.minecraft.player.isSpectator() || !this.minecraft.player.containerMenu.getCarried().isEmpty())) {
            return;
        }
        super.extractTooltipForNextRenderPass(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.inventory.SlotWidget
    public Component createNarrationContents() {
        return this.slot.isDisabled() ? Component.translatable("narration.crafter_slot.disabled") : super.createNarrationContents();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.inventory.SlotWidget
    public Component createNarrationUsage() {
        String usageKey = "narration.crafter_slot.usage." + (isFocused() ? "focused." : "hovered.");
        if (this.slot.isDisabled()) {
            return Component.translatable(usageKey + "enable");
        }
        if (!this.slot.hasItem() && this.minecraft.player.containerMenu.getCarried().isEmpty()) {
            return Component.translatable(usageKey + "disable");
        }
        return super.createNarrationUsage();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.inventory.SlotWidget, net.minecraft.client.gui.components.AbstractWidget
    public void updateTooltipNarration(final NarrationElementOutput output) {
        if (this.slot.hasItem()) {
            super.updateTooltipNarration(output);
        }
    }
}
