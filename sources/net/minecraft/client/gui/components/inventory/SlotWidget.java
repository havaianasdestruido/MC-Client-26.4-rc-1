package net.minecraft.client.gui.components.inventory;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.BundleMouseActions;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.ItemSlotMouseAction;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/inventory/SlotWidget.class */
public class SlotWidget extends AbstractWidget {
    private static final int BORDER = 1;
    private static final int WIDTH = 18;
    private static final int HEIGHT = 18;
    private static final int QUICK_CRAFT_TINT_COLOR = -2130706433;
    protected static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_back");
    protected static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_front");
    private final Slot slot;
    private final TooltipProvider tooltipProvider;
    private final Font font;
    protected final Minecraft minecraft;
    private final int containerWidth;
    private ItemStack overrideItemStack;
    private String overrideItemCount;
    private final ItemSlotMouseAction itemSlotMouseAction;

    public SlotWidget(final Slot slot, final Minecraft minecraft, final int containerWidth, final int leftPos, final int topPos, final TooltipProvider tooltipProvider) {
        super((slot.x + leftPos) - 1, (slot.y + topPos) - 1, 18, 18, CommonComponents.EMPTY);
        this.slot = slot;
        this.minecraft = minecraft;
        this.font = minecraft.font;
        this.containerWidth = containerWidth;
        this.tooltipProvider = tooltipProvider;
        this.itemSlotMouseAction = new BundleMouseActions(minecraft);
    }

    public Slot slot() {
        return this.slot;
    }

    public void updateX(final int leftPos) {
        setX((this.slot.x + leftPos) - 1);
    }

