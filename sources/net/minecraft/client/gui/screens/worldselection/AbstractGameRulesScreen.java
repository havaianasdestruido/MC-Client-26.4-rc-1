package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/AbstractGameRulesScreen.class */
public abstract class AbstractGameRulesScreen extends Screen {
    protected static final Component TITLE = Component.translatable("editGamerule.title");
    private static final Component SEARCH_HINT = Component.translatable("gui.game_rule.search").withStyle(EditBox.SEARCH_HINT_STYLE);
    private static final int SEARCH_BOX_HEIGHT = 15;
    private final Set<RuleEntry> invalidEntries;
    private final Consumer<Optional<GameRules>> exitCallback;
    protected final HeaderAndFooterLayout layout;
    protected final GameRules gameRules;
    protected EditBox searchBox;
    protected RuleList ruleList;
    protected Button doneButton;

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/AbstractGameRulesScreen$EntryFactory.class */
    public interface EntryFactory<T> {
        RuleEntry create(Component name, List<FormattedCharSequence> tooltip, String narration, GameRule<T> gameRule);
    }

    protected abstract void initContent();

    protected abstract void onDone();

    public AbstractGameRulesScreen(final GameRules gameRules, final Consumer<Optional<GameRules>> exitCallback) {
        super(TITLE);
        this.invalidEntries = new HashSet();
        this.gameRules = gameRules;
        this.exitCallback = exitCallback;
        Objects.requireNonNull(this.font);
        this.layout = new HeaderAndFooterLayout(this, (int) (12.0d + 9.0d + 15.0d), 33);
    }

