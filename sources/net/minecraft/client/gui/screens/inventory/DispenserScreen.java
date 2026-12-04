package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DispenserMenu;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/DispenserScreen.class */
public class DispenserScreen extends AbstractContainerScreen<DispenserMenu> {
    private static final Identifier CONTAINER_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/dispenser.png");

    public DispenserScreen(final DispenserMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        graphics.blit(GuiPipeline.TEXTURED, CONTAINER_LOCATION, xo, yo, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);
    }
}
