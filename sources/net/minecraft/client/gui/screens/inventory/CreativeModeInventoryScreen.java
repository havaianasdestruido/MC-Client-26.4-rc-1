package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.HotbarManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ItemTabButton;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.inventory.Hotbar;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.scores.Scoreboard;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen.class */
public class CreativeModeInventoryScreen extends AbstractContainerScreen<ItemPickerMenu> {
    private static final int NUM_ROWS = 5;
    private static final int NUM_COLS = 9;
    private static final int SCROLL_MARGIN_ROWS = 2;
    private static final int TAB_WIDTH = 26;
    private static final int TAB_SPACING = 1;
    private static final int TAB_HEIGHT = 32;
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    private float scrollOffs;
    private boolean scrolling;
    private EditBox searchBox;
    private List<Slot> originalSlots;
    private Slot destroyItemSlot;
    private CreativeInventoryListener listener;
    private boolean ignoreTextInput;
    private boolean hasClickedOutside;
    private final Set<TagKey<Item>> visibleTags;
    private final boolean displayOperatorCreativeTab;
    private final EffectsInInventory effects;
    private TabNavigationBar tabBarTop;
    private TabNavigationBar tabBarBottom;
    private final TabManager tabManager;
    private final SlotWidget.TooltipProvider tooltipProvider;
    private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("container/creative_inventory/scroller");
    private static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/creative_inventory/scroller_disabled");
    private static final SimpleContainer CONTAINER = new SimpleContainer(45);
    private static final Component TITLE = Component.translatable("container.creative_inventory");
    private static final Component DESTROY_ITEM_SLOT_NAME = Component.translatable("inventory.binSlot");
    private static final Component TOP_TAB_BAR_NAME = Component.translatable("narration.tab_navigation.top");
    private static final Component BOTTOM_TAB_BAR_NAME = Component.translatable("narration.tab_navigation.bottom");
    private static CreativeModeTab selectedTab = CreativeModeTabs.getDefaultTab();

