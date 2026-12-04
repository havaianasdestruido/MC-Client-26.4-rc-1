package net.minecraft.client.gui.screens.recipebook;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeBookPage.class */
public class RecipeBookPage extends AbstractContainerWidget {
    public static final int ITEMS_PER_PAGE = 20;
    private static final WidgetSprites PAGE_FORWARD_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/page_forward"), Identifier.withDefaultNamespace("recipe_book/page_forward_highlighted"));
    private static final WidgetSprites PAGE_BACKWARD_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/page_backward"), Identifier.withDefaultNamespace("recipe_book/page_backward_highlighted"));
    private static final Component NEXT_PAGE_TEXT = Component.translatable("gui.recipebook.next_page");
    private static final Component PREVIOUS_PAGE_TEXT = Component.translatable("gui.recipebook.previous_page");
    private static final int TURN_PAGE_SPRITE_WIDTH = 12;
    private static final int TURN_PAGE_SPRITE_HEIGHT = 17;
    private static final int RECIPE_COLUMNS = 5;
    private static final int RECIPE_ROWS = 4;
    private static final int PAGE_CONTROLS_HEIGHT = 26;
    private static final int LEFT_PADDING = 11;
    private static final int TOP_PADDING = 31;
    private final List<RecipeButton> buttons;
    private Minecraft minecraft;
    private final RecipeBookComponent<?> parent;
    private List<RecipeCollection> recipeCollections;
    private ImageButton forwardButton;
    private ImageButton backButton;
    private int totalPages;
    private int currentPage;
    private ClientRecipeBook recipeBook;
    private boolean isFiltering;
    private final List<AbstractWidget> children;
    private AbstractWidget recipeGridWidget;

    public RecipeBookPage(final RecipeBookComponent<?> parent, final SlotSelectTime slotSelectTime, final RecipeBookComponent.RecipePlacer recipePlacer, final Predicate<RecipeButton> tryOpenOverlay) {
        super(0, 0, 125, BookEditScreen.TEXT_HEIGHT, CommonComponents.EMPTY);
        this.buttons = new ArrayList(20);
        this.recipeCollections = ImmutableList.of();
        this.children = new ArrayList();
        this.parent = parent;
        for (int i = 0; i < 20; i++) {
            this.buttons.add(new RecipeButton(slotSelectTime, recipePlacer, tryOpenOverlay));
        }
    }

    public void init(final Minecraft minecraft) {
        this.children.clear();
        this.minecraft = minecraft;
        this.recipeBook = minecraft.player.getRecipeBook();
        setPosition(this.parent.getX() + 11, this.parent.getY() + 31);
        GridLayout grid = new GridLayout();
        GridLayout.RowHelper rowHelper = grid.createRowHelper(5);
        List<RecipeButton> list = this.buttons;
        Objects.requireNonNull(rowHelper);
        list.forEach((v1) -> {
            r1.addChild(v1);
        });
        ScrollableLayout recipeGrid = new ScrollableLayout(minecraft, grid, 100, AbstractScrollArea.ScrollbarSettings.NO_SCROLL, 0, ScrollableLayout.ReserveStrategy.RIGHT, GroupNarration.grid(5, "narration.group_navigation.usage.recipe"));
        recipeGrid.setPosition(getX(), getY());
        recipeGrid.arrangeElements();
        recipeGrid.allowTabNavigationInside(false);
        recipeGrid.visitWidgets(widget -> {
            this.recipeGridWidget = widget;
            this.children.add(widget);
        });
        this.backButton = new TurnPageButton(this, getX() + 27, getY() + 106, PAGE_BACKWARD_SPRITES, button -> {
            this.currentPage--;
            updateButtonsForPage();
        }, PREVIOUS_PAGE_TEXT);
        this.backButton.setTooltip(Tooltip.create(PREVIOUS_PAGE_TEXT, null));
        this.children.add(this.backButton);
        this.forwardButton = new TurnPageButton(this, getX() + 82, getY() + 106, PAGE_FORWARD_SPRITES, button2 -> {
            this.currentPage++;
            updateButtonsForPage();
        }, NEXT_PAGE_TEXT);
        this.forwardButton.setTooltip(Tooltip.create(NEXT_PAGE_TEXT, null));
        this.children.add(this.forwardButton);
    }

