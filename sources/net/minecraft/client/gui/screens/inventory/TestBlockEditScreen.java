package net.minecraft.client.gui.screens.inventory;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetTestBlockPacket;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.state.properties.TestBlockMode;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/TestBlockEditScreen.class */
public class TestBlockEditScreen extends Screen {
    private static final List<TestBlockMode> MODES = List.of((Object[]) TestBlockMode.values());
    private static final Component TITLE = Component.translatable(Blocks.TEST_BLOCK.getDescriptionId());
    private static final Component MESSAGE_LABEL = Component.translatable("test_block.message");
    private final BlockPos position;
    private TestBlockMode mode;
    private String message;
    private EditBox messageEdit;

    public TestBlockEditScreen(final TestBlockEntity block) {
        super(TITLE);
        this.position = block.getBlockPos();
        this.mode = block.getMode();
        this.message = block.getMessage();
    }

    /* JADX WARN: Type inference failed for: r1v16, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v20, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.messageEdit = new EditBox(this.font, (this.width / 2) - 152, 80, 240, 20, Component.translatable("test_block.message"));
        this.messageEdit.setMaxLength(128);
        this.messageEdit.setValue(this.message);
        addRenderableWidget(this.messageEdit);
        updateMode(this.mode);
        addRenderableWidget(CycleButton.builder((v0) -> {
            return v0.getDisplayName();
        }, this.mode).withValues(MODES).displayOnlyValue().create(((this.width / 2) - 4) - 150, 185, 50, 20, TITLE, button, value -> {
            updateMode(value);
        }));
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button2 -> {
            onDone();
        }).bounds(((this.width / 2) - 4) - 150, 210, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button3 -> {
            onCancel();
        }).bounds((this.width / 2) + 4, 210, 150, 20).build());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (this.messageEdit != null) {
            setInitialFocus(this.messageEdit);
        } else {
            super.setInitialFocus();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 10, -1);
        if (this.mode != TestBlockMode.START) {
            graphics.text(this.font, MESSAGE_LABEL, (this.width / 2) - 153, 70, CommonColors.LIGHT_GRAY);
        }
        graphics.text(this.font, this.mode.getDetailedMessage(), (this.width / 2) - 153, 174, CommonColors.LIGHT_GRAY);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInGameUi() {
        return true;
    }

    private void onDone() {
        this.message = this.messageEdit.getValue();
        this.minecraft.getConnection().send(new ServerboundSetTestBlockPacket(this.position, this.mode, this.message));
        onClose();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        onCancel();
    }

    private void onCancel() {
        this.minecraft.gui.setScreen(null);
    }

    private void updateMode(final TestBlockMode value) {
        this.mode = value;
        this.messageEdit.setVisible(value != TestBlockMode.START);
    }
}
