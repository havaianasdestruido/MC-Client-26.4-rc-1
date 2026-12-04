package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.CommandHistory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.ArrayListDeque;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent.class */
public class ChatComponent {
    private static final int MAX_CHAT_HISTORY = 100;
    private static final int MESSAGE_INDENT = 4;
    private static final int BOTTOM_MARGIN = 40;
    private static final int TOOLTIP_MAX_WIDTH = 210;
    private static final int TIME_BEFORE_MESSAGE_DELETION = 60;
    public static final int MESSAGE_BOTTOM_TO_MESSAGE_TOP = 8;
    private final Minecraft minecraft;
    private final CommandHistory commandHistory;
    private int chatScrollbarPos;
    private boolean newMessageSinceScroll;
    private Draft latestDraft;
    private ChatScreen preservedScreen;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component DELETED_CHAT_MESSAGE = Component.translatable("chat.deleted_marker").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
    public static final Identifier QUEUE_EXPAND_ID = Identifier.withDefaultNamespace("internal/expand_chat_queue");
    private static final Style QUEUE_EXPAND_TEXT_STYLE = Style.EMPTY.withClickEvent(new ClickEvent.Custom(QUEUE_EXPAND_ID, Optional.empty())).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.queue.tooltip")));
    public static final Identifier GO_TO_RESTRICTIONS_SCREEN = Identifier.withDefaultNamespace("internal/go_to_restrictions_screen");
    private final ArrayListDeque<String> recentChat = new ArrayListDeque<>(100);
    private final List<GuiMessage> allMessages = new ArrayList();
    private final List<GuiMessage.Line> trimmedMessages = new ArrayList();
    private final List<DelayedMessageDeletion> messageDeletionQueue = new ArrayList();
    private Predicate<GuiMessage> visibleMessageFilter = guiMessage -> {
        return true;
    };

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess.class */
    public interface ChatGraphicsAccess {
        void updatePose(final Consumer<Matrix3x2f> updater);

        void fill(int x0, int y0, int x1, int y1, int color);

        boolean handleMessage(int textTop, float opacity, FormattedCharSequence message);

        void handleTag(int x0, int y0, int x1, int y1, float opacity, GuiMessageTag tag);

        void handleTagIcon(int left, int bottom, boolean forceVisible, GuiMessageTag tag, GuiMessageTag.Icon icon);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$LineConsumer.class */
    public interface LineConsumer {
        void accept(GuiMessage.Line line, int lineIndex, float alpha);
    }

    public ChatComponent(final Minecraft minecraft) {
        this.minecraft = minecraft;
        this.commandHistory = new CommandHistory(minecraft.gameDirectory.toPath());
        this.recentChat.addAll(this.commandHistory.history());
    }

    public void tick() {
        if (!this.messageDeletionQueue.isEmpty()) {
            processMessageDeletionQueue();
        }
    }

    public void setVisibleMessageFilter(final Predicate<GuiMessage> visibleMessageFilter) {
        this.visibleMessageFilter = visibleMessageFilter;
        refreshTrimmedMessages();
    }

    private int forEachLine(final AlphaCalculator alphaCalculator, final LineConsumer lineConsumer) {
        int perPage = getLinesPerPage();
        int count = 0;
        for (int i = Math.min(this.trimmedMessages.size() - this.chatScrollbarPos, perPage) - 1; i >= 0; i--) {
            int messageIndex = i + this.chatScrollbarPos;
            GuiMessage.Line message = this.trimmedMessages.get(messageIndex);
            float alpha = alphaCalculator.calculate(message);
            if (alpha > 1.0E-5f) {
                count++;
                lineConsumer.accept(message, i, alpha);
            }
        }
        return count;
    }

    public void extractRenderState(final GuiGraphicsExtractor graphics, final Font font, final int ticks, final DisplayMode displayMode, final boolean changeCursorOnInsertions) {
        graphics.pose().pushMatrix();
        extractRenderState(displayMode.foreground ? new DrawingFocusedGraphicsAccess(graphics, font, graphics.mouseX(), graphics.mouseY(), changeCursorOnInsertions) : new DrawingBackgroundGraphicsAccess(graphics), graphics.guiHeight(), ticks, displayMode);
        graphics.pose().popMatrix();
    }

