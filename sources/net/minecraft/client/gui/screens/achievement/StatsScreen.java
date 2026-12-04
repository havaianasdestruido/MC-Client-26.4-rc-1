package net.minecraft.client.gui.screens.achievement;

import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ItemDisplayWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.LoadingTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen.class */
public class StatsScreen extends Screen {
    private static final Component TITLE = Component.translatable("gui.stats");
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final Identifier HEADER_SPRITE = Identifier.withDefaultNamespace("statistics/header");
    private static final Identifier SORT_UP_SPRITE = Identifier.withDefaultNamespace("statistics/sort_up");
    private static final Identifier SORT_DOWN_SPRITE = Identifier.withDefaultNamespace("statistics/sort_down");
    private static final Component PENDING_TEXT = Component.translatable("multiplayer.downloadingStats");
    private static final Component NO_VALUE_DISPLAY = Component.translatable("stats.none");
    private static final Component GENERAL_BUTTON = Component.translatable("stat.generalButton");
    private static final Component ITEMS_BUTTON = Component.translatable("stat.itemsButton");
    private static final Component MOBS_BUTTON = Component.translatable("stat.mobsButton");
    protected final Screen lastScreen;
    private static final int LIST_WIDTH = 280;
    private final HeaderAndFooterLayout layout;
    private final TabManager tabManager;
    private MenuTabBar tabNavigationBar;
    private final StatsCounter stats;
    private boolean isLoading;

