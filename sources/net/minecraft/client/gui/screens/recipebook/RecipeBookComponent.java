package net.minecraft.client.gui.screens.recipebook;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ItemTabButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundRecipeBookChangeSettingsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeBookComponent.class */
public abstract class RecipeBookComponent<T extends RecipeBookMenu> extends AbstractContainerWidget implements Updatable {
    private static final int BACKGROUND_TEXTURE_WIDTH = 256;
    private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
    public static final int IMAGE_WIDTH = 147;
    public static final int IMAGE_HEIGHT = 166;
    private static final int OFFSET_X_POSITION = 86;
    private static final int MIN_WIDTH = 379;
    private static final int TAB_WIDTH = 35;
    private static final int TAB_HEIGHT = 27;
    private static final int TAB_ICON_SPACING = 11;
    private static final int TAB_TWO_ICONS_X_OFFSET = -1;
    private static final int TAB_X_OFFSET_WHEN_SELECTED = -2;
    private static final int BORDER_WIDTH = 8;
    private static final int TICKS_TO_SWAP_SLOT = 30;
    private int xOffset;
    private float time;
    private RecipeDisplayId lastPlacedRecipe;
    private final GhostSlots ghostSlots;
    protected CycleButton<Boolean> filterButton;
    protected final T menu;
    protected Minecraft minecraft;
    private EditBox searchBox;
    private ScreenRectangle magnifierIconPlacement;
    private String lastSearch;
    private final List<TabInfo> tabInfos;
    private ClientRecipeBook book;
    private final RecipeBookPage recipeBookPage;
    private RecipeDisplayId lastRecipe;
    private RecipeCollection lastRecipeCollection;
    private final StackedItemContents stackedContents;
    private int timesInventoryChanged;
    private boolean ignoreTextInput;
    private boolean widthTooNarrow;
    private int screenWidth;
    private int screenHeight;
    private final List<AbstractWidget> children;
    private final OverlayRecipeComponent overlay;
    private final TabManager tabManager;
    private TabNavigationBar tabBar;
    public static final WidgetSprites RECIPE_BUTTON_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/button"), Identifier.withDefaultNamespace("recipe_book/button_highlighted"));
    protected static final Identifier RECIPE_BOOK_LOCATION = Identifier.withDefaultNamespace("textures/gui/recipe_book.png");
    private static final Component SEARCH_BOX_NAME = Component.translatable("gui.recipebook.search_box");
    private static final Component SEARCH_HINT = Component.translatable("gui.recipebook.search_hint").withStyle(EditBox.SEARCH_HINT_STYLE);
    private static final WidgetSprites TAB_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/tab"), Identifier.withDefaultNamespace("recipe_book/tab_selected"));
    private static final Component ALL_RECIPES_TOOLTIP = Component.translatable("gui.recipebook.toggleRecipes.all");
    private static final Component FILTER_BUTTON_NAME = Component.translatable("gui.recipebook.filter");

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeBookComponent$RecipePlacer.class */
    public interface RecipePlacer {
        void placeRecipe(RecipeCollection collection, RecipeDisplayId recipe, boolean useMaxItems);
    }

    protected abstract WidgetSprites getFilterButtonTextures();

    protected abstract boolean isCraftingSlot(Slot slot);

    protected abstract void selectMatchingRecipes(RecipeCollection collection, StackedItemContents stackedContents);

    protected abstract Component getRecipeFilterName();

    protected abstract void fillGhostRecipe(GhostSlots ghostSlots, RecipeDisplay recipe, ContextMap context);

    public RecipeBookComponent(final T menu, final List<TabInfo> tabInfos) {
        super(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT, CommonComponents.EMPTY);
        this.lastSearch = LocalTime.ROOT_LOCALE;
        this.stackedContents = new StackedItemContents();
        this.children = new ArrayList();
        this.tabManager = new TabManager(abstractWidget -> {
        }, abstractWidget2 -> {
        }, tab -> {
            updateCollections(true, isFiltering());
        }, tab2 -> {
        });
        this.menu = menu;
        this.tabInfos = tabInfos;
        SlotSelectTime slotSelectTime = () -> {
            return Mth.floor(this.time / 30.0f);
        };
        this.ghostSlots = new GhostSlots(slotSelectTime);
        this.overlay = new OverlayRecipeComponent(slotSelectTime, menu instanceof AbstractFurnaceMenu, this::tryPlaceRecipe);
        this.recipeBookPage = new RecipeBookPage(this, slotSelectTime, this::tryPlaceRecipe, this::tryOpenOverlay);
    }

