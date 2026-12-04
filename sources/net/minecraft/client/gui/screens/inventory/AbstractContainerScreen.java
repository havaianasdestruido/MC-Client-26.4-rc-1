package net.minecraft.client.gui.screens.inventory;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/AbstractContainerScreen.class */
public abstract class AbstractContainerScreen<T extends AbstractContainerMenu> extends Screen implements MenuAccess<T> {
    public static final int RECIPE_BOOK_TAB_GROUP = 0;
    public static final int EQUIPMENT_TAB_GROUP = 1;
    public static final int CONTAINER_TAB_GROUP = 2;
    public static final int BEFORE_INPUT_TAB_GROUP = 3;
    public static final int INPUT_TAB_GROUP = 4;
    public static final int SECOND_INPUT_TAB_GROUP = 5;
    public static final int FUEL_TAB_GROUP = 6;
    public static final int BETWEEN_INPUT_OUTPUT_TAB_GROUP = 7;
    public static final int RESULT_TAB_GROUP = 8;
    public static final int AFTER_RESULT_TAB_GROUP = 9;
    public static final int INVENTORY_TAB_GROUP = 10;
    public static final int HOTBAR_TAB_GROUP = 11;
    protected static final int BACKGROUND_TEXTURE_WIDTH = 256;
    protected static final int BACKGROUND_TEXTURE_HEIGHT = 256;
    protected static final int DEFAULT_IMAGE_WIDTH = 176;
    protected static final int DEFAULT_IMAGE_HEIGHT = 166;
    private static final long DOUBLE_KEY_PRESS_THRESHOLD_MS = 250;
    private static final int KEYBOARD_CARRIED_ITEM_OFFSET = 2;
    private static final float KEYBOARD_CARRIED_ITEM_SMOOTHING_MS = 50.0f;
    protected final int imageWidth;
    protected final int imageHeight;
    protected int titleLabelX;
    protected int titleLabelY;
    protected int inventoryLabelX;
    protected int inventoryLabelY;
    protected final T menu;
    protected final Component playerInventoryTitle;
    private final List<SlotGroup> slotGroups;
    private SlotWidget lastClickSlotWidget;
    private SlotWidget lastKeyPressedSlotWidget;
    protected int leftPos;
    protected int topPos;
    protected final Set<SlotWidget> quickCraftSlots;
    private boolean isQuickCrafting;
    private int quickCraftingType;
    private int quickCraftingButton;
    private boolean skipNextRelease;
    private int quickCraftingRemainder;
    private boolean doubleclick;
    private boolean doubleKeyPress;
    private long lastKeyPressTime;
    private int lastKeyPressed;
    private ItemStack lastQuickMoved;
    private boolean carriedItemAnimStarted;
    private float carriedItemAnimX;
    private float carriedItemAnimY;
    private long carriedItemAnimTime;
    public static final Identifier INVENTORY_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/inventory.png");
    private static final Component EQUIPMENT_GROUP_NAME = Component.translatable("narration.slot_group.equipment");
    private static final Component INPUT_GROUP_NAME = Component.translatable("narration.slot_group.input");
    private static final Component SECOND_INPUT_GROUP_NAME = Component.translatable("narration.slot_group.second_input");
    private static final Component FUEL_GROUP_NAME = Component.translatable("narration.slot_group.fuel");
    private static final Component RESULT_GROUP_NAME = Component.translatable("narration.slot_group.result");
    private static final Component INVENTORY_GROUP_NAME = Component.translatable("narration.slot_group.inventory");
    private static final Component HOTBAR_GROUP_NAME = Component.translatable("narration.slot_group.hotbar");
    private static final Component DESTROY_ITEM_GROUP_NAME = Component.translatable("inventory.binSlot");

    public AbstractContainerScreen(final T menu, final Inventory inventory, final Component title) {
        this(menu, inventory, title, DEFAULT_IMAGE_WIDTH, 166);
    }

