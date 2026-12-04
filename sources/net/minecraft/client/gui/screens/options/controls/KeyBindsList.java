package net.minecraft.client.gui.screens.options.controls;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.CommonColors;
import org.apache.commons.lang3.ArrayUtils;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/controls/KeyBindsList.class */
public class KeyBindsList extends ContainerObjectSelectionList<Entry> {
    private static final int ITEM_HEIGHT = 20;
    private final KeyBindsScreen keyBindsScreen;
    private int maxNameWidth;

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/controls/KeyBindsList$Entry.class */
    public static abstract class Entry extends ContainerObjectSelectionList.Entry<Entry> {
        public abstract void refreshEntry();
    }

    public KeyBindsList(final KeyBindsScreen keyBindsScreen, final Minecraft minecraft) {
        super(minecraft, keyBindsScreen.width, keyBindsScreen.layout.getContentHeight(), keyBindsScreen.layout.getHeaderHeight(), 20);
        this.keyBindsScreen = keyBindsScreen;
        KeyMapping[] keyMappings = (KeyMapping[]) ArrayUtils.clone(minecraft.options.keyMappings);
        Arrays.sort(keyMappings);
        KeyMapping.Category previousCategory = null;
        for (KeyMapping key : keyMappings) {
            KeyMapping.Category category = key.getCategory();
            if (category != previousCategory) {
                previousCategory = category;
                addEntry(new CategoryEntry(this, category));
            }
            Component name = Component.translatable(key.getName());
            int width = minecraft.font.width(name);
            if (width > this.maxNameWidth) {
                this.maxNameWidth = width;
            }
            addEntry(new KeyEntry(this, key, name));
        }
    }

    public void resetMappingAndUpdateButtons() {
        KeyMapping.resetMapping();
        refreshEntries();
        this.keyBindsScreen.updateResetAllButton();
    }

    public void refreshEntries() {
        children().forEach((v0) -> {
            v0.refreshEntry();
        });
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/controls/KeyBindsList$CategoryEntry.class */
    public class CategoryEntry extends Entry {
        private final FocusableTextWidget categoryName;
        final /* synthetic */ KeyBindsList this$0;

        public CategoryEntry(final KeyBindsList this$0, final KeyMapping.Category category) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.categoryName = FocusableTextWidget.builder(category.label().copy().withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD), this$0.minecraft.font).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS).build();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            this.categoryName.setPosition((this.this$0.width / 2) - (this.categoryName.getWidth() / 2), getContentBottom() - this.categoryName.getHeight());
            this.categoryName.extractRenderState(graphics);
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return List.of(this.categoryName);
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return List.of(this.categoryName);
        }

        @Override // net.minecraft.client.gui.screens.options.controls.KeyBindsList.Entry
        public void refreshEntry() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/controls/KeyBindsList$KeyEntry.class */
    public class KeyEntry extends Entry {
        private static final Component RESET_BUTTON_TITLE = Component.translatable("controls.reset");
        private static final int PADDING = 10;
        private final KeyMapping key;
        private final Component name;
        private final Button changeButton;
        private final Button resetButton;
        private boolean hasCollision;
        final /* synthetic */ KeyBindsList this$0;

        /* JADX WARN: Type inference failed for: r1v11, types: [net.minecraft.client.gui.components.Button$Builder] */
        /* JADX WARN: Type inference failed for: r1v6, types: [net.minecraft.client.gui.components.Button$Builder] */
        private KeyEntry(final KeyBindsList this$0, final KeyMapping key, final Component name) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.hasCollision = false;
            this.key = key;
            this.name = name;
            this.changeButton = Button.builder(name, button -> {
                this$0.keyBindsScreen.selectedKey = key;
                this$0.resetMappingAndUpdateButtons();
            }).bounds(0, 0, 75, 20).createNarration(defaultNarrationSupplier -> {
                if (key.isUnbound()) {
                    return Component.translatable("narrator.controls.unbound", name);
                }
                return Component.translatable("narrator.controls.bound", name, defaultNarrationSupplier.get());
            }).build();
            this.resetButton = Button.builder(RESET_BUTTON_TITLE, button2 -> {
                key.setKey(key.getDefaultKey());
                this$0.resetMappingAndUpdateButtons();
            }).bounds(0, 0, 50, 20).createNarration(defaultNarrationSupplier2 -> {
                return Component.translatable("narrator.controls.reset", name);
            }).build();
            refreshEntry();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            updateChangeButtonMessage();
            int resetButtonX = (this.this$0.scrollBarX() - this.resetButton.getWidth()) - 10;
            int buttonY = getContentY() - 2;
            this.resetButton.setPosition(resetButtonX, buttonY);
            this.resetButton.extractRenderState(graphics);
            int changeButtonX = (resetButtonX - 5) - this.changeButton.getWidth();
            this.changeButton.setPosition(changeButtonX, buttonY);
            this.changeButton.extractRenderState(graphics);
            Font font = this.this$0.minecraft.font;
            Component component = this.name;
            int contentX = getContentX();
            int contentYMiddle = getContentYMiddle();
            Objects.requireNonNull(this.this$0.minecraft.font);
            graphics.text(font, component, contentX, contentYMiddle - (9 / 2), -1);
            if (this.hasCollision) {
                int stripeLeft = this.changeButton.getX() - 6;
                graphics.fill(stripeLeft, getContentY() - 1, stripeLeft + 3, getContentBottom(), CommonColors.YELLOW);
            }
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.changeButton, this.resetButton);
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of(this.changeButton, this.resetButton);
        }

        @Override // net.minecraft.client.gui.screens.options.controls.KeyBindsList.Entry
        public void refreshEntry() {
            KeyMapping[] keyMappingArr;
            this.resetButton.active = !this.key.isDefault();
            this.hasCollision = false;
            MutableComponent tooltip = Component.empty();
            if (!this.key.isUnbound()) {
                for (KeyMapping otherKey : this.this$0.minecraft.options.keyMappings) {
                    if (otherKey != this.key && this.key.same(otherKey) && (!otherKey.isDefault() || !this.key.isDefault())) {
                        if (this.hasCollision) {
                            tooltip.append(ComponentUtils.DEFAULT_SEPARATOR_TEXT);
                        }
                        this.hasCollision = true;
                        tooltip.append(Component.translatable(otherKey.getName()));
                    }
                }
            }
            if (this.hasCollision) {
                this.changeButton.setTooltip(Tooltip.create(Component.translatable("controls.keybinds.duplicateKeybinds", tooltip)));
            } else {
                this.changeButton.setTooltip(null);
            }
            updateChangeButtonMessage();
        }

        private void updateChangeButtonMessage() {
            Component message = this.key.getTranslatedKeyMessage();
            if (this.hasCollision) {
                message = Component.literal("[ ").append(message.copy().withStyle(ChatFormatting.WHITE)).append(" ]").withStyle(ChatFormatting.YELLOW);
            }
            if (this.this$0.keyBindsScreen.selectedKey == this.key) {
                message = Component.literal("> ").append(message.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE)).append(" <").withStyle(ChatFormatting.YELLOW);
            }
            this.changeButton.setMessage(message);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    public int getRowWidth() {
        return 340;
    }
}
