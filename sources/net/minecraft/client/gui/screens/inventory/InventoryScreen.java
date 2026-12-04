package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/InventoryScreen.class */
public class InventoryScreen extends AbstractRecipeBookScreen<InventoryMenu> {
    private boolean buttonClicked;
    private final EffectsInInventory effects;

    public InventoryScreen(final Player player) {
        super(player.inventoryMenu, new CraftingRecipeBookComponent(player.inventoryMenu), player.getInventory(), Component.translatable("container.crafting"));
        player.containerMenu = player.inventoryMenu;
        this.titleLabelX = 97;
        this.effects = new EffectsInInventory(this);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen, net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void containerTick() {
        super.containerTick();
        if (this.minecraft.player.hasInfiniteMaterials()) {
            this.minecraft.gui.setScreen(new CreativeModeInventoryScreen(this.minecraft.player, this.minecraft.player.connection.enabledFeatures(), this.minecraft.options.operatorItemsTab().get().booleanValue()));
        }
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen
    protected ScreenPosition getRecipeBookButtonPosition() {
        return new ScreenPosition(this.leftPos + 104, (this.height / 2) - 22);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen
    protected int getRecipeBookButtonTabOrderGroup() {
        return 9;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen
    protected void onRecipeBookButtonClick() {
        this.buttonClicked = true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void extractLabels(final GuiGraphicsExtractor graphics) {
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, CommonColors.DARK_GRAY, false);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen, net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        this.effects.extractRenderState(graphics);
        super.extractRenderState(graphics);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean showsActiveEffects() {
        return this.effects.canSeeEffects();
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen
    protected boolean isBiggerResultSlot() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int xo = this.leftPos;
        int yo = this.topPos;
        graphics.blit(GuiPipeline.TEXTURED, INVENTORY_LOCATION, xo, yo, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);
        EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, xo + 26, yo + 8, xo + 75, yo + 78, 30.0f, 0.0625f, this.minecraft.player);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (this.buttonClicked) {
            this.buttonClicked = false;
            return true;
        }
        return super.mouseReleased(event);
    }
}
