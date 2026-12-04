package net.minecraft.client.gui.screens.debug;

import it.unimi.dsi.fastutil.floats.FloatComparators;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugOptionsScreen.class */
public class DebugOptionsScreen extends Screen {
    private static final Component TITLE = Component.translatable("debug.options.title");
    private static final Component SUBTITLE = Component.translatable("debug.options.warning").withColor(CommonColors.SOFT_RED);
    private static final Component ENABLED_TEXT = Component.translatable("debug.entry.always");
    private static final Component IN_OVERLAY_TEXT = Component.translatable("debug.entry.overlay");
    private static final Component DISABLED_TEXT = CommonComponents.OPTION_OFF;
    private static final Component NOT_ALLOWED_TOOLTIP = Component.translatable("debug.options.notAllowed.tooltip");
    private static final Component SEARCH = Component.translatable("debug.options.search").withStyle(EditBox.SEARCH_HINT_STYLE);
    private final HeaderAndFooterLayout layout;
    private OptionList optionList;
    private EditBox searchBox;
    private final List<Button> profileButtons;

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugOptionsScreen$AbstractOptionEntry.class */
    public static abstract class AbstractOptionEntry extends ContainerObjectSelectionList.Entry<AbstractOptionEntry> {
        public abstract void refreshEntry();
    }