    public void updateCollections(final List<RecipeCollection> recipeCollections, final boolean resetPage, final boolean isFiltering) {
        this.recipeCollections = recipeCollections;
        this.isFiltering = isFiltering;
        this.totalPages = (int) Math.ceil(recipeCollections.size() / 20.0d);
        if (this.totalPages <= this.currentPage || resetPage) {
            this.currentPage = 0;
        }
        updateButtonsForPage();
    }

    private void updateButtonsForPage() {
        int startOffset = 20 * this.currentPage;
        ContextMap context = SlotDisplayContext.fromLevel(this.minecraft.level);
        for (int i = 0; i < this.buttons.size(); i++) {
            RecipeButton button = this.buttons.get(i);
            if (startOffset + i < this.recipeCollections.size()) {
                RecipeCollection recipeCollection = this.recipeCollections.get(startOffset + i);
                button.update(recipeCollection, this.isFiltering, this, context);
                button.setVisible(true);
            } else {
                button.setVisible(false);
            }
        }
        updateArrowButtons();
    }

    private void updateArrowButtons() {
        if (this.forwardButton == null || this.backButton == null) {
            return;
        }
        boolean forwardVisible = this.totalPages > 1 && this.currentPage < this.totalPages - 1;
        boolean backVisible = this.totalPages > 1 && this.currentPage > 0;
        this.forwardButton.setVisible(forwardVisible);
        this.backButton.setVisible(backVisible);
        if (this.minecraft.getLastInputType().isKeyboard()) {
            if (this.forwardButton.isFocused() && !forwardVisible) {
                setFocused(this.backButton);
            } else if (this.backButton.isFocused() && !backVisible) {
                setFocused(this.forwardButton);
            }
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        if (this.totalPages > 1) {
            Component pageNumbers = Component.translatable("gui.recipebook.page", Integer.valueOf(this.currentPage + 1), Integer.valueOf(this.totalPages));
            int pWidth = this.minecraft.font.width(pageNumbers);
            graphics.text(this.minecraft.font, pageNumbers, getX() + ((getWidth() - pWidth) / 2), getY() + 110, -1);
        }
        for (AbstractWidget child : this.children) {
            child.extractRenderState(graphics);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        return getHeight();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
    }

    @Override // net.minecraft.client.gui.narration.NarratableEntry
    public Collection<? extends NarratableEntry> getNarratables() {
        return this.children;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public List<? extends GuiEventListener> children() {
        return this.children;
    }

    public void setRecipeGridActive(final boolean active) {
        if (this.recipeGridWidget != null) {
            this.recipeGridWidget.active = active;
        }
    }

    public void focusRecipeButton(final RecipeButton button) {
        AbstractWidget abstractWidget = this.recipeGridWidget;
        if (abstractWidget instanceof ContainerEventHandler) {
            ContainerEventHandler grid = (ContainerEventHandler) abstractWidget;
            ComponentPath.path(button, grid, this).applyFocus(true);
        }
    }

    public void recipeShown(final RecipeDisplayId recipe) {
        this.parent.recipeShown(recipe);
    }

    public ClientRecipeBook getRecipeBook() {
        return this.recipeBook;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeBookPage$TurnPageButton.class */
    private class TurnPageButton extends ImageButton {
        final /* synthetic */ RecipeBookPage this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private TurnPageButton(final RecipeBookPage this$0, final int x, final int y, final WidgetSprites sprites, final Button.OnPress onPress, final Component message) {
            super(x, y, 12, 17, sprites, onPress, message);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.Button, net.minecraft.client.gui.components.AbstractWidget
        public MutableComponent createNarrationMessage() {
            return CommonComponents.joinForNarration(super.createNarrationMessage(), Component.translatable("narration.recipe_book.current_page", Integer.valueOf(this.this$0.currentPage + 1), Integer.valueOf(this.this$0.totalPages)));
        }
    }
}
