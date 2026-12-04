package net.minecraft.client.gui.screens.packs;

import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.SelectableEntry;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/TransferableSelectionList.class */
public class TransferableSelectionList extends ObjectSelectionList<Entry> {
    private static final Identifier SELECT_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("transferable_list/select_highlighted");
    private static final Identifier SELECT_SPRITE = Identifier.withDefaultNamespace("transferable_list/select");
    private static final Identifier UNSELECT_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("transferable_list/unselect_highlighted");
    private static final Identifier UNSELECT_SPRITE = Identifier.withDefaultNamespace("transferable_list/unselect");
    private static final Identifier MOVE_UP_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("transferable_list/move_up_highlighted");
    private static final Identifier MOVE_UP_SPRITE = Identifier.withDefaultNamespace("transferable_list/move_up");
    private static final Identifier MOVE_DOWN_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("transferable_list/move_down_highlighted");
    private static final Identifier MOVE_DOWN_SPRITE = Identifier.withDefaultNamespace("transferable_list/move_down");
    private static final Component INCOMPATIBLE_TITLE = Component.translatable("pack.incompatible");
    private static final Component INCOMPATIBLE_CONFIRM_TITLE = Component.translatable("pack.incompatible.confirm.title");
    private static final int ENTRY_PADDING = 2;
    private final Component title;
    private final PackSelectionScreen screen;

