package net.minecraft.client.gui.screens;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import net.minecraft.SharedConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.narration.ScreenNarrationCollector;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/Screen.class */
public abstract class Screen extends AbstractContainerEventHandler implements Renderable, Updatable {
    protected static final float FADE_IN_TIME = 2000.0f;
    protected final Component title;
    private final List<GuiEventListener> children;
    private final List<NarratableEntry> narratables;
    protected final Minecraft minecraft;
    private boolean initialized;
    public int width;
    public int height;
    private final List<Renderable> renderables;
    private final List<Updatable> updatables;
    protected final Font font;
    private static final long NARRATE_DELAY_MOUSE_MOVE = 750;
    private static final long NARRATE_DELAY_MOUSE_ACTION = 200;
    private static final long NARRATE_DELAY_KEYBOARD_ACTION = 200;
    private final ScreenNarrationCollector narrationState;
    private long narrationSuppressTime;
    private long nextNarrationTime;
    protected CycleButton<NarratorStatus> narratorButton;
    private NarratableEntry lastNarratable;
    private NarrationTrigger nextNarrationTriggeredBy;
    protected final Executor screenExecutor;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component SCREEN_USAGE_NARRATION = Component.translatable("narrator.screen.usage");
    public static final Identifier MENU_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/menu_background.png");
    public static final Identifier HEADER_SEPARATOR = Identifier.withDefaultNamespace("textures/gui/header_separator.png");
    public static final Identifier FOOTER_SEPARATOR = Identifier.withDefaultNamespace("textures/gui/footer_separator.png");
    public static final Identifier MENU_LIST_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/menu_list_background.png");
    private static final Identifier INWORLD_MENU_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/inworld_menu_background.png");
    private static final Identifier INWORLD_HEADER_SEPARATOR = Identifier.withDefaultNamespace("textures/gui/inworld_header_separator.png");
    private static final Identifier INWORLD_FOOTER_SEPARATOR = Identifier.withDefaultNamespace("textures/gui/inworld_footer_separator.png");
    public static final Identifier INWORLD_MENU_LIST_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");
    private static final long NARRATE_SUPPRESS_AFTER_INIT_TIME = TimeUnit.SECONDS.toMillis(2);
    private static final long NARRATE_DELAY_NARRATOR_ENABLED = NARRATE_SUPPRESS_AFTER_INIT_TIME;

