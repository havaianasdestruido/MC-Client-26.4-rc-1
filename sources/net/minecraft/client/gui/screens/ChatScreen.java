package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.ChatAbilities;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import org.apache.commons.lang3.StringUtils;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/ChatScreen.class */
public class ChatScreen extends Screen {
    public static final double MOUSE_SCROLL_SPEED = 7.0d;
    private static final Component USAGE_TEXT = Component.translatable("chat_screen.usage");
    public static final int USAGE_BACKGROUND_COLOR = -805306368;
    private final boolean closeOnSubmit;
    private String historyBuffer;
    private int historyPos;
    protected EditBox input;
    protected String initial;
    protected boolean isDraft;
    private ChatComponent.DisplayMode displayMode;
    protected ExitReason exitReason;
    private CommandSuggestions commandSuggestions;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/ChatScreen$ChatConstructor.class */
    public interface ChatConstructor<T extends ChatScreen> {
        T create(String initial, boolean isDraft);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/ChatScreen$ExitReason.class */
    public enum ExitReason {
        INTENTIONAL,
        INTERRUPTED,
        DONE
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x002F: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x002F: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.ChatScreen.handleComponentClicked(net.minecraft.network.chat.Style, boolean):boolean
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
    private boolean handleComponentClicked(net.minecraft.network.chat.Style r7, boolean r8) {
        /*
            r6 = this;
            r0 = r7
            net.minecraft.network.chat.ClickEvent r0 = r0.getClickEvent()
            r9 = r0
            r0 = r8
            if (r0 == 0) goto L1c
            r0 = r7
            java.lang.String r0 = r0.getInsertion()
            if (r0 == 0) goto Ld1
            r0 = r6
            r1 = r7
            java.lang.String r1 = r1.getInsertion()
            r2 = 0
            r0.insertText(r1, r2)
            goto Ld1
            r0 = r9
            if (r0 == 0) goto Ld1
            r0 = r9
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r10 = r0
            r0 = 0
            r11 = r0
            r0 = r10
            r1 = r11
            // decode failed: Can't encode constant CLASS as encoded value
            long r1 = (long) r1
            r2 = -1
            r3 = r8
            r4 = 0
            r2[r3] = r4
            r2 = r10
            net.minecraft.network.chat.ClickEvent$Custom r2 = (net.minecraft.network.chat.ClickEvent.Custom) r2
            r12 = r2
            r2 = r12
            net.minecraft.resources.Identifier r2 = r2.id()
            net.minecraft.resources.Identifier r3 = net.minecraft.client.gui.components.ChatComponent.QUEUE_EXPAND_ID
            boolean r2 = r2.equals(r3)
            if (r2 != 0) goto L67
            r2 = 1
            r11 = r2
            goto L27
            r2 = r6
            net.minecraft.client.Minecraft r2 = r2.minecraft
            net.minecraft.client.gui.Gui r2 = r2.gui
            net.minecraft.client.multiplayer.chat.ChatListener r2 = r2.chatListener()
            r13 = r2
            r2 = r13
            long r2 = r2.queueSize()
            r3 = 0
            int r2 = (r2 > r3 ? 1 : (r2 == r3 ? 0 : -1))
            if (r2 == 0) goto L82
            r2 = r13
            r2.acceptNextDelayedMessage()
            goto Lcb
            r2 = r10
            net.minecraft.network.chat.ClickEvent$Custom r2 = (net.minecraft.network.chat.ClickEvent.Custom) r2
            r13 = r2
            r2 = r13
            net.minecraft.resources.Identifier r2 = r2.id()
            net.minecraft.resources.Identifier r3 = net.minecraft.client.gui.components.ChatComponent.GO_TO_RESTRICTIONS_SCREEN
            boolean r2 = r2.equals(r3)
            if (r2 != 0) goto La0
            r2 = 2
            r11 = r2
            goto L27
            r2 = r6
            net.minecraft.client.Minecraft r2 = r2.minecraft
            net.minecraft.client.gui.Gui r2 = r2.gui
            net.minecraft.client.gui.screens.multiplayer.RestrictionsScreen r3 = new net.minecraft.client.gui.screens.multiplayer.RestrictionsScreen
            r4 = r3
            r5 = r6
            r6 = r6
            net.minecraft.client.Minecraft r6 = r6.minecraft
            net.minecraft.client.player.LocalPlayer r6 = r6.player
            net.minecraft.client.multiplayer.chat.ChatAbilities r6 = r6.chatAbilities()
            r4.<init>(r5, r6)
            r2.setScreen(r3)
            goto Lcb
            r2 = r9
            r3 = r6
            net.minecraft.client.Minecraft r3 = r3.minecraft
            r4 = r6
            defaultHandleGameClickEvent(r2, r3, r4)
            goto Lcb
            r2 = 1
            return r2
            r2 = 0
            return r2
            r0 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.ChatScreen.handleComponentClicked(net.minecraft.network.chat.Style, boolean):boolean");
    }

    public ChatScreen(final String initial, final boolean isDraft) {
        this(initial, isDraft, true);
    }

    public ChatScreen(final String initial, final boolean isDraft, final boolean closeOnSubmit) {
        super(Component.translatable("chat_screen.title"));
        this.historyBuffer = LocalTime.ROOT_LOCALE;
        this.historyPos = -1;
        this.displayMode = ChatComponent.DisplayMode.FOREGROUND;
        this.exitReason = ExitReason.INTERRUPTED;
        this.closeOnSubmit = closeOnSubmit;
        this.initial = initial;
        this.isDraft = isDraft;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.historyPos = this.minecraft.gui.hud.getChat().getRecentChat().size();
        this.input = new EditBox(this, this.minecraft.fontFilterFishy, 4, this.height - 12, this.width - 4, 12, Component.translatable("chat.editBox")) { // from class: net.minecraft.client.gui.screens.ChatScreen.1
            final /* synthetic */ ChatScreen this$0;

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
        this.input.setMaxLength(256);
        this.input.setBordered(false);
        this.input.setValue(this.initial);
        this.input.setResponder(this::onEdited);
        this.input.addFormatter(this::formatChat);
        this.input.setCanLoseFocus(false);
        addRenderableWidget(this.input);
        this.commandSuggestions = new CommandSuggestions(this.minecraft, this, this.input, this.font, false, false, 1, 10, true, USAGE_BACKGROUND_COLOR);
        this.commandSuggestions.setAllowHiding(false);
        this.commandSuggestions.setAllowSuggestions(false);
        ChatAbilities chatAbilities = this.minecraft.player.chatAbilities();
        if (chatAbilities.hasAnyRestrictions()) {
            this.displayMode = ChatComponent.DisplayMode.FOREGROUND_RESTRICTED;
        } else if (this.minecraft.allowChatOnlyWithFriend()) {
            this.displayMode = ChatComponent.DisplayMode.FOREGROUND_RESTRICTED_FRIENDS_ONLY;
        } else {
            this.displayMode = ChatComponent.DisplayMode.FOREGROUND;
        }
        this.commandSuggestions.setRestrictions(chatAbilities.canSendMessages(), chatAbilities.canSendCommands());
        this.commandSuggestions.updateCommandInfo();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.input);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void resize(final int width, final int height) {
        this.initial = this.input.getValue();
        init(width, height);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.exitReason = ExitReason.INTENTIONAL;
        super.onClose();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.minecraft.gui.hud.getChat().resetChatScroll();
        this.initial = this.input.getValue();
        if (shouldDiscardDraft() || StringUtils.isBlank(this.initial)) {
            this.minecraft.gui.hud.getChat().discardDraft();
        } else if (!this.isDraft) {
            this.minecraft.gui.hud.getChat().saveAsDraft(this.initial);
        }
    }

