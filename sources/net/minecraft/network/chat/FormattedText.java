package net.minecraft.network.chat;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.Unit;

/* loaded from: client (1).jar:net/minecraft/network/chat/FormattedText.class */
public interface FormattedText {
    public static final int DEFAULT_MAX_ITERATION = 65536;
    public static final Optional<Unit> STOP_ITERATION = Optional.of(Unit.INSTANCE);
    public static final FormattedText EMPTY = new FormattedText() { // from class: net.minecraft.network.chat.FormattedText.1
        @Override // net.minecraft.network.chat.FormattedText
        public <T> Optional<T> visitUnbounded(final ContentConsumer<T> output) {
            return Optional.empty();
        }

        @Override // net.minecraft.network.chat.FormattedText
        public <T> Optional<T> visitUnbounded(final StyledContentConsumer<T> output, final Style parentStyle) {
            return Optional.empty();
        }
    };

    <T> Optional<T> visitUnbounded(ContentConsumer<T> output);

    <T> Optional<T> visitUnbounded(StyledContentConsumer<T> output, final Style parentStyle);

    default <T> Optional<T> visit(final ContentConsumer<T> output, final T terminator) {
        return visitUnbounded(output.bounded(65536, terminator));
    }

    default void visitWithoutResult(final ContentConsumer<Unit> ouput) {
        visit(ouput, Unit.INSTANCE);
    }

    default <T> Optional<T> visit(final StyledContentConsumer<T> output, final T terminator, final Style parentStyle) {
        return visitUnbounded(output.bounded(65536, terminator), parentStyle);
    }

    default void visitWithoutResult(final StyledContentConsumer<Unit> ouput, final Style parentStyle) {
        visit(ouput, Unit.INSTANCE, parentStyle);
    }

    static FormattedText of(final String text) {
        return new FormattedText() { // from class: net.minecraft.network.chat.FormattedText.2
            @Override // net.minecraft.network.chat.FormattedText
            public <T> Optional<T> visitUnbounded(final ContentConsumer<T> output) {
                return output.accept(text);
            }

            @Override // net.minecraft.network.chat.FormattedText
            public <T> Optional<T> visitUnbounded(final StyledContentConsumer<T> output, final Style parentStyle) {
                return output.accept(parentStyle, text);
            }
        };
    }

    static FormattedText of(final String text, final Style style) {
        return new FormattedText() { // from class: net.minecraft.network.chat.FormattedText.3
            @Override // net.minecraft.network.chat.FormattedText
            public <T> Optional<T> visitUnbounded(final ContentConsumer<T> output) {
                return output.accept(text);
            }

            @Override // net.minecraft.network.chat.FormattedText
            public <T> Optional<T> visitUnbounded(final StyledContentConsumer<T> output, final Style parentStyle) {
                return output.accept(style.applyTo(parentStyle), text);
            }
        };
    }

    static FormattedText composite(final FormattedText... parts) {
        return composite((List<? extends FormattedText>) ImmutableList.copyOf(parts));
    }

    static FormattedText composite(final List<? extends FormattedText> parts) {
        return new FormattedText() { // from class: net.minecraft.network.chat.FormattedText.4
            @Override // net.minecraft.network.chat.FormattedText
            public <T> Optional<T> visitUnbounded(final ContentConsumer<T> output) {
                for (FormattedText part : parts) {
                    Optional<T> result = part.visitUnbounded(output);
                    if (result.isPresent()) {
                        return result;
                    }
                }
                return Optional.empty();
            }

            @Override // net.minecraft.network.chat.FormattedText
            public <T> Optional<T> visitUnbounded(final StyledContentConsumer<T> output, final Style parentStyle) {
                for (FormattedText part : parts) {
                    Optional<T> result = part.visitUnbounded(output, parentStyle);
                    if (result.isPresent()) {
                        return result;
                    }
                }
                return Optional.empty();
            }
        };
    }

    default String getString(final int limit) {
        StringBuilder builder = new StringBuilder();
        visitWithoutResult(contents -> {
            int remaining = limit - builder.length();
            if (remaining <= 0) {
                return STOP_ITERATION;
            }
            builder.append(contents.length() <= remaining ? contents : contents.substring(0, remaining));
            return Optional.empty();
        });
        return builder.toString();
    }

    /* loaded from: client (1).jar:net/minecraft/network/chat/FormattedText$StyledContentConsumer.class */
    public interface StyledContentConsumer<T> {
        Optional<T> accept(Style style, String contents);

        default StyledContentConsumer<T> bounded(final int limit, final T terminator) {
            return new StyledContentConsumer<T>(this) { // from class: net.minecraft.network.chat.FormattedText.StyledContentConsumer.1
                private int count;
                final /* synthetic */ StyledContentConsumer this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.network.chat.FormattedText.StyledContentConsumer
                public Optional<T> accept(final Style style, final String contents) {
                    int i = this.count + 1;
                    this.count = i;
                    if (i > limit) {
                        return Optional.of(terminator);
                    }
                    return this.this$0.accept(style, contents);
                }
            };
        }
    }

    /* loaded from: client (1).jar:net/minecraft/network/chat/FormattedText$ContentConsumer.class */
    public interface ContentConsumer<T> {
        Optional<T> accept(String contents);

        default ContentConsumer<T> bounded(final int limit, final T terminator) {
            return new ContentConsumer<T>(this) { // from class: net.minecraft.network.chat.FormattedText.ContentConsumer.1
                private int count;
                final /* synthetic */ ContentConsumer this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.network.chat.FormattedText.ContentConsumer
                public Optional<T> accept(final String contents) {
                    int i = this.count + 1;
                    this.count = i;
                    if (i > limit) {
                        return Optional.of(terminator);
                    }
                    return this.this$0.accept(contents);
                }
            };
        }
    }
}
