package net.minecraft.client.gui.screens.debug;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/GameModeSwitcherScreen.class */
public class GameModeSwitcherScreen extends Screen {
    private static final int SPRITE_SHEET_WIDTH = 128;
    private static final int SPRITE_SHEET_HEIGHT = 128;
    private static final int SLOT_AREA = 26;
    private static final int SLOT_PADDING = 5;
    private static final int SLOT_AREA_PADDED = 31;
    private static final int HELP_TIPS_OFFSET_Y = 5;
    private final GameModeIcon previousHovered;
    private GameModeIcon currentlyHovered;
    private int firstMouseX;
    private int firstMouseY;
    private boolean setFirstMousePos;
    private final List<GameModeSlot> slots;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("gamemode_switcher/slot");
    private static final Identifier SELECTION_SPRITE = Identifier.withDefaultNamespace("gamemode_switcher/selection");
    private static final Identifier GAMEMODE_SWITCHER_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/gamemode_switcher.png");
    private static final int ALL_SLOTS_WIDTH = (GameModeIcon.values().length * 31) - 5;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/GameModeSwitcherScreen$GameModeIcon.class */
    public enum GameModeIcon {
        CREATIVE(Component.translatable("gameMode.creative"), GameType.CREATIVE, new ItemStack(Blocks.GRASS_BLOCK)),
        SURVIVAL(Component.translatable("gameMode.survival"), GameType.SURVIVAL, new ItemStack(Items.IRON_SWORD)),
        ADVENTURE(Component.translatable("gameMode.adventure"), GameType.ADVENTURE, new ItemStack(Items.BURIED_TREASURE_MAP)),
        SPECTATOR(Component.translatable("gameMode.spectator"), GameType.SPECTATOR, new ItemStack(Items.ENDER_EYE));
        
        private static final GameModeIcon[] VALUES = values();
        private static final int ICON_AREA = 16;
        private static final int ICON_TOP_LEFT = 5;
        private final Component name;
        private final GameType mode;
        private final ItemStack renderStack;

        GameModeIcon(final Component name, final GameType mode, final ItemStack renderStack) {
            this.name = name;
            this.mode = mode;
            this.renderStack = renderStack;
        }

        private void extractIcon(final GuiGraphicsExtractor graphics, final int x, final int y) {
            graphics.item(this.renderStack, x, y);
        }

