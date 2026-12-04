package net.minecraft.client.multiplayer.chat;

import com.mojang.authlib.GameProfile;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.util.StringDecomposer;
import net.minecraft.util.Util;
import org.apache.commons.lang3.StringUtils;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/chat/ChatListener.class */
public class ChatListener {
    private static final Component CHAT_VALIDATION_ERROR = Component.translatable("chat.validation_error").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC);
    private final Minecraft minecraft;
    private final Deque<Message> delayedMessageQueue = new ArrayDeque();
    private long messageDelay;
    private long previousMessageTime;

    public ChatListener(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void tick() {
        Message message;
        if (this.minecraft.isPaused()) {
            if (this.messageDelay > 0) {
                this.previousMessageTime += 50;
            }
        } else if (this.messageDelay == 0) {
            if (!this.delayedMessageQueue.isEmpty()) {
                flushQueue();
            }
        } else if (Util.getMillis() >= this.previousMessageTime + this.messageDelay) {
            do {
                message = this.delayedMessageQueue.poll();
                if (message == null) {
                    return;
                }
            } while (!message.accept());
        }
    }

    public void setMessageDelay(final double messageDelaySeconds) {
        long messageDelay = (long) (messageDelaySeconds * 1000.0d);
        if (messageDelay == 0 && this.messageDelay > 0 && !this.minecraft.isPaused()) {
            flushQueue();
        }
        this.messageDelay = messageDelay;
    }

    public void acceptNextDelayedMessage() {
        this.delayedMessageQueue.remove().accept();
    }

    public long queueSize() {
        return this.delayedMessageQueue.size();
    }

    public void flushQueue() {
        this.delayedMessageQueue.forEach((v0) -> {
            v0.accept();
        });
        this.delayedMessageQueue.clear();
        this.previousMessageTime = 0L;
    }

    public boolean removeFromDelayedMessageQueue(final MessageSignature signature) {
        return this.delayedMessageQueue.removeIf(message -> {
            return signature.equals(message.signature());
        });
    }

    private void handleMessage(final MessageSignature signature, final BooleanSupplier handler) {
        if (this.messageDelay > 0) {
            this.delayedMessageQueue.add(new Message(signature, handler));
        } else {
            handler.getAsBoolean();
        }
    }

    public void handlePlayerChatMessage(final PlayerChatMessage message, final GameProfile sender, final ChatType.Bound boundChatType) {
        boolean onlyShowSecure = this.minecraft.options.onlyShowSecureChat().get().booleanValue();
        PlayerChatMessage displayedMessage = onlyShowSecure ? message.removeUnsignedContent() : message;
        Component displayedContent = displayedMessage.decoratedContent();
        Instant received = Instant.now();
        handleMessage(message.signature(), () -> {
            boolean wasShown = showMessageToPlayer(boundChatType, message, displayedContent, sender, onlyShowSecure, received);
            ClientPacketListener connection = this.minecraft.getConnection();
            if (connection != null && message.signature() != null) {
                connection.markMessageAsProcessed(message.signature(), wasShown);
            }
            return wasShown;
        });
    }

    public void handleChatMessageError(final UUID senderId, final MessageSignature invalidSignature, final ChatType.Bound boundChatType) {
        handleMessage(null, () -> {
            LocalPlayer receiver;
            ClientPacketListener connection = this.minecraft.getConnection();
            if (connection != null && invalidSignature != null) {
                connection.markMessageAsProcessed(invalidSignature, false);
            }
            if (this.minecraft.isBlocked(senderId) || this.minecraft.isFriendOnlyRestricted(senderId) || (receiver = this.minecraft.player) == null || !receiver.chatAbilities().canReceivePlayerMessages()) {
                return false;
            }
            Component decoratedMessage = boundChatType.decorate(CHAT_VALIDATION_ERROR);
            this.minecraft.gui.hud.getChat().addPlayerMessage(decoratedMessage, null, GuiMessageTag.chatError());
            this.minecraft.getNarrator().saySystemChatQueued(boundChatType.decorateNarration(CHAT_VALIDATION_ERROR));
            this.previousMessageTime = Util.getMillis();
            return true;
        });
    }

    public void handleDisguisedChatMessage(final Component message, final ChatType.Bound boundChatType) {
        Instant received = Instant.now();
        handleMessage(null, () -> {
            LocalPlayer receiver = this.minecraft.player;
            if (receiver == null || !receiver.chatAbilities().canReceivePlayerMessages()) {
                return false;
            }
            Component decoratedMessage = boundChatType.decorate(message);
            this.minecraft.gui.hud.getChat().addPlayerMessage(decoratedMessage, null, GuiMessageTag.system());
            narrateChatMessage(boundChatType, message);
            logSystemMessage(decoratedMessage, received);
            this.previousMessageTime = Util.getMillis();
            return true;
        });
    }

    private boolean showMessageToPlayer(final ChatType.Bound boundChatType, final PlayerChatMessage message, final Component displayedContent, final GameProfile sender, final boolean onlyShowSecure, final Instant received) {
        LocalPlayer receiver;
        Component decoratedMessage = boundChatType.decorate(displayedContent);
        ChatTrustLevel trustLevel = evaluateTrustLevel(message, decoratedMessage, received);
        if ((onlyShowSecure && trustLevel.isNotSecure()) || this.minecraft.isBlocked(message.sender()) || message.isFullyFiltered() || this.minecraft.isFriendOnlyRestricted(message.sender()) || (receiver = this.minecraft.player) == null || !receiver.chatAbilities().canReceivePlayerMessages()) {
            return false;
        }
        GuiMessageTag tag = trustLevel.createTag(message);
        MessageSignature signature = message.signature();
        FilterMask filterMask = message.filterMask();
        if (filterMask.isEmpty()) {
            this.minecraft.gui.hud.getChat().addPlayerMessage(decoratedMessage, signature, tag);
            narrateChatMessage(boundChatType, displayedContent);
        } else {
            Component filteredContent = filterMask.applyWithFormatting(message.signedContent());
            if (filteredContent != null) {
                this.minecraft.gui.hud.getChat().addPlayerMessage(boundChatType.decorate(filteredContent), signature, tag);
                narrateChatMessage(boundChatType, filteredContent);
            }
        }
        logPlayerMessage(message, sender, trustLevel);
        this.previousMessageTime = Util.getMillis();
        return true;
    }

    private void narrateChatMessage(final ChatType.Bound boundChatType, final Component content) {
        this.minecraft.getNarrator().sayChatQueued(boundChatType.decorateNarration(content));
    }

    private ChatTrustLevel evaluateTrustLevel(final PlayerChatMessage message, final Component decoratedMessage, final Instant received) {
        if (isSenderLocalPlayer(message.sender())) {
            return ChatTrustLevel.SECURE;
        }
        return ChatTrustLevel.evaluate(message, decoratedMessage, received);
    }

    private void logPlayerMessage(final PlayerChatMessage message, final GameProfile sender, final ChatTrustLevel trustLevel) {
        ChatLog chatLog = this.minecraft.getReportingContext().chatLog();
        chatLog.push(LoggedChatMessage.player(sender, message, trustLevel));
    }

    private void logSystemMessage(final Component message, final Instant timeStamp) {
        ChatLog chatLog = this.minecraft.getReportingContext().chatLog();
        chatLog.push(LoggedChatMessage.system(message, timeStamp));
    }

    public void handleSystemMessage(final Component message, final boolean remote) {
        LocalPlayer receiver;
        UUID guessedUUID = guessChatUUID(message);
        if (this.minecraft.options.hideMatchedNames().get().booleanValue() && this.minecraft.isBlocked(guessedUUID)) {
            return;
        }
        if ((guessedUUID != Util.NIL_UUID && this.minecraft.isFriendOnlyRestricted(guessedUUID)) || (receiver = this.minecraft.player) == null || !receiver.chatAbilities().canReceiveSystemMessages()) {
            return;
        }
        if (remote) {
            this.minecraft.gui.hud.getChat().addServerSystemMessage(message);
            logSystemMessage(message, Instant.now());
        } else {
            this.minecraft.gui.hud.getChat().addClientSystemMessage(message);
        }
        this.minecraft.getNarrator().saySystemChatQueued(message);
    }

    public void handleOverlay(final Component message) {
        this.minecraft.gui.hud.setOverlayMessage(message, false);
        this.minecraft.getNarrator().saySystemQueued(message);
    }

    private UUID guessChatUUID(final Component message) {
        String noFormatMessage = StringDecomposer.getPlainText(message);
        String possibleMention = StringUtils.substringBetween(noFormatMessage, "<", ">");
        if (possibleMention == null) {
            return Util.NIL_UUID;
        }
        return this.minecraft.getPlayerSocialManager().getDiscoveredUUID(possibleMention);
    }

    private boolean isSenderLocalPlayer(final UUID senderProfileId) {
        if (this.minecraft.isLocalServer() && this.minecraft.player != null) {
            UUID localProfileId = this.minecraft.player.getGameProfile().id();
            return localProfileId.equals(senderProfileId);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/chat/ChatListener$Message.class */
    public static final class Message extends Record {
        private final MessageSignature signature;
        private final BooleanSupplier handler;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.chat.ChatListener.Message.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.chat.ChatListener.Message.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.chat.ChatListener.Message.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.chat.ChatListener.Message.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.chat.ChatListener.Message.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.chat.ChatListener.Message.equals(java.lang.Object):boolean");
        }

        private Message(MessageSignature signature, BooleanSupplier handler) {
            this.signature = signature;
            this.handler = handler;
        }

        public MessageSignature signature() {
            return this.signature;
        }

        public BooleanSupplier handler() {
            return this.handler;
        }

        public boolean accept() {
            return this.handler.getAsBoolean();
        }
    }
}
