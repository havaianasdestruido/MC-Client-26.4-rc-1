package net.minecraft.client.gui.screens.inventory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/AbstractRecipeBookScreen.class */
public abstract class AbstractRecipeBookScreen<T extends RecipeBookMenu> extends AbstractContainerScreen<T> implements RecipeUpdateListener {
    private final RecipeBookComponent<?> recipeBookComponent;

    protected abstract ScreenPosition getRecipeBookButtonPosition();

    public AbstractRecipeBookScreen(final T menu, final RecipeBookComponent<?> recipeBookComponent, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.recipeBookComponent = recipeBookComponent;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.recipeBookComponent.init(this.width, this.height, this.minecraft);
        updateScreenPositions();
        initButton();
    }

    private void initButton() {
        ScreenPosition buttonPos = getRecipeBookButtonPosition();
        addWidget(this.recipeBookComponent);
        AbstractRecipeBookScreen<T>.RecipeBookToggleButton recipeButton = (RecipeBookToggleButton) addRenderableWidget(new RecipeBookToggleButton(this, buttonPos.x(), buttonPos.y(), button -> {
            this.recipeBookComponent.toggleVisibility();
            updateScreenPositions();
            ScreenPosition updatedButtonPos = getRecipeBookButtonPosition();
            button.setPosition(updatedButtonPos.x(), updatedButtonPos.y());
            onRecipeBookButtonClick();
        }));
        recipeButton.setTabOrderGroup(getRecipeBookButtonTabOrderGroup());
        this.recipeBookComponent.setTabOrderGroup(0);
    }

