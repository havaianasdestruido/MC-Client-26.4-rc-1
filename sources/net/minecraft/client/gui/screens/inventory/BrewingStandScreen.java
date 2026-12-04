package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.Slot;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BrewingStandScreen.class */
public class BrewingStandScreen extends AbstractContainerScreen<BrewingStandMenu> {
    private static final Identifier FUEL_LENGTH_SPRITE = Identifier.withDefaultNamespace("container/brewing_stand/fuel_length");
    private static final Identifier BREW_PROGRESS_SPRITE = Identifier.withDefaultNamespace("container/brewing_stand/brew_progress");
    private static final Identifier BUBBLES_SPRITE = Identifier.withDefaultNamespace("container/brewing_stand/bubbles");
    private static final Identifier BREWING_STAND_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/brewing_stand.png");
    private static final int[] BUBBLELENGTHS = {29, 24, 20, 16, 11, 6, 0};

    public BrewingStandScreen(final BrewingStandMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    protected int getTabOrderGroup(final Slot.Section section) {
        if (section == Slot.Section.FUEL) {
            return 3;
        }
        return super.getTabOrderGroup(section);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        graphics.blit(GuiPipeline.TEXTURED, BREWING_STAND_LOCATION, xo, yo, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);
        int fuel = ((BrewingStandMenu) this.menu).getFuel();
        int totalFuel = ((BrewingStandMenu) this.menu).getTotalFuel();
        int fuelLength = totalFuel > 0 ? Math.clamp(Mth.positiveCeilDiv(18 * fuel, totalFuel), 0, 18) : 0;
        if (fuelLength > 0) {
            graphics.blitSprite(GuiPipeline.TEXTURED, FUEL_LENGTH_SPRITE, 18, 4, 0, 0, xo + 60, yo + 44, fuelLength, 4);
        }
        int tickCount = ((BrewingStandMenu) this.menu).getBrewingTicks();
        int totalTickCount = ((BrewingStandMenu) this.menu).getTotalBrewingTicks();
        if (tickCount > 0 && totalTickCount > 0) {
            int length = (int) (28.0f * (1.0f - (tickCount / totalTickCount)));
            if (length > 0) {
                graphics.blitSprite(GuiPipeline.TEXTURED, BREW_PROGRESS_SPRITE, 9, 28, 0, 0, xo + 97, yo + 16, 9, length);
            }
            int length2 = BUBBLELENGTHS[(tickCount / 2) % 7];
            if (length2 > 0) {
                graphics.blitSprite(GuiPipeline.TEXTURED, BUBBLES_SPRITE, 12, 29, 0, 29 - length2, xo + 63, ((yo + 14) + 29) - length2, 12, length2);
            }
        }
    }
}
