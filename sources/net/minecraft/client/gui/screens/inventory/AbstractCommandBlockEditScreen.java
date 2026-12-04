package net.minecraft.client.gui.screens.inventory;

import java.util.Objects;
import net.minecraft.SharedConstants;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/AbstractCommandBlockEditScreen.class */
public abstract class AbstractCommandBlockEditScreen extends Screen {
    private static final Component SET_COMMAND_LABEL = Component.translatable("advMode.setCommand");
    private static final Component COMMAND_LABEL = Component.translatable("advMode.command");
    private static final Component PREVIOUS_OUTPUT_LABEL = Component.translatable("advMode.previousOutput");
    protected EditBox commandEdit;
    protected EditBox previousEdit;
    protected Button doneButton;
    protected Button cancelButton;
    protected CycleButton<Boolean> outputButton;
    private CommandSuggestions commandSuggestions;

    protected abstract BaseCommandBlock getCommandBlock();

    protected abstract int getPreviousY();

    protected abstract void populateAndSendPacket();

    public AbstractCommandBlockEditScreen() {
        super(GameNarrator.NO_TITLE);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (!getCommandBlock().isValid()) {
            onClose();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r2v13, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v9, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        boolean trackOutput = getCommandBlock().isTrackOutput();
        this.commandEdit = new EditBox(this, this.font, (this.width / 2) - 150, 50, 300, 20, Component.translatable("advMode.command")) { // from class: net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen.1
            final /* synthetic */ AbstractCommandBlockEditScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // net.minecraft.client.gui.components.EditBox, net.minecraft.client.gui.components.AbstractWidget
            public MutableComponent createNarrationMessage() {
                return super.createNarrationMessage().append(this.this$0.commandSuggestions.getNarrationMessage());
            }
        };
        this.commandEdit.setMaxLength(SharedConstants.MAX_USER_INPUT_COMMAND_LENGTH);
        this.commandEdit.setResponder(this::onEdited);
        addWidget(this.commandEdit);
        this.previousEdit = new EditBox(this.font, (this.width / 2) - 150, getPreviousY(), 276, 20, Component.translatable("advMode.previousOutput"));
        this.previousEdit.setMaxLength(SharedConstants.MAX_USER_INPUT_COMMAND_LENGTH);
        this.previousEdit.setEditable(false);
        this.previousEdit.setValue("-");
        addWidget(this.previousEdit);
        this.outputButton = (CycleButton) addRenderableWidget(CycleButton.booleanBuilder(Component.literal("O"), Component.literal("X"), trackOutput).displayOnlyValue().create(((this.width / 2) + 150) - 20, getPreviousY(), 20, 20, Component.translatable("advMode.trackOutput"), button, value -> {
            BaseCommandBlock commandBlock = getCommandBlock();
            commandBlock.setTrackOutput(value.booleanValue());
            updatePreviousOutput(value.booleanValue());
        }));
        addExtraControls();
        this.doneButton = (Button) addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button2 -> {
            onDone();
        }).bounds(((this.width / 2) - 4) - 150, (this.height / 4) + 120 + 12, 150, 20).build());
        this.cancelButton = (Button) addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button3 -> {
            onClose();
        }).bounds((this.width / 2) + 4, (this.height / 4) + 120 + 12, 150, 20).build());
        this.commandSuggestions = new CommandSuggestions(this.minecraft, this, this.commandEdit, this.font, true, true, 0, 7, false, ChunkSkyLightSources.NEGATIVE_INFINITY);
        this.commandSuggestions.setAllowSuggestions(true);
        this.commandSuggestions.updateCommandInfo();
        updatePreviousOutput(trackOutput);
    }

    protected void addExtraControls() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.commandEdit);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public Component getUsageNarration() {
        if (this.commandSuggestions.isVisible()) {
            return this.commandSuggestions.getUsageNarration();
        }
        return super.getUsageNarration();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void resize(final int width, final int height) {
        String oldText = this.commandEdit.getValue();
        init(width, height);
        this.commandEdit.setValue(oldText);
        this.commandSuggestions.updateCommandInfo();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updatePreviousOutput(final boolean isTracking) {
        this.previousEdit.setValue(isTracking ? getCommandBlock().getLastOutput().getString() : "-");
    }

    protected void onDone() {
        populateAndSendPacket();
        BaseCommandBlock commandBlock = getCommandBlock();
        if (!commandBlock.isTrackOutput()) {
            commandBlock.setLastOutput(null);
        }
        this.minecraft.gui.setScreen(null);
    }

    private void onEdited(final String value) {
        this.commandSuggestions.updateCommandInfo();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInGameUi() {
        return true;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.commandSuggestions.keyPressed(event) || super.keyPressed(event)) {
            return true;
        }
        if (event.isConfirmation()) {
            onDone();
            return true;
        }
        return false;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        if (this.commandSuggestions.mouseScrolled(scrollY)) {
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.commandSuggestions.mouseClicked(event)) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, SET_COMMAND_LABEL, this.width / 2, 20, -1);
        graphics.text(this.font, COMMAND_LABEL, ((this.width / 2) - 150) + 1, 40, CommonColors.LIGHT_GRAY);
        this.commandEdit.extractRenderState(graphics);
        if (!this.previousEdit.getValue().isEmpty()) {
            Objects.requireNonNull(this.font);
            int y = 75 + ((((5 * 9) + 1) + getPreviousY()) - 135);
            graphics.text(this.font, PREVIOUS_OUTPUT_LABEL, ((this.width / 2) - 150) + 1, y + 4, CommonColors.LIGHT_GRAY);
            this.previousEdit.extractRenderState(graphics);
        }
        this.commandSuggestions.extractRenderState(graphics);
    }
}