    public TransferableSelectionList(final Minecraft minecraft, final PackSelectionScreen screen, final int width, final int height, final Component title) {
        super(minecraft, width, height, 33, 36);
        this.screen = screen;
        this.title = title;
        this.centerListVertically = false;
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    public int getRowWidth() {
        return this.width - 4;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractSelectionList, net.minecraft.client.gui.components.AbstractScrollArea
    public int scrollBarX() {
        return getRight() - scrollbarWidth();
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (getSelected() != 0) {
            return ((Entry) getSelected()).keyPressed(event);
        }
        return super.keyPressed(event);
    }

    public void updateList(final Stream<PackSelectionModel.Entry> entries, final PackSelectionModel.EntryBase transferredEntry) {
        clearEntries();
        Component header = Component.empty().append(this.title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
        HeaderEntry headerEntry = new HeaderEntry(this, this.minecraft.font, header);
        Objects.requireNonNull(this.minecraft.font);
        addEntry(headerEntry, (int) (9.0f * 1.5f));
        setSelected(null);
        entries.forEach(e -> {
            PackEntry entry = new PackEntry(this, this.minecraft, this, e);
            addEntry(entry);
            if (transferredEntry != null && transferredEntry.getId().equals(e.getId())) {
                this.screen.setFocused(this);
                setFocused(entry);
            }
        });
        refreshScrollAmount();
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/TransferableSelectionList$Entry.class */
    public abstract class Entry extends ObjectSelectionList.Entry<Entry> {
        final /* synthetic */ TransferableSelectionList this$0;

        public abstract String getPackId();

        public Entry(final TransferableSelectionList this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement
        public int getWidth() {
            return super.getWidth() - (this.this$0.scrollable() ? this.this$0.scrollbarWidth() : 0);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/TransferableSelectionList$PackEntry.class */
    public class PackEntry extends Entry implements SelectableEntry {
        private static final int MAX_DESCRIPTION_WIDTH_PIXELS = 157;
        public static final int ICON_SIZE = 32;
        private final TransferableSelectionList parent;
        protected final Minecraft minecraft;
        private final PackSelectionModel.Entry pack;
        private final StringWidget nameWidget;
        private final MultiLineTextWidget descriptionWidget;
        final /* synthetic */ TransferableSelectionList this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public PackEntry(final TransferableSelectionList this$0, final Minecraft minecraft, final TransferableSelectionList parent, final PackSelectionModel.Entry pack) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.minecraft = minecraft;
            this.pack = pack;
            this.parent = parent;
            this.nameWidget = new StringWidget(pack.getTitle(), minecraft.font);
            this.descriptionWidget = new MultiLineTextWidget(ComponentUtils.mergeStyles(pack.getExtendedDescription(), Style.EMPTY.withColor(CommonColors.GRAY)), minecraft.font);
            this.descriptionWidget.setMaxRows(2);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return Component.translatable("narrator.select", this.pack.getTitle());
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            PackCompatibility compatibility = this.pack.getCompatibility();
            if (!compatibility.isCompatible()) {
                int x0 = getContentX() - 1;
                int y0 = getContentY() - 1;
                int x1 = getContentRight() + 1;
                int y1 = getContentBottom() + 1;
                graphics.fill(x0, y0, x1, y1, -8978432);
            }
            graphics.blit(GuiPipeline.TEXTURED, this.pack.getIconTexture(), getContentX(), getContentY(), 0.0f, 0.0f, 32, 32, 32, 32);
            if (!this.nameWidget.getMessage().equals(this.pack.getTitle())) {
                this.nameWidget.setMessage(this.pack.getTitle());
            }
            if (!this.descriptionWidget.getMessage().getContents().equals(this.pack.getExtendedDescription().getContents())) {
                this.descriptionWidget.setMessage(ComponentUtils.mergeStyles(this.pack.getExtendedDescription(), Style.EMPTY.withColor(CommonColors.GRAY)));
            }
            if (showHoverOverlay() && (hovered || (this.parent.getSelected() == this && this.parent.isFocused()))) {
                graphics.fill(getContentX(), getContentY(), getContentX() + 32, getContentY() + 32, -1601138544);
                int relX = graphics.mouseX() - getContentX();
                int relY = graphics.mouseY() - getContentY();
                if (!this.pack.getCompatibility().isCompatible()) {
                    this.nameWidget.setMessage(TransferableSelectionList.INCOMPATIBLE_TITLE);
                    this.descriptionWidget.setMessage(this.pack.getCompatibility().getDescription());
                }
                if (this.pack.canSelect()) {
                    if (mouseOverIcon(relX, relY, 32)) {
                        graphics.blitSprite(GuiPipeline.TEXTURED, TransferableSelectionList.SELECT_HIGHLIGHTED_SPRITE, getContentX(), getContentY(), 32, 32);
                        this.this$0.handleCursor(graphics);
                    } else {
                        graphics.blitSprite(GuiPipeline.TEXTURED, TransferableSelectionList.SELECT_SPRITE, getContentX(), getContentY(), 32, 32);
                    }
                } else {
                    if (this.pack.canUnselect()) {
                        if (mouseOverLeftHalf(relX, relY, 32)) {
                            graphics.blitSprite(GuiPipeline.TEXTURED, TransferableSelectionList.UNSELECT_HIGHLIGHTED_SPRITE, getContentX(), getContentY(), 32, 32);
                            this.this$0.handleCursor(graphics);
                        } else {
                            graphics.blitSprite(GuiPipeline.TEXTURED, TransferableSelectionList.UNSELECT_SPRITE, getContentX(), getContentY(), 32, 32);
                        }
                    }
                    if (this.pack.canMoveUp()) {
                        if (mouseOverTopRightQuarter(relX, relY, 32)) {
                            graphics.blitSprite(GuiPipeline.TEXTURED, TransferableSelectionList.MOVE_UP_HIGHLIGHTED_SPRITE, getContentX(), getContentY(), 32, 32);
                            this.this$0.handleCursor(graphics);
                        } else {
                            graphics.blitSprite(GuiPipeline.TEXTURED, TransferableSelectionList.MOVE_UP_SPRITE, getContentX(), getContentY(), 32, 32);
                        }
                    }
                    if (this.pack.canMoveDown()) {
                        if (mouseOverBottomRightQuarter(relX, relY, 32)) {
                            graphics.blitSprite(GuiPipeline.TEXTURED, TransferableSelectionList.MOVE_DOWN_HIGHLIGHTED_SPRITE, getContentX(), getContentY(), 32, 32);
                            this.this$0.handleCursor(graphics);
                        } else {
                            graphics.blitSprite(GuiPipeline.TEXTURED, TransferableSelectionList.MOVE_DOWN_SPRITE, getContentX(), getContentY(), 32, 32);
                        }
                    }
                }
            }
            this.nameWidget.setMaxWidth(MAX_DESCRIPTION_WIDTH_PIXELS - (this.this$0.scrollable() ? 6 : 0));
            this.nameWidget.setPosition(getContentX() + 32 + 2, getContentY() + 1);
            this.nameWidget.extractRenderState(graphics);
            this.descriptionWidget.setMaxWidth(MAX_DESCRIPTION_WIDTH_PIXELS - (this.this$0.scrollable() ? 6 : 0));
            this.descriptionWidget.setPosition(getContentX() + 32 + 2, getContentY() + 12);
            this.descriptionWidget.extractRenderState(graphics);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (event.isLeftMouse()) {
                if (showHoverOverlay()) {
                    int relX = ((int) event.x()) - getContentX();
                    int relY = ((int) event.y()) - getContentY();
                    if (this.pack.canSelect() && mouseOverIcon(relX, relY, 32)) {
                        handlePackSelection();
                        return true;
                    } else if (this.pack.canUnselect() && mouseOverLeftHalf(relX, relY, 32)) {
                        this.pack.unselect();
                        return true;
                    } else if (this.pack.canMoveUp() && mouseOverTopRightQuarter(relX, relY, 32)) {
                        this.pack.moveUp();
                        return true;
                    } else if (this.pack.canMoveDown() && mouseOverBottomRightQuarter(relX, relY, 32)) {
                        this.pack.moveDown();
                        return true;
                    } else {
                        return true;
                    }
                }
                return true;
            }
            return false;
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (event.isConfirmation()) {
                keyboardSelection();
                return true;
            }
            if (event.hasShiftDown()) {
                if (event.isUp()) {
                    keyboardMoveUp();
                    return true;
                } else if (event.isDown()) {
                    keyboardMoveDown();
                    return true;
                }
            }
            return super.keyPressed(event);
        }

        private boolean showHoverOverlay() {
            return (this.pack.isFixedPosition() && this.pack.isRequired()) ? false : true;
        }

        public void keyboardSelection() {
            if (this.pack.canSelect()) {
                handlePackSelection();
            } else if (this.pack.canUnselect()) {
                this.pack.unselect();
            }
        }

        private void keyboardMoveUp() {
            if (this.pack.canMoveUp()) {
                this.pack.moveUp();
            }
        }

        private void keyboardMoveDown() {
            if (this.pack.canMoveDown()) {
                this.pack.moveDown();
            }
        }

        private void handlePackSelection() {
            if (this.pack.getCompatibility().isCompatible()) {
                this.pack.select();
                return;
            }
            Component reason = this.pack.getCompatibility().getConfirmation();
            this.minecraft.gui.setScreen(new ConfirmScreen(result -> {
                this.minecraft.gui.setScreen(this.parent.screen);
                if (result) {
                    this.pack.select();
                }
            }, TransferableSelectionList.INCOMPATIBLE_CONFIRM_TITLE, reason));
        }

        @Override // net.minecraft.client.gui.screens.packs.TransferableSelectionList.Entry
        public String getPackId() {
            return this.pack.getId();
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean shouldTakeFocusAfterInteraction() {
            return this.this$0.children().stream().anyMatch(entry -> {
                return entry.getPackId().equals(getPackId());
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/TransferableSelectionList$HeaderEntry.class */
    public class HeaderEntry extends Entry {
        private final Font font;
        private final Component text;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public HeaderEntry(final TransferableSelectionList this$0, final Font font, final Component text) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.font = font;
            this.text = text;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            Font font = this.font;
            Component component = this.text;
            int x = getX() + (getWidth() / 2);
            int contentYMiddle = getContentYMiddle();
            Objects.requireNonNull(this.font);
            graphics.centeredText(font, component, x, contentYMiddle - (9 / 2), -1);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return this.text;
        }

        @Override // net.minecraft.client.gui.screens.packs.TransferableSelectionList.Entry
        public String getPackId() {
            return LocalTime.ROOT_LOCALE;
        }
    }
}