    /*  JADX ERROR: Dependency scan failed at insn: 0x001D: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x001D: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.Screen.defaultHandleGameClickEvent(net.minecraft.network.chat.ClickEvent, net.minecraft.client.Minecraft, net.minecraft.client.gui.screens.Screen):void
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
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    protected static void defaultHandleGameClickEvent(net.minecraft.network.chat.ClickEvent r6, net.minecraft.client.Minecraft r7, net.minecraft.client.gui.screens.Screen r8) {
        /*
            r0 = r7
            net.minecraft.client.player.LocalPlayer r0 = r0.player
            java.lang.String r1 = "Player not available"
            java.lang.Object r0 = java.util.Objects.requireNonNull(r0, r1)
            net.minecraft.client.player.LocalPlayer r0 = (net.minecraft.client.player.LocalPlayer) r0
            r9 = r0
            r0 = r6
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r10 = r0
            r0 = 0
            r11 = r0
            r0 = r10
            r1 = r11
            // decode failed: Can't encode constant CLASS as encoded value
            r0 = r0 ^ r1
            r1 = -1
            r2 = r6
            r6 = r2
            r8 = r1
            r1 = r10
            net.minecraft.network.chat.ClickEvent$RunCommand r1 = (net.minecraft.network.chat.ClickEvent.RunCommand) r1
            r12 = r1
            r1 = r12
            java.lang.String r1 = r1.command()
            r14 = r1
            r1 = r14
            r13 = r1
            r1 = r9
            r2 = r13
            r3 = r8
            clickCommandAction(r1, r2, r3)
            goto La6
            r1 = r10
            net.minecraft.network.chat.ClickEvent$ShowDialog r1 = (net.minecraft.network.chat.ClickEvent.ShowDialog) r1
            r14 = r1
            r1 = r9
            net.minecraft.client.multiplayer.ClientPacketListener r1 = r1.connection
            r2 = r14
            net.minecraft.core.Holder r2 = r2.dialog()
            r3 = r8
            r1.showDialog(r2, r3)
            goto La6
            r1 = r10
            net.minecraft.network.chat.ClickEvent$Custom r1 = (net.minecraft.network.chat.ClickEvent.Custom) r1
            r15 = r1
            r1 = r9
            net.minecraft.client.multiplayer.ClientPacketListener r1 = r1.connection
            net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket r2 = new net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket
            r3 = r2
            r4 = r15
            net.minecraft.resources.Identifier r4 = r4.id()
            r5 = r15
            java.util.Optional r5 = r5.payload()
            r3.<init>(r4, r5)
            r1.send(r2)
            r1 = r7
            net.minecraft.client.gui.Gui r1 = r1.gui
            net.minecraft.client.gui.screens.Screen r1 = r1.screen()
            r2 = r8
            if (r1 == r2) goto La6
            r1 = r7
            net.minecraft.client.gui.Gui r1 = r1.gui
            r2 = r8
            r1.setScreen(r2)
            goto La6
            r1 = r6
            r2 = r7
            r3 = r8
            defaultHandleClickEvent(r1, r2, r3)
            goto Lba
            r10 = r0
            java.lang.MatchException r0 = new java.lang.MatchException
            r1 = r0
            r2 = r10
            java.lang.String r2 = r2.toString()
            r3 = r10
            r1.<init>(r2, r3)
            throw r0
            return
            r1 = 0
            r8 = r1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.Screen.defaultHandleGameClickEvent(net.minecraft.network.chat.ClickEvent, net.minecraft.client.Minecraft, net.minecraft.client.gui.screens.Screen):void");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x000F: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x000F: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.Screen.defaultHandleClickEvent(net.minecraft.network.chat.ClickEvent, net.minecraft.client.Minecraft, net.minecraft.client.gui.screens.Screen):void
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
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    protected static void defaultHandleClickEvent(net.minecraft.network.chat.ClickEvent r5, net.minecraft.client.Minecraft r6, net.minecraft.client.gui.screens.Screen r7) {
        /*
            r0 = r5
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r9 = r0
            r0 = 0
            r10 = r0
            r0 = r9
            r1 = r10
            // decode failed: Can't encode constant CLASS as encoded value
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            r1 = 0
            r2 = r7
            r8 = r2
            r-1[r0] = r1
            long r-2 = -r-2
            r-1 = r9
            net.minecraft.network.chat.ClickEvent$OpenUrl r-1 = (net.minecraft.network.chat.ClickEvent.OpenUrl) r-1
            r11 = r-1
            r-1 = r11
            r-1.uri()
            r13 = r-1
            r-1 = r13
            r12 = r-1
            r-1 = r6
            r0 = r7
            r1 = r12
            clickUrlAction(r-1, r0, r1)
            r-1 = 0
            goto Lb1
            r0 = r9
            net.minecraft.network.chat.ClickEvent$OpenFile r0 = (net.minecraft.network.chat.ClickEvent.OpenFile) r0
            r13 = r0
            r0 = r13
            java.io.File r0 = r0.file()
            java.nio.file.Path r0 = r0.toPath()
            com.mojang.blaze3d.Blaze3D.openPath(r0)
            r0 = 1
            goto Lb1
            r1 = r9
            net.minecraft.network.chat.ClickEvent$SuggestCommand r1 = (net.minecraft.network.chat.ClickEvent.SuggestCommand) r1
            r14 = r1
            r1 = r14
            java.lang.String r1 = r1.command()
            r16 = r1
            r1 = r16
            r15 = r1
            r1 = r7
            if (r1 == 0) goto L81
            r1 = r7
            r2 = r15
            r3 = 1
            r1.insertText(r2, r3)
            r1 = 1
            goto Lb1
            r2 = r9
            net.minecraft.network.chat.ClickEvent$CopyToClipboard r2 = (net.minecraft.network.chat.ClickEvent.CopyToClipboard) r2
            r16 = r2
            r2 = r16
            java.lang.String r2 = r2.value()
            r18 = r2
            r2 = r18
            r17 = r2
            r2 = r6
            net.minecraft.client.KeyboardHandler r2 = r2.keyboardHandler
            r3 = r17
            r2.setClipboard(r3)
            r2 = 1
            goto Lb1
            org.slf4j.Logger r3 = net.minecraft.client.gui.screens.Screen.LOGGER
            java.lang.String r4 = "Don't know how to handle {}"
            r5 = r5
            r3.error(r4, r5)
            r3 = 1
            r8 = r-1
            r-1 = r8
            if (r-1 == 0) goto Ldd
            r-1 = r6
            net.minecraft.client.gui.Gui r-1 = r-1.gui
            r-1.screen()
            r0 = r7
            if (r-1 == r0) goto Ldd
            r-1 = r6
            net.minecraft.client.gui.Gui r-1 = r-1.gui
            r0 = r7
            r-1.setScreen(r0)
            goto Ldd
            r9 = r-2
            java.lang.MatchException r-2 = new java.lang.MatchException
            r-1 = r-2
            r0 = r9
            java.lang.String r0 = r0.toString()
            r1 = r9
            r-1.<init>(r0, r1)
            throw r-2
            return
            r-1 = 0
            r7 = r-1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.Screen.defaultHandleClickEvent(net.minecraft.network.chat.ClickEvent, net.minecraft.client.Minecraft, net.minecraft.client.gui.screens.Screen):void");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Screen(final Component title) {
        this(Minecraft.getInstance(), Minecraft.getInstance().font, title);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Screen(final Minecraft minecraft, final Font font, final Component title) {
        this.children = new ArrayList();
        this.narratables = new ArrayList();
        this.renderables = new ArrayList();
        this.updatables = new ArrayList();
        this.narrationState = new ScreenNarrationCollector();
        this.narrationSuppressTime = Long.MIN_VALUE;
        this.nextNarrationTime = DynamicGraphMinFixedPoint.SOURCE;
        this.nextNarrationTriggeredBy = NarrationTrigger.SYSTEM;
        this.minecraft = minecraft;
        this.font = font;
        this.title = title;
        this.screenExecutor = runnable -> {
            minecraft.execute(() -> {
                if (minecraft.gui.screen() == this) {
                    runnable.run();
                }
            });
        };
    }

    public Component getTitle() {
        return this.title;
    }

    public Component getNarrationMessage() {
        return getTitle();
    }

    public final void extractRenderStateWithTooltipAndSubtitles(final GuiGraphicsExtractor graphics) {
        graphics.nextStratum();
        extractBackground(graphics);
        graphics.nextStratum();
        extractRenderState(graphics);
        graphics.extractDeferredElements();
    }

    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        for (Renderable renderable : this.renderables) {
            renderable.extractRenderState(graphics);
        }
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        FocusNavigationEvent focusNavigationEvent;
        if (event.isEscape() && shouldCloseOnEsc()) {
            onClose();
            return true;
        } else if (super.keyPressed(event)) {
            return true;
        } else {
            switch (event.shortcutKey()) {
                case 9:
                    focusNavigationEvent = createTabEvent(!event.hasShiftDown());
                    break;
                case InputConstants.KEYCODE_RIGHT /* 1073741903 */:
                    focusNavigationEvent = createArrowEvent(ScreenDirection.RIGHT);
                    break;
                case InputConstants.KEYCODE_LEFT /* 1073741904 */:
                    focusNavigationEvent = createArrowEvent(ScreenDirection.LEFT);
                    break;
                case 1073741905:
                    focusNavigationEvent = createArrowEvent(ScreenDirection.DOWN);
                    break;
                case 1073741906:
                    focusNavigationEvent = createArrowEvent(ScreenDirection.UP);
                    break;
                default:
                    focusNavigationEvent = null;
                    break;
            }
            FocusNavigationEvent navigationEvent = focusNavigationEvent;
            if (navigationEvent != null) {
                ComponentPath focusPath = super.nextFocusPath(navigationEvent);
                if (focusPath == null && (navigationEvent instanceof FocusNavigationEvent.TabNavigation)) {
                    clearFocus();
                    focusPath = super.nextFocusPath(navigationEvent);
                }
                if (focusPath != null) {
                    changeFocus(focusPath);
                    return false;
                }
                return false;
            }
            return false;
        }
    }

    private FocusNavigationEvent.TabNavigation createTabEvent(final boolean forward) {
        return new FocusNavigationEvent.TabNavigation(forward);
    }

    private FocusNavigationEvent.ArrowNavigation createArrowEvent(final ScreenDirection direction) {
        return new FocusNavigationEvent.ArrowNavigation(direction);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setInitialFocus() {
        if (this.minecraft.getLastInputType().isKeyboard()) {
            FocusNavigationEvent.TabNavigation forwardTabEvent = new FocusNavigationEvent.TabNavigation(true);
            ComponentPath focusPath = super.nextFocusPath(forwardTabEvent);
            if (focusPath != null) {
                changeFocus(focusPath);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setInitialFocus(final GuiEventListener target) {
        ComponentPath path = ComponentPath.path(this, target.nextFocusPath(new FocusNavigationEvent.InitialFocus()));
        if (path != null) {
            changeFocus(path);
        }
    }

    public void clearFocus() {
        ComponentPath componentPath = getCurrentFocusPath();
        if (componentPath != null) {
            componentPath.applyFocus(false);
        }
    }

    public boolean isInputCaptured() {
        ComponentPath focusPath = getCurrentFocusPath();
        return focusPath != null && focusPath.leafComponent().capturesInput();
    }

    @VisibleForTesting
    protected void changeFocus(final ComponentPath componentPath) {
        clearFocus();
        componentPath.applyFocus(true);
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    public void onClose() {
        this.minecraft.gui.setScreen(null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(final T widget) {
        this.renderables.add(widget);
        return (T) addWidget(widget);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <T extends GuiEventListener & NarratableEntry> T addWidget(final T widget) {
        this.children.add(widget);
        this.narratables.add(widget);
        if (widget instanceof Updatable) {
            Updatable updatable = (Updatable) widget;
            this.updatables.add(updatable);
        }
        return widget;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void removeWidget(final GuiEventListener widget) {
        if (widget instanceof Renderable) {
            Renderable renderable = (Renderable) widget;
            this.renderables.remove(renderable);
        }
        if (widget instanceof NarratableEntry) {
            NarratableEntry narratableEntry = (NarratableEntry) widget;
            this.narratables.remove(narratableEntry);
        }
        if (widget instanceof Updatable) {
            Updatable updatable = (Updatable) widget;
            this.updatables.remove(updatable);
        }
        if (getFocused() == widget) {
            clearFocus();
        }
        this.children.remove(widget);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void clearWidgets() {
        this.renderables.clear();
        this.children.clear();
        this.narratables.clear();
        this.updatables.clear();
    }

    public static List<Component> getTooltipFromItem(final Minecraft minecraft, final ItemStack itemStack) {
        return itemStack.getTooltipLines(Item.TooltipContext.of(minecraft.level), minecraft.player, minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
    }

    protected void insertText(final String text, final boolean replace) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean clickUrlAction(final Minecraft minecraft, final Screen screen, final URI uri) {
        if (!minecraft.options.chatLinks().get().booleanValue()) {
            return false;
        }
        if (minecraft.options.chatLinksPrompt().get().booleanValue()) {
            minecraft.gui.setScreen(new ConfirmLinkScreen(result -> {
                if (result) {
                    Blaze3D.openUri(uri);
                }
                minecraft.gui.setScreen(screen);
            }, uri, false));
            return true;
        }
        Blaze3D.openUri(uri);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void clickCommandAction(final LocalPlayer player, final String command, final Screen screenAfterCommand) {
        player.connection.sendUnattendedCommand(Commands.trimOptionalPrefix(command), screenAfterCommand);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final boolean isInitialized() {
        return this.initialized;
    }

    public final void init(final int width, final int height) {
        this.width = width;
        this.height = height;
        if (!this.initialized) {
            init();
            setInitialFocus();
        } else {
            repositionElements();
        }
        this.initialized = true;
        triggerImmediateNarration(false);
        if (this.minecraft.getLastInputType().isKeyboard()) {
            setNarrationSuppressTime(DynamicGraphMinFixedPoint.SOURCE);
        } else {
            suppressNarration(NARRATE_SUPPRESS_AFTER_INIT_TIME);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void rebuildWidgets() {
        clearWidgets();
        clearFocus();
        init();
        setInitialFocus();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void fadeWidgets(final float widgetFade) {
        for (GuiEventListener button : children()) {
            if (button instanceof AbstractWidget) {
                AbstractWidget widget = (AbstractWidget) button;
                widget.setAlpha(widgetFade);
            }
        }
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public List<? extends GuiEventListener> children() {
        return this.children;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void init() {
    }

    public void tick() {
    }

    public void update(final DeltaTracker deltaTracker) {
        for (Updatable updatable : this.updatables) {
            updatable.update(deltaTracker);
        }
    }

    public void removed() {
    }

    public void added() {
    }

    public void extractBackground(final GuiGraphicsExtractor graphics) {
        if (isInGameUi()) {
            extractTransparentBackground(graphics);
        } else {
            if (this.minecraft.level == null) {
                extractPanorama(graphics);
            }
            extractBlurredBackground(graphics);
            extractMenuBackground(graphics);
        }
        this.minecraft.gui.hud.extractDeferredSubtitles();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void extractBackgroundScreen(final GuiGraphicsExtractor graphics, final Screen screen) {
        graphics.extractWithoutMouse(() -> {
            screen.extractBackground(graphics);
            graphics.nextStratum();
            screen.extractRenderState(graphics);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractBlurredBackground(final GuiGraphicsExtractor graphics) {
        float blurRadius = this.minecraft.options.getMenuBackgroundBlurriness();
        if (blurRadius >= 1.0f) {
            graphics.blurBeforeThisStratum();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractPanorama(final GuiGraphicsExtractor graphics) {
        this.minecraft.gameRenderer.panorama().extractRenderState(graphics, this.width, this.height);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        extractMenuBackground(graphics, 0, 0, this.width, this.height);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractMenuBackground(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height) {
        extractMenuBackgroundTexture(graphics, this.minecraft.level == null ? MENU_BACKGROUND : INWORLD_MENU_BACKGROUND, x, y, 0.0f, 0.0f, width, height);
    }

    public static void extractMenuBackgroundTexture(final GuiGraphicsExtractor graphics, final Identifier menuBackground, final int x, final int y, final float u, final float v, final int width, final int height) {
        graphics.blit(GuiPipeline.TEXTURED, menuBackground, x, y, u, v, width, height, 32, 32);
    }

    public void extractTransparentBackground(final GuiGraphicsExtractor graphics) {
        graphics.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
    }

    public void extractListSeparators(final GuiGraphicsExtractor graphics, final HeaderAndFooterLayout layout, final int separatorHeight) {
        int top = layout.getHeaderHeight();
        int bottom = this.height - layout.getFooterHeight();
        extractListSeparators(graphics, 0, top, bottom, this.width, separatorHeight, this.minecraft.level != null);
    }

    public static void extractListSeparators(final GuiGraphicsExtractor graphics, final int left, final int top, final int bottom, final int width, final int separatorHeight, final boolean inWorld) {
        Identifier headerSeparator = inWorld ? INWORLD_HEADER_SEPARATOR : HEADER_SEPARATOR;
        Identifier footerSeparator = inWorld ? INWORLD_FOOTER_SEPARATOR : FOOTER_SEPARATOR;
        graphics.blit(GuiPipeline.TEXTURED, headerSeparator, left, top - 2, 0.0f, 0.0f, width, separatorHeight, 32, separatorHeight);
        graphics.blit(GuiPipeline.TEXTURED, footerSeparator, left, bottom, 0.0f, 0.0f, width, separatorHeight, 32, separatorHeight);
    }

    public boolean isPauseScreen() {
        return true;
    }

    public boolean isInGameUi() {
        return false;
    }

    public boolean isAllowedInPortal() {
        return isPauseScreen();
    }

    protected void repositionElements() {
        rebuildWidgets();
    }

    public void resize(final int width, final int height) {
        this.width = width;
        this.height = height;
        repositionElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isValidCharacterForName(final String currentName, final int newChar, final int cursorPos) {
        int colonPos = currentName.indexOf(58);
        int slashPos = currentName.indexOf(47);
        return newChar == 58 ? (slashPos == -1 || cursorPos <= slashPos) && colonPos == -1 : newChar == 47 ? cursorPos > colonPos : newChar == 95 || newChar == 45 || (newChar >= 97 && newChar <= 122) || ((newChar >= 48 && newChar <= 57) || newChar == 46);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean isMouseOver(final double mouseX, final double mouseY) {
        return true;
    }

    public void onFilesDrop(final List<Path> files) {
    }

    private void scheduleNarration(final long delay, final boolean ignoreSuppression, final NarrationTrigger narrationTrigger) {
        this.nextNarrationTime = Util.getMillis() + delay;
        this.nextNarrationTriggeredBy = narrationTrigger;
        if (ignoreSuppression) {
            this.narrationSuppressTime = Long.MIN_VALUE;
        }
    }

    private void suppressNarration(final long duration) {
        setNarrationSuppressTime(Util.getMillis() + duration);
    }

    private void setNarrationSuppressTime(final long narrationSuppressTime) {
        this.narrationSuppressTime = narrationSuppressTime;
    }

    public void scheduleNarration() {
        scheduleNarration(0L, true, NarrationTrigger.SYSTEM);
    }

    public void afterMouseMove() {
        scheduleNarration(NARRATE_DELAY_MOUSE_MOVE, false, NarrationTrigger.MOUSE);
    }

    public void afterMouseAction() {
        scheduleNarration(200L, true, NarrationTrigger.MOUSE);
    }

    public void afterKeyboardAction() {
        scheduleNarration(200L, true, NarrationTrigger.KEYBOARD);
    }

    private boolean shouldRunNarration() {
        return SharedConstants.DEBUG_UI_NARRATION || this.minecraft.getNarrator().isActive();
    }

    public void handleDelayedNarration() {
        if (shouldRunNarration()) {
            long currentTime = Util.getMillis();
            if (currentTime > this.nextNarrationTime && currentTime > this.narrationSuppressTime) {
                runNarration(true, this.nextNarrationTriggeredBy);
                this.nextNarrationTime = DynamicGraphMinFixedPoint.SOURCE;
            }
        }
    }

    public void triggerImmediateNarration(final boolean onlyChanged) {
        if (shouldRunNarration()) {
            runNarration(onlyChanged, NarrationTrigger.SYSTEM);
        }
    }

    private void runNarration(final boolean onlyChanged, final NarrationTrigger narrationTrigger) {
        this.narrationState.update(this::updateNarrationState, narrationTrigger);
        String narration = this.narrationState.collectNarrationText(!onlyChanged);
        if (!narration.isEmpty()) {
            this.minecraft.getNarrator().saySystemNow(narration);
        }
    }

    protected boolean shouldNarrateNavigation() {
        return true;
    }

    protected void updateNarrationState(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getNarrationMessage());
        updateNarratedWidget(output);
    }

    protected void updateNarratedWidget(final NarrationElementOutput output) {
        List<? extends NarratableEntry> activeNarratables = this.narratables.stream().flatMap(narratableEntry -> {
            return narratableEntry.getNarratables().stream();
        }).filter((v0) -> {
            return v0.isActive();
        }).sorted(Comparator.comparingInt((v0) -> {
            return v0.getTabOrderGroup();
        })).toList();
        NarratableSearchResult result = findNarratableWidget(activeNarratables, output.narrationTrigger() == NarrationTrigger.KEYBOARD ? null : this.lastNarratable, output.narrationTrigger());
        if (result != null) {
            if (result.priority.isTerminal()) {
                this.lastNarratable = result.entry;
            }
            if (activeNarratables.size() > 1) {
                output.add(NarratedElementType.POSITION, Component.translatable("narrator.position.screen", Integer.valueOf(result.index + 1), Integer.valueOf(activeNarratables.size())));
                if (result.priority == NarratableEntry.NarrationPriority.FOCUSED) {
                    output.add(NarratedElementType.USAGE, getUsageNarration());
                }
            }
            result.entry.updateNarration(output.nest());
        } else if (shouldNarrateNavigation()) {
            output.add(NarratedElementType.USAGE, SCREEN_USAGE_NARRATION);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Component getUsageNarration() {
        return Component.translatable("narration.component_list.usage");
    }

    public static NarratableSearchResult findNarratableWidget(final List<? extends NarratableEntry> narratableEntries, final NarratableEntry lastNarratable, final NarrationTrigger narrationTrigger) {
        NarratableSearchResult result = null;
        NarratableSearchResult lowPrioNarratable = null;
        int narratablesSize = narratableEntries.size();
        for (int i = 0; i < narratablesSize; i++) {
            NarratableEntry narratable = narratableEntries.get(i);
            NarratableEntry.NarrationPriority priority = narratable.narrationPriority(narrationTrigger);
            if (priority.isTerminal()) {
                if (narratable == lastNarratable) {
                    lowPrioNarratable = new NarratableSearchResult(narratable, i, priority);
                } else {
                    return new NarratableSearchResult(narratable, i, priority);
                }
            } else if (priority.compareTo(result != null ? result.priority : NarratableEntry.NarrationPriority.NONE) > 0) {
                result = new NarratableSearchResult(narratable, i, priority);
            }
        }
        return result != null ? result : lowPrioNarratable;
    }

    public void updateNarratorStatus(final boolean wasDisabled, final NarrationTrigger narrationTrigger) {
        if (wasDisabled) {
            scheduleNarration(NARRATE_DELAY_NARRATOR_ENABLED, false, narrationTrigger);
        }
        if (this.narratorButton != null) {
            this.narratorButton.setValue(this.minecraft.options.narrator().get());
        }
    }

    public Font getFont() {
        return this.font;
    }

    public boolean showsActiveEffects() {
        return false;
    }

    public boolean canInterruptWithAnotherScreen() {
        return shouldCloseOnEsc();
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/Screen$NarratableSearchResult.class */
    public static final class NarratableSearchResult extends Record {
        private final NarratableEntry entry;
        private final int index;
        private final NarratableEntry.NarrationPriority priority;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.Screen.NarratableSearchResult.toString():java.lang.String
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.Screen.NarratableSearchResult.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.Screen.NarratableSearchResult.hashCode():int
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.Screen.NarratableSearchResult.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.Screen.NarratableSearchResult.equals(java.lang.Object):boolean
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.Screen.NarratableSearchResult.equals(java.lang.Object):boolean");
        }

        public NarratableSearchResult(NarratableEntry entry, int index, NarratableEntry.NarrationPriority priority) {
            this.entry = entry;
            this.index = index;
            this.priority = priority;
        }

        public NarratableEntry entry() {
            return this.entry;
        }

        public int index() {
            return this.index;
        }

        public NarratableEntry.NarrationPriority priority() {
            return this.priority;
        }
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public ScreenRectangle getRectangle() {
        return new ScreenRectangle(0, 0, this.width, this.height);
    }

    public Music getBackgroundMusic() {
        return null;
    }
}
