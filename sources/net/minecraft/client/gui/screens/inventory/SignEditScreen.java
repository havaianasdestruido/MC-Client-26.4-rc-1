package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.PlainSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/SignEditScreen.class */
public class SignEditScreen extends AbstractSignEditScreen {
    private static final float MAGIC_BACKGROUND_SCALE = 3.9f;
    private static final int TEXTURE_WIDTH = 24;
    private static final int TEXTURE_HEIGHT = 26;
    private static final int POST_HEIGHT = 14;
    private static final int TEXT_Y_OFFSET = -26;
    private static final int TEXT_SPACING = 10;
    private final int displayedHeight;
    private final Identifier texture;

    public SignEditScreen(final SignBlockEntity sign, final SignTextSlot slot, final boolean shouldFilter) {
        super(sign, slot, shouldFilter);
        this.texture = Identifier.withDefaultNamespace("textures/gui/signs/" + this.woodType.name() + ".png");
        boolean isWallSign = PlainSignBlock.getAttachmentPoint(sign.getBlockState()) == PlainSignBlock.Attachment.WALL;
        this.displayedHeight = isWallSign ? 12 : 26;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen
    protected int getSignTextYOffset() {
        return TEXT_Y_OFFSET;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen
    protected void extractSignBackground(final GuiGraphicsExtractor graphics) {
        graphics.pose().scale((float) MAGIC_BACKGROUND_SCALE, (float) MAGIC_BACKGROUND_SCALE);
        graphics.blit(GuiPipeline.TEXTURED, this.texture, -12, -13, 0.0f, 0.0f, 24, this.displayedHeight, 24, 26);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen
    protected int getSignTextSpacing() {
        return 10;
    }
}