        private GameModeIcon getNext() {
            switch (ordinal()) {
                case 0:
                    return SURVIVAL;
                case 1:
                    return ADVENTURE;
                case 2:
                    return SPECTATOR;
                case 3:
                    return CREATIVE;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        private static GameModeIcon getFromGameType(final GameType gameType) {
            switch (gameType) {
                case SPECTATOR:
                    return SPECTATOR;
                case SURVIVAL:
                    return SURVIVAL;
                case CREATIVE:
                    return CREATIVE;
                case ADVENTURE:
                    return ADVENTURE;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }
    }

    public GameModeSwitcherScreen() {
        super(GameNarrator.NO_TITLE);
        this.slots = new ArrayList();
        this.previousHovered = GameModeIcon.getFromGameType(getDefaultSelected());
        this.currentlyHovered = this.previousHovered;
    }

    private GameType getDefaultSelected() {
        MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
        GameType previous = gameMode.getPreviousPlayerMode();
        if (previous != null) {
            return previous;
        }
        return gameMode.getPlayerMode() == GameType.CREATIVE ? GameType.SURVIVAL : GameType.CREATIVE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.slots.clear();
        this.currentlyHovered = this.previousHovered;
        for (int i = 0; i < GameModeIcon.VALUES.length; i++) {
            GameModeIcon icon = GameModeIcon.VALUES[i];
            this.slots.add(new GameModeSlot(icon, ((this.width / 2) - (ALL_SLOTS_WIDTH / 2)) + (i * 31), (this.height / 2) - 31));
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        graphics.centeredText(this.font, this.currentlyHovered.name, this.width / 2, ((this.height / 2) - 31) - 20, -1);
        graphics.centeredText(this.font, getSelectNextHint(), this.width / 2, (this.height / 2) + 5, -1);
        if (!this.setFirstMousePos) {
            this.firstMouseX = graphics.mouseX();
            this.firstMouseY = graphics.mouseY();
            this.setFirstMousePos = true;
        }
        boolean sameAsFirstMousePos = this.firstMouseX == graphics.mouseX() && this.firstMouseY == graphics.mouseY();
        for (GameModeSlot slot : this.slots) {
            slot.extractRenderState(graphics);
            slot.setSelected(this.currentlyHovered == slot.icon);
            if (!sameAsFirstMousePos && slot.isMouseWithinSlot(graphics.mouseX(), graphics.mouseY())) {
                this.currentlyHovered = slot.icon;
            }
        }
    }

    private MutableComponent getSelectNextHint() {
        return Component.translatable("debug.gamemodes.select_next", this.minecraft.options.keyDebugSwitchGameMode.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.AQUA));
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void updateNarrationState(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.currentlyHovered.name);
        output.add(NarratedElementType.USAGE, getSelectNextHint());
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        int xo = (this.width / 2) - 62;
        int yo = ((this.height / 2) - 31) - 27;
        graphics.blit(GuiPipeline.TEXTURED, GAMEMODE_SWITCHER_LOCATION, xo, yo, 0.0f, 0.0f, 125, 75, 128, 128);
    }

    private void switchToHoveredGameMode() {
        switchToHoveredGameMode(this.minecraft, this.currentlyHovered);
    }

    private static void switchToHoveredGameMode(final Minecraft minecraft, final GameModeIcon toGameMode) {
        if (!minecraft.canSwitchGameMode()) {
            return;
        }
        GameModeIcon currentGameMode = GameModeIcon.getFromGameType(minecraft.gameMode.getPlayerMode());
        if (toGameMode != currentGameMode && GameModeCommand.PERMISSION_CHECK.check(minecraft.player.permissions())) {
            minecraft.player.connection.send(new ServerboundChangeGameModePacket(toGameMode.mode));
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.minecraft.options.keyDebugSwitchGameMode.matches(event)) {
            this.setFirstMousePos = false;
            this.currentlyHovered = this.currentlyHovered.getNext();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyReleased(final KeyEvent event) {
        if (this.minecraft.options.keyDebugModifier.matches(event)) {
            switchToHoveredGameMode();
            this.minecraft.gui.setScreen(null);
            return true;
        }
        return super.keyReleased(event);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (this.minecraft.options.keyDebugModifier.matchesMouse(event)) {
            switchToHoveredGameMode();
            this.minecraft.gui.setScreen(null);
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/GameModeSwitcherScreen$GameModeSlot.class */
    public static class GameModeSlot extends AbstractWidget {
        private final GameModeIcon icon;
        private boolean isSelected;

        public GameModeSlot(final GameModeIcon icon, final int x, final int y) {
            super(x, y, 26, 26, icon.name);
            this.icon = icon;
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
            extractSlot(graphics);
            if (this.isSelected) {
                extractSelection(graphics);
            }
            this.icon.extractIcon(graphics, getX() + 5, getY() + 5);
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        public void updateWidgetNarration(final NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }

        private boolean isMouseWithinSlot(final double mouseX, final double mouseY) {
            return areCoordinatesInRectangle(mouseX, mouseY);
        }

        public void setSelected(final boolean isSelected) {
            this.isSelected = isSelected;
        }

        private void extractSlot(final GuiGraphicsExtractor graphics) {
            graphics.blitSprite(GuiPipeline.TEXTURED, GameModeSwitcherScreen.SLOT_SPRITE, getX(), getY(), 26, 26);
        }

        private void extractSelection(final GuiGraphicsExtractor graphics) {
            graphics.blitSprite(GuiPipeline.TEXTURED, GameModeSwitcherScreen.SELECTION_SPRITE, getX(), getY(), 26, 26);
        }
    }
}
