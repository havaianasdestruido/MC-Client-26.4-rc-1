package net.minecraft.client.gui.screens.inventory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.CrafterSlotWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CrafterSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CrafterScreen.class */
public class CrafterScreen extends AbstractContainerScreen<CrafterMenu> {
    private static final Identifier POWERED_REDSTONE_LOCATION_SPRITE = Identifier.withDefaultNamespace("container/crafter/powered_redstone");
    private static final Identifier UNPOWERED_REDSTONE_LOCATION_SPRITE = Identifier.withDefaultNamespace("container/crafter/unpowered_redstone");
    private static final Identifier CONTAINER_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/crafter.png");
    private final Player player;

    public CrafterScreen(final CrafterMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.player = inventory.player;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        Iterator<Slot> it = ((CrafterMenu) this.menu).slots.iterator();
        while (it.hasNext()) {
            Slot slot = it.next();
            if (slot instanceof CrafterSlot) {
                CrafterSlot crafterSlot = (CrafterSlot) slot;
                widgets.add(new CrafterSlotWidget(crafterSlot, this.minecraft, this.imageWidth, this.leftPos, this.topPos));
            } else {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)));
            }
        }
        setSlotWidgets(widgets);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    protected void slotClicked(final SlotWidget slotWidget, final int slotId, final int buttonNum, final ContainerInput containerInput) {
        if (slotWidget != null) {
            Slot slot = slotWidget.slot();
            if (slot instanceof CrafterSlot) {
                CrafterSlot crafterSlot = (CrafterSlot) slot;
                if (!crafterSlot.hasItem() && !this.player.isSpectator()) {
                    switch (containerInput) {
                        case PICKUP:
                            if (crafterSlot.isDisabled()) {
                                enableSlot(slotId);
                                break;
                            } else if (((CrafterMenu) this.menu).getCarried().isEmpty()) {
                                disableSlot(slotId);
                                break;
                            }
                            break;
                        case SWAP:
                            ItemStack playerInventoryItem = this.player.getInventory().getItem(buttonNum);
                            if (crafterSlot.isDisabled() && !playerInventoryItem.isEmpty()) {
                                enableSlot(slotId);
                                break;
                            }
                            break;
                    }
                }
            }
        }
        super.slotClicked(slotWidget, slotId, buttonNum, containerInput);
    }

    private void enableSlot(final int slotId) {
        updateSlotState(slotId, true);
    }

    private void disableSlot(final int slotId) {
        updateSlotState(slotId, false);
    }

    private void updateSlotState(final int slotId, final boolean enabled) {
        ((CrafterMenu) this.menu).setSlotState(slotId, enabled);
        super.handleSlotStateChanged(slotId, ((CrafterMenu) this.menu).containerId, enabled);
        float pitch = enabled ? 1.0f : 0.75f;
        this.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.4f, pitch);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractRedstone(graphics);
    }

    private void extractRedstone(final GuiGraphicsExtractor graphics) {
        Identifier redstoneArrowTexture;
        int xo = (this.width / 2) + 9;
        int yo = (this.height / 2) - 48;
        if (((CrafterMenu) this.menu).isPowered()) {
            redstoneArrowTexture = POWERED_REDSTONE_LOCATION_SPRITE;
        } else {
            redstoneArrowTexture = UNPOWERED_REDSTONE_LOCATION_SPRITE;
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, redstoneArrowTexture, xo, yo, 16, 16);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        graphics.blit(GuiPipeline.TEXTURED, CONTAINER_LOCATION, xo, yo, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);
    }
}