    protected void createAndConfigureSearchBox(final LinearLayout headerLayout) {
        this.searchBox = (EditBox) headerLayout.addChild(new EditBox(this.font, 200, 15, SEARCH_HINT));
        this.searchBox.setHint(SEARCH_HINT);
        this.searchBox.setResponder(this::filterGameRules);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(TITLE, this.font));
        createAndConfigureSearchBox(header);
        initContent();
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        this.doneButton = (Button) footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> {
            onDone();
        }).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        this.layout.arrangeElements();
        if (this.ruleList != null) {
            this.ruleList.updateSize(this.width, this.layout);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (this.searchBox != null) {
            setInitialFocus(this.searchBox);
        }
    }

    private void markInvalid(final RuleEntry invalidEntry) {
        this.invalidEntries.add(invalidEntry);
        updateDoneButton();
    }

    private void clearInvalid(final RuleEntry invalidEntry) {
        this.invalidEntries.remove(invalidEntry);
        updateDoneButton();
    }

    private void updateDoneButton() {
        if (this.doneButton != null) {
            this.doneButton.active = this.invalidEntries.isEmpty();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void closeAndDiscardChanges() {
        this.exitCallback.accept(Optional.empty());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void closeAndApplyChanges() {
        this.exitCallback.accept(Optional.of(this.gameRules));
    }

    protected void filterGameRules(final String filter) {
        if (this.ruleList != null) {
            this.ruleList.populateChildren(filter);
            this.ruleList.setScrollAmount(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            repositionElements();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/AbstractGameRulesScreen$RuleEntry.class */
    public static abstract class RuleEntry extends ContainerObjectSelectionList.Entry<RuleEntry> {
        private final List<FormattedCharSequence> tooltip;

        public RuleEntry(final List<FormattedCharSequence> tooltip) {
            this.tooltip = tooltip;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/AbstractGameRulesScreen$CategoryRuleEntry.class */
    public class CategoryRuleEntry extends RuleEntry {
        private final FocusableTextWidget widget;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CategoryRuleEntry(final AbstractGameRulesScreen this$0, final Component label) {
            super(null);
            Objects.requireNonNull(this$0);
            this.widget = FocusableTextWidget.builder(label, this$0.minecraft.font).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS).build();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            this.widget.setPosition(getContentXMiddle() - (this.widget.getWidth() / 2), getContentYMiddle() - (this.widget.getHeight() / 2));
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
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/AbstractGameRulesScreen$GameRuleEntry.class */
    public abstract class GameRuleEntry extends RuleEntry {
        private final List<FormattedCharSequence> label;
        protected final List<AbstractWidget> children;
        final /* synthetic */ AbstractGameRulesScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GameRuleEntry(final AbstractGameRulesScreen this$0, final List<FormattedCharSequence> tooltip, final Component label) {
            super(tooltip);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.children = new ArrayList();
            this.label = this$0.minecraft.font.split(label, 170);
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return this.children;
        }

        protected void extractLabel(final GuiGraphicsExtractor graphics, final int rowTop, final int rowLeft) {
            if (this.label.size() == 1) {
                graphics.text(this.this$0.minecraft.font, this.label.get(0), rowLeft, rowTop + 5, -1);
            } else if (this.label.size() >= 2) {
                graphics.text(this.this$0.minecraft.font, this.label.get(0), rowLeft, rowTop, -1);
                graphics.text(this.this$0.minecraft.font, this.label.get(1), rowLeft, rowTop + 10, -1);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/AbstractGameRulesScreen$BooleanRuleEntry.class */
    public class BooleanRuleEntry extends GameRuleEntry {
        private final CycleButton<Boolean> checkbox;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BooleanRuleEntry(final AbstractGameRulesScreen this$0, final Component name, final List<FormattedCharSequence> tooltip, final String narration, final GameRule<Boolean> gameRule) {
            super(this$0, tooltip, name);
            Objects.requireNonNull(this$0);
            this.checkbox = CycleButton.onOffBuilder(((Boolean) this$0.gameRules.get(gameRule)).booleanValue()).displayOnlyValue().withCustomNarration(button -> {
                return button.createDefaultNarrationMessage().append(SigningCryptoUtils.MIME_LINE_SEPARATOR).append(narration);
            }).create(10, 5, 44, 20, name, button2, newValue -> {
                this$0.gameRules.set(gameRule, newValue, null);
            });
            this.children.add(this.checkbox);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            extractLabel(graphics, getContentY(), getContentX());
            this.checkbox.setX(getContentRight() - 45);
            this.checkbox.setY(getContentY());
            this.checkbox.extractRenderState(graphics);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/AbstractGameRulesScreen$IntegerRuleEntry.class */
    public class IntegerRuleEntry extends GameRuleEntry {
        private final EditBox input;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public IntegerRuleEntry(final AbstractGameRulesScreen this$0, final Component label, final List<FormattedCharSequence> tooltip, final String narration, final GameRule<Integer> gameRule) {
            super(this$0, tooltip, label);
            Objects.requireNonNull(this$0);
            this.input = new EditBox(this$0.minecraft.font, 10, 5, 44, 20, label.copy().append(SigningCryptoUtils.MIME_LINE_SEPARATOR).append(narration).append(SigningCryptoUtils.MIME_LINE_SEPARATOR));
            this.input.setValue(this$0.gameRules.getAsString(gameRule));
            this.input.setResponder(v -> {
                DataResult<Integer> value = gameRule.deserialize(v);
                if (value.isSuccess()) {
                    this.input.setTextColor(-2039584);
                    this$0.clearInvalid(this);
                    this$0.gameRules.set(gameRule, (Integer) value.getOrThrow(), null);
                    return;
                }
                this.input.setTextColor(CommonColors.RED);
                this$0.markInvalid(this);
            });
            this.children.add(this.input);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            extractLabel(graphics, getContentY(), getContentX());
            this.input.setX(getContentRight() - 45);
            this.input.setY(getContentY());
            this.input.extractRenderState(graphics);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/AbstractGameRulesScreen$RuleList.class */
    public class RuleList extends ContainerObjectSelectionList<RuleEntry> {
        private static final int ITEM_HEIGHT = 24;
        private final GameRules gameRules;
        final /* synthetic */ AbstractGameRulesScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public RuleList(final AbstractGameRulesScreen this$0, final GameRules gameRules) {
            super(Minecraft.getInstance(), this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 24);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.gameRules = gameRules;
            populateChildren(LocalTime.ROOT_LOCALE);
        }

        private void populateChildren(final String filter) {
            clearEntries();
            final Map<GameRuleCategory, Map<GameRule<?>, RuleEntry>> entries = new HashMap<>();
            final String lowerCaseFilter = filter.toLowerCase(Locale.ROOT);
            this.gameRules.visitGameRuleTypes(new GameRuleTypeVisitor(this) { // from class: net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen.RuleList.1
                final /* synthetic */ RuleList this$1;

                {
                    Objects.requireNonNull(this);
                    this.this$1 = this;
                }

                @Override // net.minecraft.world.level.gamerules.GameRuleTypeVisitor
                public void visitBoolean(final GameRule<Boolean> gameRule) {
                    addEntry(gameRule, x$0, x$1, x$2, x$3 -> {
                        return new BooleanRuleEntry(this.this$1.this$0, x$0, x$1, x$2, x$3);
                    });
                }

                @Override // net.minecraft.world.level.gamerules.GameRuleTypeVisitor
                public void visitInteger(final GameRule<Integer> gameRule) {
                    addEntry(gameRule, x$0, x$1, x$2, x$3 -> {
                        return new IntegerRuleEntry(this.this$1.this$0, x$0, x$1, x$2, x$3);
                    });
                }

                private <T> void addEntry(final GameRule<T> gameRule, final EntryFactory<T> factory) {
                    List<FormattedCharSequence> tooltip;
                    String narration;
                    Component readableName = Component.translatable(gameRule.getDescriptionId());
                    String descriptionKey = gameRule.getDescriptionId() + ".description";
                    Optional<MutableComponent> optionalDescription = Optional.of(Component.translatable(descriptionKey)).filter((v0) -> {
                        return ComponentUtils.isTranslationResolvable(v0);
                    });
                    if (!RuleList.matchesFilter(gameRule.id(), readableName.getString(), gameRule.category().label().getString(), optionalDescription, lowerCaseFilter)) {
                        return;
                    }
                    Component actualName = Component.literal(gameRule.id()).withStyle(ChatFormatting.YELLOW);
                    Component defaultValue = Component.translatable("editGamerule.default", Component.literal(gameRule.serialize(gameRule.defaultValue()))).withStyle(ChatFormatting.GRAY);
                    if (optionalDescription.isPresent()) {
                        ImmutableList.Builder<FormattedCharSequence> result = ImmutableList.builder().add(actualName.getVisualOrderText());
                        List<FormattedCharSequence> split = this.this$1.this$0.font.split(optionalDescription.get(), 150);
                        Objects.requireNonNull(result);
                        split.forEach((v1) -> {
                            r1.add(v1);
                        });
                        tooltip = result.add(defaultValue.getVisualOrderText()).build();
                        narration = optionalDescription.get().getString() + "\n" + defaultValue.getString();
                    } else {
                        tooltip = ImmutableList.of(actualName.getVisualOrderText(), defaultValue.getVisualOrderText());
                        narration = defaultValue.getString();
                    }
                    ((Map) entries.computeIfAbsent(gameRule.category(), k -> {
                        return new HashMap();
                    })).put(gameRule, factory.create(readableName, tooltip, narration, gameRule));
                }
            });
            entries.entrySet().stream().sorted(Map.Entry.comparingByKey(Comparator.comparing((v0) -> {
                return v0.getDescriptionId();
            }))).forEach(e -> {
                addEntry(new CategoryRuleEntry(this.this$0, ((GameRuleCategory) e.getKey()).label().withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW, ChatFormatting.UNDERLINE)));
                ((Map) e.getValue()).entrySet().stream().sorted(Map.Entry.comparingByKey(Comparator.comparing((v0) -> {
                    return v0.getDescriptionId();
                }))).forEach(v -> {
                    addEntry((RuleEntry) v.getValue());
                });
            });
        }

        private static boolean matchesFilter(final String gameRuleId, final String readableName, final String categoryName, final Optional<MutableComponent> optionalDescription, final String lowerCaseFilter) {
            return toLowerCaseMatchesFilter(gameRuleId, lowerCaseFilter) || toLowerCaseMatchesFilter(readableName, lowerCaseFilter) || toLowerCaseMatchesFilter(categoryName, lowerCaseFilter) || ((Boolean) optionalDescription.map(description -> {
                return Boolean.valueOf(toLowerCaseMatchesFilter(description.getString(), lowerCaseFilter));
            }).orElse(false)).booleanValue();
        }

        private static boolean toLowerCaseMatchesFilter(final String gameRuleId, final String lowerCaseFilter) {
            return gameRuleId.toLowerCase(Locale.ROOT).contains(lowerCaseFilter);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList, net.minecraft.client.gui.components.AbstractWidget
        public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
            super.extractWidgetRenderState(graphics);
            RuleEntry hovered = (RuleEntry) getHovered();
            if (hovered != null && hovered.tooltip != null) {
                graphics.setTooltipForNextFrame(hovered.tooltip, graphics.mouseX(), graphics.mouseY());
            }
        }
    }
}
