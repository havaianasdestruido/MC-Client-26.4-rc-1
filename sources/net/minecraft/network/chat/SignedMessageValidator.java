package net.minecraft.network.chat;

import com.mojang.logging.LogUtils;
import java.util.function.BooleanSupplier;
import net.minecraft.util.SignatureValidator;
import org.slf4j.Logger;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/network/chat/SignedMessageValidator.class */
public interface SignedMessageValidator {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final SignedMessageValidator ACCEPT_UNSIGNED = (v0) -> {
        return v0.removeSignature();
    };
    public static final SignedMessageValidator REJECT_ALL = message -> {
        LOGGER.error("Received chat message from {}, but they have no chat session initialized and secure chat is enforced", message.sender());
        return null;
    };

    PlayerChatMessage updateAndValidate(PlayerChatMessage message);

    /* loaded from: client (1).jar:net/minecraft/network/chat/SignedMessageValidator$KeyBased.class */
    public static class KeyBased implements SignedMessageValidator {
        private final SignatureValidator validator;
        private final BooleanSupplier expired;
        private PlayerChatMessage lastMessage;
        private boolean isChainValid = true;

        public KeyBased(final SignatureValidator validator, final BooleanSupplier expired) {
            this.validator = validator;
            this.expired = expired;
        }

        private boolean validateChain(final PlayerChatMessage message) {
            if (!message.equals(this.lastMessage) && this.lastMessage != null && !message.link().isDescendantOf(this.lastMessage.link())) {
                LOGGER.error("Received out-of-order chat message from {}: expected index > {} for session {}, but was {} for session {}", new Object[]{message.sender(), Integer.valueOf(this.lastMessage.link().index()), this.lastMessage.link().sessionId(), Integer.valueOf(message.link().index()), message.link().sessionId()});
                return false;
            }
            return true;
        }

        private boolean validate(final PlayerChatMessage message) {
            if (this.expired.getAsBoolean()) {
                LOGGER.error("Received message with expired profile public key from {} with session {}", message.sender(), message.link().sessionId());
                return false;
            } else if (!message.verify(this.validator)) {
                LOGGER.error("Received message with invalid signature (is the session wrong, or signature cache out of sync?): {}", PlayerChatMessage.describeSigned(message));
                return false;
            } else {
                return validateChain(message);
            }
        }

        @Override // net.minecraft.network.chat.SignedMessageValidator
        public PlayerChatMessage updateAndValidate(final PlayerChatMessage message) {
            this.isChainValid = this.isChainValid && validate(message);
            if (!this.isChainValid) {
                return null;
            }
            this.lastMessage = message;
            return message;
        }
    }
}
