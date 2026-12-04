package net.minecraft.client.gui.screens.dialog;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.body.DialogBodyHandlers;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogAction;
import net.minecraft.server.dialog.Input;
import net.minecraft.server.dialog.body.DialogBody;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/DialogScreen.class */
public abstract class DialogScreen<T extends Dialog> extends Screen {
    private static final int WARNING_BUTTON_SIZE = 20;
    private final T dialog;
    private final HeaderAndFooterLayout layout;
    private final Screen previousScreen;
    private ScrollableLayout bodyScroll;
    private Button warningButton;
    private final DialogConnectionAccess connectionAccess;
    private Supplier<Optional<ClickEvent>> onClose;
    public static final Component DISCONNECT = Component.translatable("menu.custom_screen_info.disconnect");
    private static final WidgetSprites WARNING_BUTTON_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("dialog/warning_button"), Identifier.withDefaultNamespace("dialog/warning_button_disabled"), Identifier.withDefaultNamespace("dialog/warning_button_highlighted"));

    /*  JADX ERROR: Dependency scan failed at insn: 0x000D: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x000D: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.dialog.DialogScreen.handleDialogClickEvent(net.minecraft.network.chat.ClickEvent, net.minecraft.client.gui.screens.Screen):void
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    private void handleDialogClickEvent(net.minecraft.network.chat.ClickEvent r6, net.minecraft.client.gui.screens.Screen r7) {
        /*
            r5 = this;
            r0 = r6
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r8 = r0
            r0 = 0
            r9 = r0
            r0 = r8
            r1 = r9
            // decode failed: Can't encode constant CLASS as encoded value
            int r0 = r0 >>> r1
            r1 = -1
            r2 = r5
            r7 = r2
            r-1[r0] = r1
            r-1 = r8
            net.minecraft.network.chat.ClickEvent$RunCommand r-1 = (net.minecraft.network.chat.ClickEvent.RunCommand) r-1
            r10 = r-1
            r-1 = r10
            r-1.command()
            r12 = r-1
            r-1 = r12
            r11 = r-1
            r-1 = r5
            net.minecraft.client.gui.screens.dialog.DialogConnectionAccess r-1 = r-1.connectionAccess
            r0 = r11
            java.lang.String r0 = net.minecraft.commands.Commands.trimOptionalPrefix(r0)
            r1 = r7
            r-1.runCommand(r0, r1)
            goto L93
            r-1 = r8
            net.minecraft.network.chat.ClickEvent$ShowDialog r-1 = (net.minecraft.network.chat.ClickEvent.ShowDialog) r-1
            r12 = r-1
            r-1 = r5
            net.minecraft.client.gui.screens.dialog.DialogConnectionAccess r-1 = r-1.connectionAccess
            r0 = r12
            net.minecraft.core.Holder r0 = r0.dialog()
            r1 = r7
            r-1.openDialog(r0, r1)
            goto L93
            r-1 = r8
            net.minecraft.network.chat.ClickEvent$Custom r-1 = (net.minecraft.network.chat.ClickEvent.Custom) r-1
            r13 = r-1
            r-1 = r5
            net.minecraft.client.gui.screens.dialog.DialogConnectionAccess r-1 = r-1.connectionAccess
            r0 = r13
            net.minecraft.resources.Identifier r0 = r0.id()
            r1 = r13
            java.util.Optional r1 = r1.payload()
            r-1.sendCustomAction(r0, r1)
            r-1 = r5
            net.minecraft.client.Minecraft r-1 = r-1.minecraft
            net.minecraft.client.gui.Gui r-1 = r-1.gui
            r0 = r7
            r-1.setScreen(r0)
            goto L93
            r-1 = r6
            r0 = r5
            net.minecraft.client.Minecraft r0 = r0.minecraft
            r1 = r7
            defaultHandleClickEvent(r-1, r0, r1)
            goto La4
            r8 = r-2
            java.lang.MatchException r-2 = new java.lang.MatchException
            r0 = move-exception
            r1 = r8
            java.lang.String r1 = r1.toString()
            r2 = r8
            r0.<init>(r1, r2)
            throw r-1
            return
            r-1 = 0
            char r-2 = r-2[r-1]
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.dialog.DialogScreen.handleDialogClickEvent(net.minecraft.network.chat.ClickEvent, net.minecraft.client.gui.screens.Screen):void");
    }

    public DialogScreen(final Screen previousScreen, final T dialog, final DialogConnectionAccess connectionAccess) {
        super(dialog.common().title());
        this.layout = new HeaderAndFooterLayout(this);
        this.onClose = DialogControlSet.EMPTY_ACTION;
        this.dialog = dialog;
        this.previousScreen = previousScreen;
        this.connectionAccess = connectionAccess;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public final void init() {
        super.init();
        this.warningButton = createWarningButton();
        this.warningButton.setTabOrderGroup(-10);
        DialogControlSet controlSet = new DialogControlSet(this);
        LinearLayout body = LinearLayout.vertical().spacing(10);
        body.defaultCellSetting().alignHorizontallyCenter();
        this.layout.addToHeader(createTitleWithWarningButton());
        for (DialogBody dialogBody : this.dialog.common().body()) {
            LayoutElement bodyElement = DialogBodyHandlers.createBodyElement(this, dialogBody);
            if (bodyElement != null) {
                body.addChild(bodyElement);
            }
        }
        for (Input input : this.dialog.common().inputs()) {
            Objects.requireNonNull(body);
            controlSet.addInput(input, this::addChild);
        }
        populateBodyElements(body, controlSet, this.dialog, this.connectionAccess);
        this.bodyScroll = new ScrollableLayout(this.minecraft, body, this.layout.getContentHeight());
        this.layout.addToContents(this.bodyScroll);
        updateHeaderAndFooter(this.layout, controlSet, this.dialog, this.connectionAccess);
        this.onClose = controlSet.bindAction(this.dialog.onCancel());
        this.layout.visitWidgets(widget -> {
            if (widget != this.warningButton) {
                addRenderableWidget(widget);
            }
        });
        addRenderableWidget(this.warningButton);
        repositionElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void populateBodyElements(final LinearLayout layout, final DialogControlSet controlSet, final T dialog, final DialogConnectionAccess connectionAccess) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateHeaderAndFooter(final HeaderAndFooterLayout layout, final DialogControlSet controlSet, final T dialog, final DialogConnectionAccess connectionAccess) {
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.bodyScroll.arrangeElements();
        this.bodyScroll.setMaxHeight(this.layout.getContentHeight());
        this.layout.arrangeElements();
        makeSureWarningButtonIsInBounds();
    }

    protected LayoutElement createTitleWithWarningButton() {
        LinearLayout layout = LinearLayout.horizontal().spacing(10);
        layout.defaultCellSetting().alignHorizontallyCenter().alignVerticallyMiddle();
        layout.addChild(new StringWidget(this.title, this.font));
        layout.addChild(this.warningButton);
        return layout;
    }

    protected void makeSureWarningButtonIsInBounds() {
        int x = this.warningButton.getX();
        int y = this.warningButton.getY();
        if (x < 0 || y < 0 || x > this.width - 20 || y > this.height - 20) {
            this.warningButton.setX(Math.max(0, this.width - 40));
            this.warningButton.setY(Math.min(5, this.height));
        }
    }

    private Button createWarningButton() {
        ImageButton result = new ImageButton(0, 0, 20, 20, WARNING_BUTTON_SPRITES, button -> {
            this.minecraft.gui.setScreen(WarningScreen.create(this.minecraft, this.connectionAccess, this));
        }, Component.translatable("menu.custom_screen_info.button_narration"));
        result.setTooltip(Tooltip.create(Component.translatable("menu.custom_screen_info.tooltip")));
        return result;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return this.dialog.common().pause();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return this.dialog.common().canCloseWithEscape();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        runAction(this.onClose.get(), DialogAction.CLOSE);
    }

    public void runAction(final Optional<ClickEvent> closeAction) {
        runAction(closeAction, this.dialog.common().afterAction());
    }

    public void runAction(final Optional<ClickEvent> closeAction, final DialogAction afterAction) {
        Screen waitingForResponseScreen;
        switch (afterAction) {
            case NONE:
                waitingForResponseScreen = this;
                break;
            case CLOSE:
                waitingForResponseScreen = this.previousScreen;
                break;
            case WAIT_FOR_RESPONSE:
                waitingForResponseScreen = new WaitingForResponseScreen(this.previousScreen);
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        Screen screenToActivate = waitingForResponseScreen;
        if (closeAction.isPresent()) {
            handleDialogClickEvent(closeAction.get(), screenToActivate);
        } else {
            this.minecraft.gui.setScreen(screenToActivate);
        }
    }

    public Screen previousScreen() {
        return this.previousScreen;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static LayoutElement packControlsIntoColumns(final List<? extends LayoutElement> controls, final int columns) {
        GridLayout gridLayout = new GridLayout();
        gridLayout.defaultCellSetting().alignHorizontallyCenter();
        gridLayout.columnSpacing(2).rowSpacing(2);
        int count = controls.size();
        int lastFullRow = count / columns;
        int countInFullRows = lastFullRow * columns;
        for (int i = 0; i < countInFullRows; i++) {
            gridLayout.addChild(controls.get(i), i / columns, i % columns);
        }
        if (count != countInFullRows) {
            LinearLayout lastRow = LinearLayout.horizontal().spacing(2);
            lastRow.defaultCellSetting().alignHorizontallyCenter();
            for (int i2 = countInFullRows; i2 < count; i2++) {
                lastRow.addChild(controls.get(i2));
            }
            gridLayout.addChild(lastRow, lastFullRow, 0, 1, columns);
        }
        return gridLayout;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/DialogScreen$WarningScreen.class */
    public static class WarningScreen extends ConfirmScreen {
        private final MutableObject<Screen> returnScreen;

        public static Screen create(final Minecraft minecraft, final DialogConnectionAccess connectionAccess, final Screen returnScreen) {
            return new WarningScreen(minecraft, connectionAccess, new MutableObject(returnScreen));
        }

        private WarningScreen(final Minecraft minecraft, final DialogConnectionAccess connectionAccess, final MutableObject<Screen> returnScreen) {
            super(disconnect -> {
                if (disconnect) {
                    connectionAccess.disconnect(DialogScreen.DISCONNECT);
                } else {
                    minecraft.gui.setScreen((Screen) returnScreen.get());
                }
            }, Component.translatable("menu.custom_screen_info.title"), Component.translatable("menu.custom_screen_info.contents"), CommonComponents.disconnectButtonLabel(minecraft.isLocalServer()), CommonComponents.GUI_BACK);
            this.returnScreen = returnScreen;
        }

        public Screen returnScreen() {
            return (Screen) this.returnScreen.get();
        }

        public void updateReturnScreen(final Screen newReturnScreen) {
            this.returnScreen.setValue(newReturnScreen);
        }
    }
}