    public void captureClickableText(final ActiveTextCollector activeTextCollector, final int screenHeight, final int ticks, final DisplayMode displayMode) {
        extractRenderState(new ClickableTextOnlyGraphicsAccess(activeTextCollector), screenHeight, ticks, displayMode);
    }

    private void extractRenderState(final ChatGraphicsAccess graphics, final int screenHeight, final int ticks, final DisplayMode displayMode) {
        boolean isForeground = displayMode.foreground;
        RestrictedPrompt restrictedPrompt = displayMode.restrictedPrompt;
        int total = this.trimmedMessages.size();
        if (total == 0 && restrictedPrompt == null) {
            return;
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("chat");
        float scale = (float) getScale();
        int maxWidth = Mth.ceil(getWidth() / scale);
        final int chatBottom = Mth.floor((screenHeight - 40) / scale);
        final float textOpacity = (this.minecraft.options.chatOpacity().get().floatValue() * 0.9f) + 0.1f;
        float backgroundOpacity = this.minecraft.options.textBackgroundOpacity().get().floatValue();
        Objects.requireNonNull(this.minecraft.font);
        double chatLineSpacing = this.minecraft.options.chatLineSpacing().get().doubleValue();
        final int entryHeight = (int) (9 * (chatLineSpacing + 1.0d));
        final int entryBottomToMessageY = (int) Math.round((8.0d * (chatLineSpacing + 1.0d)) - (4.0d * chatLineSpacing));
        long queueSize = this.minecraft.gui.chatListener().queueSize();
        AlphaCalculator alphaCalculator = isForeground ? AlphaCalculator.FULLY_VISIBLE : AlphaCalculator.timeBased(ticks);
        graphics.updatePose(pose -> {
            pose.scale(scale, scale);
            pose.translate(4.0f, 0.0f);
        });
        int count = forEachLine(alphaCalculator, line, lineIndex, alpha -> {
            int entryBottom = chatBottom - (lineIndex * entryHeight);
            int entryTop = entryBottom - entryHeight;
            graphics.fill(-4, entryTop, maxWidth + 4 + 4, entryBottom, ARGB.black(alpha * backgroundOpacity));
        });
        int lineAboveMessagesY = chatBottom - ((count + 1) * entryHeight);
        if (queueSize > 0) {
            graphics.fill(-2, chatBottom, maxWidth + 4, chatBottom + 9, ARGB.black(backgroundOpacity));
        }
        if (restrictedPrompt != null) {
            graphics.fill(-2, lineAboveMessagesY, maxWidth + 4 + 4, lineAboveMessagesY + entryHeight, ARGB.black(backgroundOpacity));
        }
        forEachLine(alphaCalculator, new LineConsumer(this) { // from class: net.minecraft.client.gui.components.ChatComponent.1
            private boolean hoveredOverCurrentMessage;
            final /* synthetic */ ChatComponent this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.client.gui.components.ChatComponent.LineConsumer
            public void accept(final GuiMessage.Line line2, final int lineIndex2, final float alpha2) {
                boolean forceIconRendering;
                int entryBottom = chatBottom - (lineIndex2 * entryHeight);
                int entryTop = entryBottom - entryHeight;
                int textTop = entryBottom - entryBottomToMessageY;
                boolean hoveredOverCurrentLine = graphics.handleMessage(textTop, alpha2 * textOpacity, line2.content());
                this.hoveredOverCurrentMessage |= hoveredOverCurrentLine;
                if (line2.endOfEntry()) {
                    forceIconRendering = this.hoveredOverCurrentMessage;
                    this.hoveredOverCurrentMessage = false;
                } else {
                    forceIconRendering = false;
                }
                GuiMessageTag tag = line2.tag();
                if (tag != null) {
                    graphics.handleTag(-4, entryTop, -2, entryBottom, alpha2 * textOpacity, tag);
                    if (tag.icon() != null) {
                        int iconLeft = line2.getTagIconLeft(this.this$0.minecraft.font);
                        int textBottom = textTop + val$messageHeight;
                        graphics.handleTagIcon(iconLeft, textBottom, forceIconRendering, tag, tag.icon());
                    }
                }
            }
        });
        if (queueSize > 0) {
            int queueLineBottom = chatBottom + 9;
            Component queueMessage = Component.translatable("chat.queue", Long.valueOf(queueSize)).setStyle(QUEUE_EXPAND_TEXT_STYLE);
            graphics.handleMessage(queueLineBottom - 8, 0.5f * textOpacity, queueMessage.getVisualOrderText());
        }
        if (restrictedPrompt != null) {
            int restrictedMessageWidth = this.minecraft.font.width(restrictedPrompt.message);
            FormattedCharSequence restrictedMessage = restrictedMessageWidth > maxWidth ? ComponentRenderUtils.clipText(restrictedPrompt.messageWithHover, this.minecraft.font, maxWidth) : restrictedPrompt.message.getVisualOrderText();
            graphics.handleMessage(((lineAboveMessagesY + entryHeight) - entryBottomToMessageY) - 1, textOpacity, restrictedMessage);
        }
        if (total > 0 && isForeground) {
            int chatHeight = count * entryHeight;
            int virtualHeight = total * entryHeight;
            int y = ((this.chatScrollbarPos * chatHeight) / total) - chatBottom;
            int height = (chatHeight * chatHeight) / virtualHeight;
            if (virtualHeight != chatHeight) {
                int alpha2 = y > 0 ? 170 : 96;
                int color = this.newMessageSinceScroll ? 13382451 : 3355562;
                int scrollBarStartX = maxWidth + 4;
                graphics.fill(scrollBarStartX, -y, scrollBarStartX + 2, (-y) - height, ARGB.color(alpha2, color));
                graphics.fill(scrollBarStartX + 2, -y, scrollBarStartX + 1, (-y) - height, ARGB.color(alpha2, 13421772));
            }
        }
        profiler.pop();
    }

    public void clearMessages(final boolean history) {
        this.minecraft.gui.chatListener().flushQueue();
        this.messageDeletionQueue.clear();
        this.trimmedMessages.clear();
        this.allMessages.clear();
        if (history) {
            this.recentChat.clear();
            this.recentChat.addAll(this.commandHistory.history());
        }
    }

    public void addClientSystemMessage(final Component message) {
        addMessage(message, null, GuiMessageSource.SYSTEM_CLIENT, GuiMessageTag.systemSinglePlayer());
    }

    public void addServerSystemMessage(final Component message) {
        addMessage(message, null, GuiMessageSource.SYSTEM_SERVER, GuiMessageTag.systemSinglePlayer());
    }

    public void addPlayerMessage(final Component message, final MessageSignature signature, final GuiMessageTag tag) {
        addMessage(message, signature, GuiMessageSource.PLAYER, tag);
    }

    private void addMessage(final Component contents, final MessageSignature signature, final GuiMessageSource source, final GuiMessageTag tag) {
        GuiMessage message = new GuiMessage(this.minecraft.gui.hud.getGuiTicks(), contents, signature, source, tag);
        if (this.visibleMessageFilter.test(message)) {
            logChatMessage(message);
            addMessageToDisplayQueue(message);
            addMessageToQueue(message);
        }
    }

    private void logChatMessage(final GuiMessage message) {
        String messageString = message.content().getString().replaceAll("\r", "\\\\r").replaceAll(SigningCryptoUtils.MIME_LINE_SEPARATOR, "\\\\n");
        String logTag = (String) Optionull.map(message.tag(), (v0) -> {
            return v0.logTag();
        });
        if (logTag != null) {
            LOGGER.info("[{}] [CHAT] {}", logTag, messageString);
        } else {
            LOGGER.info("[CHAT] {}", messageString);
        }
    }

    private void addMessageToDisplayQueue(final GuiMessage message) {
        int maxWidth = Mth.floor(getWidth() / getScale());
        List<FormattedCharSequence> lines = message.splitLines(this.minecraft.font, maxWidth);
        boolean chatting = isChatFocused();
        int i = 0;
        while (i < lines.size()) {
            FormattedCharSequence line = lines.get(i);
            if (chatting && this.chatScrollbarPos > 0) {
                this.newMessageSinceScroll = true;
                scrollChat(1);
            }
            boolean endOfEntry = i == lines.size() - 1;
            this.trimmedMessages.addFirst(new GuiMessage.Line(message, line, endOfEntry));
            i++;
        }
        while (this.trimmedMessages.size() > 100) {
            this.trimmedMessages.removeLast();
        }
    }

    private void addMessageToQueue(final GuiMessage message) {
        this.allMessages.addFirst(message);
        while (this.allMessages.size() > 100) {
            this.allMessages.removeLast();
        }
    }

    private void processMessageDeletionQueue() {
        int time = this.minecraft.gui.hud.getGuiTicks();
        this.messageDeletionQueue.removeIf(entry -> {
            return time >= entry.deletableAfter() && deleteMessageOrDelay(entry.signature()) == null;
        });
    }

    public void deleteMessage(final MessageSignature signature) {
        DelayedMessageDeletion delayedMessage = deleteMessageOrDelay(signature);
        if (delayedMessage != null) {
            this.messageDeletionQueue.add(delayedMessage);
        }
    }

    private DelayedMessageDeletion deleteMessageOrDelay(final MessageSignature signature) {
        int time = this.minecraft.gui.hud.getGuiTicks();
        ListIterator<GuiMessage> iterator = this.allMessages.listIterator();
        while (iterator.hasNext()) {
            GuiMessage message = iterator.next();
            if (signature.equals(message.signature())) {
                int deletableAfter = message.addedTime() + 60;
                if (time >= deletableAfter) {
                    iterator.set(createDeletedMarker(message));
                    refreshTrimmedMessages();
                    return null;
                }
                return new DelayedMessageDeletion(signature, deletableAfter);
            }
        }
        return null;
    }

    private static GuiMessage createDeletedMarker(final GuiMessage message) {
        return new GuiMessage(message.addedTime(), DELETED_CHAT_MESSAGE, null, GuiMessageSource.SYSTEM_SERVER, GuiMessageTag.system());
    }

    public void rescaleChat() {
        resetChatScroll();
        refreshTrimmedMessages();
    }

    private void refreshTrimmedMessages() {
        this.trimmedMessages.clear();
        for (GuiMessage message : Lists.reverse(this.allMessages)) {
            if (this.visibleMessageFilter.test(message)) {
                addMessageToDisplayQueue(message);
            }
        }
    }

    public ArrayListDeque<String> getRecentChat() {
        return this.recentChat;
    }

    public void addRecentChat(final String message) {
        if (!message.equals(this.recentChat.peekLast())) {
            if (this.recentChat.size() >= 100) {
                this.recentChat.removeFirst();
            }
            this.recentChat.addLast(message);
        }
        if (message.startsWith("/")) {
            this.commandHistory.addCommand(message);
        }
    }

    public void resetChatScroll() {
        this.chatScrollbarPos = 0;
        this.newMessageSinceScroll = false;
    }

    public void scrollChat(final int dir) {
        this.chatScrollbarPos += dir;
        int max = this.trimmedMessages.size();
        if (this.chatScrollbarPos > max - getLinesPerPage()) {
            this.chatScrollbarPos = max - getLinesPerPage();
        }
        if (this.chatScrollbarPos <= 0) {
            this.chatScrollbarPos = 0;
            this.newMessageSinceScroll = false;
        }
    }

    public boolean isChatFocused() {
        return this.minecraft.gui.screen() instanceof ChatScreen;
    }

    private int getWidth() {
        return getWidth(this.minecraft.options.chatWidth().get().doubleValue());
    }

    private int getHeight() {
        return getHeight((isChatFocused() ? this.minecraft.options.chatHeightFocused().get() : this.minecraft.options.chatHeightUnfocused().get()).doubleValue());
    }

    private double getScale() {
        return this.minecraft.options.chatScale().get().doubleValue();
    }

    public static int getWidth(final double pct) {
        return Mth.floor((pct * 280.0d) + 40.0d);
    }

    public static int getHeight(final double pct) {
        return Mth.floor((pct * 160.0d) + 20.0d);
    }

    public static double defaultUnfocusedPct() {
        return 70.0d / (getHeight(1.0d) - 20);
    }

    public int getLinesPerPage() {
        return getHeight() / getLineHeight();
    }

    private int getLineHeight() {
        Objects.requireNonNull(this.minecraft.font);
        return (int) (9.0d * (this.minecraft.options.chatLineSpacing().get().doubleValue() + 1.0d));
    }

    public void saveAsDraft(final String text) {
        boolean isCommand = text.startsWith("/");
        this.latestDraft = new Draft(text, isCommand ? ChatMethod.COMMAND : ChatMethod.MESSAGE);
    }

    public void discardDraft() {
        this.latestDraft = null;
    }

    public <T extends ChatScreen> T createScreen(final ChatMethod chatMethod, final ChatScreen.ChatConstructor<T> chat) {
        if (this.latestDraft != null && chatMethod.isDraftRestorable(this.latestDraft)) {
            return chat.create(this.latestDraft.text(), true);
        }
        return chat.create(chatMethod.prefix(), false);
    }

    public void openScreen(final ChatMethod chatMethod, final ChatScreen.ChatConstructor<?> chat) {
        this.minecraft.gui.setScreen(createScreen(chatMethod, chat));
    }

    public void preserveCurrentChatScreen() {
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof ChatScreen) {
            ChatScreen chatScreen = (ChatScreen) screen;
            this.preservedScreen = chatScreen;
        }
    }

