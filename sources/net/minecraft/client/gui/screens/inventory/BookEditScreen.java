package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BookEditScreen.class */
public class BookEditScreen extends Screen {
    public static final int TEXT_WIDTH = 114;
    public static final int TEXT_HEIGHT = 126;
    public static final int IMAGE_WIDTH = 192;
    public static final int IMAGE_HEIGHT = 192;
    public static final int BACKGROUND_TEXTURE_WIDTH = 256;
    public static final int BACKGROUND_TEXTURE_HEIGHT = 256;
    private static final int MENU_BUTTON_MARGIN = 4;
    private static final int MENU_BUTTON_SIZE = 98;
    private static final int PAGE_BUTTON_Y = 157;
    private static final int PAGE_BACK_BUTTON_X = 43;
    private static final int PAGE_FORWARD_BUTTON_X = 116;
    private static final int PAGE_INDICATOR_TEXT_Y_OFFSET = 16;
    private static final int PAGE_INDICATOR_X_OFFSET = 148;
    private static final Component TITLE = Component.translatable("book.edit.title");
    private static final Component SIGN_BOOK_LABEL = Component.translatable("book.signButton");
    private final Player owner;
    private final ItemStack book;
    private final BookSignScreen signScreen;
    private int currentPage;
    private final List<String> pages;
    private PageButton forwardButton;
    private PageButton backButton;
    private final InteractionHand hand;
    private Component numberOfPages;
    private MultiLineEditBox page;

    public BookEditScreen(final Player owner, final ItemStack book, final InteractionHand hand, final WritableBookContent content) {
        super(TITLE);
        this.pages = new ArrayList();
        this.numberOfPages = CommonComponents.EMPTY;
        this.owner = owner;
        this.book = book;
        this.hand = hand;
        Stream<String> pages = content.getPages(Minecraft.getInstance().isTextFilteringEnabled());
        List<String> list = this.pages;
        Objects.requireNonNull(list);
        pages.forEach((v1) -> {
            r1.add(v1);
        });
        if (this.pages.isEmpty()) {
            this.pages.add(LocalTime.ROOT_LOCALE);
        }
        this.signScreen = new BookSignScreen(this, owner, hand, this.pages);
    }

    private int getNumPages() {
        return this.pages.size();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v26, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v31, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        int left = backgroundLeft();
        int top = backgroundTop();
        this.page = MultiLineEditBox.builder().setShowDecorations(false).setTextColor(-16777216).setCursorColor(-16777216).setShowBackground(false).setTextShadow(false).setX(((this.width - 114) / 2) - 8).setY(28).build(this.font, InputConstants.KEYCODE_Z, 134, CommonComponents.EMPTY);
        this.page.setCharacterLimit(1024);
        MultiLineEditBox multiLineEditBox = this.page;
        Objects.requireNonNull(this.font);
        multiLineEditBox.setLineLimit(TEXT_HEIGHT / 9);
        this.page.setValueListener(value -> {
            this.pages.set(this.currentPage, value);
        });
        addRenderableWidget(this.page);
        updatePageContent();
        this.numberOfPages = getPageNumberMessage();
        this.backButton = (PageButton) addRenderableWidget(new PageButton(left + 43, top + PAGE_BUTTON_Y, false, button -> {
            pageBack();
        }, true));
        this.forwardButton = (PageButton) addRenderableWidget(new PageButton(left + PAGE_FORWARD_BUTTON_X, top + PAGE_BUTTON_Y, true, button2 -> {
            pageForward();
        }, true));
        addRenderableWidget(Button.builder(SIGN_BOOK_LABEL, button3 -> {
            this.minecraft.gui.setScreen(this.signScreen);
        }).pos(((this.width / 2) - 98) - 2, menuControlsTop()).width(98).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button4 -> {
            this.minecraft.gui.setScreen(null);
            saveChanges();
        }).pos((this.width / 2) + 2, menuControlsTop()).width(98).build());
        updateButtonVisibility();
    }

    private int backgroundLeft() {
        return (this.width - 192) / 2;
    }

    private int backgroundTop() {
        return 2;
    }

    private int menuControlsTop() {
        return backgroundTop() + 192 + 2;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.page);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), getPageNumberMessage());
    }

    private Component getPageNumberMessage() {
        return Component.translatable("book.pageIndicator", Integer.valueOf(this.currentPage + 1), Integer.valueOf(getNumPages())).withColor(-16777216).withoutShadow();
    }

    private void pageBack() {
        if (this.currentPage > 0) {
            this.currentPage--;
            updatePageContent();
        }
        updateButtonVisibility();
    }

    private void pageForward() {
        if (this.currentPage < getNumPages() - 1) {
            this.currentPage++;
        } else {
            appendPageToBook();
            if (this.currentPage < getNumPages() - 1) {
                this.currentPage++;
            }
        }
        updatePageContent();
        updateButtonVisibility();
    }

    private void updatePageContent() {
        this.page.setValue(this.pages.get(this.currentPage), true);
        this.numberOfPages = getPageNumberMessage();
    }

    private void updateButtonVisibility() {
        this.backButton.setVisible(this.currentPage > 0);
        this.forwardButton.setVisible(this.currentPage < 99);
    }

    private void eraseEmptyTrailingPages() {
        ListIterator<String> pagesIt = this.pages.listIterator(this.pages.size());
        while (pagesIt.hasPrevious() && pagesIt.previous().isEmpty()) {
            pagesIt.remove();
        }
    }

    private void saveChanges() {
        eraseEmptyTrailingPages();
        updateLocalCopy();
        int slot = this.hand == InteractionHand.MAIN_HAND ? this.owner.getInventory().getSelectedSlot() : 40;
        this.minecraft.getConnection().send(new ServerboundEditBookPacket(slot, this.pages, Optional.empty()));
    }

    private void updateLocalCopy() {
        this.book.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(this.pages.stream().map((v0) -> {
            return Filterable.passThrough(v0);
        }).toList()));
    }

    private void appendPageToBook() {
        if (getNumPages() >= 100) {
            return;
        }
        this.pages.add(LocalTime.ROOT_LOCALE);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInGameUi() {
        return true;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        switch (event.shortcutKey()) {
            case InputConstants.KEYCODE_PAGEUP /* 1073741899 */:
                this.backButton.onPress(event);
                return true;
            case InputConstants.KEYCODE_PAGEDOWN /* 1073741902 */:
                this.forwardButton.onPress(event);
                return true;
            default:
                return super.keyPressed(event);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        visitText(graphics.textRenderer());
    }

    private void visitText(final ActiveTextCollector collector) {
        int left = backgroundLeft();
        int top = backgroundTop();
        collector.accept(TextAlignment.RIGHT, left + PAGE_INDICATOR_X_OFFSET, top + 16, this.numberOfPages);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BookViewScreen.BOOK_LOCATION, backgroundLeft(), backgroundTop(), 0.0f, 0.0f, 192, 192, 256, 256);
    }
}
