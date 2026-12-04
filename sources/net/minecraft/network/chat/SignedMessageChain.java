package net.minecraft.network.chat;

import com.mojang.logging.LogUtils;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.Signer;
import net.minecraft.world.entity.player.ProfilePublicKey;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/network/chat/SignedMessageChain.class */
public class SignedMessageChain {
    private static final Logger LOGGER = LogUtils.getLogger();
    private SignedMessageLink nextLink;
    private Instant lastTimeStamp = Instant.EPOCH;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/network/chat/SignedMessageChain$Encoder.class */
    public interface Encoder {
        public static final Encoder UNSIGNED = body -> {
            return null;
        };

        MessageSignature pack(SignedMessageBody body);
    }

    public SignedMessageChain(final UUID profileId, final UUID sessionId) {
        this.nextLink = SignedMessageLink.root(profileId, sessionId);
    }

    public Encoder encoder(final Signer signer) {
        return body -> {
            SignedMessageLink link = this.nextLink;
            if (link == null) {
                return null;
            }
            this.nextLink = link.advance();
            return new MessageSignature(signer.sign(output -> {
                PlayerChatMessage.updateSignature(output, link, body);
            }));
        };
    }

    public Decoder decoder(final ProfilePublicKey profilePublicKey) {
        final SignatureValidator signatureValidator = profilePublicKey.createSignatureValidator();
        return new Decoder(this) { // from class: net.minecraft.network.chat.SignedMessageChain.1
            final /* synthetic */ SignedMessageChain this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.network.chat.SignedMessageChain.Decoder
            public PlayerChatMessage unpack(final MessageSignature signature, final SignedMessageBody body) throws DecodeException {
                if (signature == null) {
                    throw new DecodeException(DecodeException.MISSING_PROFILE_KEY);
                }
                if (profilePublicKey.data().hasExpired()) {
                    throw new DecodeException(DecodeException.EXPIRED_PROFILE_KEY);
                }
                SignedMessageLink link = this.this$0.nextLink;
                if (link == null) {
                    throw new DecodeException(DecodeException.CHAIN_BROKEN);
                }
                if (body.timeStamp().isBefore(this.this$0.lastTimeStamp)) {
                    setChainBroken();
                    throw new DecodeException(DecodeException.OUT_OF_ORDER_CHAT);
                }
                this.this$0.lastTimeStamp = body.timeStamp();
                PlayerChatMessage unpacked = new PlayerChatMessage(link, signature, body, null, FilterMask.PASS_THROUGH);
                if (!unpacked.verify(signatureValidator)) {
                    setChainBroken();
                    throw new DecodeException(DecodeException.INVALID_SIGNATURE);
                }
                if (unpacked.hasExpiredServer(Instant.now())) {
                    SignedMessageChain.LOGGER.warn("Received expired chat: '{}'. Is the client/server system time unsynchronized?", body.content());
                }
                this.this$0.nextLink = link.advance();
                return unpacked;
            }

            @Override // net.minecraft.network.chat.SignedMessageChain.Decoder
            public void setChainBroken() {
                this.this$0.nextLink = null;
            }
        };
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/network/chat/SignedMessageChain$Decoder.class */
    public interface Decoder {
        PlayerChatMessage unpack(MessageSignature signature, SignedMessageBody body) throws DecodeException;

        static Decoder unsigned(final UUID profileId, final BooleanSupplier enforcesSecureChat) {
            return signature, body -> {
                if (enforcesSecureChat.getAsBoolean()) {
                    throw new DecodeException(DecodeException.MISSING_PROFILE_KEY);
                }
                return PlayerChatMessage.unsigned(profileId, body.content());
            };
        }

        default void setChainBroken() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/network/chat/SignedMessageChain$DecodeException.class */
    public static class DecodeException extends ThrowingComponent {
        private static final Component MISSING_PROFILE_KEY = Component.translatable("chat.disabled.missingProfileKey");
        private static final Component CHAIN_BROKEN = Component.translatable("chat.disabled.chain_broken");
        private static final Component EXPIRED_PROFILE_KEY = Component.translatable("chat.disabled.expiredProfileKey");
        private static final Component INVALID_SIGNATURE = Component.translatable("chat.disabled.invalid_signature");
        private static final Component OUT_OF_ORDER_CHAT = Component.translatable("chat.disabled.out_of_order_chat");

        public DecodeException(final Component component) {
            super(component);
        }
    }
}
