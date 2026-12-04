package net.minecraft.client.gui.spectator;

import com.google.common.base.MoreObjects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.spectator.categories.SpectatorPage;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:net/minecraft/client/gui/spectator/SpectatorMenu.class */
public class SpectatorMenu {
    private static final int MAX_PER_PAGE = 8;
    private final SpectatorMenuListener listener;
    private int page;
    private static final Identifier CLOSE_SPRITE = Identifier.withDefaultNamespace("spectator/close");
    private static final Identifier SCROLL_LEFT_SPRITE = Identifier.withDefaultNamespace("spectator/scroll_left");
    private static final Identifier SCROLL_RIGHT_SPRITE = Identifier.withDefaultNamespace("spectator/scroll_right");
    private static final SpectatorMenuItem CLOSE_ITEM = new CloseSpectatorItem();
    private static final SpectatorMenuItem SCROLL_LEFT = new ScrollMenuItem(-1, true);
    private static final SpectatorMenuItem SCROLL_RIGHT_ENABLED = new ScrollMenuItem(1, true);
    private static final SpectatorMenuItem SCROLL_RIGHT_DISABLED = new ScrollMenuItem(1, false);
    private static final Component CLOSE_MENU_TEXT = Component.translatable("spectatorMenu.close");
    private static final Component PREVIOUS_PAGE_TEXT = Component.translatable("spectatorMenu.previous_page");
    private static final Component NEXT_PAGE_TEXT = Component.translatable("spectatorMenu.next_page");
    public static final SpectatorMenuItem EMPTY_SLOT = new SpectatorMenuItem() { // from class: net.minecraft.client.gui.spectator.SpectatorMenu.1
        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public void selectItem(final SpectatorMenu menu) {
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public Component getName() {
            return CommonComponents.EMPTY;
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public void extractIcon(final GuiGraphicsExtractor graphics, final float brightness, final float alpha) {
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public boolean isEnabled() {
            return false;
        }
    };
    private int selectedSlot = -1;
    private SpectatorMenuCategory category = new RootSpectatorMenuCategory();

    public SpectatorMenu(final SpectatorMenuListener listener) {
        this.listener = listener;
    }

    public SpectatorMenuItem getItem(final int slot) {
        int index = slot + (this.page * 6);
        if (this.page > 0 && slot == 0) {
            return SCROLL_LEFT;
        }
        if (slot == 7) {
            if (index < this.category.getItems().size()) {
                return SCROLL_RIGHT_ENABLED;
            }
            return SCROLL_RIGHT_DISABLED;
        } else if (slot == 8) {
            return CLOSE_ITEM;
        } else {
            if (index < 0 || index >= this.category.getItems().size()) {
                return EMPTY_SLOT;
            }
            return (SpectatorMenuItem) MoreObjects.firstNonNull(this.category.getItems().get(index), EMPTY_SLOT);
        }
    }

    public List<SpectatorMenuItem> getItems() {
        List<SpectatorMenuItem> items = new ArrayList<>();
        for (int i = 0; i <= 8; i++) {
            items.add(getItem(i));
        }
        return items;
    }

    public SpectatorMenuItem getSelectedItem() {
        return getItem(this.selectedSlot);
    }

    public SpectatorMenuCategory getSelectedCategory() {
        return this.category;
    }

    public void selectSlot(final int slot) {
        SpectatorMenuItem item = getItem(slot);
        if (item != EMPTY_SLOT) {
            if (this.selectedSlot == slot && item.isEnabled()) {
                item.selectItem(this);
            } else {
                this.selectedSlot = slot;
            }
        }
    }

    public void exit() {
        this.listener.onSpectatorMenuClosed(this);
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }

    public void selectCategory(final SpectatorMenuCategory category) {
        this.category = category;
        this.selectedSlot = -1;
        this.page = 0;
    }

    public SpectatorPage getCurrentPage() {
        return new SpectatorPage(getItems(), this.selectedSlot);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/spectator/SpectatorMenu$CloseSpectatorItem.class */
    private static class CloseSpectatorItem implements SpectatorMenuItem {
        private CloseSpectatorItem() {
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public void selectItem(final SpectatorMenu menu) {
            menu.exit();
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public Component getName() {
            return SpectatorMenu.CLOSE_MENU_TEXT;
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public void extractIcon(final GuiGraphicsExtractor graphics, final float brightness, final float alpha) {
            graphics.blitSprite(GuiPipeline.TEXTURED, SpectatorMenu.CLOSE_SPRITE, 0, 0, 16, 16, ARGB.colorFromFloat(alpha, brightness, brightness, brightness));
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public boolean isEnabled() {
            return true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/spectator/SpectatorMenu$ScrollMenuItem.class */
    private static class ScrollMenuItem implements SpectatorMenuItem {
        private final int direction;
        private final boolean enabled;

        public ScrollMenuItem(final int direction, final boolean enabled) {
            this.direction = direction;
            this.enabled = enabled;
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public void selectItem(final SpectatorMenu menu) {
            menu.page += this.direction;
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public Component getName() {
            return this.direction < 0 ? SpectatorMenu.PREVIOUS_PAGE_TEXT : SpectatorMenu.NEXT_PAGE_TEXT;
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public void extractIcon(final GuiGraphicsExtractor graphics, final float brightness, final float alpha) {
            int color = ARGB.colorFromFloat(alpha, brightness, brightness, brightness);
            if (this.direction < 0) {
                graphics.blitSprite(GuiPipeline.TEXTURED, SpectatorMenu.SCROLL_LEFT_SPRITE, 0, 0, 16, 16, color);
            } else {
                graphics.blitSprite(GuiPipeline.TEXTURED, SpectatorMenu.SCROLL_RIGHT_SPRITE, 0, 0, 16, 16, color);
            }
        }

        @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
        public boolean isEnabled() {
            return this.enabled;
        }
    }
}
