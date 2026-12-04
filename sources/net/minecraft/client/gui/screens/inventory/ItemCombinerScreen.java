package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/ItemCombinerScreen.class */
public abstract class ItemCombinerScreen<T extends ItemCombinerMenu> extends AbstractContainerScreen<T> implements ContainerListener {
    private final Identifier menuResource;

    protected abstract void extractErrorIcon(final GuiGraphicsExtractor graphics, final int xo, final int yo);

    public ItemCombinerScreen(final T menu, final Inventory inventory, final Component title, final Identifier menuResource) {
        super(menu, inventory, title);
        this.menuResource = menuResource;
    }

    protected void subInit() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        subInit();
        ((ItemCombinerMenu) this.menu).addSlotListener(this);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    public void removed() {
        super.removed();
        ((ItemCombinerMenu) this.menu).removeSlotListener(this);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, this.menuResource, this.leftPos, this.topPos, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);
        extractErrorIcon(graphics, this.leftPos, this.topPos);
    }

    @Override // net.minecraft.world.inventory.ContainerListener
    public void dataChanged(final AbstractContainerMenu container, final int id, final int value) {
    }

    public void slotChanged(final AbstractContainerMenu container, final int slotIndex, final ItemStack itemStack) {
    }
}
