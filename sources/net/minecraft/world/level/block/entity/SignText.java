package net.minecraft.world.level.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.TooltipProvider;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SignText.class */
public class SignText {
    public static final int LINES = 4;
    public static final Codec<SignText> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(ComponentSerialization.CODEC.listOf(4, 4).fieldOf("messages").forGetter(o -> {
            return o.messages;
        }), ComponentSerialization.CODEC.listOf(4, 4).lenientOptionalFieldOf("filtered_messages").forGetter((v0) -> {
            return v0.filteredMessagesForSerialization();
        }), ExtraCodecs.optionalAlwaysPresentFieldOf(DyeColor.CODEC, "color", DyeColor.BLACK).forGetter(o2 -> {
            return o2.color;
        }), ExtraCodecs.optionalAlwaysPresentFieldOf(Codec.BOOL, "has_glowing_text", false).forGetter(o3 -> {
            return Boolean.valueOf(o3.hasGlowingText);
        })).apply(i, (v0, v1, v2, v3) -> {
            return load(v0, v1, v2, v3);
        });
    }).validate(SignText::validateLineCounts);
    public static final StreamCodec<RegistryFriendlyByteBuf, SignText> STREAM_CODEC = StreamCodec.composite(ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.fixedSizeList(4)), o -> {
        return o.messages;
    }, ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.fixedSizeList(4)).apply(ByteBufCodecs::optional), (v0) -> {
        return v0.filteredMessagesForSerialization();
    }, DyeColor.STREAM_CODEC, o2 -> {
        return o2.color;
    }, ByteBufCodecs.BOOL, o3 -> {
        return Boolean.valueOf(o3.hasGlowingText);
    }, (v0, v1, v2, v3) -> {
        return load(v0, v1, v2, v3);
    });
    public static final TooltipProvider.Getter<SignText> FRONT_TEXT = createTooltip(Component.translatable("sign.front_text").withStyle(ChatFormatting.GRAY));
    public static final TooltipProvider.Getter<SignText> BACK_TEXT = createTooltip(Component.translatable("sign.back_text").withStyle(ChatFormatting.GRAY));
    private static final List<Component> EMPTY_MESSAGES = Collections.nCopies(4, CommonComponents.EMPTY);
    public static final SignText EMPTY = new SignText(EMPTY_MESSAGES, EMPTY_MESSAGES, DyeColor.BLACK, false);
    private final List<Component> messages;
    private final List<Component> filteredMessages;
    private final DyeColor color;
    private final boolean hasGlowingText;
    private FormattedCharSequence[] renderMessages;
    private boolean renderMessagedFiltered;

    public SignText(final List<Component> messages, final List<Component> filteredMessages, final DyeColor color, final boolean hasGlowingText) {
        this.messages = messages;
        this.filteredMessages = filteredMessages;
        this.color = color;
        this.hasGlowingText = hasGlowingText;
    }

    private static SignText load(final List<Component> messages, final Optional<List<Component>> filteredMessages, final DyeColor color, final boolean hasGlowingText) {
        return new SignText(messages, filteredMessages.orElse(messages), color, hasGlowingText);
    }

    private static DataResult<SignText> validateLineCounts(final SignText signText) {
        if (signText.filteredMessages.size() != signText.messages.size()) {
            return DataResult.error(() -> {
                return "Filtered and raw line counts are not equal";
            });
        }
        return DataResult.success(signText);
    }

    public boolean hasGlowingText() {
        return this.hasGlowingText;
    }

    public SignText withGlowingText(final boolean hasGlowingText) {
        if (hasGlowingText == this.hasGlowingText) {
            return this;
        }
        return new SignText(this.messages, this.filteredMessages, this.color, hasGlowingText);
    }

    public DyeColor getColor() {
        return this.color;
    }

    public SignText withColor(final DyeColor color) {
        if (color == getColor()) {
            return this;
        }
        return new SignText(this.messages, this.filteredMessages, color, this.hasGlowingText);
    }

    public boolean hasMessage(final boolean shouldFilter) {
        return getMessages(shouldFilter).stream().anyMatch(component -> {
            return !component.getString().isEmpty();
        });
    }

    public List<Component> getMessages(final boolean shouldFilter) {
        return shouldFilter ? this.filteredMessages : this.messages;
    }

    public FormattedCharSequence[] getRenderMessages(final boolean shouldFilter, final Function<Component, FormattedCharSequence> prepare) {
        if (this.renderMessages == null || this.renderMessagedFiltered != shouldFilter) {
            List<Component> messages = getMessages(shouldFilter);
            this.renderMessagedFiltered = shouldFilter;
            this.renderMessages = new FormattedCharSequence[messages.size()];
            for (int i = 0; i < messages.size(); i++) {
                this.renderMessages[i] = prepare.apply(messages.get(i));
            }
        }
        return this.renderMessages;
    }

    private Optional<List<Component>> filteredMessagesForSerialization() {
        return this.filteredMessages.equals(this.messages) ? Optional.empty() : Optional.of(this.filteredMessages);
    }

    public boolean hasAnyClickCommands(final boolean shouldFilter) {
        for (Component message : getMessages(shouldFilter)) {
            Style style = message.getStyle();
            ClickEvent event = style.getClickEvent();
            if (event != null && event.action() == ClickEvent.Action.RUN_COMMAND) {
                return true;
            }
        }
        return false;
    }

    public boolean hasEditableText(final boolean shouldFilter) {
        return getMessages(shouldFilter).stream().allMatch(message -> {
            return message.equals(CommonComponents.EMPTY) || (message.getContents() instanceof PlainTextContents);
        });
    }

    public boolean equals(final Object object) {
        if (object instanceof SignText) {
            SignText signText = (SignText) object;
            return this.hasGlowingText == signText.hasGlowingText && this.messages.equals(signText.messages) && this.filteredMessages.equals(signText.filteredMessages) && this.color == signText.color;
        }
        return false;
    }

    public int hashCode() {
        int result = (31 * 1) + this.messages.hashCode();
        return (31 * ((31 * ((31 * result) + this.filteredMessages.hashCode())) + this.color.hashCode())) + Boolean.hashCode(this.hasGlowingText);
    }

    public Mutable asMutable() {
        return new Mutable(this);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SignText$Mutable.class */
    public static class Mutable {
        private final Component[] messages;
        private final Component[] filteredMessages;
        private DyeColor color;
        private boolean isTextGlowing;

        private Mutable(final SignText original) {
            this.messages = (Component[]) original.messages.toArray(x$0 -> {
                return new Component[x$0];
            });
            this.filteredMessages = (Component[]) original.messages.toArray(x$02 -> {
                return new Component[x$02];
            });
            this.color = original.color;
            this.isTextGlowing = original.hasGlowingText;
        }

        public SignText asImmutable() {
            return new SignText(List.of((Object[]) this.messages), List.of((Object[]) this.filteredMessages), this.color, this.isTextGlowing);
        }

        public Mutable setLine(final int index, final Component raw, final Component filtered) {
            this.messages[index] = raw;
            this.filteredMessages[index] = filtered;
            return this;
        }

        public Mutable setLine(final int index, final Component text) {
            return setLine(index, text, text);
        }

        public Mutable modifyLine(final int index, final UnaryOperator<Component> modifier) {
            this.messages[index] = (Component) modifier.apply(this.messages[index]);
            this.filteredMessages[index] = (Component) modifier.apply(this.filteredMessages[index]);
            return this;
        }

        public Mutable modifyLines(final UnaryOperator<Component> modifier) {
            for (int i = 0; i < this.messages.length; i++) {
                modifyLine(i, modifier);
            }
            return this;
        }

        public Mutable setColor(final DyeColor color) {
            this.color = color;
            return this;
        }

        public Mutable setTextGlowing(final boolean flag) {
            this.isTextGlowing = flag;
            return this;
        }
    }

    public static TooltipProvider.Getter<SignText> createTooltip(final Component title) {
        return component -> {
            if (component.equals(EMPTY)) {
                return tooltipContext, consumer, tooltipFlag, dataComponentGetter -> {
                };
            }
            return tooltipContext2, consumer2, tooltipFlag2, dataComponentGetter2 -> {
                consumer2.accept(title);
                for (Component message : component.messages) {
                    consumer2.accept(Component.literal("  ").append(message));
                }
            };
        };
    }
}
