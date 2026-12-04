package net.minecraft.client.gui.screens.inventory;

import java.util.Objects;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/LecternScreen.class */
public class LecternScreen extends BookViewScreen implements MenuAccess<LecternMenu> {
    private static final int MENU_BUTTON_MARGIN = 4;
    private static final int MENU_BUTTON_SIZE = 98;
    private static final Component TAKE_BOOK_LABEL = Component.translatable("lectern.take_book");
    private final LecternMenu menu;
    private final ContainerListener listener = new ContainerListener(this) { // from class: net.minecraft.client.gui.screens.inventory.LecternScreen.1
        final /* synthetic */ LecternScreen this$0;

        {
            Objects.requireNonNull(this);
            this.this$0 = this;
        }

        @Override // net.minecraft.world.inventory.ContainerListener
        public void slotChanged(final AbstractContainerMenu container, final int slotIndex, final ItemStack itemStack) {
            this.this$0.bookChanged();
        }

        @Override // net.minecraft.world.inventory.ContainerListener
        public void dataChanged(final AbstractContainerMenu container, final int id, final int value) {
            if (id == 0) {
                this.this$0.pageChanged();
            }
        }
    };

    public LecternScreen(final LecternMenu menu, final Inventory inventory, final Component title) {
        this.menu = menu;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.gui.screens.inventory.MenuAccess
    public LecternMenu getMenu() {
        return this.menu;
    }

    @Override // net.minecraft.client.gui.screens.inventory.BookViewScreen, net.minecraft.client.gui.screens.Screen
    protected void init() {
        super.init();
        this.menu.addSlotListener(this.listener);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.player.closeContainer();
        super.onClose();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        super.removed();
        this.menu.removeSlotListener(this.listener);
    }

    /* JADX WARN: Type inference failed for: r1v3, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v8, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.inventory.BookViewScreen
    protected void createMenuControls() {
        if (this.minecraft.player.mayBuild()) {
            int buttonY = menuControlsTop();
            int middle = this.width / 2;
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
                onClose();
            }).pos((middle - 98) - 2, buttonY).width(98).build());
            addRenderableWidget(Button.builder(TAKE_BOOK_LABEL, button2 -> {
                sendButtonClick(3);
            }).pos(middle + 2, buttonY).width(98).build());
            return;
        }
        super.createMenuControls();
    }

    @Override // net.minecraft.client.gui.screens.inventory.BookViewScreen
    protected void pageBack() {
        sendButtonClick(1);
    }

    @Override // net.minecraft.client.gui.screens.inventory.BookViewScreen
    protected void pageForward() {
        sendButtonClick(2);
    }

    @Override // net.minecraft.client.gui.screens.inventory.BookViewScreen
    protected boolean forcePage(final int page) {
        if (page != this.menu.getPage()) {
            sendButtonClick(100 + page);
            return true;
        }
        return false;
    }

    private void sendButtonClick(final int button) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return false;
    }

    private void bookChanged() {
        ItemStack book = this.menu.getBook();
        setBookAccess((BookViewScreen.BookAccess) Objects.requireNonNullElse(BookViewScreen.BookAccess.fromItem(book), BookViewScreen.EMPTY_ACCESS));
    }

    private void pageChanged() {
        setPage(this.menu.getPage());
    }

    @Override // net.minecraft.client.gui.screens.inventory.BookViewScreen
    protected void closeContainerOnServer() {
        this.minecraft.player.closeContainer();
    }
}