    public StatsScreen(final Screen lastScreen, final StatsCounter stats) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.tabManager = new TabManager(x$0 -> {
            this.addRenderableWidget(x$0);
        }, x$02 -> {
            this.removeWidget(x$02);
        });
        this.isLoading = true;
        this.lastScreen = lastScreen;
        this.stats = stats;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v11, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        Component loadingTitle = PENDING_TEXT;
        this.tabNavigationBar = MenuTabBar.builder(this.tabManager, this.width).addTab(GENERAL_BUTTON, new LoadingTab(getFont(), loadingTitle)).addTab(ITEMS_BUTTON, new LoadingTab(getFont(), loadingTitle)).addTab(MOBS_BUTTON, new LoadingTab(getFont(), loadingTitle)).build();
        addRenderableWidget(this.tabNavigationBar);
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> {
            onClose();
        }).width(200).build());
        this.tabNavigationBar.setTabActiveState(0, true);
        this.tabNavigationBar.setTabActiveState(1, false);
        this.tabNavigationBar.setTabActiveState(2, false);
        this.layout.visitWidgets(button2 -> {
            button2.setTabOrderGroup(1);
            addRenderableWidget(button2);
        });
        this.tabNavigationBar.selectTab(0, false);
        repositionElements();
        this.minecraft.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
    }

    public void onStatsUpdated() {
        if (this.isLoading) {
            if (this.tabNavigationBar != null) {
                removeWidget(this.tabNavigationBar);
            }
            this.tabNavigationBar = MenuTabBar.builder(this.tabManager, this.width).addTab(GENERAL_BUTTON, new StatisticsTab(this, new GeneralStatisticsList(this, this.minecraft))).addTab(ITEMS_BUTTON, new StatisticsTab(this, new ItemStatisticsList(this, this.minecraft))).addTab(MOBS_BUTTON, new StatisticsTab(this, new MobsStatisticsList(this, this.minecraft))).build();
            setFocused(this.tabNavigationBar);
            addRenderableWidget(this.tabNavigationBar);
            setTabActiveStateAndTooltip(1);
            setTabActiveStateAndTooltip(2);
            this.tabNavigationBar.selectTab(0, false);
            repositionElements();
            this.isLoading = false;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:13:0x0047  */
    /* JADX WARN: Removed duplicated region for block: B:14:0x0053  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void setTabActiveStateAndTooltip(final int r5) {
        /*
            r4 = this;
            r0 = r4
            net.minecraft.client.gui.components.tabs.MenuTabBar r0 = r0.tabNavigationBar
            if (r0 != 0) goto L8
            return
        L8:
            r0 = r4
            net.minecraft.client.gui.components.tabs.MenuTabBar r0 = r0.tabNavigationBar
            java.util.List r0 = r0.getTabs()
            r1 = r5
            java.lang.Object r0 = r0.get(r1)
            r8 = r0
            r0 = r8
            boolean r0 = r0 instanceof net.minecraft.client.gui.screens.achievement.StatsScreen.StatisticsTab
            if (r0 == 0) goto L38
            r0 = r8
            net.minecraft.client.gui.screens.achievement.StatsScreen$StatisticsTab r0 = (net.minecraft.client.gui.screens.achievement.StatsScreen.StatisticsTab) r0
            r7 = r0
            r0 = r7
            net.minecraft.client.gui.components.AbstractSelectionList<?> r0 = r0.list
            java.util.List r0 = r0.children()
            boolean r0 = r0.isEmpty()
            if (r0 != 0) goto L38
            r0 = 1
            goto L39
        L38:
            r0 = 0
        L39:
            r6 = r0
            r0 = r4
            net.minecraft.client.gui.components.tabs.MenuTabBar r0 = r0.tabNavigationBar
            r1 = r5
            r2 = r6
            r0.setTabActiveState(r1, r2)
            r0 = r6
            if (r0 == 0) goto L53
            r0 = r4
            net.minecraft.client.gui.components.tabs.MenuTabBar r0 = r0.tabNavigationBar
            r1 = r5
            r2 = 0
            r0.setTabTooltip(r1, r2)
            goto L63
        L53:
            r0 = r4
            net.minecraft.client.gui.components.tabs.MenuTabBar r0 = r0.tabNavigationBar
            r1 = r5
            java.lang.String r2 = "gui.stats.none_found"
            net.minecraft.network.chat.MutableComponent r2 = net.minecraft.network.chat.Component.translatable(r2)
            net.minecraft.client.gui.components.Tooltip r2 = net.minecraft.client.gui.components.Tooltip.create(r2)
            r0.setTabTooltip(r1, r2)
        L63:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.achievement.StatsScreen.setTabActiveStateAndTooltip(int):void");
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.tabNavigationBar == null) {
            return;
        }
        this.tabNavigationBar.arrangeElements(this.width);
        int tabAreaTop = this.tabNavigationBar.getRectangle().bottom();
        ScreenRectangle tabArea = new ScreenRectangle(0, tabAreaTop, this.width, (this.height - this.layout.getFooterHeight()) - tabAreaTop);
        this.tabNavigationBar.getTabs().forEach(tab -> {
            tab.visitChildren(child -> {
                child.setHeight(tabArea.height());
            });
        });
        this.tabManager.setTabArea(tabArea);
        this.layout.setHeaderHeight(tabAreaTop);
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.tabNavigationBar != null && this.tabNavigationBar.keyPressed(event)) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.blit(GuiPipeline.TEXTURED, Screen.FOOTER_SEPARATOR, 0, this.height - this.layout.getFooterHeight(), 0.0f, 0.0f, this.width, 2, 32, 2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.TEXTURED, CreateWorldScreen.TAB_HEADER_BACKGROUND, 0, 0, 0.0f, 0.0f, this.width, this.layout.getHeaderHeight(), 16, 16);
        extractMenuBackground(graphics, 0, this.layout.getHeaderHeight(), this.width, this.height);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$StatisticsTab.class */
    public class StatisticsTab extends GridLayoutTab {
        protected final AbstractSelectionList<?> list;
        final /* synthetic */ StatsScreen this$0;

        public StatisticsTab(final StatsScreen this$0, final AbstractSelectionList<?> list) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.layout.addChild(list, 1, 1);
            this.list = list;
        }

        @Override // net.minecraft.client.gui.components.tabs.GridLayoutTab, net.minecraft.client.gui.components.tabs.Tab
        public void doLayout(final ScreenRectangle screenRectangle) {
            this.list.updateSizeAndPosition(this.this$0.width, this.this$0.layout.getContentHeight(), this.this$0.layout.getHeaderHeight());
            super.doLayout(screenRectangle);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$GeneralStatisticsList.class */
    public class GeneralStatisticsList extends ObjectSelectionList<Entry> {
        final /* synthetic */ StatsScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GeneralStatisticsList(final StatsScreen this$0, final Minecraft minecraft) {
            super(minecraft, this$0.width, this$0.layout.getContentHeight(), 33, 14);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            ObjectArrayList<Stat<Identifier>> stats = new ObjectArrayList<>(Stats.CUSTOM.iterator());
            stats.sort(Comparator.comparing(k -> {
                return I18n.get(StatsScreen.getTranslationKey(k), new Object[0]);
            }));
            ObjectListIterator it = stats.iterator();
            while (it.hasNext()) {
                Stat<Identifier> stat = (Stat) it.next();
                addEntry(new Entry(this, stat));
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return StatsScreen.LIST_WIDTH;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        protected void extractListBackground(final GuiGraphicsExtractor graphics) {
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        protected void extractListSeparators(final GuiGraphicsExtractor graphics) {
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$GeneralStatisticsList$Entry.class */
        private class Entry extends ObjectSelectionList.Entry<Entry> {
            private final Stat<Identifier> stat;
            private final Component statDisplay;
            final /* synthetic */ GeneralStatisticsList this$1;

            private Entry(final GeneralStatisticsList this$1, final Stat<Identifier> stat) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.stat = stat;
                this.statDisplay = Component.translatable(StatsScreen.getTranslationKey(stat));
            }

            private String getValueText() {
                return this.stat.format(this.this$1.this$0.stats.getValue(this.stat));
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                int contentYMiddle = getContentYMiddle();
                Objects.requireNonNull(this.this$1.this$0.font);
                int y = contentYMiddle - (9 / 2);
                int index = this.this$1.children().indexOf(this);
                int color = index % 2 == 0 ? -1 : CommonColors.LIGHTER_GRAY;
                graphics.text(this.this$1.this$0.font, this.statDisplay, getContentX() + 2, y, color);
                String msg = getValueText();
                graphics.text(this.this$1.this$0.font, msg, (getContentRight() - this.this$1.this$0.font.width(msg)) - 4, y, color);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", Component.empty().append(this.statDisplay).append(CommonComponents.SPACE).append(getValueText()));
            }
        }
    }

    private static String getTranslationKey(final Stat<Identifier> stat) {
        return "stat." + stat.getValue().toString().replace(':', '.');
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList.class */
    public class ItemStatisticsList extends ContainerObjectSelectionList<Entry> {
        private static final int SLOT_BG_SIZE = 18;
        private static final int SLOT_STAT_HEIGHT = 22;
        private static final int SLOT_BG_Y = 1;
        private static final int SORT_NONE = 0;
        private static final int SORT_DOWN = -1;
        private static final int SORT_UP = 1;
        private static final List<StatType<Block>> BLOCK_COLUMNS = List.of(Stats.BLOCK_MINED);
        private static final List<StatType<Item>> ITEM_COLUMNS = List.of(Stats.ITEM_BROKEN, Stats.ITEM_CRAFTED, Stats.ITEM_USED, Stats.ITEM_PICKED_UP, Stats.ITEM_DROPPED);
        protected final Comparator<ItemRow> itemStatSorter;
        protected StatType<?> sortColumn;
        protected int sortOrder;
        final /* synthetic */ StatsScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ItemStatisticsList(final StatsScreen this$0, final Minecraft minecraft) {
            super(minecraft, this$0.width, this$0.layout.getContentHeight(), 33, 22);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.itemStatSorter = new ItemRowComparator(this);
            Set<Item> items = Sets.newIdentityHashSet();
            for (Item item : BuiltInRegistries.ITEM) {
                boolean addToList = false;
                for (StatType<Item> type : ITEM_COLUMNS) {
                    if (type.contains(item) && this$0.stats.getValue(type.get(item)) > 0) {
                        addToList = true;
                    }
                }
                if (addToList) {
                    items.add(item);
                }
            }
            for (Block block : BuiltInRegistries.BLOCK) {
                boolean addToList2 = false;
                for (StatType<Block> type2 : BLOCK_COLUMNS) {
                    if (type2.contains(block) && this$0.stats.getValue(type2.get(block)) > 0) {
                        addToList2 = true;
                    }
                }
                if (addToList2) {
                    items.add(block.asItem());
                }
            }
            items.remove(Items.AIR);
            if (!items.isEmpty()) {
                addEntry(new HeaderEntry(this));
                for (Item item2 : items) {
                    addEntry(new ItemRow(this, item2));
                }
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        protected void extractListBackground(final GuiGraphicsExtractor graphics) {
        }

        private int getColumnX(final int col) {
            return 75 + (40 * col);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return StatsScreen.LIST_WIDTH;
        }

        private StatType<?> getColumn(final int i) {
            return i < BLOCK_COLUMNS.size() ? BLOCK_COLUMNS.get(i) : ITEM_COLUMNS.get(i - BLOCK_COLUMNS.size());
        }

        private int getColumnIndex(final StatType<?> column) {
            int i = BLOCK_COLUMNS.indexOf(column);
            if (i >= 0) {
                return i;
            }
            int j = ITEM_COLUMNS.indexOf(column);
            if (j >= 0) {
                return j + BLOCK_COLUMNS.size();
            }
            return -1;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public void sortByColumn(final StatType<?> column) {
            if (column != this.sortColumn) {
                this.sortColumn = column;
                this.sortOrder = -1;
            } else if (this.sortOrder == -1) {
                this.sortOrder = 1;
            } else {
                this.sortColumn = null;
                this.sortOrder = 0;
            }
            sortItems(this.itemStatSorter);
        }

        protected void sortItems(final Comparator<ItemRow> comparator) {
            List<ItemRow> itemRows = getItemRows();
            itemRows.sort(comparator);
            clearEntriesExcept((Entry) children().getFirst());
            for (ItemRow newChild : itemRows) {
                addEntry(newChild);
            }
        }

        private List<ItemRow> getItemRows() {
            List<ItemRow> itemRows = new ArrayList<>();
            children().forEach(entry -> {
                if (entry instanceof ItemRow) {
                    ItemRow itemRow = (ItemRow) entry;
                    itemRows.add(itemRow);
                }
            });
            return itemRows;
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRowComparator.class */
        private class ItemRowComparator implements Comparator<ItemRow> {
            final /* synthetic */ ItemStatisticsList this$1;

            private ItemRowComparator(final ItemStatisticsList this$1) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
            }

            @Override // java.util.Comparator
            public int compare(final ItemRow one, final ItemRow two) {
                int key1;
                int key2;
                int i;
                int i2;
                Item item1 = one.getItem();
                Item item2 = two.getItem();
                if (this.this$1.sortColumn == null) {
                    key1 = 0;
                    key2 = 0;
                } else if (ItemStatisticsList.BLOCK_COLUMNS.contains(this.this$1.sortColumn)) {
                    StatType<?> statType = this.this$1.sortColumn;
                    if (item1 instanceof BlockItem) {
                        BlockItem blockItem = (BlockItem) item1;
                        i = this.this$1.this$0.stats.getValue(statType, blockItem.getBlock());
                    } else {
                        i = -1;
                    }
                    key1 = i;
                    if (item2 instanceof BlockItem) {
                        BlockItem blockItem2 = (BlockItem) item2;
                        i2 = this.this$1.this$0.stats.getValue(statType, blockItem2.getBlock());
                    } else {
                        i2 = -1;
                    }
                    key2 = i2;
                } else {
                    StatType<?> statType2 = this.this$1.sortColumn;
                    key1 = this.this$1.this$0.stats.getValue(statType2, item1);
                    key2 = this.this$1.this$0.stats.getValue(statType2, item2);
                }
                if (key1 == key2) {
                    return this.this$1.sortOrder * Integer.compare(Item.getId(item1), Item.getId(item2));
                }
                return this.this$1.sortOrder * Integer.compare(key1, key2);
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        protected void extractListSeparators(final GuiGraphicsExtractor graphics) {
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$Entry.class */
        public static abstract class Entry extends ContainerObjectSelectionList.Entry<Entry> {
            private Entry() {
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow.class */
        public class ItemRow extends Entry {
            private final Item item;
            private final ItemRowWidget itemRowWidget;
            final /* synthetic */ ItemStatisticsList this$1;

            private ItemRow(final ItemStatisticsList this$1, final Item item) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.item = item;
                this.itemRowWidget = new ItemRowWidget(this, item.getDefaultInstance());
            }

            protected Item getItem() {
                return this.item;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                Stat<Block> stat;
                this.itemRowWidget.setPosition(getContentX(), getContentY());
                this.itemRowWidget.extractRenderState(graphics);
                ItemStatisticsList itemStatsList = this.this$1;
                int index = itemStatsList.children().indexOf(this);
                for (int col = 0; col < ItemStatisticsList.BLOCK_COLUMNS.size(); col++) {
                    Item item = this.item;
                    if (item instanceof BlockItem) {
                        BlockItem blockItem = (BlockItem) item;
                        stat = ItemStatisticsList.BLOCK_COLUMNS.get(col).get(blockItem.getBlock());
                    } else {
                        stat = null;
                    }
                    Stat<Block> stat2 = stat;
                    int contentX = getContentX() + this.this$1.getColumnX(col);
                    int contentYMiddle = getContentYMiddle();
                    Objects.requireNonNull(this.this$1.this$0.font);
                    extractStat(graphics, stat2, contentX, contentYMiddle - (9 / 2), index % 2 == 0);
                }
                for (int col2 = 0; col2 < ItemStatisticsList.ITEM_COLUMNS.size(); col2++) {
                    Stat<Item> stat3 = ItemStatisticsList.ITEM_COLUMNS.get(col2).get(this.item);
                    int contentX2 = getContentX() + this.this$1.getColumnX(col2 + ItemStatisticsList.BLOCK_COLUMNS.size());
                    int contentYMiddle2 = getContentYMiddle();
                    Objects.requireNonNull(this.this$1.this$0.font);
                    extractStat(graphics, stat3, contentX2, contentYMiddle2 - (9 / 2), index % 2 == 0);
                }
            }

            protected void extractStat(final GuiGraphicsExtractor graphics, final Stat<?> stat, final int x, final int y, final boolean shaded) {
                Component msg = stat == null ? StatsScreen.NO_VALUE_DISPLAY : Component.literal(stat.format(this.this$1.this$0.stats.getValue(stat)));
                graphics.text(this.this$1.this$0.font, msg, x - this.this$1.this$0.font.width(msg), y, shaded ? -1 : CommonColors.LIGHTER_GRAY);
            }

            @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
            public List<? extends NarratableEntry> narratables() {
                return List.of(this.itemRowWidget);
            }

            @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
            public List<? extends GuiEventListener> children() {
                return List.of(this.itemRowWidget);
            }

            /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow$ItemRowWidget.class */
            private class ItemRowWidget extends ItemDisplayWidget {
                final /* synthetic */ ItemRow this$2;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                private ItemRowWidget(final ItemRow this$2, final ItemStack itemStack) {
                    super(this$2.this$1.minecraft, 1, 1, 18, 18, itemStack.getHoverName(), itemStack, false, true);
                    Objects.requireNonNull(this$2);
                    this.this$2 = this$2;
                }

                /* JADX INFO: Access modifiers changed from: protected */
                @Override // net.minecraft.client.gui.components.ItemDisplayWidget, net.minecraft.client.gui.components.AbstractWidget
                public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, StatsScreen.SLOT_SPRITE, this.this$2.getContentX(), this.this$2.getContentY(), 18, 18);
                    super.extractWidgetRenderState(graphics);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$HeaderEntry.class */
        public class HeaderEntry extends Entry {
            private static final Identifier BLOCK_MINED_SPRITE = Identifier.withDefaultNamespace("statistics/block_mined");
            private static final Identifier ITEM_BROKEN_SPRITE = Identifier.withDefaultNamespace("statistics/item_broken");
            private static final Identifier ITEM_CRAFTED_SPRITE = Identifier.withDefaultNamespace("statistics/item_crafted");
            private static final Identifier ITEM_USED_SPRITE = Identifier.withDefaultNamespace("statistics/item_used");
            private static final Identifier ITEM_PICKED_UP_SPRITE = Identifier.withDefaultNamespace("statistics/item_picked_up");
            private static final Identifier ITEM_DROPPED_SPRITE = Identifier.withDefaultNamespace("statistics/item_dropped");
            private final StatSortButton blockMined;
            private final StatSortButton itemBroken;
            private final StatSortButton itemCrafted;
            private final StatSortButton itemUsed;
            private final StatSortButton itemPickedUp;
            private final StatSortButton itemDropped;
            private final List<AbstractWidget> children;
            final /* synthetic */ ItemStatisticsList this$1;

            private HeaderEntry(final ItemStatisticsList this$1) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.children = new ArrayList();
                this.blockMined = new StatSortButton(this, 0, BLOCK_MINED_SPRITE);
                this.itemBroken = new StatSortButton(this, 1, ITEM_BROKEN_SPRITE);
                this.itemCrafted = new StatSortButton(this, 2, ITEM_CRAFTED_SPRITE);
                this.itemUsed = new StatSortButton(this, 3, ITEM_USED_SPRITE);
                this.itemPickedUp = new StatSortButton(this, 4, ITEM_PICKED_UP_SPRITE);
                this.itemDropped = new StatSortButton(this, 5, ITEM_DROPPED_SPRITE);
                this.children.addAll(List.of(this.blockMined, this.itemBroken, this.itemCrafted, this.itemUsed, this.itemPickedUp, this.itemDropped));
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                this.blockMined.setPosition((getContentX() + this.this$1.getColumnX(0)) - 18, getContentY() + 1);
                this.blockMined.extractRenderState(graphics);
                this.itemBroken.setPosition((getContentX() + this.this$1.getColumnX(1)) - 18, getContentY() + 1);
                this.itemBroken.extractRenderState(graphics);
                this.itemCrafted.setPosition((getContentX() + this.this$1.getColumnX(2)) - 18, getContentY() + 1);
                this.itemCrafted.extractRenderState(graphics);
                this.itemUsed.setPosition((getContentX() + this.this$1.getColumnX(3)) - 18, getContentY() + 1);
                this.itemUsed.extractRenderState(graphics);
                this.itemPickedUp.setPosition((getContentX() + this.this$1.getColumnX(4)) - 18, getContentY() + 1);
                this.itemPickedUp.extractRenderState(graphics);
                this.itemDropped.setPosition((getContentX() + this.this$1.getColumnX(5)) - 18, getContentY() + 1);
                this.itemDropped.extractRenderState(graphics);
                if (this.this$1.sortColumn != null) {
                    int offset = this.this$1.getColumnX(this.this$1.getColumnIndex(this.this$1.sortColumn)) - 36;
                    Identifier sprite = this.this$1.sortOrder == 1 ? StatsScreen.SORT_UP_SPRITE : StatsScreen.SORT_DOWN_SPRITE;
                    graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getContentX() + offset, getContentY() + 1, 18, 18);
                }
            }

            @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
            public List<? extends GuiEventListener> children() {
                return this.children;
            }

            @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
            public List<? extends NarratableEntry> narratables() {
                return this.children;
            }

            /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$HeaderEntry$StatSortButton.class */
            private class StatSortButton extends ImageButton {
                private final Identifier sprite;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                private StatSortButton(final HeaderEntry this$2, final int column, final Identifier sprite) {
                    super(18, 18, new WidgetSprites(StatsScreen.HEADER_SPRITE, StatsScreen.SLOT_SPRITE), button -> {
                        this$2.this$1.sortByColumn(this$2.this$1.getColumn(column));
                    }, this$2.this$1.getColumn(column).getDisplayName());
                    Objects.requireNonNull(this$2);
                    this.sprite = sprite;
                    setTooltip(Tooltip.create(getMessage()));
                }

                @Override // net.minecraft.client.gui.components.ImageButton, net.minecraft.client.gui.components.AbstractButton
                public void extractContents(final GuiGraphicsExtractor graphics) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, this.sprites.get(isActive(), isHighlighted()), getX(), getY(), this.width, this.height);
                    graphics.blitSprite(GuiPipeline.TEXTURED, this.sprite, getX(), getY(), this.width, this.height);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$MobsStatisticsList.class */
    public class MobsStatisticsList extends ObjectSelectionList<MobRow> {
        final /* synthetic */ StatsScreen this$0;

        /* JADX WARN: Illegal instructions before constructor call */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public MobsStatisticsList(final net.minecraft.client.gui.screens.achievement.StatsScreen r9, final net.minecraft.client.Minecraft r10) {
            /*
                r8 = this;
                r0 = r8
                r1 = r9
                r2 = r1
                java.lang.Object r2 = java.util.Objects.requireNonNull(r2)
                r0.this$0 = r1
                r0 = r8
                r1 = r10
                r2 = r9
                int r2 = r2.width
                r3 = r9
                net.minecraft.client.gui.layouts.HeaderAndFooterLayout r3 = r3.layout
                int r3 = r3.getContentHeight()
                r4 = 33
                r5 = r9
                net.minecraft.client.gui.Font r5 = net.minecraft.client.gui.screens.achievement.StatsScreen.access$900(r5)
                java.lang.Object r5 = java.util.Objects.requireNonNull(r5)
                r5 = 9
                r6 = 4
                int r5 = r5 * r6
                r0.<init>(r1, r2, r3, r4, r5)
                net.minecraft.core.DefaultedRegistry<net.minecraft.world.entity.EntityType<?>> r0 = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                java.util.Iterator r0 = r0.iterator()
                r11 = r0
            L31:
                r0 = r11
                boolean r0 = r0.hasNext()
                if (r0 == 0) goto L7b
                r0 = r11
                java.lang.Object r0 = r0.next()
                net.minecraft.world.entity.EntityType r0 = (net.minecraft.world.entity.EntityType) r0
                r12 = r0
                r0 = r9
                net.minecraft.stats.StatsCounter r0 = r0.stats
                net.minecraft.stats.StatType<net.minecraft.world.entity.EntityType<?>> r1 = net.minecraft.stats.Stats.ENTITY_KILLED
                r2 = r12
                net.minecraft.stats.Stat r1 = r1.get(r2)
                int r0 = r0.getValue(r1)
                if (r0 > 0) goto L69
                r0 = r9
                net.minecraft.stats.StatsCounter r0 = r0.stats
                net.minecraft.stats.StatType<net.minecraft.world.entity.EntityType<?>> r1 = net.minecraft.stats.Stats.ENTITY_KILLED_BY
                r2 = r12
                net.minecraft.stats.Stat r1 = r1.get(r2)
                int r0 = r0.getValue(r1)
                if (r0 <= 0) goto L78
            L69:
                r0 = r8
                net.minecraft.client.gui.screens.achievement.StatsScreen$MobsStatisticsList$MobRow r1 = new net.minecraft.client.gui.screens.achievement.StatsScreen$MobsStatisticsList$MobRow
                r2 = r1
                r3 = r8
                r4 = r12
                r2.<init>(r3, r4)
                int r0 = r0.addEntry(r1)
            L78:
                goto L31
            L7b:
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.achievement.StatsScreen.MobsStatisticsList.<init>(net.minecraft.client.gui.screens.achievement.StatsScreen, net.minecraft.client.Minecraft):void");
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return StatsScreen.LIST_WIDTH;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        protected void extractListBackground(final GuiGraphicsExtractor graphics) {
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        protected void extractListSeparators(final GuiGraphicsExtractor graphics) {
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/achievement/StatsScreen$MobsStatisticsList$MobRow.class */
        private class MobRow extends ObjectSelectionList.Entry<MobRow> {
            private final Component mobName;
            private final Component kills;
            private final Component killedBy;
            private final boolean hasKills;
            private final boolean wasKilledBy;
            final /* synthetic */ MobsStatisticsList this$1;

            public MobRow(final MobsStatisticsList this$1, final EntityType<?> type) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.mobName = type.getDescription();
                int kills = this$1.this$0.stats.getValue(Stats.ENTITY_KILLED.get(type));
                if (kills == 0) {
                    this.kills = Component.translatable("stat_type.minecraft.killed.none", this.mobName);
                    this.hasKills = false;
                } else {
                    this.kills = Component.translatable("stat_type.minecraft.killed", Integer.valueOf(kills), this.mobName);
                    this.hasKills = true;
                }
                int killedBy = this$1.this$0.stats.getValue(Stats.ENTITY_KILLED_BY.get(type));
                if (killedBy == 0) {
                    this.killedBy = Component.translatable("stat_type.minecraft.killed_by.none", this.mobName);
                    this.wasKilledBy = false;
                    return;
                }
                this.killedBy = Component.translatable("stat_type.minecraft.killed_by", this.mobName, Integer.valueOf(killedBy));
                this.wasKilledBy = true;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                graphics.text(this.this$1.this$0.font, this.mobName, getContentX() + 2, getContentY() + 1, -1);
                Font font = this.this$1.this$0.font;
                Component component = this.kills;
                int contentX = getContentX() + 2 + 10;
                Objects.requireNonNull(this.this$1.this$0.font);
                graphics.text(font, component, contentX, getContentY() + 2 + 9, this.hasKills ? CommonColors.LIGHTER_GRAY : CommonColors.GRAY);
                Font font2 = this.this$1.this$0.font;
                Component component2 = this.killedBy;
                int contentX2 = getContentX() + 2 + 10;
                Objects.requireNonNull(this.this$1.this$0.font);
                graphics.text(font2, component2, contentX2, getContentY() + 2 + (9 * 2), this.wasKilledBy ? CommonColors.LIGHTER_GRAY : CommonColors.GRAY);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", CommonComponents.joinForNarration(this.kills, this.killedBy));
            }
        }
    }
}
