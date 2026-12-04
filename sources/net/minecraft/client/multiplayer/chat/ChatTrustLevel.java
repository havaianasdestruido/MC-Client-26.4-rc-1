package net.minecraft.client.multiplayer.chat;

import com.mojang.serialization.Codec;
import java.time.Instant;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/chat/ChatTrustLevel.class */
public enum ChatTrustLevel implements StringRepresentable {
    SECURE("secure"),
    MODIFIED("modified"),
    NOT_SECURE("not_secure");
    
    public static final Codec<ChatTrustLevel> CODEC = StringRepresentable.fromEnum(ChatTrustLevel::values);
    private final String serializedName;

    ChatTrustLevel(final String serializedName) {
        this.serializedName = serializedName;
    }

    public static ChatTrustLevel evaluate(final PlayerChatMessage message, final Component decoratedMessage, final Instant received) {
        if (!message.hasSignature() || message.hasExpiredClient(received)) {
            return NOT_SECURE;
        }
        if (isModified(message, decoratedMessage)) {
            return MODIFIED;
        }
        return SECURE;
    }

    private static boolean isModified(final PlayerChatMessage message, final Component decoratedMessage) {
        if (!decoratedMessage.getString().contains(message.signedContent())) {
            return true;
        }
        Component decoratedContent = message.unsignedContent();
        if (decoratedContent == null) {
            return false;
        }
        return containsModifiedStyle(decoratedContent);
    }

    private static boolean containsModifiedStyle(final Component decoratedContent) {
        return ((Boolean) decoratedContent.visit(style, str -> {
            if (isModifiedStyle(style)) {
                return Optional.of(true);
            }
            return Optional.empty();
        }, true, Style.EMPTY).orElse(false)).booleanValue();
    }

    private static boolean isModifiedStyle(final Style style) {
        return !style.getFont().equals(FontDescription.DEFAULT);
    }

    public boolean isNotSecure() {
        return this == NOT_SECURE;
    }

    public GuiMessageTag createTag(final PlayerChatMessage message) {
        switch (ordinal()) {
            case 1:
                return GuiMessageTag.chatModified(message.signedContent());
            case 2:
                return GuiMessageTag.chatNotSecure();
            default:
                return null;
        }
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.serializedName;
    }
}