    public ChatScreen restoreChatScreen() {
        ChatScreen restoredScreen = this.preservedScreen;
        this.preservedScreen = null;
        return restoredScreen;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$DelayedMessageDeletion.class */
    public static final class DelayedMessageDeletion extends Record {
        private final MessageSignature signature;
        private final int deletableAfter;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.DelayedMessageDeletion.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.DelayedMessageDeletion.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.DelayedMessageDeletion.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.DelayedMessageDeletion.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.DelayedMessageDeletion.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.DelayedMessageDeletion.equals(java.lang.Object):boolean");
        }

        private DelayedMessageDeletion(MessageSignature signature, int deletableAfter) {
            this.signature = signature;
            this.deletableAfter = deletableAfter;
        }

        public MessageSignature signature() {
            return this.signature;
        }

        public int deletableAfter() {
            return this.deletableAfter;
        }
    }

    public State storeState() {
        return new State(List.copyOf(this.allMessages), List.copyOf(this.recentChat), List.copyOf(this.messageDeletionQueue));
    }

    public void restoreState(final State state) {
        this.recentChat.clear();
        this.recentChat.addAll(state.history);
        this.messageDeletionQueue.clear();
        this.messageDeletionQueue.addAll(state.delayedMessageDeletions);
        this.allMessages.clear();
        this.allMessages.addAll(state.messages);
        refreshTrimmedMessages();
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$State.class */
    public static class State {
        private final List<GuiMessage> messages;
        private final List<String> history;
        private final List<DelayedMessageDeletion> delayedMessageDeletions;

        public State(final List<GuiMessage> messages, final List<String> history, final List<DelayedMessageDeletion> delayedMessageDeletions) {
            this.messages = messages;
            this.history = history;
            this.delayedMessageDeletions = delayedMessageDeletions;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$Draft.class */
    public static final class Draft extends Record {
        private final String text;
        private final ChatMethod chatMethod;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.Draft.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.Draft.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.Draft.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.Draft.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.Draft.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.Draft.equals(java.lang.Object):boolean");
        }

        public Draft(String text, ChatMethod chatMethod) {
            this.text = text;
            this.chatMethod = chatMethod;
        }

        public String text() {
            return this.text;
        }

        public ChatMethod chatMethod() {
            return this.chatMethod;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$ChatMethod.class */
    public enum ChatMethod {
        MESSAGE(LocalTime.ROOT_LOCALE) { // from class: net.minecraft.client.gui.components.ChatComponent.ChatMethod.1
            @Override // net.minecraft.client.gui.components.ChatComponent.ChatMethod
            public boolean isDraftRestorable(final Draft draft) {
                return true;
            }
        },
        COMMAND("/") { // from class: net.minecraft.client.gui.components.ChatComponent.ChatMethod.2
            @Override // net.minecraft.client.gui.components.ChatComponent.ChatMethod
            public boolean isDraftRestorable(final Draft draft) {
                return this == draft.chatMethod;
            }
        };
        
        private final String prefix;

        public abstract boolean isDraftRestorable(Draft draft);

        ChatMethod(final String prefix) {
            this.prefix = prefix;
        }

        public String prefix() {
            return this.prefix;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$AlphaCalculator.class */
    public interface AlphaCalculator {
        public static final AlphaCalculator FULLY_VISIBLE = line -> {
            return 1.0f;
        };

        float calculate(GuiMessage.Line message);

        static AlphaCalculator timeBased(final int currentTickTime) {
            return message -> {
                int tickDelta = currentTickTime - message.addedTime();
                double t = Math.clamp((1.0d - (tickDelta / 200.0d)) * 10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
                return (float) (t * t);
            };
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$DrawingBackgroundGraphicsAccess.class */
    public static class DrawingBackgroundGraphicsAccess implements ChatGraphicsAccess {
        private final GuiGraphicsExtractor graphics;
        private final ActiveTextCollector textRenderer;
        private ActiveTextCollector.Parameters parameters;

        public DrawingBackgroundGraphicsAccess(final GuiGraphicsExtractor graphics) {
            this.graphics = graphics;
            this.textRenderer = graphics.textRenderer(GuiGraphicsExtractor.HoveredTextEffects.NONE, null);
            this.parameters = this.textRenderer.defaultParameters();
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void updatePose(final Consumer<Matrix3x2f> updater) {
            updater.accept(this.graphics.pose());
            this.parameters = this.parameters.withPose(new Matrix3x2f(this.graphics.pose()));
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void fill(final int x0, final int y0, final int x1, final int y1, final int color) {
            this.graphics.fill(x0, y0, x1, y1, color);
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public boolean handleMessage(final int textTop, final float opacity, final FormattedCharSequence message) {
            this.textRenderer.accept(TextAlignment.LEFT, 0, textTop, this.parameters.withOpacity(opacity), message);
            return false;
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void handleTag(final int x0, final int y0, final int x1, final int y1, final float opacity, final GuiMessageTag tag) {
            int indicatorColor = ARGB.color(opacity, tag.indicatorColor());
            this.graphics.fill(x0, y0, x1, y1, indicatorColor);
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void handleTagIcon(final int left, final int bottom, final boolean forceVisible, final GuiMessageTag tag, final GuiMessageTag.Icon icon) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$DrawingFocusedGraphicsAccess.class */
    public static class DrawingFocusedGraphicsAccess implements ChatGraphicsAccess, Consumer<Style> {
        private final GuiGraphicsExtractor graphics;
        private final Font font;
        private final ActiveTextCollector textRenderer;
        private ActiveTextCollector.Parameters parameters;
        private final int globalMouseX;
        private final int globalMouseY;
        private final Vector2f localMousePos = new Vector2f();
        private Style hoveredStyle;
        private final boolean changeCursorOnInsertions;

        public DrawingFocusedGraphicsAccess(final GuiGraphicsExtractor graphics, final Font font, final int mouseX, final int mouseY, final boolean changeCursorOnInsertions) {
            this.graphics = graphics;
            this.font = font;
            this.textRenderer = graphics.textRenderer(GuiGraphicsExtractor.HoveredTextEffects.TOOLTIP_AND_CURSOR, this);
            this.globalMouseX = mouseX;
            this.globalMouseY = mouseY;
            this.changeCursorOnInsertions = changeCursorOnInsertions;
            this.parameters = this.textRenderer.defaultParameters();
            updateLocalMousePos();
        }

        private void updateLocalMousePos() {
            this.graphics.pose().invert(new Matrix3x2f()).transformPosition(this.globalMouseX, this.globalMouseY, this.localMousePos);
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void updatePose(final Consumer<Matrix3x2f> updater) {
            updater.accept(this.graphics.pose());
            this.parameters = this.parameters.withPose(new Matrix3x2f(this.graphics.pose()));
            updateLocalMousePos();
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void fill(final int x0, final int y0, final int x1, final int y1, final int color) {
            this.graphics.fill(x0, y0, x1, y1, color);
        }

        @Override // java.util.function.Consumer
        public void accept(final Style style) {
            this.hoveredStyle = style;
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public boolean handleMessage(final int textTop, final float opacity, final FormattedCharSequence message) {
            this.hoveredStyle = null;
            this.textRenderer.accept(TextAlignment.LEFT, 0, textTop, this.parameters.withOpacity(opacity), message);
            if (this.changeCursorOnInsertions && this.hoveredStyle != null && this.hoveredStyle.getInsertion() != null) {
                this.graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
            return this.hoveredStyle != null;
        }

        private boolean isMouseOver(final int left, final int top, final int right, final int bottom) {
            return ActiveTextCollector.isPointInRectangle(this.localMousePos.x, this.localMousePos.y, left, top, right, bottom);
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void handleTag(final int x0, final int y0, final int x1, final int y1, final float opacity, final GuiMessageTag tag) {
            int indicatorColor = ARGB.color(opacity, tag.indicatorColor());
            this.graphics.fill(x0, y0, x1, y1, indicatorColor);
            if (isMouseOver(x0, y0, x1, y1)) {
                showTooltip(tag);
            }
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void handleTagIcon(final int left, final int bottom, final boolean forceVisible, final GuiMessageTag tag, final GuiMessageTag.Icon icon) {
            int top = (bottom - icon.height) - 1;
            int right = left + icon.width;
            boolean isMouseOver = isMouseOver(left, top, right, bottom);
            if (isMouseOver) {
                showTooltip(tag);
            }
            if (forceVisible || isMouseOver) {
                icon.extractRenderState(this.graphics, left, top);
            }
        }

        private void showTooltip(final GuiMessageTag tag) {
            if (tag.text() != null) {
                this.graphics.setTooltipForNextFrame(this.font, this.font.split(tag.text(), ChatComponent.TOOLTIP_MAX_WIDTH), this.globalMouseX, this.globalMouseY);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$ClickableTextOnlyGraphicsAccess.class */
    private static class ClickableTextOnlyGraphicsAccess implements ChatGraphicsAccess {
        private final ActiveTextCollector output;

        public ClickableTextOnlyGraphicsAccess(final ActiveTextCollector output) {
            this.output = output;
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void updatePose(final Consumer<Matrix3x2f> updater) {
            ActiveTextCollector.Parameters defaultParameters = this.output.defaultParameters();
            Matrix3x2f newPose = new Matrix3x2f(defaultParameters.pose());
            updater.accept(newPose);
            this.output.defaultParameters(defaultParameters.withPose(newPose));
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void fill(final int x0, final int y0, final int x1, final int y1, final int color) {
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public boolean handleMessage(final int textTop, final float opacity, final FormattedCharSequence message) {
            this.output.accept(TextAlignment.LEFT, 0, textTop, message);
            return false;
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void handleTag(final int x0, final int y0, final int x1, final int y1, final float opacity, final GuiMessageTag tag) {
        }

        @Override // net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess
        public void handleTagIcon(final int left, final int bottom, final boolean forceVisible, final GuiMessageTag tag, final GuiMessageTag.Icon icon) {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$DisplayMode.class */
    public enum DisplayMode {
        BACKGROUND(false, null),
        FOREGROUND(true, null),
        FOREGROUND_RESTRICTED(true, new RestrictedPrompt(Component.translatable("chat_screen.restricted"), Component.translatable("chat_screen.restricted.narration"))),
        FOREGROUND_RESTRICTED_FRIENDS_ONLY(true, new RestrictedPrompt(Component.translatable("chat_screen.restricted_friends_only"), Component.translatable("chat_screen.restricted_friends_only.narration")));
        
        public final boolean foreground;
        public final RestrictedPrompt restrictedPrompt;

        DisplayMode(final boolean foreground, final RestrictedPrompt restrictedPrompt) {
            this.foreground = foreground;
            this.restrictedPrompt = restrictedPrompt;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ChatComponent$RestrictedPrompt.class */
    public static final class RestrictedPrompt extends Record {
        private final Component message;
        private final Component messageWithHover;
        private final Component narration;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.RestrictedPrompt.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.RestrictedPrompt.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.RestrictedPrompt.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.RestrictedPrompt.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.ChatComponent.RestrictedPrompt.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.RestrictedPrompt.equals(java.lang.Object):boolean");
        }

        public RestrictedPrompt(Component message, Component messageWithHover, Component narration) {
            this.message = message;
            this.messageWithHover = messageWithHover;
            this.narration = narration;
        }

        public Component message() {
            return this.message;
        }

        public Component messageWithHover() {
            return this.messageWithHover;
        }

        public Component narration() {
            return this.narration;
        }

        /* JADX WARN: Illegal instructions before constructor call */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public RestrictedPrompt(final net.minecraft.network.chat.Component r9, final net.minecraft.network.chat.Component r10) {
            /*
                r8 = this;
                r0 = r9
                net.minecraft.network.chat.MutableComponent r0 = r0.copy()
                net.minecraft.network.chat.Style r1 = net.minecraft.network.chat.Style.EMPTY
                net.minecraft.ChatFormatting r2 = net.minecraft.ChatFormatting.RED
                net.minecraft.network.chat.Style r1 = r1.withColor(r2)
                r2 = 1
                java.lang.Boolean r2 = java.lang.Boolean.valueOf(r2)
                net.minecraft.network.chat.Style r1 = r1.withUnderlined(r2)
                net.minecraft.network.chat.ClickEvent$Custom r2 = new net.minecraft.network.chat.ClickEvent$Custom
                r3 = r2
                net.minecraft.resources.Identifier r4 = net.minecraft.client.gui.components.ChatComponent.GO_TO_RESTRICTIONS_SCREEN
                java.util.Optional r5 = java.util.Optional.empty()
                r3.<init>(r4, r5)
                net.minecraft.network.chat.Style r1 = r1.withClickEvent(r2)
                net.minecraft.network.chat.MutableComponent r0 = r0.withStyle(r1)
                r11 = r0
                r0 = r8
                r1 = r11
                r2 = r11
                net.minecraft.network.chat.MutableComponent r2 = r2.copy()
                net.minecraft.network.chat.Style r3 = net.minecraft.network.chat.Style.EMPTY
                net.minecraft.network.chat.HoverEvent$ShowText r4 = new net.minecraft.network.chat.HoverEvent$ShowText
                r5 = r4
                r6 = r9
                r5.<init>(r6)
                net.minecraft.network.chat.Style r3 = r3.withHoverEvent(r4)
                net.minecraft.network.chat.MutableComponent r2 = net.minecraft.network.chat.ComponentUtils.mergeStyles(r2, r3)
                r3 = r10
                r0.<init>(r1, r2, r3)
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.ChatComponent.RestrictedPrompt.<init>(net.minecraft.network.chat.Component, net.minecraft.network.chat.Component):void");
        }
    }
}
