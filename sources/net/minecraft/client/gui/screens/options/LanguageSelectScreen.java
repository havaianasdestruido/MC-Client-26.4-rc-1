package net.minecraft.client.gui.screens.options;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.SortedMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/LanguageSelectScreen.class */
public class LanguageSelectScreen extends OptionsSubScreen {
    private static final int FOOTER_HEIGHT = 53;
    private static final int SEARCH_BOX_HEIGHT = 15;
    private final LanguageManager languageManager;
    private LanguageSelectionList languageSelectionList;
    private EditBox search;
    private static final Component WARNING_LABEL = Component.translatable("options.languageAccuracyWarning").withColor(CommonColors.LIGHTER_GRAY);
    private static final Component SEARCH_HINT = Component.translatable("gui.language.search").withStyle(EditBox.SEARCH_HINT_STYLE);

    public LanguageSelectScreen(final Screen lastScreen, final Options options, final LanguageManager languageManager) {
        super(lastScreen, options, Component.translatable("options.language.title"));
        this.languageManager = languageManager;
        this.layout.setFooterHeight(53);
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen
    protected void addTitle() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));
        this.search = (EditBox) header.addChild(new EditBox(this.font, 0, 0, 200, 15, SEARCH_HINT));
        this.search.setHint(SEARCH_HINT);
        this.search.setResponder(string -> {
            if (this.languageSelectionList != null) {
                this.languageSelectionList.filterEntries(string);
            }
        });
        HeaderAndFooterLayout headerAndFooterLayout = this.layout;
        Objects.requireNonNull(this.font);
        headerAndFooterLayout.setHeaderHeight((int) (12.0d + 9.0d + 15.0d));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (this.search != null) {
            setInitialFocus(this.search);
        } else {
            super.setInitialFocus();
        }
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen
    protected void addContents() {
        this.languageSelectionList = (LanguageSelectionList) this.layout.addToContents(new LanguageSelectionList(this, this.minecraft));
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen
    protected void addOptions() {
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen
    protected void addFooter() {
        LinearLayout footer = ((LinearLayout) this.layout.addToFooter(LinearLayout.vertical())).spacing(8);
        footer.defaultCellSetting().alignHorizontallyCenter();
        footer.addChild(new StringWidget(WARNING_LABEL, this.font));
        LinearLayout bottomButtons = (LinearLayout) footer.addChild(LinearLayout.horizontal().spacing(8));
        bottomButtons.addChild(Button.builder(Component.translatable("options.font"), button -> {
            this.minecraft.gui.setScreen(new FontOptionsScreen(this, this.options));
        }).build());
        bottomButtons.addChild(Button.builder(CommonComponents.GUI_DONE, button2 -> {
            onDone();
        }).build());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen, net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        super.repositionElements();
        if (this.languageSelectionList != null) {
            this.languageSelectionList.updateSize(this.width, this.layout);
        }
    }

    private void onDone() {
        if (this.languageSelectionList != null && this.languageSelectionList.getSelected() != 0) {
            LanguageSelectionList.Entry selectedEntry = (LanguageSelectionList.Entry) this.languageSelectionList.getSelected();
            if (!selectedEntry.code.equals(this.languageManager.getSelected())) {
                this.languageManager.setSelected(selectedEntry.code);
                this.options.languageCode = selectedEntry.code;
                this.minecraft.reloadResourcePacks();
            }
        }
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/LanguageSelectScreen$LanguageSelectionList.class */
    public class LanguageSelectionList extends ObjectSelectionList<Entry> {
        final /* synthetic */ LanguageSelectScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public LanguageSelectionList(final LanguageSelectScreen this$0, final Minecraft minecraft) {
            super(minecraft, this$0.width, (this$0.height - 33) - 53, 33, 18);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            String selectedLanguage = this$0.languageManager.getSelected();
            this$0.languageManager.getLanguages().forEach(code, info -> {
                Entry entry = new Entry(this, code, info);
                addEntry(entry);
                if (selectedLanguage.equals(code)) {
                    setSelected(entry);
                }
            });
            if (getSelected() != 0) {
                centerScrollOn((Entry) getSelected());
            }
        }

        private void filterEntries(final String filter) {
            SortedMap<String, LanguageInfo> languages = this.this$0.languageManager.getLanguages();
            List<Entry> filteredEntries = languages.entrySet().stream().filter(entry -> {
                return filter.isEmpty() || ((LanguageInfo) entry.getValue()).name().toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT)) || ((LanguageInfo) entry.getValue()).region().toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT));
            }).map(entry2 -> {
                return new Entry(this, (String) entry2.getKey(), (LanguageInfo) entry2.getValue());
            }).toList();
            Entry selected = (Entry) getSelected();
            replaceEntries(filteredEntries);
            if (selected != null) {
                filteredEntries.forEach(entry3 -> {
                    if (entry3.code.equals(selected.code)) {
                        setSelected(entry3);
                    }
                });
            }
            refreshScrollAmount();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return super.getRowWidth() + 50;
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/LanguageSelectScreen$LanguageSelectionList$Entry.class */
        public class Entry extends ObjectSelectionList.Entry<Entry> {
            private final String code;
            private final Component language;
            final /* synthetic */ LanguageSelectionList this$1;

            public Entry(final LanguageSelectionList this$1, final String code, final LanguageInfo language) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.code = code;
                this.language = language.toComponent();
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                int contentYMiddle = getContentYMiddle();
                Objects.requireNonNull(this.this$1.this$0.font);
                graphics.centeredText(this.this$1.this$0.font, this.language, this.this$1.width / 2, contentYMiddle - (9 / 2), -1);
            }

            @Override // net.minecraft.client.gui.components.events.GuiEventListener
            public boolean keyPressed(final KeyEvent event) {
                if (event.isSelection()) {
                    select();
                    this.this$1.this$0.onDone();
                    return true;
                }
                return super.keyPressed(event);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                if (event.isLeftMouse()) {
                    select();
                    if (doubleClick) {
                        this.this$1.this$0.onDone();
                        return true;
                    }
                    return true;
                }
                return false;
            }

            private void select() {
                this.this$1.setSelected(this);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", this.language);
            }
        }
    }
}
