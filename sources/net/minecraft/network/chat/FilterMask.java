package net.minecraft.network.chat;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import java.util.BitSet;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import org.apache.commons.lang3.StringUtils;

/* loaded from: client (1).jar:net/minecraft/network/chat/FilterMask.class */
public class FilterMask {
    public static final Codec<FilterMask> CODEC = StringRepresentable.fromEnum(Type::values).dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.codec();
    });
    public static final StreamCodec<ByteBuf, FilterMask> STREAM_CODEC = Type.STREAM_CODEC.dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.streamCodec();
    });
    public static final FilterMask FULLY_FILTERED = new FilterMask(new BitSet(0), Type.FULLY_FILTERED);
    public static final FilterMask PASS_THROUGH = new FilterMask(new BitSet(0), Type.PASS_THROUGH);
    public static final Style FILTERED_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.filtered")));
    private static final char HASH = '#';
    private final BitSet mask;
    private final Type type;

    private FilterMask(final BitSet mask, final Type type) {
        this.mask = mask;
        this.type = type;
    }

    private FilterMask(final BitSet mask) {
        this.mask = mask;
        this.type = Type.PARTIALLY_FILTERED;
    }

    public FilterMask(final int length) {
        this(new BitSet(length), Type.PARTIALLY_FILTERED);
    }

    private Type type() {
        return this.type;
    }

    private BitSet mask() {
        return this.mask;
    }

    public void setFiltered(final int index) {
        this.mask.set(index);
    }

    public String apply(final String text) {
        switch (this.type.ordinal()) {
            case 0:
                return text;
            case 1:
                return null;
            case 2:
                char[] chars = text.toCharArray();
                for (int i = 0; i < chars.length && i < this.mask.length(); i++) {
                    if (this.mask.get(i)) {
                        chars[i] = '#';
                    }
                }
                return new String(chars);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public Component applyWithFormatting(final String text) {
        switch (this.type.ordinal()) {
            case 0:
                return Component.literal(text);
            case 1:
                return null;
            case 2:
                MutableComponent result = Component.empty();
                int previousIndex = 0;
                boolean filtered = this.mask.get(0);
                while (true) {
                    int nextIndex = filtered ? this.mask.nextClearBit(previousIndex) : this.mask.nextSetBit(previousIndex);
                    int nextIndex2 = nextIndex < 0 ? text.length() : nextIndex;
                    if (nextIndex2 != previousIndex) {
                        if (filtered) {
                            result.append(Component.literal(StringUtils.repeat('#', nextIndex2 - previousIndex)).withStyle(FILTERED_STYLE));
                        } else {
                            result.append(text.substring(previousIndex, nextIndex2));
                        }
                        filtered = !filtered;
                        previousIndex = nextIndex2;
                    } else {
                        return result;
                    }
                }
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public boolean isEmpty() {
        return this.type == Type.PASS_THROUGH;
    }

    public boolean isFullyFiltered() {
        return this.type == Type.FULLY_FILTERED;
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        FilterMask that = (FilterMask) o;
        return this.mask.equals(that.mask) && this.type == that.type;
    }

    public int hashCode() {
        int result = this.mask.hashCode();
        return (31 * result) + this.type.hashCode();
    }

    /* loaded from: client (1).jar:net/minecraft/network/chat/FilterMask$Type.class */
    private enum Type implements StringRepresentable {
        PASS_THROUGH(0, "pass_through", () -> {
            return MapCodec.unit(FilterMask.PASS_THROUGH);
        }, () -> {
            return StreamCodec.unit(FilterMask.PASS_THROUGH);
        }),
        FULLY_FILTERED(1, "fully_filtered", () -> {
            return MapCodec.unit(FilterMask.FULLY_FILTERED);
        }, () -> {
            return StreamCodec.unit(FilterMask.FULLY_FILTERED);
        }),
        PARTIALLY_FILTERED(2, "partially_filtered", () -> {
            return ExtraCodecs.BIT_SET.xmap(FilterMask::new, (v0) -> {
                return v0.mask();
            }).fieldOf("value");
        }, () -> {
            return ByteBufCodecs.BIT_SET.map(FilterMask::new, (v0) -> {
                return v0.mask();
            });
        });
        
        public static final StreamCodec<ByteBuf, Type> STREAM_CODEC = ByteBufCodecs.enumCodec(Type.class, t -> {
            return t.id;
        });
        private final int id;
        private final String serializedName;
        private final Supplier<MapCodec<FilterMask>> codec;
        private final Supplier<StreamCodec<ByteBuf, FilterMask>> streamCodec;

        Type(final int id, final String serializedName, final Supplier codec, final Supplier streamCodec) {
            this.id = id;
            this.serializedName = serializedName;
            Objects.requireNonNull(codec);
            this.codec = Suppliers.memoize(this::get);
            Objects.requireNonNull(streamCodec);
            this.streamCodec = Suppliers.memoize(this::get);
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.serializedName;
        }

        private MapCodec<FilterMask> codec() {
            return this.codec.get();
        }

        private StreamCodec<ByteBuf, FilterMask> streamCodec() {
            return this.streamCodec.get();
        }
    }
}