    public DebugOptionsScreen() {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this, 61, 33);
        this.profileButtons = new ArrayList();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v29, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(8));
        this.optionList = new OptionList(this);
        int optionListWidth = this.optionList.getRowWidth();
        LinearLayout title = LinearLayout.horizontal().spacing(8);
        title.addChild(new SpacerElement(optionListWidth / 3, 1));
        title.addChild((LinearLayout) new StringWidget(TITLE, this.font), title.newCellSettings().alignVerticallyMiddle());
        this.searchBox = new EditBox(this.font, 0, 0, optionListWidth / 3, 20, this.searchBox, SEARCH);
        this.searchBox.setResponder(value -> {
            this.optionList.updateSearch(value);
        });
        this.searchBox.setHint(SEARCH);
        title.addChild(this.searchBox);
        header.addChild(title, (v0) -> {
            v0.alignHorizontallyCenter();
        });
        header.addChild((LinearLayout) new MultiLineTextWidget(SUBTITLE, this.font).setMaxWidth(optionListWidth).setCentered(true), (v0) -> {
            v0.alignHorizontallyCenter();
        });
        this.layout.addToContents(this.optionList);
        LinearLayout bottomButtons = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(4));
        addProfileButton(DebugScreenProfile.DEFAULT, bottomButtons);
        addProfileButton(DebugScreenProfile.PERFORMANCE, bottomButtons);
        AbstractWidget guiScaleButton = this.minecraft.options.debugGuiScale().createButton(this.minecraft.options);
        guiScaleButton.setWidth(110);
        bottomButtons.addChild(guiScaleButton);
        bottomButtons.addChild(Button.builder(CommonComponents.GUI_DONE, button -> {
            onClose();
        }).width(60).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBlurredBackground(final GuiGraphicsExtractor graphics) {
        this.minecraft.gui.hud.extractDebugOverlay(graphics);
        super.extractBlurredBackground(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.searchBox);
    }

    /* JADX WARN: Type inference failed for: r0v4, types: [net.minecraft.client.gui.components.Button$Builder] */
    private void addProfileButton(final DebugScreenProfile profile, final LinearLayout bottomButtons) {
        Button profileButton = Button.builder(Component.translatable(profile.translationKey()), button -> {
            this.minecraft.debugEntries.loadProfile(profile);
            this.minecraft.debugEntries.save();
            this.optionList.refreshEntries();
            for (Button listButton : this.profileButtons) {
                listButton.active = true;
            }
            button.active = false;
        }).width(120).build();
        profileButton.active = !this.minecraft.debugEntries.isUsingProfile(profile);
        this.profileButtons.add(profileButton);
        bottomButtons.addChild(profileButton);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        if (this.optionList != null) {
            this.optionList.updateSize(this.width, this.layout);
        }
    }

    public OptionList getOptionList() {
        return this.optionList;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugOptionsScreen$OptionList.class */
    public class OptionList extends ContainerObjectSelectionList<AbstractOptionEntry> {
        private static final Comparator<Holder.Reference<DebugScreenEntry>> COMPARATOR = o1, o2 -> {
            int byCategory = FloatComparators.NATURAL_COMPARATOR.compare(((DebugScreenEntry) o1.value()).category().sortKey(), ((DebugScreenEntry) o2.value()).category().sortKey());
            if (byCategory != 0) {
                return byCategory;
            }
            return o1.key().identifier().compareTo(o2.key().identifier());
        };
        private static final int ITEM_HEIGHT = 20;
        final /* synthetic */ DebugOptionsScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public OptionList(final DebugOptionsScreen this$0) {
            super(Minecraft.getInstance(), this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 20);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            updateSearch(LocalTime.ROOT_LOCALE);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList, net.minecraft.client.gui.components.AbstractWidget
        public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
            super.extractWidgetRenderState(graphics);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return 350;
        }

        public void refreshEntries() {
            children().forEach((v0) -> {
                v0.refreshEntry();
            });
        }

        public void updateSearch(final String value) {
            clearEntries();
            List<Holder.Reference<DebugScreenEntry>> all = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.listElements().sorted(COMPARATOR).toList();
            DebugEntryCategory currentCategory = null;
            for (Holder.Reference<DebugScreenEntry> holder : all) {
                if (holder.value().isAllowed(false) && holder.key().identifier().getPath().contains(value)) {
                    DebugEntryCategory newCategory = holder.value().category();
                    if (!newCategory.equals(currentCategory)) {
                        addEntry(new CategoryEntry(this.this$0, newCategory.label()));
                        currentCategory = newCategory;
                    }
                    addEntry(new OptionEntry(this.this$0, holder.key()));
                }
            }
            notifyListUpdated();
        }

        private void notifyListUpdated() {
            refreshScrollAmount();
            this.this$0.triggerImmediateNarration(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugOptionsScreen$CategoryEntry.class */
    public class CategoryEntry extends AbstractOptionEntry {
        private final FocusableTextWidget widget;

        public CategoryEntry(final DebugOptionsScreen this$0, final Component category) {
            Objects.requireNonNull(this$0);
            this.widget = FocusableTextWidget.builder(category, this$0.minecraft.font).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS).build();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            this.widget.setPosition((getContentX() + (getContentWidth() / 2)) - (this.widget.getWidth() / 2), getContentYMiddle() - (this.widget.getHeight() / 2));
            this.widget.extractRenderState(graphics);
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return List.of(this.widget);
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return List.of(this.widget);
        }

        @Override // net.minecraft.client.gui.screens.debug.DebugOptionsScreen.AbstractOptionEntry
        public void refreshEntry() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugOptionsScreen$OptionEntry.class */
    public class OptionEntry extends AbstractOptionEntry {
        private static final int BUTTON_WIDTH = 60;
        private final ResourceKey<DebugScreenEntry> key;
        protected final List<AbstractWidget> children;
        private final CycleButton<Boolean> always;
        private final CycleButton<Boolean> overlay;
        private final CycleButton<Boolean> never;
        private final String name;
        private final boolean isAllowed;
        final /* synthetic */ DebugOptionsScreen this$0;

        public OptionEntry(final DebugOptionsScreen this$0, final ResourceKey<DebugScreenEntry> key) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.children = new ArrayList();
            this.key = key;
            DebugScreenEntry entry = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(key);
            this.isAllowed = entry != null && entry.isAllowed(this$0.minecraft.showOnlyReducedInfo());
            String name = key.identifier().getPath();
            if (this.isAllowed) {
                this.name = name;
            } else {
                this.name = String.valueOf(ChatFormatting.ITALIC) + name;
            }
            this.always = CycleButton.booleanBuilder(DebugOptionsScreen.ENABLED_TEXT.copy().withColor(CommonColors.SOFT_RED), DebugOptionsScreen.ENABLED_TEXT.copy().withColor(CommonColors.LIGHTER_GRAY), false).displayOnlyValue().withCustomNarration(this::narrateButton).create(10, 5, 60, 16, Component.literal(name), button, newValue -> {
                setValue(key, DebugScreenEntryStatus.ALWAYS_ON);
            });
            this.overlay = CycleButton.booleanBuilder(DebugOptionsScreen.IN_OVERLAY_TEXT.copy().withColor(CommonColors.SOFT_YELLOW), DebugOptionsScreen.IN_OVERLAY_TEXT.copy().withColor(CommonColors.LIGHTER_GRAY), false).displayOnlyValue().withCustomNarration(this::narrateButton).create(10, 5, 60, 16, Component.literal(name), button2, newValue2 -> {
                setValue(key, DebugScreenEntryStatus.IN_OVERLAY);
            });
            this.never = CycleButton.booleanBuilder(DebugOptionsScreen.DISABLED_TEXT.copy().withColor(-1), DebugOptionsScreen.DISABLED_TEXT.copy().withColor(CommonColors.LIGHTER_GRAY), false).displayOnlyValue().withCustomNarration(this::narrateButton).create(10, 5, 60, 16, Component.literal(name), button3, newValue3 -> {
                setValue(key, DebugScreenEntryStatus.NEVER);
            });
            this.children.add(this.never);
            this.children.add(this.overlay);
            this.children.add(this.always);
            refreshEntry();
        }

        private MutableComponent narrateButton(final CycleButton<Boolean> booleanCycleButton) {
            DebugScreenEntryStatus status = this.this$0.minecraft.debugEntries.getStatus(this.key);
            MutableComponent current = Component.translatable("debug.entry.currently." + status.getSerializedName(), this.name);
            return CommonComponents.optionNameValue(current, booleanCycleButton.getMessage());
        }

        private void setValue(final ResourceKey<DebugScreenEntry> location, final DebugScreenEntryStatus never) {
            this.this$0.minecraft.debugEntries.setStatus(location, never);
            for (Button profileButton : this.this$0.profileButtons) {
                profileButton.active = true;
            }
            refreshEntry();
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return this.children;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int x = getContentX();
            int y = getContentY();
            graphics.text(this.this$0.minecraft.font, this.name, x, y + 5, this.isAllowed ? -1 : CommonColors.GRAY);
            int buttonsStartX = (((x + getContentWidth()) - this.never.getWidth()) - this.overlay.getWidth()) - this.always.getWidth();
            if (!this.isAllowed && hovered && graphics.mouseX() < buttonsStartX) {
                graphics.setTooltipForNextFrame(DebugOptionsScreen.NOT_ALLOWED_TOOLTIP, graphics.mouseX(), graphics.mouseY());
            }
            this.never.setX(buttonsStartX);
            this.overlay.setX(this.never.getX() + this.never.getWidth());
            this.always.setX(this.overlay.getX() + this.overlay.getWidth());
            this.always.setY(y);
            this.overlay.setY(y);
            this.never.setY(y);
            this.always.extractRenderState(graphics);
            this.overlay.extractRenderState(graphics);
            this.never.extractRenderState(graphics);
        }

        @Override // net.minecraft.client.gui.screens.debug.DebugOptionsScreen.AbstractOptionEntry
        public void refreshEntry() {
            DebugScreenEntryStatus status = this.this$0.minecraft.debugEntries.getStatus(this.key);
            this.always.setValue(Boolean.valueOf(status == DebugScreenEntryStatus.ALWAYS_ON));
            this.overlay.setValue(Boolean.valueOf(status == DebugScreenEntryStatus.IN_OVERLAY));
            this.never.setValue(Boolean.valueOf(status == DebugScreenEntryStatus.NEVER));
            this.always.active = !this.always.getValue().booleanValue();
            this.overlay.active = !this.overlay.getValue().booleanValue();
            this.never.active = !this.never.getValue().booleanValue();
        }
    }
}
