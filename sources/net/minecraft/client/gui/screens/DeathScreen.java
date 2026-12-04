package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.reporting.DraftIconButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/DeathScreen.class */
public class DeathScreen extends Screen {
    private static final int TITLE_SCALE = 2;
    private int delayTicker;
    private final Component causeOfDeath;
    private final boolean hardcore;
    private final LocalPlayer player;
    private final Component deathScore;
    private final List<Button> exitButtons;
    private Button exitToTitleButton;

    public DeathScreen(final Component causeOfDeath, final boolean hardcore, final LocalPlayer player) {
        super(Component.translatable(hardcore ? "deathScreen.title.hardcore" : "deathScreen.title"));
        this.exitButtons = new ArrayList();
        this.causeOfDeath = causeOfDeath;
        this.hardcore = hardcore;
        this.player = player;
        Component scoreValue = Component.literal(Integer.toString(player.getScore())).withStyle(ChatFormatting.YELLOW);
        this.deathScore = Component.translatable("deathScreen.score.value", scoreValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r2v2, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.delayTicker = 0;
        this.exitButtons.clear();
        Component message = this.hardcore ? Component.translatable("deathScreen.spectate") : Component.translatable("deathScreen.respawn");
        this.exitButtons.add((Button) addRenderableWidget(Button.builder(message, button -> {
            this.player.respawn();
            button.active = false;
        }).bounds((this.width / 2) - 100, (this.height / 4) + 72, 200, 20).build()));
        this.exitToTitleButton = (Button) addRenderableWidget(new DraftIconButton((this.width / 2) - 100, (this.height / 4) + 96, 200, 20, Component.translatable("deathScreen.titleScreen"), button2 -> {
            this.minecraft.getReportingContext().draftReportHandled(this.minecraft, this, this::handleExitToTitleScreen, true, (v0) -> {
                return v0.isUnreportableLater();
            });
        }, PauseScreen.DRAFT_REPORT_TOOLTIP, (v0) -> {
            return v0.isUnreportableLater();
        }));
        this.exitButtons.add(this.exitToTitleButton);
        setButtonsActive(false);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    private void handleExitToTitleScreen() {
        if (this.hardcore) {
            exitToTitleScreen();
            return;
        }
        ConfirmScreen confirm = new TitleConfirmScreen(this, result -> {
            if (result) {
                exitToTitleScreen();
                return;
            }
            this.player.respawn();
            this.minecraft.gui.setScreen(null);
        }, Component.translatable("deathScreen.quit.confirm"), CommonComponents.EMPTY, Component.translatable("deathScreen.titleScreen"), Component.translatable("deathScreen.respawn"));
        this.minecraft.gui.setScreen(confirm);
        confirm.setDelay(20);
    }

    private void exitToTitleScreen() {
        if (this.minecraft.level != null) {
            this.minecraft.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
        }
        this.minecraft.disconnectWithSavingScreen();
        this.minecraft.gui.setScreen(new TitleScreen());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        visitText(graphics.textRenderer(GuiGraphicsExtractor.HoveredTextEffects.TOOLTIP_AND_CURSOR));
    }

    private void visitText(final ActiveTextCollector output) {
        ActiveTextCollector.Parameters normalParameters = output.defaultParameters();
        int middleLine = this.width / 2;
        output.defaultParameters(normalParameters.withScale(2.0f));
        output.accept(TextAlignment.CENTER, middleLine / 2, 30, this.title);
        output.defaultParameters(normalParameters);
        if (this.causeOfDeath != null) {
            output.accept(TextAlignment.CENTER, middleLine, 85, this.causeOfDeath);
        }
        output.accept(TextAlignment.CENTER, middleLine, 100, this.deathScore);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        extractDeathBackground(graphics, this.width, this.height);
    }

    private static void extractDeathBackground(final GuiGraphicsExtractor graphics, final int width, final int height) {
        graphics.fillGradient(0, 0, width, height, 1615855616, -1602211792);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.isLeftMouse()) {
            ActiveTextCollector.ClickableStyleFinder finder = new ActiveTextCollector.ClickableStyleFinder(getFont(), (int) event.x(), (int) event.y());
            visitText(finder);
            Style clickedStyle = finder.result();
            if (clickedStyle != null) {
                ClickEvent clickEvent = clickedStyle.getClickEvent();
                if (clickEvent instanceof ClickEvent.OpenUrl) {
                    ClickEvent.OpenUrl openUrl = (ClickEvent.OpenUrl) clickEvent;
                    return clickUrlAction(this.minecraft, this, openUrl.uri());
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isAllowedInPortal() {
        return true;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        this.delayTicker++;
        if (this.delayTicker == 20) {
            setButtonsActive(true);
        }
    }

    private void setButtonsActive(final boolean isActive) {
        for (Button button : this.exitButtons) {
            button.active = isActive;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/DeathScreen$TitleConfirmScreen.class */
    public static class TitleConfirmScreen extends ConfirmScreen {
        private final Screen previousScreen;

        public TitleConfirmScreen(final Screen previousScreen, final BooleanConsumer callback, final Component title, final Component message, final Component yesButton, final Component noButton) {
            super(callback, title, message, yesButton, noButton);
            this.previousScreen = previousScreen;
        }

        @Override // net.minecraft.client.gui.screens.Screen
        public void extractBackground(final GuiGraphicsExtractor graphics) {
            DeathScreen.extractDeathBackground(graphics, this.width, this.height);
        }

        @Override // net.minecraft.client.gui.screens.ConfirmScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (hasPressedEscape(event)) {
                this.minecraft.setScreenAndShow(this.previousScreen);
                return true;
            }
            return super.keyPressed(event);
        }
    }
}