    public AbstractContainerScreen(final T menu, final Inventory inventory, final Component title, final int imageWidth, final int imageHeight) {
        super(title);
        this.slotGroups = new ArrayList();
        this.quickCraftSlots = new HashSet();
        this.lastQuickMoved = ItemStack.EMPTY;
        this.menu = menu;
        this.playerInventoryTitle = inventory.getDisplayName();
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.skipNextRelease = true;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = imageHeight - 94;
    }

    private boolean isQuickCrafting() {
        return this.isQuickCrafting;
    }

    private void setQuickCrafting(final boolean isQuickCrafting) {
        this.isQuickCrafting = isQuickCrafting;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        updateSlotWidgets();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        Iterator<Slot> it = this.menu.slots.iterator();
        while (it.hasNext()) {
            Slot slot = it.next();
            widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)));
        }
        setSlotWidgets(widgets);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void setSlotWidgets(final List<SlotWidget> widgets) {
        this.slotGroups.forEach(x$0 -> {
            this.removeWidget(x$0);
        });
        this.slotGroups.clear();
        Map<Slot.Section, List<SlotWidget>> slotsBySection = new EnumMap<>(Slot.Section.class);
        for (SlotWidget widget : widgets) {
            slotsBySection.computeIfAbsent(widget.slot().getSection(), section -> {
                return new ArrayList();
            }).add(widget);
        }
        for (Slot.Section section2 : slotsBySection.keySet()) {
            List<SlotWidget> sectionSlots = slotsBySection.get(section2);
            SlotGroup group = (SlotGroup) addWidget(new SlotGroup(getSlotGroupName(section2), sectionSlots));
            group.setTabOrderGroup(getTabOrderGroup(section2));
            this.slotGroups.add(group);
        }
    }

    private Component getSlotGroupName(final Slot.Section section) {
        switch (section) {
            case EQUIPMENT:
                return EQUIPMENT_GROUP_NAME;
            case CONTAINER:
                return getTitle();
            case INPUT:
                return INPUT_GROUP_NAME;
            case SECOND_INPUT:
                return SECOND_INPUT_GROUP_NAME;
            case FUEL:
                return FUEL_GROUP_NAME;
            case RESULT:
                return RESULT_GROUP_NAME;
            case INVENTORY:
                return INVENTORY_GROUP_NAME;
            case HOTBAR:
                return HOTBAR_GROUP_NAME;
            case DESTROY_ITEM:
                return DESTROY_ITEM_GROUP_NAME;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getTabOrderGroup(final Slot.Section section) {
        switch (section) {
            case EQUIPMENT:
                return 1;
            case CONTAINER:
                return 2;
            case INPUT:
                return 4;
            case SECOND_INPUT:
                return 5;
            case FUEL:
                return 6;
            case RESULT:
                return 8;
            case INVENTORY:
                return 10;
            case HOTBAR:
            case DESTROY_ITEM:
                return 11;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        extractContents(graphics);
        extractCarriedItem(graphics);
    }

    public void extractContents(final GuiGraphicsExtractor graphics) {
        int xo = this.leftPos;
        int yo = this.topPos;
        super.extractRenderState(graphics);
        graphics.pose().pushMatrix();
        graphics.pose().translate(xo, yo);
        extractLabels(graphics);
        graphics.pose().popMatrix();
        extractSlots(graphics);
    }

    public void updateScreenPositions() {
        this.slotGroups.forEach(group -> {
            group.updateX(this.leftPos);
        });
    }

    public void extractCarriedItem(final GuiGraphicsExtractor graphics) {
        int x;
        int y;
        ItemStack carried = this.menu.getCarried();
        if (!carried.isEmpty()) {
            if (isQuickCrafting() && this.quickCraftSlots.size() > 1) {
                carried = carried.copyWithCount(this.quickCraftingRemainder);
            }
            graphics.nextStratum();
            ComponentPath currentFocusPath = getCurrentFocusPath();
            if (this.minecraft.getLastInputType().isKeyboard() && currentFocusPath != null) {
                GuiEventListener leafComponent = currentFocusPath.leafComponent();
                if (leafComponent instanceof AbstractWidget) {
                    AbstractWidget widget = (AbstractWidget) leafComponent;
                    float targetX = widget.getX() + 2;
                    float targetY = widget.getY() - 2;
                    long now = Util.getMillis();
                    if (this.carriedItemAnimStarted) {
                        float lerpFactor = 1.0f - ((float) Math.exp(((float) (-(now - this.carriedItemAnimTime))) / KEYBOARD_CARRIED_ITEM_SMOOTHING_MS));
                        this.carriedItemAnimX = Mth.lerp(lerpFactor, this.carriedItemAnimX, targetX);
                        this.carriedItemAnimY = Mth.lerp(lerpFactor, this.carriedItemAnimY, targetY);
                    } else {
                        this.carriedItemAnimX = targetX;
                        this.carriedItemAnimY = targetY;
                        this.carriedItemAnimStarted = true;
                    }
                    this.carriedItemAnimTime = now;
                    x = Math.round(this.carriedItemAnimX);
                    y = Math.round(this.carriedItemAnimY);
                    extractFloatingItem(graphics, carried, x, y);
                    return;
                }
            }
            this.carriedItemAnimStarted = false;
            x = graphics.mouseX() - 8;
            y = graphics.mouseY() - 8;
            extractFloatingItem(graphics, carried, x, y);
            return;
        }
        this.carriedItemAnimStarted = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractSlots(final GuiGraphicsExtractor graphics) {
        for (SlotGroup group : this.slotGroups) {
            for (SlotWidget slotWidget : group.children()) {
                if (slotWidget.slot().isActive()) {
                    updateQuickCrafting(slotWidget);
                }
            }
            group.extractRenderState(graphics);
        }
    }

    private void extractFloatingItem(final GuiGraphicsExtractor graphics, final ItemStack carried, final int x, final int y) {
        graphics.item(carried, x, y);
        graphics.itemDecorations(this.font, carried, x, y);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractLabels(final GuiGraphicsExtractor graphics) {
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, CommonColors.DARK_GRAY, false);
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, CommonColors.DARK_GRAY, false);
    }

    private void updateQuickCrafting(final SlotWidget slotWidget) {
        Slot slot = slotWidget.slot();
        ItemStack carried = this.menu.getCarried();
        if (isQuickCrafting() && this.quickCraftSlots.size() > 1 && this.quickCraftSlots.contains(slotWidget) && !carried.isEmpty()) {
            if (AbstractContainerMenu.canItemQuickReplace(slot, carried, true) && this.menu.canDragTo(slot)) {
                int maxSize = Math.min(carried.getMaxStackSize(), slot.getMaxStackSize(carried));
                int carry = slot.getItem().isEmpty() ? 0 : slot.getItem().getCount();
                int newCount = AbstractContainerMenu.getQuickCraftPlaceCount(this.quickCraftSlots.size(), this.quickCraftingType, carried) + carry;
                String overrideItemCount = null;
                if (newCount > maxSize) {
                    newCount = maxSize;
                    overrideItemCount = ChatFormatting.YELLOW.toString() + maxSize;
                }
                slotWidget.overrideItemToRender(carried.copyWithCount(newCount), overrideItemCount);
                return;
            }
            this.quickCraftSlots.remove(slotWidget);
            recalculateQuickCraftRemaining();
        }
        slotWidget.overrideItemToRender(null, null);
    }

    private void recalculateQuickCraftRemaining() {
        ItemStack carried = this.menu.getCarried();
        if (carried.isEmpty() || !isQuickCrafting()) {
            return;
        }
        if (this.quickCraftingType == 2) {
            this.quickCraftingRemainder = carried.getMaxStackSize();
            return;
        }
        this.quickCraftingRemainder = carried.getCount();
        for (SlotWidget slotWidget : this.quickCraftSlots) {
            Slot slot = slotWidget.slot();
            ItemStack slotItemStack = slot.getItem();
            int carry = slotItemStack.isEmpty() ? 0 : slotItemStack.getCount();
            int maxSize = Math.min(carried.getMaxStackSize(), slot.getMaxStackSize(carried));
            int newCount = Math.min(AbstractContainerMenu.getQuickCraftPlaceCount(this.quickCraftSlots.size(), this.quickCraftingType, carried) + carry, maxSize);
            this.quickCraftingRemainder -= newCount - carry;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SlotWidget getHoveredSlot() {
        double mouseX = this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        double mouseY = this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        for (SlotGroup group : this.slotGroups) {
            for (SlotWidget slotWidget : group.children()) {
                if (slotWidget.isMouseOver(mouseX, mouseY)) {
                    return slotWidget;
                }
            }
        }
        return null;
    }

    private static int getContainerClickButton(final MouseButtonEvent event) {
        switch (event.button()) {
            case 1:
                return 0;
            case 3:
                return 1;
            default:
                return event.button();
        }
    }

    private static int getContainerClickButton(final KeyEvent event) {
        return event.hasControlDown() ? 1 : 0;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        int slotId;
        boolean mouseClickedResult = super.mouseClicked(event, doubleClick);
        boolean cloning = this.minecraft.options.keyPickItem.matchesMouse(event) && this.minecraft.player.hasInfiniteMaterials();
        SlotWidget slotWidget = getHoveredSlot();
        this.doubleclick = this.lastClickSlotWidget == slotWidget && doubleClick;
        this.lastClickSlotWidget = slotWidget;
        this.skipNextRelease = false;
        if (!event.isLeftMouse() && !event.isRightMouse() && !cloning) {
            return checkHotbarSwap(keyMapping -> {
                return keyMapping.matchesMouse(event);
            }) || mouseClickedResult;
        } else if (isQuickCrafting()) {
            return true;
        } else {
            if (hasClickedOutside(event.x(), event.y())) {
                slotId = -999;
            } else if (slotWidget != null) {
                slotId = slotWidget.slot().index;
            } else {
                return true;
            }
            if (this.menu.getCarried().isEmpty()) {
                tryPickUpItem(slotWidget, slotId, getContainerClickButton(event), cloning, event.hasShiftDown());
                return true;
            }
            setupQuickCrafting(event.isLeftMouse(), event.isRightMouse(), cloning, getContainerClickButton(event));
            return true;
        }
    }

    private void tryPickUpItem(final SlotWidget slotWidget, final int slotId, final int button, final boolean cloning, final boolean hasShiftDown) {
        ContainerInput containerInput;
        if (cloning) {
            containerInput = ContainerInput.CLONE;
        } else if (slotId == -999) {
            containerInput = ContainerInput.THROW;
        } else if (hasShiftDown) {
            containerInput = ContainerInput.QUICK_MOVE;
        } else {
            containerInput = ContainerInput.PICKUP;
        }
        slotClicked(slotWidget, slotId, button, containerInput);
        this.skipNextRelease = true;
    }

    private void setupQuickCrafting(final boolean shouldBeCharitable, final boolean shouldBeGreedy, final boolean cloning, final int button) {
        setQuickCrafting(true);
        this.quickCraftingButton = button;
        this.quickCraftSlots.clear();
        if (shouldBeGreedy) {
            this.quickCraftingType = 1;
        } else if (cloning) {
            this.quickCraftingType = 2;
        } else if (shouldBeCharitable) {
            this.quickCraftingType = 0;
        }
    }

    private boolean checkHotbarSwap(final Predicate<KeyMapping> matches) {
        SlotWidget hoveredSlotWidget;
        if (!this.menu.getCarried().isEmpty() || (hoveredSlotWidget = getSlotWidgetToMove()) == null) {
            return false;
        }
        Slot hoveredSlot = hoveredSlotWidget.slot();
        if (matches.test(this.minecraft.options.keySwapOffhand)) {
            slotClicked(hoveredSlotWidget, hoveredSlot.index, 40, ContainerInput.SWAP);
            return true;
        }
        for (int i = 0; i < 9; i++) {
            if (matches.test(this.minecraft.options.keyHotbarSlots[i])) {
                slotClicked(hoveredSlotWidget, hoveredSlot.index, i, ContainerInput.SWAP);
                return true;
            }
        }
        return false;
    }

    private SlotWidget getSlotWidgetToMove() {
        SlotWidget hoveredSlot = getHoveredSlot();
        if (hoveredSlot != null) {
            return hoveredSlot;
        }
        return getFocusedSlotWidget();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean hasClickedOutside(final double mx, final double my) {
        return mx < ((double) this.leftPos) || my < ((double) this.topPos) || mx >= ((double) (this.leftPos + this.imageWidth)) || my >= ((double) (this.topPos + this.imageHeight));
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        SlotWidget slotWidget = getHoveredSlot();
        ItemStack carried = this.menu.getCarried();
        if (slotWidget != null && shouldAddSlotToQuickCraft(slotWidget, carried, this.doubleclick) && this.quickCraftSlots.add(slotWidget)) {
            recalculateQuickCraftRemaining();
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseReleased(final MouseButtonEvent event) {
        int slotId;
        SlotWidget slotWidget = getHoveredSlot();
        if (hasClickedOutside(event.x(), event.y())) {
            slotId = -999;
        } else if (slotWidget != null) {
            slotId = slotWidget.slot().index;
        } else {
            slotId = -1;
        }
        if (handleDoublePress(slotWidget, this.doubleclick, event.hasShiftDown(), getContainerClickButton(event))) {
            this.doubleclick = false;
            setQuickCrafting(false);
            return super.mouseReleased(event);
        } else if (isQuickCrafting() && this.quickCraftingButton != getContainerClickButton(event)) {
            setQuickCrafting(false);
            this.quickCraftSlots.clear();
            this.skipNextRelease = true;
            return true;
        } else if (this.skipNextRelease) {
            this.skipNextRelease = false;
            return true;
        } else {
            if (isQuickCrafting() && !this.quickCraftSlots.isEmpty()) {
                quickCraftToSlots();
            } else if (!this.menu.getCarried().isEmpty()) {
                releaseCarriedItem(slotWidget, slotId, getContainerClickButton(event), this.minecraft.options.keyPickItem.matchesMouse(event), event.hasShiftDown());
            }
            setQuickCrafting(false);
            return super.mouseReleased(event);
        }
    }

    private boolean handleDoublePress(final SlotWidget slotWidget, final boolean isDoublePress, final boolean hasShiftDown, final int button) {
        if (slotWidget == null || !isDoublePress || button != 0 || !this.menu.canTakeItemForPickAll(ItemStack.EMPTY, slotWidget.slot())) {
            return false;
        }
        int slotId = slotWidget.slot().index;
        if (!hasShiftDown) {
            slotClicked(slotWidget, slotId, button, ContainerInput.PICKUP_ALL);
            return true;
        } else if (!this.lastQuickMoved.isEmpty()) {
            for (SlotGroup group : this.slotGroups) {
                for (SlotWidget targetWidget : group.children()) {
                    Slot target = targetWidget.slot();
                    if (target.mayPickup(this.minecraft.player) && target.hasItem() && target.container == slotWidget.slot().container && AbstractContainerMenu.canItemQuickReplace(target, this.lastQuickMoved, true)) {
                        slotClicked(targetWidget, target.index, button, ContainerInput.QUICK_MOVE);
                    }
                }
            }
            return true;
        } else {
            return true;
        }
    }

    private void releaseCarriedItem(final SlotWidget slotWidget, final int slotId, final int button, final boolean cloning, final boolean hasShiftDown) {
        ContainerInput containerInput;
        if (cloning) {
            containerInput = ContainerInput.CLONE;
        } else if (slotId != -999 && hasShiftDown) {
            containerInput = ContainerInput.QUICK_MOVE;
        } else {
            containerInput = ContainerInput.PICKUP;
        }
        slotClicked(slotWidget, slotId, button, containerInput);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isHovering(final int left, final int top, final int w, final int h, double xm, double ym) {
        int xo = this.leftPos;
        int yo = this.topPos;
        double xm2 = xm - xo;
        double ym2 = ym - yo;
        return xm2 >= ((double) (left - 1)) && xm2 < ((double) ((left + w) + 1)) && ym2 >= ((double) (top - 1)) && ym2 < ((double) ((top + h) + 1));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void slotClicked(final SlotWidget slotWidget, int slotId, final int buttonNum, final ContainerInput containerInput) {
        if (slotWidget != null) {
            Slot slot = slotWidget.slot();
            slotId = slot.index;
            slotWidget.clickSlot(containerInput);
            if (containerInput == ContainerInput.QUICK_MOVE) {
                updateLastQuickMoved(slot);
            }
        }
        this.minecraft.gameMode.handleContainerInput(this.menu.containerId, slotId, buttonNum, containerInput, this.minecraft.player);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateLastQuickMoved(final Slot slot) {
        this.lastQuickMoved = (slot == null || !slot.hasItem()) ? ItemStack.EMPTY : slot.getItem().copy();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleSlotStateChanged(final int slotId, final int containerId, final boolean newState) {
        this.minecraft.gameMode.handleSlotStateChanged(slotId, containerId, newState);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (isInputCaptured()) {
            return super.keyPressed(event);
        }
        boolean keyPressedResult = super.keyPressed(event);
        if (this.minecraft.options.keyInventory.matches(event)) {
            onClose();
            return true;
        }
        checkHotbarKeyPressed(event);
        boolean selectionPressed = event.isSelection() && !event.repeat();
        if (selectionPressed) {
            this.skipNextRelease = false;
        }
        SlotWidget focusedSlotWidget = getFocusedSlotWidget();
        if (!event.repeat()) {
            this.doubleKeyPress = this.lastKeyPressedSlotWidget == focusedSlotWidget && Util.getMillis() - this.lastKeyPressTime < 250 && this.lastKeyPressed == event.key();
            this.lastKeyPressTime = Util.getMillis();
            this.lastKeyPressedSlotWidget = focusedSlotWidget;
            this.lastKeyPressed = event.key();
        }
        SlotWidget slotWidget = null;
        if (focusedSlotWidget != null) {
            if (selectionPressed && !isQuickCrafting()) {
                boolean cloning = event.hasAltDown() && this.minecraft.player.hasInfiniteMaterials();
                if (this.menu.getCarried().isEmpty()) {
                    tryPickUpItem(focusedSlotWidget, focusedSlotWidget.slot().index, getContainerClickButton(event), cloning, event.hasShiftDown());
                } else {
                    setupQuickCrafting(!event.hasControlDown(), event.hasControlDown(), cloning, getContainerClickButton(event));
                }
            }
            if (shouldAddSlotToQuickCraft(focusedSlotWidget, this.menu.getCarried(), this.doubleKeyPress) && this.quickCraftSlots.add(focusedSlotWidget)) {
                recalculateQuickCraftRemaining();
            }
            slotWidget = focusedSlotWidget;
        }
        SlotWidget hoveredSlotWidget = getHoveredSlot();
        if (hoveredSlotWidget != null && hoveredSlotWidget.slot().hasItem()) {
            slotWidget = hoveredSlotWidget;
        }
        if (slotWidget != null) {
            if (this.minecraft.options.keyPickItem.matches(event) && this.minecraft.player.hasInfiniteMaterials()) {
                slotClicked(slotWidget, slotWidget.slot().index, 0, ContainerInput.CLONE);
            } else if (this.minecraft.options.keyDrop.matches(event)) {
                slotClicked(slotWidget, slotWidget.slot().index, getContainerClickButton(event), ContainerInput.THROW);
            }
        }
        return keyPressedResult;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyReleased(final KeyEvent event) {
        if (!event.isSelection()) {
            return super.keyReleased(event);
        }
        SlotWidget slotWidget = getFocusedSlotWidget();
        if (handleDoublePress(slotWidget, this.doubleKeyPress, event.hasShiftDown(), getContainerClickButton(event))) {
            this.doubleKeyPress = false;
            setQuickCrafting(false);
            return super.keyReleased(event);
        } else if (this.skipNextRelease) {
            this.skipNextRelease = false;
            return true;
        } else {
            if (isQuickCrafting() && !this.quickCraftSlots.isEmpty()) {
                quickCraftToSlots();
            } else if (slotWidget != null && !this.menu.getCarried().isEmpty()) {
                slotClicked(slotWidget, slotWidget.slot().index, getContainerClickButton(event), event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP);
            }
            setQuickCrafting(false);
            return super.keyReleased(event);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean checkHotbarKeyPressed(final KeyEvent event) {
        return checkHotbarSwap(keyMapping -> {
            return keyMapping.matches(event);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SlotWidget getFocusedSlotWidget() {
        ComponentPath currentFocusPath;
        if (this.minecraft.getLastInputType().isKeyboard() && (currentFocusPath = getCurrentFocusPath()) != null) {
            GuiEventListener leafComponent = currentFocusPath.leafComponent();
            if (leafComponent instanceof SlotWidget) {
                SlotWidget focusedSlotWidget = (SlotWidget) leafComponent;
                return focusedSlotWidget;
            }
            return null;
        }
        return null;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        if (this.minecraft.player == null) {
            return;
        }
        this.menu.removed(this.minecraft.player);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInGameUi() {
        return true;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public final void tick() {
        super.tick();
        if (!this.minecraft.player.isAlive() || this.minecraft.player.isRemoved()) {
            this.minecraft.player.closeContainer();
        } else {
            containerTick();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void containerTick() {
    }

    private boolean shouldAddSlotToQuickCraft(final SlotWidget slotWidget, final ItemStack carried, final boolean doublePress) {
        return isQuickCrafting() && !carried.isEmpty() && (carried.getCount() > this.quickCraftSlots.size() || this.quickCraftingType == 2) && AbstractContainerMenu.canItemQuickReplace(slotWidget.slot(), carried, true) && slotWidget.slot().mayPlace(carried) && this.menu.canDragTo(slotWidget.slot()) && !doublePress;
    }

    private void quickCraftToSlots() {
        slotClicked(null, AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, AbstractContainerMenu.getQuickcraftMask(0, this.quickCraftingType), ContainerInput.QUICK_CRAFT);
        for (SlotWidget quickSlotWidget : this.quickCraftSlots) {
            slotClicked(quickSlotWidget, quickSlotWidget.slot().index, AbstractContainerMenu.getQuickcraftMask(1, this.quickCraftingType), ContainerInput.QUICK_CRAFT);
        }
        slotClicked(null, AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, AbstractContainerMenu.getQuickcraftMask(2, this.quickCraftingType), ContainerInput.QUICK_CRAFT);
        this.quickCraftSlots.clear();
    }

    @Override // net.minecraft.client.gui.screens.inventory.MenuAccess
    public T getMenu() {
        return this.menu;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        SlotWidget hoveredSlotWidget = getHoveredSlot();
        if (hoveredSlotWidget != null) {
            hoveredSlotWidget.onStopHovering();
        }
        this.minecraft.player.closeContainer();
        super.onClose();
    }
}