    protected boolean shouldDiscardDraft() {
        return (this.exitReason == ExitReason.INTERRUPTED || (this.exitReason == ExitReason.INTENTIONAL && this.minecraft.options.saveChatDrafts().get().booleanValue())) ? false : true;
    }

    private void onEdited(final String value) {
        this.commandSuggestions.setAllowSuggestions(true);
        this.commandSuggestions.updateCommandInfo();
        this.isDraft = false;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.commandSuggestions.keyPressed(event)) {
            return true;
        }
        if (this.isDraft && event.shortcutKey() == 8) {
            this.input.setValue(LocalTime.ROOT_LOCALE);
            this.isDraft = false;
            return true;
        } else if (super.keyPressed(event)) {
            return true;
        } else {
            if (event.isConfirmation()) {
                if (!this.commandSuggestions.hasAllowedInput()) {
                    return true;
                }
                handleChatInput(this.input.getValue(), true);
                if (this.closeOnSubmit) {
                    this.exitReason = ExitReason.DONE;
                    this.minecraft.gui.setScreen(null);
                    return true;
                }
                this.input.setValue(LocalTime.ROOT_LOCALE);
                this.minecraft.gui.hud.getChat().resetChatScroll();
                return true;
            }
            switch (event.shortcutKey()) {
                case InputConstants.KEYCODE_PAGEUP /* 1073741899 */:
                    this.minecraft.gui.hud.getChat().scrollChat(this.minecraft.gui.hud.getChat().getLinesPerPage() - 1);
                    return true;
                case 1073741900:
                case InputConstants.KEYCODE_END /* 1073741901 */:
                case InputConstants.KEYCODE_RIGHT /* 1073741903 */:
                case InputConstants.KEYCODE_LEFT /* 1073741904 */:
                default:
                    return false;
                case InputConstants.KEYCODE_PAGEDOWN /* 1073741902 */:
                    this.minecraft.gui.hud.getChat().scrollChat((-this.minecraft.gui.hud.getChat().getLinesPerPage()) + 1);
                    return true;
                case 1073741905:
                    moveInHistory(1);
                    return true;
                case 1073741906:
                    moveInHistory(-1);
                    return true;
            }
        }
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, double scrollY) {
        double scrollY2 = Math.clamp(scrollY, -1.0d, 1.0d);
        if (this.commandSuggestions.mouseScrolled(scrollY2)) {
            return true;
        }
        if (!this.minecraft.hasShiftDown()) {
            scrollY2 *= 7.0d;
        }
        this.minecraft.gui.hud.getChat().scrollChat((int) scrollY2);
        return true;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.commandSuggestions.mouseClicked(event)) {
            return true;
        }
        if (event.isLeftMouse()) {
            int screenHeight = this.minecraft.getWindow().getGuiScaledHeight();
            ActiveTextCollector.ClickableStyleFinder finder = new ActiveTextCollector.ClickableStyleFinder(getFont(), (int) event.x(), (int) event.y()).includeInsertions(insertionClickMode());
            this.minecraft.gui.hud.getChat().captureClickableText(finder, screenHeight, this.minecraft.gui.hud.getGuiTicks(), this.displayMode);
            Style clicked = finder.result();
            if (clicked != null && handleComponentClicked(clicked, insertionClickMode())) {
                this.initial = this.input.getValue();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean insertionClickMode() {
        return this.minecraft.hasShiftDown();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void insertText(final String text, final boolean replace) {
        if (replace) {
            this.input.setValue(text);
        } else {
            this.input.insertText(text);
        }
    }

    public void moveInHistory(final int dir) {
        int newPos = this.historyPos + dir;
        int max = this.minecraft.gui.hud.getChat().getRecentChat().size();
        int newPos2 = Math.clamp(newPos, 0, max);
        if (newPos2 == this.historyPos) {
            return;
        }
        if (newPos2 == max) {
            this.historyPos = max;
            this.input.setValue(this.historyBuffer);
            return;
        }
        if (this.historyPos == max) {
            this.historyBuffer = this.input.getValue();
        }
        this.input.setValue(this.minecraft.gui.hud.getChat().getRecentChat().get(newPos2));
        this.commandSuggestions.setAllowSuggestions(false);
        this.historyPos = newPos2;
    }

    private FormattedCharSequence formatChat(final String text, final int offset) {
        if (this.isDraft) {
            return FormattedCharSequence.forward(text, Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true));
        }
        return null;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        graphics.fill(2, this.height - 14, this.width - 2, this.height - 2, this.minecraft.options.getBackgroundColor(ChunkSkyLightSources.NEGATIVE_INFINITY));
        this.minecraft.gui.hud.getChat().extractRenderState(graphics, this.font, this.minecraft.gui.hud.getGuiTicks(), this.displayMode, insertionClickMode());
        super.extractRenderState(graphics);
        this.commandSuggestions.extractRenderState(graphics);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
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
    protected void updateNarrationState(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getTitle());
        if (this.displayMode.restrictedPrompt != null) {
            output.add(NarratedElementType.USAGE, CommonComponents.joinForNarration(USAGE_TEXT, this.displayMode.restrictedPrompt.narration()));
        } else {
            output.add(NarratedElementType.USAGE, USAGE_TEXT);
        }
        String value = this.input.getValue();
        if (!value.isEmpty()) {
            output.nest().add(NarratedElementType.TITLE, Component.translatable("chat_screen.message", value));
        }
    }

    public void handleChatInput(String msg, final boolean addToRecent) {
        String msg2 = normalizeChatMessage(msg);
        if (msg2.isEmpty()) {
            return;
        }
        if (addToRecent) {
            this.minecraft.gui.hud.getChat().addRecentChat(msg2);
        }
        if (msg2.startsWith("/")) {
            this.minecraft.player.connection.sendCommand(msg2.substring(1));
        } else {
            this.minecraft.player.connection.sendChat(msg2);
        }
    }

    public String normalizeChatMessage(final String message) {
        return StringUtil.trimChatMessage(StringUtils.normalizeSpace(message.trim()));
    }
}