    public CreativeModeInventoryScreen(final LocalPlayer player, final FeatureFlagSet enabledFeatures, final boolean displayOperatorCreativeTab) {
        super(new ItemPickerMenu(player), player.getInventory(), TITLE, 195, 136);
        this.visibleTags = new HashSet();
        this.tabManager = new TabManager(abstractWidget -> {
        }, abstractWidget2 -> {
        }, tab -> {
            if (tab instanceof CreativeModeTabAdapter) {
                CreativeModeTabAdapter tabAdapter = (CreativeModeTabAdapter) tab;
                showTab(tabAdapter.tab());
            }
        }, tab2 -> {
            if (tab2 instanceof CreativeModeTabAdapter) {
                CreativeModeTabAdapter tabAdapter = (CreativeModeTabAdapter) tab2;
                if (tabAdapter.tab().getType() == CreativeModeTab.Type.INVENTORY) {
                    ((ItemPickerMenu) this.menu).slots.clear();
                    ((ItemPickerMenu) this.menu).slots.addAll(this.originalSlots);
                    this.originalSlots = null;
                }
            }
        });
        this.tooltipProvider = slot, item -> {
            boolean isCreativeSlot = slot instanceof CustomCreativeSlot;
            boolean isSingleCategoryTab = selectedTab.getType() == CreativeModeTab.Type.CATEGORY;
            boolean isSearchTab = selectedTab.getType() == CreativeModeTab.Type.SEARCH;
            TooltipFlag.Default originalTooltipStyle = this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
            TooltipFlag tooltipStyle = isCreativeSlot ? originalTooltipStyle.asCreative() : originalTooltipStyle;
            List<Component> originalLines = item.getTooltipLines(Item.TooltipContext.of(this.minecraft.level), this.minecraft.player, tooltipStyle);
            if (originalLines.isEmpty() || (isSingleCategoryTab && isCreativeSlot)) {
                return Tooltip.createForItem(originalLines, item);
            }
            List<Component> linesToDisplay = new ArrayList<>(originalLines);
            if (isSearchTab && isCreativeSlot) {
                this.visibleTags.forEach(tag -> {
                    if (item.is(tag)) {
                        linesToDisplay.add(1, Component.literal("#" + String.valueOf(tag.location())).withStyle(ChatFormatting.DARK_PURPLE));
                    }
                });
            }
            int i = 1;
            for (CreativeModeTab tab3 : CreativeModeTabs.tabs()) {
                if (tab3.getType() != CreativeModeTab.Type.SEARCH && tab3.contains(item)) {
                    int i2 = i;
                    i++;
                    linesToDisplay.add(i2, tab3.getDisplayName().copy().withStyle(ChatFormatting.BLUE));
                }
            }
            return Tooltip.createForItem(linesToDisplay, item);
        };
        player.containerMenu = this.menu;
        this.displayOperatorCreativeTab = displayOperatorCreativeTab;
        tryRebuildTabContents(player.connection.searchTrees(), enabledFeatures, hasPermissions(player), player.level().registryAccess());
        this.effects = new EffectsInInventory(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    public void init() {
        if (!this.minecraft.player.hasInfiniteMaterials()) {
            this.minecraft.gui.setScreen(new InventoryScreen(this.minecraft.player));
            return;
        }
        super.init();
        TabNavigationBar.Builder tabBarTopBuilder = TabNavigationBar.builder(this.tabManager, this.leftPos, (this.topPos - 32) + 4, this.imageWidth, 32, LinearLayout.Orientation.HORIZONTAL).spacing(1).name(TOP_TAB_BAR_NAME);
        TabNavigationBar.Builder tabBarBottomBuilder = TabNavigationBar.builder(this.tabManager, this.leftPos, (this.topPos + this.imageHeight) - 4, this.imageWidth, 32, LinearLayout.Orientation.HORIZONTAL).spacing(1).name(BOTTOM_TAB_BAR_NAME);
        for (CreativeModeTab tab : CreativeModeTabs.tabs()) {
            boolean isTop = tab.row() == CreativeModeTab.Row.TOP;
            int index = Math.clamp(tab.column(), 0, 6) + 1;
            String row = isTop ? "top" : PartNames.BOTTOM;
            WidgetSprites tabSprite = new WidgetSprites(Identifier.withDefaultNamespace("container/creative_inventory/tab_" + row + "_unselected_" + index), Identifier.withDefaultNamespace("container/creative_inventory/tab_" + row + "_selected_" + index));
            CreativeModeTabAdapter tabAdapter = new CreativeModeTabAdapter(tab);
            ItemTabButton tabButton = ItemTabButton.builder(this.tabManager, tabAdapter, tabSprite).size(26, 32).icon(tab.getIconItem()).iconYOffset(isTop ? 1 : -1).message(tab.getDisplayName()).build();
            TabNavigationBar.Builder tabBarBuilder = isTop ? tabBarTopBuilder : tabBarBottomBuilder;
            TabNavigationBar.Align align = tab.isAlignedRight() ? TabNavigationBar.Align.RIGHT_OR_BOTTOM : TabNavigationBar.Align.LEFT_OR_TOP;
            tabBarBuilder.addTabToGroup(align, tabButton, tabAdapter);
        }
        this.tabBarTop = (TabNavigationBar) addWidget(tabBarTopBuilder.build());
        this.tabBarBottom = (TabNavigationBar) addWidget(tabBarBottomBuilder.build());
        Objects.requireNonNull(this.font);
        this.searchBox = new EditBox(this.font, this.leftPos + 82, this.topPos + 6, 80, 9, Component.translatable("itemGroup.search"));
        this.searchBox.setMaxLength(50);
        this.searchBox.setBordered(false);
        this.searchBox.setVisible(false);
        this.searchBox.setTextColor(-1);
        this.searchBox.setInvertHighlightedTextColor(false);
        this.searchBox.setResponder(value -> {
            if (selectedTab.getType() == CreativeModeTab.Type.SEARCH) {
                refreshSearchResults();
            }
        });
        addRenderableWidget(this.searchBox);
        this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
        this.listener = new CreativeInventoryListener(this.minecraft);
        this.minecraft.player.inventoryMenu.addSlotListener(this.listener);
        if (!selectedTab.shouldDisplay()) {
            selectedTab = CreativeModeTabs.getDefaultTab();
        }
        selectTab(selectedTab);
    }

    private boolean hasPermissions(final Player player) {
        return player.canUseGameMasterBlocks() && this.displayOperatorCreativeTab;
    }

    private void tryRefreshInvalidatedTabs(final FeatureFlagSet enabledFeatures, final boolean hasPermissions, final HolderLookup.Provider holders) {
        ClientPacketListener connection = this.minecraft.getConnection();
        if (tryRebuildTabContents(connection != null ? connection.searchTrees() : null, enabledFeatures, hasPermissions, holders)) {
            for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
                Collection<ItemStack> displayList = tab.getDisplayItems();
                if (tab == selectedTab) {
                    if (tab.getType() == CreativeModeTab.Type.CATEGORY && displayList.isEmpty()) {
                        selectTab(CreativeModeTabs.getDefaultTab());
                    } else {
                        refreshCurrentTabContents(displayList);
                    }
                }
            }
        }
    }

    private boolean tryRebuildTabContents(final SessionSearchTrees searchTrees, final FeatureFlagSet enabledFeatures, final boolean hasPermissions, final HolderLookup.Provider holders) {
        if (!CreativeModeTabs.tryRebuildTabContents(enabledFeatures, hasPermissions, holders)) {
            return false;
        }
        if (searchTrees != null) {
            List<ItemStack> creativeSearchItems = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
            searchTrees.updateCreativeTooltips(holders, creativeSearchItems);
            searchTrees.updateCreativeTags(creativeSearchItems);
            return true;
        }
        return true;
    }

    private void refreshCurrentTabContents(final Collection<ItemStack> displayList) {
        int oldRowIndex = ((ItemPickerMenu) this.menu).getRowIndexForScroll(this.scrollOffs);
        ((ItemPickerMenu) this.menu).items.clear();
        if (selectedTab.getType() == CreativeModeTab.Type.SEARCH) {
            refreshSearchResults();
        } else {
            ((ItemPickerMenu) this.menu).items.addAll(displayList);
        }
        this.scrollOffs = ((ItemPickerMenu) this.menu).getScrollForRowIndex(oldRowIndex);
        ((ItemPickerMenu) this.menu).scrollTo(this.scrollOffs);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void containerTick() {
        super.containerTick();
        LocalPlayer player = this.minecraft.player;
        if (player != null) {
            tryRefreshInvalidatedTabs(player.connection.enabledFeatures(), hasPermissions(player), player.level().registryAccess());
            if (!player.hasInfiniteMaterials()) {
                this.minecraft.gui.setScreen(new InventoryScreen(player));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void slotClicked(final SlotWidget slotWidget, final int slotId, final int buttonNum, ContainerInput containerInput) {
        if (isCreativeSlot(slotWidget) && !this.minecraft.getLastInputType().isKeyboard()) {
            this.searchBox.moveCursorToEnd(false);
            this.searchBox.setHighlightPos(0);
        }
        Slot slot = slotWidget != null ? slotWidget.slot() : null;
        boolean quickKey = containerInput == ContainerInput.QUICK_MOVE;
        if (quickKey) {
            updateLastQuickMoved(slot);
        }
        ContainerInput containerInput2 = (slotId == -999 && containerInput == ContainerInput.PICKUP) ? ContainerInput.THROW : containerInput;
        if (containerInput2 == ContainerInput.THROW && !this.minecraft.player.canDropItems()) {
            return;
        }
        if (slotWidget != null) {
            slotWidget.clickSlot(containerInput2);
        }
        if (slot != null || selectedTab.getType() == CreativeModeTab.Type.INVENTORY || containerInput2 == ContainerInput.QUICK_CRAFT) {
            if (slot != null && !slot.mayPickup(this.minecraft.player)) {
                return;
            }
            if (slot == this.destroyItemSlot && quickKey) {
                for (int i = 0; i < this.minecraft.player.inventoryMenu.getItems().size(); i++) {
                    this.minecraft.player.inventoryMenu.getSlot(i).set(ItemStack.EMPTY);
                    this.minecraft.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, i);
                }
            } else if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY) {
                if (slot == this.destroyItemSlot) {
                    ((ItemPickerMenu) this.menu).setCarried(ItemStack.EMPTY);
                } else if (containerInput2 == ContainerInput.THROW && slot != null && slot.hasItem()) {
                    ItemStack toDrop = slot.remove(buttonNum == 0 ? 1 : slot.getItem().getMaxStackSize());
                    ItemStack afterDrop = slot.getItem();
                    this.minecraft.player.drop(toDrop, true, Prediction.PREDICTED);
                    this.minecraft.gameMode.handleCreativeModeItemDrop(toDrop);
                    this.minecraft.gameMode.handleCreativeModeItemAdd(afterDrop, ((SlotWrapper) slot).target.index);
                } else if (containerInput2 == ContainerInput.THROW && slotId == -999 && !((ItemPickerMenu) this.menu).getCarried().isEmpty()) {
                    this.minecraft.player.drop(((ItemPickerMenu) this.menu).getCarried(), true, Prediction.PREDICTED);
                    this.minecraft.gameMode.handleCreativeModeItemDrop(((ItemPickerMenu) this.menu).getCarried());
                    ((ItemPickerMenu) this.menu).setCarried(ItemStack.EMPTY);
                } else {
                    this.minecraft.player.inventoryMenu.clicked(slot == null ? slotId : ((SlotWrapper) slot).target.index, buttonNum, containerInput2, this.minecraft.player);
                    this.minecraft.player.inventoryMenu.broadcastChanges();
                }
            } else if (containerInput2 == ContainerInput.QUICK_CRAFT || slot == null || slot.container != CONTAINER) {
                if (this.menu != 0) {
                    ItemStack oldItemStack = slot == null ? ItemStack.EMPTY : ((ItemPickerMenu) this.menu).getSlot(slot.index).getItem();
                    ((ItemPickerMenu) this.menu).clicked(slot == null ? slotId : slot.index, buttonNum, containerInput2, this.minecraft.player);
                    if (AbstractContainerMenu.getQuickcraftHeader(buttonNum) == 2) {
                        this.minecraft.player.inventoryMenu.broadcastChanges();
                    } else if (slot != null && Inventory.isHotbarSlot(slot.getContainerSlot()) && selectedTab.getType() != CreativeModeTab.Type.INVENTORY) {
                        if (containerInput2 == ContainerInput.THROW && !oldItemStack.isEmpty() && !((ItemPickerMenu) this.menu).getCarried().isEmpty()) {
                            int numToDrop = buttonNum == 0 ? 1 : oldItemStack.getCount();
                            ItemStack toDrop2 = oldItemStack.copyWithCount(numToDrop);
                            oldItemStack.shrink(numToDrop);
                            this.minecraft.player.drop(toDrop2, true, Prediction.PREDICTED);
                            this.minecraft.gameMode.handleCreativeModeItemDrop(toDrop2);
                        }
                        this.minecraft.player.inventoryMenu.broadcastChanges();
                    }
                }
            } else {
                ItemStack carried = ((ItemPickerMenu) this.menu).getCarried();
                ItemStack clicked = slot.getItem();
                if (containerInput2 == ContainerInput.SWAP) {
                    if (!clicked.isEmpty()) {
                        this.minecraft.player.getInventory().setItem(buttonNum, clicked.copyWithCount(clicked.getMaxStackSize()));
                        this.minecraft.player.inventoryMenu.broadcastChanges();
                    }
                } else if (containerInput2 == ContainerInput.CLONE) {
                    if (((ItemPickerMenu) this.menu).getCarried().isEmpty() && slot.hasItem()) {
                        ItemStack item = slot.getItem();
                        ((ItemPickerMenu) this.menu).setCarried(item.copyWithCount(item.getMaxStackSize()));
                    }
                } else if (containerInput2 == ContainerInput.THROW) {
                    if (!clicked.isEmpty()) {
                        ItemStack toDrop3 = clicked.copyWithCount(buttonNum == 0 ? 1 : clicked.getMaxStackSize());
                        this.minecraft.player.drop(toDrop3, true, Prediction.PREDICTED);
                        this.minecraft.gameMode.handleCreativeModeItemDrop(toDrop3);
                    }
                } else if (!carried.isEmpty() && !clicked.isEmpty() && ItemStack.isSameItemSameComponents(carried, clicked)) {
                    if (buttonNum == 0) {
                        if (quickKey) {
                            carried.setCount(carried.getMaxStackSize());
                            return;
                        } else if (carried.getCount() < carried.getMaxStackSize()) {
                            carried.grow(1);
                            return;
                        } else {
                            return;
                        }
                    }
                    carried.shrink(1);
                } else if (clicked.isEmpty() || !carried.isEmpty()) {
                    if (buttonNum == 0) {
                        ((ItemPickerMenu) this.menu).setCarried(ItemStack.EMPTY);
                    } else if (!((ItemPickerMenu) this.menu).getCarried().isEmpty()) {
                        ((ItemPickerMenu) this.menu).getCarried().shrink(1);
                    }
                } else {
                    int count = quickKey ? clicked.getMaxStackSize() : clicked.getCount();
                    ((ItemPickerMenu) this.menu).setCarried(clicked.copyWithCount(count));
                }
            }
        } else if (!((ItemPickerMenu) this.menu).getCarried().isEmpty() && this.hasClickedOutside && this.minecraft.player.canDropItems()) {
            if (buttonNum == 0) {
                this.minecraft.player.drop(((ItemPickerMenu) this.menu).getCarried(), true, Prediction.PREDICTED);
                this.minecraft.gameMode.handleCreativeModeItemDrop(((ItemPickerMenu) this.menu).getCarried());
                ((ItemPickerMenu) this.menu).setCarried(ItemStack.EMPTY);
            }
            if (buttonNum == 1) {
                ItemStack removedItem = ((ItemPickerMenu) this.menu).getCarried().split(1);
                this.minecraft.player.drop(removedItem, true, Prediction.PREDICTED);
                this.minecraft.gameMode.handleCreativeModeItemDrop(removedItem);
            }
        }
    }

    private boolean isCreativeSlot(final SlotWidget slotWidget) {
        return slotWidget != null && slotWidget.slot().container == CONTAINER;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void resize(final int width, final int height) {
        int oldRowIndex = ((ItemPickerMenu) this.menu).getRowIndexForScroll(this.scrollOffs);
        String oldEdit = this.searchBox.getValue();
        init(width, height);
        if (!oldEdit.isEmpty()) {
            this.searchBox.setValue(oldEdit);
        }
        this.scrollOffs = ((ItemPickerMenu) this.menu).getScrollForRowIndex(oldRowIndex);
        ((ItemPickerMenu) this.menu).scrollTo(this.scrollOffs);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    public void removed() {
        super.removed();
        if (this.minecraft.player != null && this.minecraft.player.getInventory() != null) {
            this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
        }
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean charTyped(final CharacterEvent event) {
        if (this.ignoreTextInput || selectedTab.getType() != CreativeModeTab.Type.SEARCH) {
            return false;
        }
        return super.charTyped(event);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean preeditUpdated(final PreeditEvent event) {
        if (this.ignoreTextInput || selectedTab.getType() != CreativeModeTab.Type.SEARCH) {
            return false;
        }
        return super.preeditUpdated(event);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        this.ignoreTextInput = false;
        if (tryScrollGrid(event)) {
            return true;
        }
        if (selectedTab.getType() != CreativeModeTab.Type.SEARCH) {
            if (this.minecraft.options.keyChat.matches(event)) {
                this.ignoreTextInput = true;
                selectTab(CreativeModeTabs.searchTab());
                setFocused(this.searchBox);
                return true;
            }
            return super.keyPressed(event);
        }
        SlotWidget hoveredSlotWidget = getHoveredSlot();
        boolean doQuickSwap = !isCreativeSlot(hoveredSlotWidget) || hoveredSlotWidget.slot().hasItem();
        boolean pressingNumber = InputConstants.getKey(event).getNumericKeyValue().isPresent();
        if (doQuickSwap && pressingNumber && checkHotbarKeyPressed(event)) {
            this.ignoreTextInput = true;
            return true;
        }
        return super.keyPressed(event);
    }

    private boolean tryScrollGrid(final KeyEvent event) {
        SlotWidget focusedSlotWidget = getFocusedSlotWidget();
        if (!canScroll() || focusedSlotWidget == null) {
            return false;
        }
        Slot slot = focusedSlotWidget.slot();
        if (!(slot instanceof CustomCreativeSlot)) {
            return false;
        }
        CustomCreativeSlot creativeSlot = (CustomCreativeSlot) slot;
        int row = creativeSlot.row();
        float oldScrollOffs = this.scrollOffs;
        if (event.isDown() && row >= 3) {
            this.scrollOffs = ((ItemPickerMenu) this.menu).subtractInputFromScroll(this.scrollOffs, -1.0d);
            ((ItemPickerMenu) this.menu).scrollTo(this.scrollOffs);
        }
        if (event.isUp() && row < 2) {
            this.scrollOffs = ((ItemPickerMenu) this.menu).subtractInputFromScroll(this.scrollOffs, 1.0d);
            ((ItemPickerMenu) this.menu).scrollTo(this.scrollOffs);
        }
        return oldScrollOffs != this.scrollOffs;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyReleased(final KeyEvent event) {
        this.ignoreTextInput = false;
        return super.keyReleased(event);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInputCaptured() {
        return super.isInputCaptured() || this.searchBox.capturesInput();
    }

    private void refreshSearchResults() {
        SearchTree<ItemStack> tree;
        ((ItemPickerMenu) this.menu).items.clear();
        this.visibleTags.clear();
        String searchTerm = this.searchBox.getValue().toLowerCase(Locale.ROOT);
        if (searchTerm.isEmpty()) {
            ((ItemPickerMenu) this.menu).items.addAll(selectedTab.getDisplayItems());
        } else {
            ClientPacketListener connection = this.minecraft.getConnection();
            if (connection != null) {
                SessionSearchTrees searchTrees = connection.searchTrees();
                if (searchTerm.startsWith(Scoreboard.HIDDEN_SCORE_PREFIX)) {
                    searchTerm = searchTerm.substring(1);
                    tree = searchTrees.creativeTagSearch();
                    updateVisibleTags(searchTerm);
                } else {
                    tree = searchTrees.creativeNameSearch();
                }
                ((ItemPickerMenu) this.menu).items.addAll(tree.search(searchTerm));
            }
        }
        this.scrollOffs = 0.0f;
        ((ItemPickerMenu) this.menu).scrollTo(0.0f);
    }

    private void updateVisibleTags(final String searchTerm) {
        Predicate<Identifier> matcher;
        int colonIndex = searchTerm.indexOf(58);
        if (colonIndex == -1) {
            matcher = id -> {
                return id.getPath().contains(searchTerm);
            };
        } else {
            String nsMatcher = searchTerm.substring(0, colonIndex).trim();
            String pathMatcher = searchTerm.substring(colonIndex + 1).trim();
            matcher = id2 -> {
                return id2.getNamespace().contains(nsMatcher) && id2.getPath().contains(pathMatcher);
            };
        }
        Predicate<Identifier> predicate = matcher;
        Stream filter = BuiltInRegistries.ITEM.getTags().map((v0) -> {
            return v0.key();
        }).filter(tag -> {
            return predicate.test(tag.location());
        });
        Set<TagKey<Item>> set = this.visibleTags;
        Objects.requireNonNull(set);
        filter.forEach((v1) -> {
            r1.add(v1);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void extractLabels(final GuiGraphicsExtractor graphics) {
        if (selectedTab.showTitle()) {
            graphics.text(this.font, selectedTab.getDisplayName(), 8, 6, CommonColors.DARK_GRAY, false);
        }
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.isLeftMouse() && selectedTab.getType() != CreativeModeTab.Type.INVENTORY && insideScrollbar(event.x(), event.y())) {
            this.scrolling = canScroll();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (event.isLeftMouse()) {
            this.scrolling = false;
            if (!hasClickedOutside(event.x(), event.y()) && this.searchBox.isVisible()) {
                setFocused(this.searchBox);
            }
        }
        return super.mouseReleased(event);
    }

    private boolean canScroll() {
        return selectedTab.canScroll() && ((ItemPickerMenu) this.menu).canScroll();
    }

    private void showTab(final CreativeModeTab tab) {
        int x;
        int i;
        selectedTab = tab;
        this.quickCraftSlots.clear();
        ((ItemPickerMenu) this.menu).items.clear();
        if (selectedTab.getType() == CreativeModeTab.Type.HOTBAR) {
            HotbarManager manager = this.minecraft.getHotbarManager();
            for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
                Hotbar hotbar = manager.get(hotbarIndex);
                if (hotbar.isEmpty()) {
                    for (int i2 = 0; i2 < 9; i2++) {
                        if (i2 == hotbarIndex) {
                            ItemStack placeholder = new ItemStack(Items.PAPER);
                            placeholder.set(DataComponents.CREATIVE_SLOT_LOCK, Unit.INSTANCE);
                            Component translatedKeyMessage = this.minecraft.options.keyHotbarSlots[hotbarIndex].getTranslatedKeyMessage();
                            Component activatorKeyMessage = this.minecraft.options.keySaveHotbarActivator.getTranslatedKeyMessage();
                            placeholder.set(DataComponents.ITEM_NAME, Component.translatable("inventory.hotbarInfo", activatorKeyMessage, translatedKeyMessage));
                            ((ItemPickerMenu) this.menu).items.add(placeholder);
                        } else {
                            ((ItemPickerMenu) this.menu).items.add(ItemStack.EMPTY);
                        }
                    }
                } else {
                    ((ItemPickerMenu) this.menu).items.addAll(hotbar.load(this.minecraft.level.registryAccess()));
                }
            }
        } else if (selectedTab.getType() == CreativeModeTab.Type.CATEGORY) {
            ((ItemPickerMenu) this.menu).items.addAll(selectedTab.getDisplayItems());
        }
        if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY) {
            AbstractContainerMenu invMenu = this.minecraft.player.inventoryMenu;
            if (this.originalSlots == null) {
                this.originalSlots = ImmutableList.copyOf(((ItemPickerMenu) this.menu).slots);
            }
            ((ItemPickerMenu) this.menu).slots.clear();
            for (int i3 = 5; i3 < invMenu.slots.size(); i3++) {
                if (i3 < 9) {
                    int pos = i3 - 5;
                    int col = pos / 2;
                    int row = pos % 2;
                    x = 54 + (col * 54);
                    i = 6 + (row * 27);
                } else if (i3 == 45) {
                    x = 35;
                    i = 20;
                } else {
                    int pos2 = i3 - 9;
                    int col2 = pos2 % 9;
                    int row2 = pos2 / 9;
                    x = 9 + (col2 * 18);
                    if (i3 >= 36) {
                        i = InputConstants.KEY_F21;
                    } else {
                        i = 54 + (row2 * 18);
                    }
                }
                int y = i;
                Slot slot = new SlotWrapper(invMenu.slots.get(i3), i3, x, y);
                ((ItemPickerMenu) this.menu).slots.add(slot);
            }
            this.destroyItemSlot = new Slot(CONTAINER, 0, 173, InputConstants.KEY_F21, Slot.Section.DESTROY_ITEM);
            ((ItemPickerMenu) this.menu).slots.add(this.destroyItemSlot);
        }
        if (selectedTab.getType() == CreativeModeTab.Type.SEARCH) {
            this.searchBox.setVisible(true);
            this.searchBox.setValue(LocalTime.ROOT_LOCALE);
        } else {
            this.searchBox.setVisible(false);
            this.searchBox.setValue(LocalTime.ROOT_LOCALE);
        }
        updateSlotWidgets();
        this.scrollOffs = 0.0f;
        ((ItemPickerMenu) this.menu).scrollTo(0.0f);
    }

    private void selectTab(final CreativeModeTab tab) {
        for (int index = 0; index < this.tabBarTop.getTabs().size(); index++) {
            Tab tab2 = this.tabBarTop.getTabs().get(index);
            if (tab2 instanceof CreativeModeTabAdapter) {
                CreativeModeTabAdapter tabAdapter = (CreativeModeTabAdapter) tab2;
                if (tabAdapter.tab().equals(tab)) {
                    this.tabBarTop.selectTab(index, false);
                    return;
                }
            }
        }
        for (int index2 = 0; index2 < this.tabBarBottom.getTabs().size(); index2++) {
            Tab tab3 = this.tabBarBottom.getTabs().get(index2);
            if (tab3 instanceof CreativeModeTabAdapter) {
                CreativeModeTabAdapter tabAdapter2 = (CreativeModeTabAdapter) tab3;
                if (tabAdapter2.tab().equals(tab)) {
                    this.tabBarBottom.selectTab(index2, false);
                    return;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        Iterator<Slot> it = ((ItemPickerMenu) this.menu).slots.iterator();
        while (it.hasNext()) {
            Slot slot = it.next();
            if (slot == this.destroyItemSlot) {
                widgets.add(new DestroyItemSlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos));
            } else if (slot instanceof CustomCreativeSlot) {
                widgets.add(new CreativeItemSlotWidget(this, slot));
            } else {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, this.tooltipProvider));
            }
        }
        setSlotWidgets(widgets);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (selectedTab.getType() == CreativeModeTab.Type.SEARCH) {
            setInitialFocus(this.searchBox);
        } else {
            super.setInitialFocus();
        }
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        if (super.mouseScrolled(x, y, scrollX, scrollY)) {
            return true;
        }
        if (!canScroll()) {
            return false;
        }
        this.scrollOffs = ((ItemPickerMenu) this.menu).subtractInputFromScroll(this.scrollOffs, scrollY);
        ((ItemPickerMenu) this.menu).scrollTo(this.scrollOffs);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public boolean hasClickedOutside(final double mx, final double my) {
        this.hasClickedOutside = (!super.hasClickedOutside(mx, my) || this.tabBarTop.isMouseOver(mx, my) || this.tabBarBottom.isMouseOver(mx, my)) ? false : true;
        return this.hasClickedOutside;
    }

    protected boolean insideScrollbar(final double xm, final double ym) {
        int xo = this.leftPos;
        int yo = this.topPos;
        int xscr = xo + 175;
        int yscr = yo + 18;
        int xscr2 = xscr + 14;
        int yscr2 = yscr + InputConstants.KEY_F21;
        return xm >= ((double) xscr) && ym >= ((double) yscr) && xm < ((double) xscr2) && ym < ((double) yscr2) && selectedTab.canScroll();
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        if (this.scrolling) {
            int yscr = this.topPos + 18;
            int yscr2 = yscr + InputConstants.KEY_F21;
            this.scrollOffs = ((((float) event.y()) - yscr) - 7.5f) / ((yscr2 - yscr) - 15.0f);
            this.scrollOffs = Math.clamp(this.scrollOffs, 0.0f, 1.0f);
            ((ItemPickerMenu) this.menu).scrollTo(this.scrollOffs);
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        this.effects.extractRenderState(graphics);
        super.extractRenderState(graphics);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean showsActiveEffects() {
        return this.effects.canSeeEffects();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        extractUnselectedTabButtons(graphics);
        graphics.blit(GuiPipeline.TEXTURED, selectedTab.getBackgroundTexture(), this.leftPos, this.topPos, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);
        if (insideScrollbar(graphics.mouseX(), graphics.mouseY())) {
            if (canScroll()) {
                graphics.requestCursor(this.scrolling ? CursorTypes.RESIZE_NS : CursorTypes.POINTING_HAND);
            } else {
                graphics.requestCursor(CursorTypes.NOT_ALLOWED);
            }
        }
        int xscr = this.leftPos + 175;
        int yscr = this.topPos + 18;
        int yscr2 = yscr + InputConstants.KEY_F21;
        if (selectedTab.canScroll()) {
            Identifier sprite = canScroll() ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, xscr, yscr + ((int) (((yscr2 - yscr) - 17) * this.scrollOffs)), 12, 15);
        }
        TabButton selectedTabButton = (selectedTab.row() == CreativeModeTab.Row.TOP ? this.tabBarTop : this.tabBarBottom).currentTabButton();
        if (selectedTabButton != null) {
            selectedTabButton.extractRenderState(graphics);
        }
        if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY) {
            EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, this.leftPos + 73, this.topPos + 6, this.leftPos + 105, this.topPos + 49, 20.0f, 0.0625f, this.minecraft.player);
        }
    }

    private void extractUnselectedTabButtons(final GuiGraphicsExtractor graphics) {
        for (TabNavigationBar tabBar : List.of(this.tabBarTop, this.tabBarBottom)) {
            for (GuiEventListener child : tabBar.children()) {
                if (child instanceof TabButton) {
                    TabButton tabButton = (TabButton) child;
                    if (!tabButton.isSelected()) {
                        tabButton.extractRenderState(graphics);
                    }
                }
            }
        }
    }

    public boolean isInventoryOpen() {
        return selectedTab.getType() == CreativeModeTab.Type.INVENTORY;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper.class */
    public static class SlotWrapper extends Slot {
        private final Slot target;

        public SlotWrapper(final Slot target, final int index, final int x, final int y) {
            super(target.container, index, x, y, target.getSection());
            this.target = target;
        }

        @Override // net.minecraft.world.inventory.Slot
        public void onTake(final Player player, final ItemStack carried) {
            this.target.onTake(player, carried);
        }

        @Override // net.minecraft.world.inventory.Slot
        public boolean mayPlace(final ItemStack itemStack) {
            return this.target.mayPlace(itemStack);
        }

        @Override // net.minecraft.world.inventory.Slot
        public ItemStack getItem() {
            return this.target.getItem();
        }

        @Override // net.minecraft.world.inventory.Slot
        public boolean hasItem() {
            return this.target.hasItem();
        }

        @Override // net.minecraft.world.inventory.Slot
        public void setByPlayer(final ItemStack itemStack, final ItemStack previous) {
            this.target.setByPlayer(itemStack, previous);
        }

        @Override // net.minecraft.world.inventory.Slot
        public void set(final ItemStack itemStack) {
            this.target.set(itemStack);
        }

        @Override // net.minecraft.world.inventory.Slot
        public void setChanged() {
            this.target.setChanged();
        }

        @Override // net.minecraft.world.inventory.Slot
        public int getMaxStackSize() {
            return this.target.getMaxStackSize();
        }

        @Override // net.minecraft.world.inventory.Slot
        public int getMaxStackSize(final ItemStack itemStack) {
            return this.target.getMaxStackSize(itemStack);
        }

        @Override // net.minecraft.world.inventory.Slot
        public Identifier getNoItemIcon() {
            return this.target.getNoItemIcon();
        }

        @Override // net.minecraft.world.inventory.Slot
        public Component getNarrationName() {
            return this.target.getNarrationName();
        }

        @Override // net.minecraft.world.inventory.Slot
        public ItemStack remove(final int amount) {
            return this.target.remove(amount);
        }

        @Override // net.minecraft.world.inventory.Slot
        public boolean isActive() {
            return this.target.isActive();
        }

        @Override // net.minecraft.world.inventory.Slot
        public boolean mayPickup(final Player player) {
            return this.target.mayPickup(player);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$CustomCreativeSlot.class */
    public static class CustomCreativeSlot extends Slot {
        public CustomCreativeSlot(final Container container, final int slot, final int x, final int y) {
            super(container, slot, x, y, Slot.Section.CONTAINER);
        }

        public int row() {
            return getContainerSlot() / 9;
        }

        @Override // net.minecraft.world.inventory.Slot
        public boolean mayPickup(final Player player) {
            ItemStack item = getItem();
            if (!super.mayPickup(player) || item.isEmpty()) {
                return item.isEmpty();
            }
            return item.isItemEnabled(player.level().enabledFeatures()) && !item.has(DataComponents.CREATIVE_SLOT_LOCK);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$CreativeItemSlotWidget.class */
    public class CreativeItemSlotWidget extends SlotWidget {
        private static final GroupNarration GRID_NARRATION = GroupNarration.grid(9, "narration.group_navigation.usage.slot");
        final /* synthetic */ CreativeModeInventoryScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CreativeItemSlotWidget(final CreativeModeInventoryScreen this$0, final Slot slot) {
            super(slot, this$0.minecraft, this$0.imageWidth, this$0.leftPos, this$0.topPos, this$0.tooltipProvider);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.components.inventory.SlotWidget
        protected Component createNarrationTitle(final Component groupName, final Component location) {
            Component contents = createNarrationContents();
            Component tabName = CreativeModeInventoryScreen.selectedTab.getDisplayName();
            int index = (((ItemPickerMenu) this.this$0.menu).getRowIndexForScroll(this.this$0.scrollOffs) * 9) + slot().getContainerSlot();
            int count = Math.max(((ItemPickerMenu) this.this$0.menu).items.size(), 45);
            Component position = GRID_NARRATION.position(index, count);
            if (position == null) {
                return Component.translatable("narration.creative_item", contents, tabName);
            }
            return Component.translatable("narration.creative_item.located", contents, tabName, position);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.inventory.SlotWidget
        public Component createNarrationUsage() {
            ItemStack carried = ((ItemPickerMenu) this.this$0.menu).getCarried();
            if (carried.isEmpty()) {
                return super.createNarrationUsage();
            }
            String usageKey = "narration.slot.usage." + (isFocused() ? "focused." : "hovered.");
            if (ItemStack.isSameItemSameComponents(carried, slot().getItem())) {
                if (carried.getCount() < carried.getMaxStackSize()) {
                    return Component.translatable(usageKey + "pick_up");
                }
                return null;
            }
            return Component.translatable(usageKey + "destroy", getItemNarration(carried));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$DestroyItemSlotWidget.class */
    public static class DestroyItemSlotWidget extends SlotWidget {
        private static final Tooltip TOOLTIP = Tooltip.create(CreativeModeInventoryScreen.DESTROY_ITEM_SLOT_NAME);

        public DestroyItemSlotWidget(final Slot slot, final Minecraft minecraft, final int containerWidth, final int leftPos, final int topPos) {
            super(slot, minecraft, containerWidth, leftPos, topPos, SlotWidget.defaultTooltipWithCustomEmpty(minecraft, TOOLTIP));
        }

        @Override // net.minecraft.client.gui.components.inventory.SlotWidget
        protected Component createNarrationTitle(final Component groupName, final Component location) {
            return CreativeModeInventoryScreen.DESTROY_ITEM_SLOT_NAME;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.inventory.SlotWidget
        public Component createNarrationUsage() {
            ItemStack carried = this.minecraft.player.containerMenu.getCarried();
            if (carried.isEmpty()) {
                return null;
            }
            return Component.translatable("narration.slot.usage." + (isFocused() ? "focused." : "hovered.") + "destroy", getItemNarration(carried));
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.inventory.SlotWidget, net.minecraft.client.gui.components.AbstractWidget
        public void updateTooltipNarration(final NarrationElementOutput output) {
        }
    }

    public static void handleHotbarLoadOrSave(final Minecraft minecraft, final int index, final boolean isLoadPressed, final boolean isSavePressed) {
        LocalPlayer player = minecraft.player;
        HolderGetter.Provider registries = player.level().registryAccess();
        HotbarManager manager = minecraft.getHotbarManager();
        Hotbar hotbar = manager.get(index);
        if (isLoadPressed) {
            List<ItemStack> originalItems = hotbar.load(registries);
            for (int i = 0; i < Inventory.getSelectionSize(); i++) {
                ItemStack itemStack = originalItems.get(i);
                player.getInventory().setItem(i, itemStack);
                minecraft.gameMode.handleCreativeModeItemAdd(itemStack, 36 + i);
            }
            player.inventoryMenu.broadcastChanges();
        } else if (isSavePressed) {
            hotbar.storeFrom(player.getInventory(), registries);
            Component translatedKeyMessage = minecraft.options.keyHotbarSlots[index].getTranslatedKeyMessage();
            Component activatorKeyMessage = minecraft.options.keyLoadHotbarActivator.getTranslatedKeyMessage();
            Component message = Component.translatable("inventory.hotbarSaved", activatorKeyMessage, translatedKeyMessage);
            minecraft.gui.hud.setOverlayMessage(message, false);
            minecraft.getNarrator().saySystemNow(message);
            manager.save();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu.class */
    public static class ItemPickerMenu extends AbstractContainerMenu {
        public final NonNullList<ItemStack> items;
        private final AbstractContainerMenu inventoryMenu;

        public ItemPickerMenu(final Player player) {
            super(null, 0);
            this.items = NonNullList.create();
            this.inventoryMenu = player.inventoryMenu;
            Inventory inventory = player.getInventory();
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 9; x++) {
                    addSlot(new CustomCreativeSlot(CreativeModeInventoryScreen.CONTAINER, (y * 9) + x, 9 + (x * 18), 18 + (y * 18)));
                }
            }
            addInventoryHotbarSlots(inventory, 9, InputConstants.KEY_F21);
            scrollTo(0.0f);
        }

        @Override // net.minecraft.world.inventory.AbstractContainerMenu
        public boolean stillValid(final Player player) {
            return true;
        }

        protected int calculateRowCount() {
            return Mth.positiveCeilDiv(this.items.size(), 9) - 5;
        }

        protected int getRowIndexForScroll(final float scrollOffs) {
            return Math.max((int) ((scrollOffs * calculateRowCount()) + 0.5d), 0);
        }

        protected float getScrollForRowIndex(final int rowIndex) {
            return Math.clamp(rowIndex / calculateRowCount(), 0.0f, 1.0f);
        }

        protected float subtractInputFromScroll(final float scrollOffs, final double input) {
            return Math.clamp(scrollOffs - ((float) (input / calculateRowCount())), 0.0f, 1.0f);
        }

        public void scrollTo(final float scrollOffs) {
            int rowToScrollTo = getRowIndexForScroll(scrollOffs);
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 9; x++) {
                    int slot = x + ((y + rowToScrollTo) * 9);
                    if (slot >= 0 && slot < this.items.size()) {
                        CreativeModeInventoryScreen.CONTAINER.setItem(x + (y * 9), this.items.get(slot));
                    } else {
                        CreativeModeInventoryScreen.CONTAINER.setItem(x + (y * 9), ItemStack.EMPTY);
                    }
                }
            }
        }

        public boolean canScroll() {
            return this.items.size() > 45;
        }

        @Override // net.minecraft.world.inventory.AbstractContainerMenu
        public ItemStack quickMoveStack(final Player player, final int slotIndex) {
            Slot slot;
            if (slotIndex >= this.slots.size() - 9 && slotIndex < this.slots.size() && (slot = this.slots.get(slotIndex)) != null && slot.hasItem()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            return ItemStack.EMPTY;
        }

        @Override // net.minecraft.world.inventory.AbstractContainerMenu
        public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
            return target.container != CreativeModeInventoryScreen.CONTAINER;
        }

        @Override // net.minecraft.world.inventory.AbstractContainerMenu
        public boolean canDragTo(final Slot slot) {
            return slot.container != CreativeModeInventoryScreen.CONTAINER;
        }

        @Override // net.minecraft.world.inventory.AbstractContainerMenu
        public ItemStack getCarried() {
            return this.inventoryMenu.getCarried();
        }

        @Override // net.minecraft.world.inventory.AbstractContainerMenu
        public void setCarried(final ItemStack carried) {
            this.inventoryMenu.setCarried(carried);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$CreativeModeTabAdapter.class */
    public static class CreativeModeTabAdapter implements Tab {
        private final CreativeModeTab tab;

        private CreativeModeTabAdapter(final CreativeModeTab tab) {
            this.tab = tab;
        }

        public CreativeModeTab tab() {
            return this.tab;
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