    public void init(final int screenWidth, final int screenHeight, final Minecraft minecraft) {
        this.minecraft = minecraft;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.widthTooNarrow = screenWidth < MIN_WIDTH;
        this.book = minecraft.player.getRecipeBook();
        this.timesInventoryChanged = minecraft.player.getInventory().getTimesChanged();
        this.visible = isVisibleAccordingToBookData();
        if (isVisible()) {
            initVisuals();
        }
    }

    private void initVisuals() {
        boolean isFiltering = isFiltering();
        this.xOffset = this.widthTooNarrow ? 0 : OFFSET_X_POSITION;
        int recipeBookX0 = (this.screenWidth - IMAGE_WIDTH) / 2;
        setPosition(recipeBookX0 - this.xOffset, (this.screenHeight - IMAGE_HEIGHT) / 2);
        this.children.clear();
        this.stackedContents.clear();
        this.minecraft.player.getInventory().fillStackedContents(this.stackedContents);
        this.menu.fillCraftSlotsStackedContents(this.stackedContents);
        String oldEdit = this.searchBox != null ? this.searchBox.getValue() : LocalTime.ROOT_LOCALE;
        Objects.requireNonNull(this.minecraft.font);
        this.searchBox = new EditBox(this.minecraft.font, getX() + 25, getY() + 13, 81, 9 + 5, SEARCH_BOX_NAME);
        this.searchBox.setMaxLength(50);
        this.searchBox.setVisible(true);
        this.searchBox.setTextColor(-1);
        this.searchBox.setValue(oldEdit);
        this.searchBox.setResponder(this::checkSearchStringUpdate);
        this.searchBox.setHint(SEARCH_HINT);
        this.children.add(this.searchBox);
        this.magnifierIconPlacement = ScreenRectangle.of(ScreenAxis.HORIZONTAL, getX() + 8, this.searchBox.getY(), (this.searchBox.getX() - getX()) - 8, this.searchBox.getHeight());
        this.filterButton = CycleButton.booleanBuilder(getRecipeFilterName(), ALL_RECIPES_TOOLTIP, isFiltering).withTooltip(filtering -> {
            return filtering.booleanValue() ? Tooltip.create(getRecipeFilterName(), null) : Tooltip.create(ALL_RECIPES_TOOLTIP, null);
        }).withSprite(cycleButton, filtering2 -> {
            return getFilterButtonTextures().get(filtering2.booleanValue(), cycleButton.isHighlighted());
        }).displayState(CycleButton.DisplayState.HIDE).create(getX() + 110, getY() + 12, 26, 16, FILTER_BUTTON_NAME, button, value -> {
            toggleFiltering();
            sendUpdateSettings();
            updateCollections(false, value.booleanValue());
        });
        this.children.add(this.filterButton);
        this.recipeBookPage.init(this.minecraft);
        this.recipeBookPage.setRecipeGridActive(!this.overlay.isVisible());
        this.children.add(this.recipeBookPage);
        selectMatchingRecipes();
        updateTabs(isFiltering);
        updateCollections(false, isFiltering);
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        return this.height;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public List<? extends GuiEventListener> children() {
        return getActiveChildren();
    }

    private List<AbstractWidget> getActiveChildren() {
        if (!this.overlay.isVisible()) {
            return this.children;
        }
        List<AbstractWidget> activeChildren = new ArrayList<>(this.children);
        activeChildren.add(activeChildren.indexOf(this.recipeBookPage), this.overlay);
        return activeChildren;
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        boolean leavingOverlay = (navigationEvent instanceof FocusNavigationEvent.TabNavigation) && this.overlay.isVisible() && getFocused() == this.overlay;
        ComponentPath focusPath = super.nextFocusPath(navigationEvent);
        if (leavingOverlay) {
            hideOverlay();
        }
        return focusPath;
    }

    public boolean isWidthTooNarrow() {
        return this.widthTooNarrow;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public boolean isActive() {
        return isVisible();
    }

    public void toggleVisibility() {
        setVisible(!isVisible());
    }

    private boolean isVisibleAccordingToBookData() {
        return this.book.isOpen(this.menu.getRecipeBookType());
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void setVisible(final boolean visible) {
        super.setVisible(visible);
        if (visible) {
            initVisuals();
        }
        this.book.setOpen(this.menu.getRecipeBookType(), visible);
        if (!visible) {
            closeOverlay();
        }
        sendUpdateSettings();
    }

    public boolean closeOverlay() {
        if (!this.overlay.isVisible()) {
            setFocused(false);
            return false;
        }
        hideOverlay();
        RecipeButton opener = this.overlay.getOpener();
        if (opener != null) {
            setFocused(this.recipeBookPage);
            this.recipeBookPage.focusRecipeButton(opener);
            return true;
        }
        return true;
    }

    private void hideOverlay() {
        this.overlay.setVisible(false);
        this.recipeBookPage.setRecipeGridActive(true);
    }

    private void focusOverlay() {
        setFocused(this.overlay);
        this.overlay.focusFirstButton();
    }

    public void slotClicked(final SlotWidget slotWidget) {
        if (slotWidget != null && isCraftingSlot(slotWidget.slot())) {
            this.lastPlacedRecipe = null;
            this.ghostSlots.clear();
            if (isVisible()) {
                updateStackedContents();
            }
        }
    }

    private void selectMatchingRecipes() {
        for (TabInfo tabInfo : this.tabInfos) {
            for (RecipeCollection recipeCollection : this.book.getCollection(tabInfo.category())) {
                selectMatchingRecipes(recipeCollection, this.stackedContents);
            }
        }
    }

    private void updateCollections(final boolean resetPage, final boolean isFiltering) {
        ClientPacketListener connection;
        Tab currentTab = this.tabManager.getCurrentTab();
        if (!(currentTab instanceof TabInfo)) {
            return;
        }
        TabInfo tabInfo = (TabInfo) currentTab;
        List<RecipeCollection> tabCollection = this.book.getCollection(tabInfo.category());
        List<RecipeCollection> collection = new ArrayList<>(tabCollection);
        collection.removeIf(c -> {
            return !c.hasAnySelected();
        });
        String searchTarget = this.searchBox.getValue();
        if (!searchTarget.isEmpty() && (connection = this.minecraft.getConnection()) != null) {
            ObjectLinkedOpenHashSet objectLinkedOpenHashSet = new ObjectLinkedOpenHashSet(connection.searchTrees().recipes().search(searchTarget.toLowerCase(Locale.ROOT)));
            collection.removeIf(e -> {
                return !objectLinkedOpenHashSet.contains(e);
            });
        }
        if (isFiltering) {
            collection.removeIf(c2 -> {
                return !c2.hasCraftable();
            });
        }
        this.recipeBookPage.updateCollections(collection, resetPage, isFiltering);
    }

    private void updateTabs(final boolean isFiltering) {
        Tab selectedTab = this.tabManager.getCurrentTab();
        boolean tabBarFocused = this.tabBar != null && getFocused() == this.tabBar;
        this.children.remove(this.tabBar);
        TabNavigationBar.Builder tabBarBuilder = TabNavigationBar.builder(this.tabManager, getX() - 30, getY() + 3, 35, 27 * this.tabInfos.size(), LinearLayout.Orientation.VERTICAL);
        for (TabInfo tabInfo : this.tabInfos) {
            if ((tabInfo.category() instanceof SearchRecipeBookCategory) || hasSelectedRecipes(tabInfo.category())) {
                ItemTabButton.Builder buttonBuilder = ItemTabButton.builder(this.tabManager, tabInfo, TAB_SPRITES).size(35, 27).message(tabInfo.name()).xOffsetWhenSelected(-2);
                tabInfo.secondaryIcon().ifPresentOrElse(secondaryIcon -> {
                    buttonBuilder.icons(tabInfo.primaryIcon(), secondaryIcon, 11).iconXOffset(-1);
                }, () -> {
                    buttonBuilder.icon(tabInfo.primaryIcon());
                });
                tabBarBuilder.addTab(buttonBuilder.build(), tabInfo);
            }
        }
        this.tabBar = tabBarBuilder.build();
        int selectedIndex = Math.max(this.tabBar.getTabs().indexOf(selectedTab), 0);
        this.tabBar.selectTab(selectedIndex, false);
        this.children.add(0, this.tabBar);
        if (tabBarFocused) {
            setFocused(this.tabBar);
            this.tabBar.setFocused(this.tabBar.children().get(selectedIndex));
        }
        for (GuiEventListener child : this.tabBar.children()) {
            if (child instanceof ItemTabButton) {
                ItemTabButton tabButton = (ItemTabButton) child;
                Tab tab = tabButton.tab();
                if (tab instanceof TabInfo) {
                    TabInfo tabInfo2 = (TabInfo) tab;
                    if (!(tabInfo2.category() instanceof SearchRecipeBookCategory) && hasNewRecipes(tabInfo2.category(), isFiltering)) {
                        tabButton.startAnimation();
                    }
                }
            }
        }
    }

    private boolean hasNewRecipes(final ExtendedRecipeBookCategory category, final boolean isFiltering) {
        RecipeCollection.CraftableStatus recipesToShow = isFiltering ? RecipeCollection.CraftableStatus.CRAFTABLE : RecipeCollection.CraftableStatus.ANY;
        for (RecipeCollection collection : this.book.getCollection(category)) {
            for (RecipeDisplayEntry recipe : collection.getSelectedRecipes(recipesToShow)) {
                if (this.book.willHighlight(recipe.id())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasSelectedRecipes(final ExtendedRecipeBookCategory category) {
        for (RecipeCollection collection : this.book.getCollection(category)) {
            if (collection.hasAnySelected()) {
                return true;
            }
        }
        return false;
    }

    public void tick() {
        boolean shouldBeVisible = isVisibleAccordingToBookData();
        if (isVisible() != shouldBeVisible) {
            setVisible(shouldBeVisible);
        }
        if (isVisible() && this.timesInventoryChanged != this.minecraft.player.getInventory().getTimesChanged()) {
            updateStackedContents();
            this.timesInventoryChanged = this.minecraft.player.getInventory().getTimesChanged();
        }
    }

    private void updateStackedContents() {
        this.stackedContents.clear();
        this.minecraft.player.getInventory().fillStackedContents(this.stackedContents);
        this.menu.fillCraftSlotsStackedContents(this.stackedContents);
        selectMatchingRecipes();
        updateCollections(false, isFiltering());
    }

    private boolean isFiltering() {
        return this.book.isFiltering(this.menu.getRecipeBookType());
    }

    @Override // net.minecraft.client.gui.components.Updatable
    public void update(final DeltaTracker deltaTracker) {
        if (isVisible() && !this.minecraft.hasControlDown()) {
            this.time += deltaTracker.getGameTimeDeltaTicks();
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.TEXTURED, RECIPE_BOOK_LOCATION, getX(), getY(), 1.0f, 1.0f, IMAGE_WIDTH, IMAGE_HEIGHT, 256, 256);
        if (this.overlay.isVisible()) {
            graphics.extractWithoutMouse(() -> {
                this.children.forEach(child -> {
                    child.extractRenderState(graphics);
                });
            });
        } else {
            this.children.forEach(child -> {
                child.extractRenderState(graphics);
            });
        }
        graphics.nextStratum();
        this.overlay.extractRenderState(graphics);
    }

    public Tooltip getGhostSlotTooltip(final Slot slot) {
        return this.ghostSlots.getTooltip(this.minecraft, slot);
    }

    public void extractGhostRecipe(final GuiGraphicsExtractor graphics, final int xOffset, final int yOffset, final boolean isResultSlotBig) {
        this.ghostSlots.extractRenderState(graphics, xOffset, yOffset, this.minecraft, isResultSlotBig);
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (!isVisible() || this.minecraft.player.isSpectator()) {
            return false;
        }
        if (this.overlay.isVisible()) {
            if (!this.overlay.mouseClicked(event, doubleClick)) {
                closeOverlay();
                return true;
            }
            return true;
        } else if (event.isLeftMouse() && this.searchBox != null && this.magnifierIconPlacement != null && this.magnifierIconPlacement.containsPoint(Mth.floor(event.x()), Mth.floor(event.y()))) {
            setFocused(this.searchBox);
            return true;
        } else {
            boolean clicked = super.mouseClicked(event, doubleClick);
            if (this.overlay.isVisible()) {
                focusOverlay();
            }
            return clicked;
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractScrollArea, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            return this.searchBox.mouseDragged(event, dx, dy);
        }
        return false;
    }

    private void tryPlaceRecipe(final RecipeCollection recipeCollection, final RecipeDisplayId recipe, final boolean useMaxItems) {
        if (!recipeCollection.isCraftable(recipe) && recipe.equals(this.lastPlacedRecipe)) {
            return;
        }
        this.lastPlacedRecipe = recipe;
        this.lastRecipeCollection = recipeCollection;
        this.lastRecipe = recipe;
        this.ghostSlots.clear();
        this.minecraft.gameMode.handlePlaceRecipe(this.minecraft.player.containerMenu.containerId, recipe, useMaxItems);
        if (!isOffsetNextToMainGUI()) {
            setVisible(false);
        }
    }

    public boolean repeatLastRecipe(final boolean useMaxItems) {
        if (this.lastRecipeCollection == null || this.lastRecipe == null) {
            return false;
        }
        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
        tryPlaceRecipe(this.lastRecipeCollection, this.lastRecipe, useMaxItems);
        return true;
    }

    private boolean tryOpenOverlay(final RecipeButton button) {
        if (this.overlay.isVisible() || button.isOnlyOption()) {
            return false;
        }
        this.overlay.init(button, SlotDisplayContext.fromLevel(this.minecraft.level), isFiltering(), this.recipeBookPage.getX() + (this.recipeBookPage.getWidth() / 2), this.recipeBookPage.getY() + (this.recipeBookPage.getHeight() / 2));
        this.recipeBookPage.setRecipeGridActive(false);
        focusOverlay();
        return true;
    }

    private void toggleFiltering() {
        RecipeBookType type = this.menu.getRecipeBookType();
        boolean newSetting = !this.book.isFiltering(type);
        this.book.setFiltering(type, newSetting);
    }

    public boolean hasClickedOutside(final double mx, final double my, final int leftPos, final int topPos, final int imageWidth, final int imageHeight) {
        if (!isVisible()) {
            return true;
        }
        boolean clickedOutside = mx < ((double) leftPos) || my < ((double) topPos) || mx >= ((double) (leftPos + imageWidth)) || my >= ((double) (topPos + imageHeight));
        boolean clickedOnRecipeBook = ((double) (leftPos - IMAGE_WIDTH)) < mx && mx < ((double) leftPos) && ((double) topPos) < my && my < ((double) (topPos + imageHeight));
        boolean clickedOnTab = this.tabBar.isMouseOver(mx, my);
        return (!clickedOutside || clickedOnRecipeBook || clickedOnTab) ? false : true;
    }

    public boolean focusSearchBox() {
        if (this.searchBox == null || this.searchBox.isFocused() || this.overlay.isVisible()) {
            return false;
        }
        this.ignoreTextInput = true;
        setFocused(this.searchBox);
        return true;
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        this.ignoreTextInput = false;
        if (!isVisible() || this.minecraft.player.isSpectator()) {
            return false;
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyReleased(final KeyEvent event) {
        this.ignoreTextInput = false;
        return super.keyReleased(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean charTyped(final CharacterEvent event) {
        if (this.ignoreTextInput || !isVisible() || this.minecraft.player.isSpectator()) {
            return false;
        }
        return super.charTyped(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean preeditUpdated(final PreeditEvent event) {
        if (this.ignoreTextInput || !isVisible() || this.minecraft.player.isSpectator()) {
            return false;
        }
        return super.preeditUpdated(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean capturesInput() {
        return this.searchBox != null && this.searchBox.capturesInput();
    }

    private void checkSearchStringUpdate(final String string) {
        String searchText = string.toLowerCase(Locale.ROOT);
        pirateSpeechForThePeople(searchText);
        if (!searchText.equals(this.lastSearch)) {
            updateCollections(false, isFiltering());
            this.lastSearch = searchText;
        }
    }

    private void pirateSpeechForThePeople(final String searchTarget) {
        if ("excitedze".equals(searchTarget)) {
            LanguageManager languageManager = this.minecraft.getLanguageManager();
            LanguageInfo language = languageManager.getLanguage("en_pt");
            if (language == null || languageManager.getSelected().equals("en_pt")) {
                return;
            }
            languageManager.setSelected("en_pt");
            this.minecraft.options.languageCode = "en_pt";
            this.minecraft.reloadResourcePacks();
            this.minecraft.options.save();
        }
    }

    private boolean isOffsetNextToMainGUI() {
        return this.xOffset == OFFSET_X_POSITION;
    }

    public void recipesUpdated() {
        selectMatchingRecipes();
        if (isVisible()) {
            updateTabs(isFiltering());
            updateCollections(false, isFiltering());
        }
    }

    public void recipeShown(final RecipeDisplayId recipe) {
        this.minecraft.player.removeRecipeHighlight(recipe);
    }

    public void fillGhostRecipe(final RecipeDisplay recipe) {
        this.ghostSlots.clear();
        ContextMap context = SlotDisplayContext.fromLevel((Level) Objects.requireNonNull(this.minecraft.level));
        fillGhostRecipe(this.ghostSlots, recipe, context);
    }

    protected void sendUpdateSettings() {
        if (this.minecraft.getConnection() != null) {
            RecipeBookType type = this.menu.getRecipeBookType();
            boolean open = this.book.getBookSettings().isOpen(type);
            boolean filtering = this.book.getBookSettings().isFiltering(type);
            this.minecraft.getConnection().send(new ServerboundRecipeBookChangeSettingsPacket(type, open, filtering));
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
    }

    @Override // net.minecraft.client.gui.narration.NarratableEntry
    public Collection<? extends NarratableEntry> getNarratables() {
        if (!isActive()) {
            return List.of();
        }
        return getActiveChildren().stream().flatMap(child -> {
            return child.getNarratables().stream();
        }).toList();
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeBookComponent$TabInfo.class */
    public static final class TabInfo extends Record implements Tab {
        private final ItemStack primaryIcon;
        private final Optional<ItemStack> secondaryIcon;
        private final ExtendedRecipeBookCategory category;
        private final Component name;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo.equals(java.lang.Object):boolean");
        }

        public TabInfo(ItemStack primaryIcon, Optional<ItemStack> secondaryIcon, ExtendedRecipeBookCategory category, Component name) {
            this.primaryIcon = primaryIcon;
            this.secondaryIcon = secondaryIcon;
            this.category = category;
            this.name = name;
        }

        public ItemStack primaryIcon() {
            return this.primaryIcon;
        }

        public Optional<ItemStack> secondaryIcon() {
            return this.secondaryIcon;
        }

        public ExtendedRecipeBookCategory category() {
            return this.category;
        }

        public Component name() {
            return this.name;
        }

        public TabInfo(final SearchRecipeBookCategory category) {
            this(new ItemStack(Items.COMPASS), Optional.empty(), category, Component.translatable("gui.recipebook.tab.all"));
        }

        public TabInfo(final Item icon, final RecipeBookCategory category) {
            this(new ItemStack(icon), Optional.empty(), category, categoryName(category));
        }

        public TabInfo(final Item primaryIcon, final Item secondaryIcon, final RecipeBookCategory category) {
            this(new ItemStack(primaryIcon), Optional.of(new ItemStack(secondaryIcon)), category, categoryName(category));
        }

        private static Component categoryName(final RecipeBookCategory category) {
            return Component.translatable(Util.makeDescriptionId("recipe_book_category", BuiltInRegistries.RECIPE_BOOK_CATEGORY.getKey(category)));
        }

        @Override // net.minecraft.client.gui.components.tabs.Tab
        public void visitChildren(final Consumer<AbstractWidget> childrenConsumer) {
        }

        @Override // net.minecraft.client.gui.components.tabs.Tab
        public void doLayout(final ScreenRectangle screenRectangle) {
        }

        @Override // net.minecraft.client.gui.components.tabs.Tab
        public Layout getLayout() {
            return null;
        }
    }
}