    protected int getRecipeBookButtonTabOrderGroup() {
        return 0;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void updateScreenPositions() {
        if (this.recipeBookComponent.isVisible() && !this.recipeBookComponent.isWidthTooNarrow()) {
            this.leftPos = 177 + (((this.width - this.imageWidth) - 200) / 2);
        } else {
            this.leftPos = (this.width - this.imageWidth) / 2;
        }
        super.updateScreenPositions();
    }

    protected void onRecipeBookButtonClick() {
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        if (this.recipeBookComponent.isVisible() && this.recipeBookComponent.isWidthTooNarrow()) {
            extractBackground(graphics);
        } else {
            super.extractContents(graphics);
        }
        graphics.nextStratum();
        this.recipeBookComponent.extractRenderState(graphics);
        graphics.nextStratum();
        extractCarriedItem(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        Iterator<Slot> it = ((RecipeBookMenu) this.menu).slots.iterator();
        while (it.hasNext()) {
            Slot slot = it.next();
            Minecraft minecraft = this.minecraft;
            int i = this.imageWidth;
            int i2 = this.leftPos;
            int i3 = this.topPos;
            Minecraft minecraft2 = this.minecraft;
            RecipeBookComponent<?> recipeBookComponent = this.recipeBookComponent;
            Objects.requireNonNull(recipeBookComponent);
            widgets.add(new SlotWidget(slot, minecraft, i, i2, i3, SlotWidget.defaultTooltipWithCustomEmpty(minecraft2, this::getGhostSlotTooltip)));
        }
        setSlotWidgets(widgets);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void extractSlots(final GuiGraphicsExtractor graphics) {
        super.extractSlots(graphics);
        this.recipeBookComponent.extractGhostRecipe(graphics, this.leftPos, this.topPos, isBiggerResultSlot());
    }

    protected boolean isBiggerResultSlot() {
        return true;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.recipeBookComponent.isVisible() && !this.minecraft.player.isSpectator()) {
            if (event.isEscape() && this.recipeBookComponent.closeOverlay()) {
                return true;
            }
            if (event.isEscape() && this.recipeBookComponent.isWidthTooNarrow()) {
                this.recipeBookComponent.setVisible(false);
                return true;
            } else if (this.minecraft.options.keyChat.matches(event) && this.recipeBookComponent.focusSearchBox()) {
                setFocused(this.recipeBookComponent);
                return true;
            }
        }
        if (this.minecraft.options.keyRepeatRecipeOrTrade.matches(event) && !isInputCaptured() && tryRepeatLastRecipe(event.hasShiftDown())) {
            return true;
        }
        return super.keyPressed(event);
    }

    private boolean tryRepeatLastRecipe(final boolean useMaxItems) {
        return this.recipeBookComponent.isVisible() && !this.minecraft.player.isSpectator() && this.recipeBookComponent.repeatLastRecipe(useMaxItems);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInputCaptured() {
        return super.isInputCaptured() || this.recipeBookComponent.capturesInput();
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.minecraft.options.keyRepeatRecipeOrTrade.matchesMouse(event) && tryRepeatLastRecipe(event.hasShiftDown())) {
            return true;
        }
        if (this.recipeBookComponent.mouseClicked(event, doubleClick)) {
            setFocused(this.recipeBookComponent);
            return true;
        } else if (this.recipeBookComponent.isWidthTooNarrow() && this.recipeBookComponent.isVisible()) {
            return true;
        } else {
            return super.mouseClicked(event, doubleClick);
        }
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        if (this.recipeBookComponent.mouseDragged(event, dx, dy)) {
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public SlotWidget getHoveredSlot() {
        if (this.recipeBookComponent.isWidthTooNarrow() && this.recipeBookComponent.isVisible()) {
            return null;
        }
        return super.getHoveredSlot();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public boolean hasClickedOutside(final double mx, final double my) {
        boolean clickedOutside = super.hasClickedOutside(mx, my);
        return this.recipeBookComponent.hasClickedOutside(mx, my, this.leftPos, this.topPos, this.imageWidth, this.imageHeight) && clickedOutside;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void slotClicked(final SlotWidget slotWidget, final int slotId, final int buttonNum, final ContainerInput containerInput) {
        super.slotClicked(slotWidget, slotId, buttonNum, containerInput);
        this.recipeBookComponent.slotClicked(slotWidget);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void containerTick() {
        super.containerTick();
        this.recipeBookComponent.tick();
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener
    public void recipesUpdated() {
        this.recipeBookComponent.recipesUpdated();
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener
    public void fillGhostRecipe(final RecipeDisplay display) {
        this.recipeBookComponent.fillGhostRecipe(display);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/AbstractRecipeBookScreen$RecipeBookToggleButton.class */
    public class RecipeBookToggleButton extends ImageButton {
        private static final Tooltip TOOLTIP = Tooltip.create(Component.translatable("gui.recipebook.tooltip"));
        private static final Component NARRATION = Component.translatable("narrator.button.recipe_book");
        private static final Component NARRATION_STATE_OPEN = Component.translatable("narration.button.state.open");
        private static final Component NARRATION_STATE_CLOSED = Component.translatable("narration.button.state.closed");
        private static final Component NARRATION_USAGE_FOCUSED_OPEN = Component.translatable("narration.button.usage.focused.open");
        private static final Component NARRATION_USAGE_FOCUSED_CLOSE = Component.translatable("narration.button.usage.focused.close");
        private static final Component NARRATION_USAGE_HOVERED_OPEN = Component.translatable("narration.button.usage.hovered.open");
        private static final Component NARRATION_USAGE_HOVERED_CLOSE = Component.translatable("narration.button.usage.hovered.close");
        final /* synthetic */ AbstractRecipeBookScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public RecipeBookToggleButton(final AbstractRecipeBookScreen this$0, final int x, final int y, final Button.OnPress onPress) {
            super(x, y, 20, 18, RecipeBookComponent.RECIPE_BUTTON_SPRITES, onPress, NARRATION);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setTooltip(TOOLTIP);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.Button, net.minecraft.client.gui.components.AbstractWidget
        public MutableComponent createNarrationMessage() {
            Component[] componentArr = new Component[2];
            componentArr[0] = super.createNarrationMessage();
            componentArr[1] = this.this$0.recipeBookComponent.isVisible() ? NARRATION_STATE_OPEN : NARRATION_STATE_CLOSED;
            return CommonComponents.joinForNarration(componentArr);
        }

        @Override // net.minecraft.client.gui.components.Button, net.minecraft.client.gui.components.AbstractWidget
        public void updateWidgetNarration(final NarrationElementOutput output) {
            output.add(NarratedElementType.TITLE, createNarrationMessage());
            if (this.active) {
                boolean visible = this.this$0.recipeBookComponent.isVisible();
                if (isFocused()) {
                    output.add(NarratedElementType.USAGE, visible ? NARRATION_USAGE_FOCUSED_CLOSE : NARRATION_USAGE_FOCUSED_OPEN);
                } else {
                    output.add(NarratedElementType.USAGE, visible ? NARRATION_USAGE_HOVERED_CLOSE : NARRATION_USAGE_HOVERED_OPEN);
                }
            }
        }
    }
}
