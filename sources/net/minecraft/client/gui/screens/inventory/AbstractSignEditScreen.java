package net.minecraft.client.gui.screens.inventory;

import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.properties.WoodType;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/AbstractSignEditScreen.class */
public abstract class AbstractSignEditScreen extends Screen {
    private final HeaderAndFooterLayout layout;
    private static final int LINE_COUNT = 4;
    protected final SignBlockEntity sign;
    private final SignText.Mutable text;
    private final String[] messages;
    private final SignTextSlot slot;
    private final int textColor;
    protected final WoodType woodType;
    private final SignLineEditBox[] signLines;
    private final LinearLayout content;

    protected abstract void extractSignBackground(GuiGraphicsExtractor graphics);

    protected abstract int getSignTextYOffset();

    protected abstract int getSignTextSpacing();

    public AbstractSignEditScreen(final SignBlockEntity sign, final SignTextSlot slot, final boolean shouldFilter) {
        this(sign, slot, shouldFilter, Component.translatable("sign.edit"));
    }

    public AbstractSignEditScreen(final SignBlockEntity sign, final SignTextSlot slot, final boolean shouldFilter, final Component title) {
        super(title);
        this.layout = new HeaderAndFooterLayout(this);
        this.text = SignText.EMPTY.asMutable();
        this.messages = new String[4];
        this.content = LinearLayout.vertical();
        this.sign = sign;
        SignText currentText = sign.getText(slot);
        List<Component> currentLines = currentText.getMessages(shouldFilter);
        this.slot = slot;
        this.woodType = SignBlock.getWoodType(sign.getBlockState().getBlock());
        this.textColor = (currentText.hasGlowingText() ? AbstractSignRenderer.BRIGHT_TEXT_COLORS : AbstractSignRenderer.DARK_TEXT_COLORS).pick(currentText.getColor()).intValue();
        this.text.setColor(currentText.getColor()).setTextGlowing(currentText.hasGlowingText());
        int i = 0;
        while (i < 4) {
            String stringifiedLine = i < currentLines.size() ? currentLines.get(i).getString() : LocalTime.ROOT_LOCALE;
            this.messages[i] = stringifiedLine;
            this.text.setLine(i, Component.literal(stringifiedLine));
            i++;
        }
        this.signLines = new SignLineEditBox[4];
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(this.title, this.minecraft.font);
        this.layout.addToContents(this.content);
        this.content.defaultCellSetting().alignHorizontallyCenter();
        for (int i = 0; i < 4; i++) {
            this.signLines[i] = new SignLineEditBox(this, getLineWidth(this.messages[i]), getSignTextSpacing());
            this.signLines[i].setBordered(false);
            this.signLines[i].setMaxLength(384);
            this.signLines[i].setValue(this.messages[i]);
            this.signLines[i].setTextColor(this.textColor);
            this.signLines[i].setCentered(true);
            this.signLines[i].setTextShadow(false);
            this.signLines[i].addFormatter(line, i2 -> {
                return Language.getInstance().getVisualOrder(FormattedText.of(line));
            });
            int index = i;
            this.signLines[i].setResponder(message -> {
                setMessage(index, message);
            });
            this.signLines[i].setMaxWidth(this.sign.getMaxTextLineWidth());
            this.content.addChild(this.signLines[i]);
        }
        this.signLines[0].moveCursorToEnd(true);
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        SignLineEditBox[] signLineEditBoxArr;
        for (SignLineEditBox line : this.signLines) {
            line.setWidth(getLineWidth(line.getValue()));
        }
        this.layout.arrangeElements();
        this.content.setY(((this.height / 2) - (this.content.getHeight() / 2)) + getSignTextYOffset());
    }

    private int getLineWidth(final String value) {
        return Math.clamp(this.font.width(value), this.sign.getMaxTextLineWidth(), this.width);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.signLines[0]);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (!isValid()) {
            onDone();
        }
    }

    private boolean isValid() {
        return (this.minecraft.player == null || this.sign.isRemoved() || this.sign.playerIsTooFarAwayToEdit(this.minecraft.player.getUUID())) ? false : true;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (event.isConfirmation()) {
            for (int i = 0; i < this.signLines.length; i++) {
                if (this.signLines[i].isFocused()) {
                    int nextIndex = (i + 1) % this.signLines.length;
                    setFocused(this.signLines[nextIndex]);
                    this.signLines[nextIndex].moveCursorToEnd(false);
                    return true;
                }
            }
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInputCaptured() {
        return true;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.pose().pushMatrix();
        graphics.pose().translate(this.width / 2.0f, this.height / 2.0f);
        extractSignBackground(graphics);
        graphics.pose().popMatrix();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        onDone();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        ClientPacketListener connection = this.minecraft.getConnection();
        if (connection != null) {
            connection.send(new ServerboundSignUpdatePacket(this.sign.getBlockPos(), List.of((Object[]) this.messages), this.slot));
        }
        this.minecraft.textInputManager().stopTextInput(this);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInGameUi() {
        return true;
    }

    private void setMessage(final int line, final String newMessage) {
        String currentMessage = this.messages[line];
        if (!currentMessage.equals(newMessage)) {
            this.messages[line] = newMessage;
            this.text.setLine(line, Component.literal(newMessage));
            this.sign.setText(this.text.asImmutable(), this.slot);
        }
    }

    private void onDone() {
        this.minecraft.gui.setScreen(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/AbstractSignEditScreen$SignLineEditBox.class */
    public class SignLineEditBox extends EditBox {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SignLineEditBox(final AbstractSignEditScreen this$0, final int width, final int height) {
            super(this$0.font, 0, 0, width, height, CommonComponents.EMPTY);
            Objects.requireNonNull(this$0);
        }

        @Override // net.minecraft.client.gui.components.EditBox, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
        public void setFocused(final boolean focused) {
            super.setFocused(focused);
            setCanChangeValue(true);
            if (!focused) {
                moveCursorToEnd(false);
                setHighlightPos(getCursorPosition());
            }
        }

        @Override // net.minecraft.client.gui.components.EditBox
        public void insertText(final String input) {
            super.insertText(ChatFormatting.stripFormatting(input));
        }
    }
}