    public void overrideItemToRender(final ItemStack overrideItemStack, final String overrideItemCount) {
        this.overrideItemStack = overrideItemStack;
        this.overrideItemCount = overrideItemCount;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        Identifier icon;
        if (!this.slot.isActive()) {
            return;
        }
        int itemX = getX() + 1;
        int itemY = getY() + 1;
        extractSlotHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
        ItemStack itemStackToRender = this.overrideItemStack != null ? this.overrideItemStack : this.slot.getItem();
        if (itemStackToRender.isEmpty() && (icon = this.slot.getNoItemIcon()) != null) {
            graphics.blitSprite(GuiPipeline.TEXTURED, icon, itemX, itemY, 16, 16);
            extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
            return;
        }
        if (this.overrideItemStack != null) {
            graphics.fill(itemX, itemY, itemX + 16, itemY + 16, QUICK_CRAFT_TINT_COLOR);
        }
        int seed = this.slot.x + (this.slot.y * this.containerWidth);
        if (this.slot.isFake()) {
            graphics.fakeItem(itemStackToRender, itemX, itemY, seed);
        } else {
            graphics.item(itemStackToRender, itemX, itemY, seed);
        }
        graphics.itemDecorations(this.font, itemStackToRender, itemX, itemY, this.overrideItemCount);
        extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractSlotHighlight(final GuiGraphicsExtractor graphics, final Identifier highlightSprite) {
        boolean keyboardFocused = isFocused() && this.minecraft.getLastInputType().isKeyboard();
        if (keyboardFocused || (isHovered() && this.slot.isHighlightable())) {
            graphics.blitSprite(GuiPipeline.TEXTURED, highlightSprite, getX() - 3, getY() - 3, 24, 24);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics) {
        if (this.slot.isActive()) {
            if (!isHovered() && (!isFocused() || !this.minecraft.getLastInputType().isKeyboard())) {
                return;
            }
            if (this.slot.hasItem() && !this.minecraft.player.containerMenu.getCarried().isEmpty() && !showTooltipWithItemInHand()) {
                return;
            }
            updateTooltip();
            super.extractTooltipForNextRenderPass(graphics);
        }
    }

    private boolean showTooltipWithItemInHand() {
        return ((Boolean) this.slot.getItem().getTooltipImage().map(ClientTooltipComponent::create).map((v0) -> {
            return v0.showTooltipWithItemInHand();
        }).orElse(false)).booleanValue();
    }

    private void updateTooltip() {
        setTooltip(this.tooltipProvider.forSlot(this.slot));
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        return slot().hasItem() && this.itemSlotMouseAction.matches(slot()) && this.itemSlotMouseAction.onMouseScrolled(scrollX, scrollY, slot().index, slot().getItem());
    }

    public void clickSlot(final ContainerInput containerInput) {
        if (slot().hasItem() && this.itemSlotMouseAction.matches(slot())) {
            this.itemSlotMouseAction.onSlotClicked(slot(), containerInput);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onStopHovering() {
        if (this.slot.hasItem() && this.itemSlotMouseAction.matches(this.slot)) {
            this.itemSlotMouseAction.onStopHovering(this.slot);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public boolean isActive() {
        return super.isActive() && this.slot.isActive();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void playDownSound(final SoundManager soundManager) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
        updateSlotNarration(output, null, null);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void updateNarration(final NarrationElementOutput output, final Component groupName, final Component location) {
        updateSlotNarration(output, groupName, location);
        updateTooltipNarration(output);
    }

    private void updateSlotNarration(final NarrationElementOutput output, final Component groupName, final Component location) {
        Component usage;
        output.add(NarratedElementType.TITLE, createNarrationTitle(groupName, location));
        if (!this.minecraft.player.isSpectator() && (usage = createNarrationUsage()) != null) {
            output.add(NarratedElementType.USAGE, usage);
        }
    }

    protected Component createNarrationTitle(final Component groupName, final Component location) {
        Component contents = createNarrationContents();
        Component slotName = this.slot.getNarrationName();
        Component name = slotName != null ? slotName : groupName;
        if (name == null) {
            return Component.translatable("narration.slot.title", contents);
        }
        return location != null ? Component.translatable("narration.slot.title.named.located", contents, name, location) : Component.translatable("narration.slot.title.named", contents, name);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Component createNarrationContents() {
        return this.slot.hasItem() ? getItemNarration(this.slot.getItem()) : Component.translatable("narration.slot.empty");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Component createNarrationUsage() {
        ItemStack carried = this.minecraft.player.containerMenu.getCarried();
        ItemStack slotItem = this.slot.getItem();
        String usageKey = "narration.slot.usage." + (isFocused() ? "focused." : "hovered.");
        if ((carried.getItem() instanceof BundleItem) && !slotItem.isEmpty()) {
            return Component.translatable(usageKey + "store", getItemNarration(slotItem), carried.getHoverName());
        }
        if ((slotItem.getItem() instanceof BundleItem) && !carried.isEmpty()) {
            return Component.translatable(usageKey + "store", getItemNarration(carried), slotItem.getHoverName());
        }
        if (carried.isEmpty() && this.slot.hasItem() && this.slot.mayPickup(this.minecraft.player)) {
            return Component.translatable(usageKey + "pick_up");
        }
        if (!carried.isEmpty() && this.slot.mayPlace(carried)) {
            return Component.translatable(usageKey + "place", getItemNarration(carried));
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Component getItemNarration(final ItemStack itemStack) {
        int count = itemStack.getCount();
        if (count == 1) {
            return itemStack.getHoverName();
        }
        return Component.translatable("narration.count_and_item", Integer.valueOf(count), itemStack.getHoverName());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateTooltipNarration(final NarrationElementOutput output) {
        Tooltip tooltip = this.tooltipProvider.forSlot(this.slot);
        if (tooltip != null) {
            tooltip.updateNarration(output);
        }
    }

    public static TooltipProvider defaultTooltipWithCustomEmpty(final Minecraft minecraft, final Function<Slot, Tooltip> empty) {
        return new TooltipProvider.WithDefaultFilledSlot(minecraft) { // from class: net.minecraft.client.gui.components.inventory.SlotWidget.1
            @Override // net.minecraft.client.gui.components.inventory.SlotWidget.TooltipProvider
            public Tooltip forEmptySlot(final Slot slot) {
                return (Tooltip) empty.apply(slot);
            }
        };
    }

    public static TooltipProvider defaultTooltipWithCustomEmpty(final Minecraft minecraft, final Tooltip empty) {
        return new TooltipProvider.WithDefaultFilledSlot(minecraft) { // from class: net.minecraft.client.gui.components.inventory.SlotWidget.2
            @Override // net.minecraft.client.gui.components.inventory.SlotWidget.TooltipProvider
            public Tooltip forEmptySlot(final Slot slot) {
                return empty;
            }
        };
    }

    public static TooltipProvider defaultTooltip(final Minecraft minecraft) {
        return new TooltipProvider.WithDefaultFilledSlot(minecraft);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/inventory/SlotWidget$TooltipProvider.class */
    public interface TooltipProvider {
        Tooltip forFilledSlot(Slot slot, ItemStack contents);

        default Tooltip forEmptySlot(final Slot slot) {
            return null;
        }

        default Tooltip forSlot(final Slot slot) {
            ItemStack item = slot.getItem();
            return !item.isEmpty() ? forFilledSlot(slot, item) : forEmptySlot(slot);
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/components/inventory/SlotWidget$TooltipProvider$WithDefaultFilledSlot.class */
        public static class WithDefaultFilledSlot implements TooltipProvider {
            private final Minecraft minecraft;

            protected WithDefaultFilledSlot(final Minecraft minecraft) {
                this.minecraft = minecraft;
            }

            @Override // net.minecraft.client.gui.components.inventory.SlotWidget.TooltipProvider
            public Tooltip forFilledSlot(final Slot slot, final ItemStack contents) {
                return Tooltip.createForItem(Screen.getTooltipFromItem(this.minecraft, contents), contents);
            }
        }
    }
}
