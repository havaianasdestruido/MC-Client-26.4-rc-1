package net.minecraft.network.codec;

import com.google.common.collect.ImmutableMultimap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.IdMapProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.Utf8String;
import net.minecraft.network.VarInt;
import net.minecraft.network.VarLong;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.LenientJsonParser;
import net.minecraft.util.Mth;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/network/codec/ByteBufCodecs.class */
public interface ByteBufCodecs {
    public static final int MAX_INITIAL_COLLECTION_SIZE = 65536;
    public static final int MAX_PUBLIC_KEY_HEADER_SIZE = 256;
    public static final StreamCodec<ByteBuf, Boolean> BOOL = new StreamCodec<ByteBuf, Boolean>() { // from class: net.minecraft.network.codec.ByteBufCodecs.1
        @Override // net.minecraft.network.codec.StreamDecoder
        public Boolean decode(final ByteBuf input) {
            return Boolean.valueOf(input.readBoolean());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Boolean value) {
            output.writeBoolean(value.booleanValue());
        }
    };
    public static final StreamCodec<ByteBuf, Byte> BYTE = new StreamCodec<ByteBuf, Byte>() { // from class: net.minecraft.network.codec.ByteBufCodecs.2
        @Override // net.minecraft.network.codec.StreamDecoder
        public Byte decode(final ByteBuf input) {
            return Byte.valueOf(input.readByte());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Byte value) {
            output.writeByte(value.byteValue());
        }
    };
    public static final StreamCodec<ByteBuf, Float> ROTATION_BYTE = BYTE.map((v0) -> {
        return Mth.unpackDegrees(v0);
    }, (v0) -> {
        return Mth.packDegrees(v0);
    });
    public static final StreamCodec<ByteBuf, Short> SHORT = new StreamCodec<ByteBuf, Short>() { // from class: net.minecraft.network.codec.ByteBufCodecs.3
        @Override // net.minecraft.network.codec.StreamDecoder
        public Short decode(final ByteBuf input) {
            return Short.valueOf(input.readShort());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Short value) {
            output.writeShort(value.shortValue());
        }
    };
    public static final StreamCodec<ByteBuf, Integer> UNSIGNED_SHORT = new StreamCodec<ByteBuf, Integer>() { // from class: net.minecraft.network.codec.ByteBufCodecs.4
        @Override // net.minecraft.network.codec.StreamDecoder
        public Integer decode(final ByteBuf input) {
            return Integer.valueOf(input.readUnsignedShort());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Integer value) {
            output.writeShort(value.intValue());
        }
    };
    public static final StreamCodec<ByteBuf, Integer> INT = new StreamCodec<ByteBuf, Integer>() { // from class: net.minecraft.network.codec.ByteBufCodecs.5
        @Override // net.minecraft.network.codec.StreamDecoder
        public Integer decode(final ByteBuf input) {
            return Integer.valueOf(input.readInt());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Integer value) {
            output.writeInt(value.intValue());
        }
    };
    public static final StreamCodec<ByteBuf, Integer> VAR_INT = new StreamCodec<ByteBuf, Integer>() { // from class: net.minecraft.network.codec.ByteBufCodecs.6
        @Override // net.minecraft.network.codec.StreamDecoder
        public Integer decode(final ByteBuf input) {
            return Integer.valueOf(VarInt.read(input));
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Integer value) {
            VarInt.write(output, value.intValue());
        }
    };
    public static final StreamCodec<ByteBuf, OptionalInt> OPTIONAL_VAR_INT = VAR_INT.map(i -> {
        return i.intValue() == 0 ? OptionalInt.empty() : OptionalInt.of(i.intValue() - 1);
    }, o -> {
        return Integer.valueOf(o.isPresent() ? o.getAsInt() + 1 : 0);
    });
    public static final StreamCodec<ByteBuf, Long> LONG = new StreamCodec<ByteBuf, Long>() { // from class: net.minecraft.network.codec.ByteBufCodecs.7
        @Override // net.minecraft.network.codec.StreamDecoder
        public Long decode(final ByteBuf input) {
            return Long.valueOf(input.readLong());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Long value) {
            output.writeLong(value.longValue());
        }
    };
    public static final StreamCodec<ByteBuf, Long> VAR_LONG = new StreamCodec<ByteBuf, Long>() { // from class: net.minecraft.network.codec.ByteBufCodecs.8
        @Override // net.minecraft.network.codec.StreamDecoder
        public Long decode(final ByteBuf input) {
            return Long.valueOf(VarLong.read(input));
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Long value) {
            VarLong.write(output, value.longValue());
        }
    };
    public static final StreamCodec<ByteBuf, Float> FLOAT = new StreamCodec<ByteBuf, Float>() { // from class: net.minecraft.network.codec.ByteBufCodecs.9
        @Override // net.minecraft.network.codec.StreamDecoder
        public Float decode(final ByteBuf input) {
            return Float.valueOf(input.readFloat());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Float value) {
            output.writeFloat(value.floatValue());
        }
    };
    public static final StreamCodec<ByteBuf, Double> DOUBLE = new StreamCodec<ByteBuf, Double>() { // from class: net.minecraft.network.codec.ByteBufCodecs.10
        @Override // net.minecraft.network.codec.StreamDecoder
        public Double decode(final ByteBuf input) {
            return Double.valueOf(input.readDouble());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Double value) {
            output.writeDouble(value.doubleValue());
        }
    };
    public static final StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = new StreamCodec<ByteBuf, byte[]>() { // from class: net.minecraft.network.codec.ByteBufCodecs.12
        @Override // net.minecraft.network.codec.StreamDecoder
        public byte[] decode(final ByteBuf input) {
            return FriendlyByteBuf.readByteArray(input);
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final byte[] value) {
            FriendlyByteBuf.writeByteArray(output, value);
        }
    };
    public static final StreamCodec<ByteBuf, long[]> LONG_ARRAY = new StreamCodec<ByteBuf, long[]>() { // from class: net.minecraft.network.codec.ByteBufCodecs.13
        @Override // net.minecraft.network.codec.StreamDecoder
        public long[] decode(final ByteBuf input) {
            return FriendlyByteBuf.readLongArray(input);
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final long[] value) {
            FriendlyByteBuf.writeLongArray(output, value);
        }
    };
    public static final StreamCodec<ByteBuf, BitSet> BIT_SET = new StreamCodec<ByteBuf, BitSet>() { // from class: net.minecraft.network.codec.ByteBufCodecs.15
        @Override // net.minecraft.network.codec.StreamDecoder
        public BitSet decode(final ByteBuf input) {
            return BitSet.valueOf(FriendlyByteBuf.readByteArray(input));
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final BitSet value) {
            FriendlyByteBuf.writeByteArray(output, value.toByteArray());
        }
    };
    public static final StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(32767);
    public static final StreamCodec<ByteBuf, Tag> TAG = tagCodec(NbtAccounter::defaultQuota);
    public static final StreamCodec<ByteBuf, Tag> TRUSTED_TAG = tagCodec(NbtAccounter::unlimitedHeap);
    public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = compoundTagCodec(NbtAccounter::defaultQuota);
    public static final StreamCodec<ByteBuf, CompoundTag> TRUSTED_COMPOUND_TAG = compoundTagCodec(NbtAccounter::unlimitedHeap);
    public static final StreamCodec<ByteBuf, Optional<CompoundTag>> OPTIONAL_COMPOUND_TAG = new StreamCodec<ByteBuf, Optional<CompoundTag>>() { // from class: net.minecraft.network.codec.ByteBufCodecs.21
        @Override // net.minecraft.network.codec.StreamDecoder
        public Optional<CompoundTag> decode(final ByteBuf input) {
            return Optional.ofNullable(FriendlyByteBuf.readNbt(input));
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Optional<CompoundTag> value) {
            FriendlyByteBuf.writeNbt(output, value.orElse(null));
        }
    };
    public static final StreamCodec<ByteBuf, Vector3fc> VECTOR3F = new StreamCodec<ByteBuf, Vector3fc>() { // from class: net.minecraft.network.codec.ByteBufCodecs.22
        @Override // net.minecraft.network.codec.StreamDecoder
        public Vector3fc decode(final ByteBuf input) {
            return FriendlyByteBuf.readVector3f(input);
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Vector3fc value) {
            FriendlyByteBuf.writeVector3f(output, value);
        }
    };
    public static final StreamCodec<ByteBuf, Quaternionfc> QUATERNIONF = new StreamCodec<ByteBuf, Quaternionfc>() { // from class: net.minecraft.network.codec.ByteBufCodecs.23
        @Override // net.minecraft.network.codec.StreamDecoder
        public Quaternionfc decode(final ByteBuf input) {
            return FriendlyByteBuf.readQuaternion(input);
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Quaternionfc value) {
            FriendlyByteBuf.writeQuaternion(output, value);
        }
    };
    public static final StreamCodec<ByteBuf, Integer> CONTAINER_ID = new StreamCodec<ByteBuf, Integer>() { // from class: net.minecraft.network.codec.ByteBufCodecs.24
        @Override // net.minecraft.network.codec.StreamDecoder
        public Integer decode(final ByteBuf input) {
            return Integer.valueOf(FriendlyByteBuf.readContainerId(input));
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Integer value) {
            FriendlyByteBuf.writeContainerId(output, value.intValue());
        }
    };
    public static final StreamCodec<ByteBuf, PropertyMap> GAME_PROFILE_PROPERTIES = new StreamCodec<ByteBuf, PropertyMap>() { // from class: net.minecraft.network.codec.ByteBufCodecs.37
        @Override // net.minecraft.network.codec.StreamDecoder
        public PropertyMap decode(final ByteBuf input) {
            int propertyCount = ByteBufCodecs.readCount(input, 16);
            ImmutableMultimap.Builder<String, Property> result = ImmutableMultimap.builder();
            for (int i = 0; i < propertyCount; i++) {
                String name = Utf8String.read(input, 64);
                String value = Utf8String.read(input, 32767);
                String signature = (String) FriendlyByteBuf.readNullable(input, in -> {
                    return Utf8String.read(in, 1024);
                });
                Property property = new Property(name, value, signature);
                result.put(property.name(), property);
            }
            return new PropertyMap(result.build());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final PropertyMap properties) {
            ByteBufCodecs.writeCount(output, properties.size(), 16);
            for (Property property : properties.values()) {
                Utf8String.write(output, property.name(), 64);
                Utf8String.write(output, property.value(), 32767);
                FriendlyByteBuf.writeNullable(output, property.signature(), out, signature -> {
                    Utf8String.write(out, signature, 1024);
                });
            }
        }
    };
    public static final StreamCodec<ByteBuf, String> PLAYER_NAME = stringUtf8(16);
    public static final StreamCodec<ByteBuf, GameProfile> GAME_PROFILE = StreamCodec.composite(UUIDUtil.STREAM_CODEC, (v0) -> {
        return v0.id();
    }, PLAYER_NAME, (v0) -> {
        return v0.name();
    }, GAME_PROFILE_PROPERTIES, (v0) -> {
        return v0.properties();
    }, GameProfile::new);
    public static final StreamCodec<ByteBuf, Integer> RGB_COLOR = new StreamCodec<ByteBuf, Integer>() { // from class: net.minecraft.network.codec.ByteBufCodecs.38
        @Override // net.minecraft.network.codec.StreamDecoder
        public Integer decode(final ByteBuf input) {
            return Integer.valueOf(ARGB.color(input.readByte() & 255, input.readByte() & 255, input.readByte() & 255));
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Integer value) {
            output.writeByte(ARGB.red(value.intValue()));
            output.writeByte(ARGB.green(value.intValue()));
            output.writeByte(ARGB.blue(value.intValue()));
        }
    };
    public static final StreamCodec<ByteBuf, Instant> INSTANT = LONG.map((v0) -> {
        return Instant.ofEpochMilli(v0);
    }, (v0) -> {
        return v0.toEpochMilli();
    });
    public static final StreamCodec<ByteBuf, PublicKey> X509_RSA_PUBLIC_KEY = x590PublicKeyCodec("RSA", 256);
    public static final StreamCodec<ByteBuf, PublicKey> X509_XDH_PUBLIC_KEY = x590PublicKeyCodec("XDH", 128);
    public static final StreamCodec<ByteBuf, Pattern> PATTERN = STRING_UTF8.map(pattern -> {
        try {
            return Pattern.compile(pattern);
        } catch (PatternSyntaxException e) {
            throw new DecoderException("Invalid regex pattern '" + pattern + "': " + e.getMessage());
        }
    }, (v0) -> {
        return v0.pattern();
    });

    static StreamCodec<ByteBuf, byte[]> byteArray(final int maxSize) {
        return new StreamCodec<ByteBuf, byte[]>() { // from class: net.minecraft.network.codec.ByteBufCodecs.11
            @Override // net.minecraft.network.codec.StreamDecoder
            public byte[] decode(final ByteBuf input) {
                return FriendlyByteBuf.readByteArray(input, maxSize);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final byte[] value) {
                if (value.length > maxSize) {
                    throw new EncoderException("ByteArray with size " + value.length + " is bigger than allowed " + maxSize);
                }
                FriendlyByteBuf.writeByteArray(output, value);
            }
        };
    }

    static StreamCodec<ByteBuf, String> stringUtf8(final int maxStringLength) {
        return new StreamCodec<ByteBuf, String>() { // from class: net.minecraft.network.codec.ByteBufCodecs.14
            @Override // net.minecraft.network.codec.StreamDecoder
            public String decode(final ByteBuf input) {
                return Utf8String.read(input, maxStringLength);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final String value) {
                Utf8String.write(output, value, maxStringLength);
            }
        };
    }

    static StreamCodec<ByteBuf, BitSet> fixedBitSet(final int size) {
        return new StreamCodec<ByteBuf, BitSet>() { // from class: net.minecraft.network.codec.ByteBufCodecs.16
            @Override // net.minecraft.network.codec.StreamDecoder
            public BitSet decode(final ByteBuf input) {
                return FriendlyByteBuf.readFixedBitSet(input, size);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final BitSet value) {
                FriendlyByteBuf.writeFixedBitSet(output, value, size);
            }
        };
    }

    static StreamCodec<ByteBuf, Optional<Tag>> optionalTagCodec(final Supplier<NbtAccounter> accounter) {
        return new StreamCodec<ByteBuf, Optional<Tag>>() { // from class: net.minecraft.network.codec.ByteBufCodecs.17
            @Override // net.minecraft.network.codec.StreamDecoder
            public Optional<Tag> decode(final ByteBuf input) {
                return Optional.ofNullable(FriendlyByteBuf.readNbt(input, (NbtAccounter) accounter.get()));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final Optional<Tag> value) {
                FriendlyByteBuf.writeNbt(output, value.orElse(null));
            }
        };
    }

    static StreamCodec<ByteBuf, Tag> tagCodec(final Supplier<NbtAccounter> accounter) {
        return new StreamCodec<ByteBuf, Tag>() { // from class: net.minecraft.network.codec.ByteBufCodecs.18
            @Override // net.minecraft.network.codec.StreamDecoder
            public Tag decode(final ByteBuf input) {
                Tag result = FriendlyByteBuf.readNbt(input, (NbtAccounter) accounter.get());
                if (result == null) {
                    throw new DecoderException("Expected non-null compound tag");
                }
                return result;
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final Tag value) {
                if (value == EndTag.INSTANCE) {
                    throw new EncoderException("Expected non-null compound tag");
                }
                FriendlyByteBuf.writeNbt(output, value);
            }
        };
    }

    static StreamCodec<ByteBuf, CompoundTag> compoundTagCodec(final Supplier<NbtAccounter> accounter) {
        return tagCodec(accounter).map(tag -> {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag) tag;
                return compoundTag;
            }
            throw new DecoderException("Not a compound tag: " + String.valueOf(tag));
        }, compoundTag -> {
            return compoundTag;
        });
    }

    static <T> StreamCodec<ByteBuf, T> fromCodecTrusted(final Codec<T> codec) {
        return fromCodec(codec, NbtAccounter::unlimitedHeap);
    }

    static <T, B extends ByteBuf, V> StreamCodec.CodecOperation<B, T, V> fromCodec(final DynamicOps<T> ops, final Codec<V> codec) {
        return original -> {
            return new StreamCodec<B, V>() { // from class: net.minecraft.network.codec.ByteBufCodecs.19
                /* JADX WARN: Incorrect types in method signature: (TB;)TV; */
                @Override // net.minecraft.network.codec.StreamDecoder
                public Object decode(final ByteBuf input) {
                    V decode = StreamCodec.this.decode(input);
                    return codec.parse(ops, decode).getOrThrow(msg -> {
                        return new DecoderException("Failed to decode: " + msg + " " + String.valueOf(decode));
                    });
                }

                /* JADX WARN: Incorrect types in method signature: (TB;TV;)V */
                @Override // net.minecraft.network.codec.StreamEncoder
                public void encode(final ByteBuf output, final Object value) {
                    StreamCodec.this.encode(output, codec.encodeStart(ops, value).getOrThrow(msg -> {
                        return new EncoderException("Failed to encode: " + msg + " " + String.valueOf(value));
                    }));
                }
            };
        };
    }

    static <T> StreamCodec<ByteBuf, T> fromCodec(final Codec<T> codec, final Supplier<NbtAccounter> accounter) {
        return (StreamCodec<ByteBuf, T>) tagCodec(accounter).apply(fromCodec(NbtOps.INSTANCE, codec));
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistriesTrusted(final Codec<T> codec) {
        return fromCodecWithRegistries(codec, NbtAccounter::unlimitedHeap);
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(final Codec<T> codec) {
        return fromCodecWithRegistries(codec, NbtAccounter::defaultQuota);
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(final Codec<T> codec, final Supplier<NbtAccounter> accounter) {
        final StreamCodec<ByteBuf, Tag> tagCodec = tagCodec(accounter);
        return new StreamCodec<RegistryFriendlyByteBuf, T>() { // from class: net.minecraft.network.codec.ByteBufCodecs.20
            /* JADX WARN: Multi-variable type inference failed */
            @Override // net.minecraft.network.codec.StreamEncoder
            public /* bridge */ /* synthetic */ void encode(final Object output, final Object value) {
                encode((RegistryFriendlyByteBuf) output, (RegistryFriendlyByteBuf) value);
            }

            @Override // net.minecraft.network.codec.StreamDecoder
            public T decode(final RegistryFriendlyByteBuf input) {
                Tag tag = (Tag) StreamCodec.this.decode(input);
                RegistryOps<Tag> ops = input.registries().createSerializationContext(NbtOps.INSTANCE);
                return (T) codec.parse(ops, tag).getOrThrow(msg -> {
                    return new DecoderException("Failed to decode: " + msg + " " + String.valueOf(tag));
                });
            }

            public void encode(final RegistryFriendlyByteBuf output, final T value) {
                RegistryOps<Tag> ops = output.registries().createSerializationContext(NbtOps.INSTANCE);
                Tag tag = (Tag) codec.encodeStart(ops, value).getOrThrow(msg -> {
                    return new EncoderException("Failed to encode: " + msg + " " + String.valueOf(value));
                });
                StreamCodec.this.encode(output, tag);
            }
        };
    }

    static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(final StreamCodec<? super B, V> original) {
        return (StreamCodec<B, Optional<V>>) new StreamCodec<B, Optional<V>>() { // from class: net.minecraft.network.codec.ByteBufCodecs.25
            /* JADX WARN: Incorrect types in method signature: (TB;)Ljava/util/Optional<TV;>; */
            @Override // net.minecraft.network.codec.StreamDecoder
            public Optional decode(final ByteBuf input) {
                if (input.readBoolean()) {
                    return Optional.of(StreamCodec.this.decode(input));
                }
                return Optional.empty();
            }

            /* JADX WARN: Incorrect types in method signature: (TB;Ljava/util/Optional<TV;>;)V */
            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final Optional value) {
                if (value.isPresent()) {
                    output.writeBoolean(true);
                    StreamCodec.this.encode(output, value.get());
                    return;
                }
                output.writeBoolean(false);
            }
        };
    }

    static int readCount(final ByteBuf input, final int maxSize) {
        int count = VarInt.read(input);
        if (count > maxSize) {
            throw new DecoderException(count + " elements exceeded max size of: " + maxSize);
        }
        return count;
    }

    static void writeCount(final ByteBuf output, final int count, final int maxSize) {
        if (count > maxSize) {
            throw new EncoderException(count + " elements exceeded max size of: " + maxSize);
        }
        VarInt.write(output, count);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(final IntFunction<C> constructor, final StreamCodec<? super B, V> elementCodec) {
        return collection(constructor, elementCodec, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(final IntFunction<C> constructor, final StreamCodec<? super B, V> elementCodec, final int maxSize) {
        return (StreamCodec<B, C>) new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.ByteBufCodecs.26
            /* JADX WARN: Incorrect return type in method signature: (TB;)TC; */
            @Override // net.minecraft.network.codec.StreamDecoder
            public Collection decode(final ByteBuf input) {
                int count = ByteBufCodecs.readCount(input, maxSize);
                Collection collection = (Collection) constructor.apply(Math.min(count, 65536));
                for (int i = 0; i < count; i++) {
                    collection.add(elementCodec.decode(input));
                }
                return collection;
            }

            /* JADX WARN: Incorrect types in method signature: (TB;TC;)V */
            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final Collection value) {
                ByteBufCodecs.writeCount(output, value.size(), maxSize);
                for (Object obj : value) {
                    elementCodec.encode(output, obj);
                }
            }
        };
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(final IntFunction<C> constructor) {
        return original -> {
            return collection(constructor, original);
        };
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(final IntFunction<C> constructor, final int maxSize) {
        return original -> {
            return collection(constructor, original, maxSize);
        };
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return original -> {
            return collection(ArrayList::new, original);
        };
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(final int maxSize) {
        return original -> {
            return collection(ArrayList::new, original, maxSize);
        };
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> fixedSizeCollection(final IntFunction<C> constructor, final StreamCodec<? super B, V> elementCodec, final int size) {
        return (StreamCodec<B, C>) new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.ByteBufCodecs.27
            /* JADX WARN: Incorrect return type in method signature: (TB;)TC; */
            @Override // net.minecraft.network.codec.StreamDecoder
            public Collection decode(final ByteBuf input) {
                Collection collection = (Collection) constructor.apply(size);
                for (int i = 0; i < size; i++) {
                    collection.add(elementCodec.decode(input));
                }
                return collection;
            }

            /* JADX WARN: Incorrect types in method signature: (TB;TC;)V */
            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final Collection value) {
                if (value.size() != size) {
                    throw new EncoderException("Invalid list size, expected " + size + ", but got " + value.size());
                }
                Iterator it = value.iterator();
                for (int i = 0; i < size; i++) {
                    elementCodec.encode(output, it.next());
                }
            }
        };
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> fixedSizeCollection(final IntFunction<C> constructor, final int size) {
        return original -> {
            return fixedSizeCollection(constructor, original, size);
        };
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> fixedSizeList(final int size) {
        return original -> {
            return fixedSizeCollection(ArrayList::new, original, size);
        };
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(final IntFunction<? extends M> constructor, final StreamCodec<? super B, K> keyCodec, final StreamCodec<? super B, V> valueCodec) {
        return map(constructor, keyCodec, valueCodec, Integer.MAX_VALUE);
    }

    static StreamCodec<ByteBuf, byte[]> fixedSizeByteArray(final int size) {
        return new StreamCodec<ByteBuf, byte[]>() { // from class: net.minecraft.network.codec.ByteBufCodecs.28
            @Override // net.minecraft.network.codec.StreamDecoder
            public byte[] decode(final ByteBuf input) {
                return FriendlyByteBuf.readFixedSizeByteArray(input, size);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final byte[] value) {
                if (value.length != size) {
                    throw new EncoderException("Invalid array size, expected " + size + ", but got " + value.length);
                }
                output.writeBytes(value);
            }
        };
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(final IntFunction<? extends M> constructor, final StreamCodec<? super B, K> keyCodec, final StreamCodec<? super B, V> valueCodec, final int maxSize) {
        return (StreamCodec<B, M>) new StreamCodec<B, M>() { // from class: net.minecraft.network.codec.ByteBufCodecs.29
            /* JADX WARN: Incorrect types in method signature: (TB;TM;)V */
            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final Map map) {
                ByteBufCodecs.writeCount(output, map.size(), maxSize);
                StreamCodec streamCodec = keyCodec;
                StreamCodec streamCodec2 = valueCodec;
                map.forEach(k, v -> {
                    streamCodec.encode(output, k);
                    streamCodec2.encode(output, v);
                });
            }

            /* JADX WARN: Incorrect return type in method signature: (TB;)TM; */
            @Override // net.minecraft.network.codec.StreamDecoder
            public Map decode(final ByteBuf input) {
                int count = ByteBufCodecs.readCount(input, maxSize);
                Map map = (Map) constructor.apply(Math.min(count, 65536));
                for (int i = 0; i < count; i++) {
                    V decode = keyCodec.decode(input);
                    V value = valueCodec.decode(input);
                    map.put(decode, value);
                }
                return map;
            }
        };
    }

    static <B extends ByteBuf, L, R> StreamCodec<B, Either<L, R>> either(final StreamCodec<? super B, L> leftCodec, final StreamCodec<? super B, R> rightCodec) {
        return (StreamCodec<B, Either<L, R>>) new StreamCodec<B, Either<L, R>>() { // from class: net.minecraft.network.codec.ByteBufCodecs.30
            /* JADX WARN: Incorrect types in method signature: (TB;)Lcom/mojang/datafixers/util/Either<TL;TR;>; */
            @Override // net.minecraft.network.codec.StreamDecoder
            public Either decode(final ByteBuf input) {
                if (input.readBoolean()) {
                    return Either.left(StreamCodec.this.decode(input));
                }
                return Either.right(rightCodec.decode(input));
            }

            /* JADX WARN: Incorrect types in method signature: (TB;Lcom/mojang/datafixers/util/Either<TL;TR;>;)V */
            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final Either value) {
                StreamCodec streamCodec = StreamCodec.this;
                Either ifLeft = value.ifLeft(left -> {
                    output.writeBoolean(true);
                    streamCodec.encode(output, left);
                });
                StreamCodec streamCodec2 = rightCodec;
                ifLeft.ifRight(right -> {
                    output.writeBoolean(false);
                    streamCodec2.encode(output, right);
                });
            }
        };
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, V> lengthPrefixed(final int maxSize, final BiFunction<B, ByteBuf, B> decorator) {
        return original -> {
            return new StreamCodec<B, V>() { // from class: net.minecraft.network.codec.ByteBufCodecs.31
                /* JADX WARN: Incorrect types in method signature: (TB;)TV; */
                @Override // net.minecraft.network.codec.StreamDecoder
                public Object decode(final ByteBuf input) {
                    int size = VarInt.read(input);
                    if (size > maxSize) {
                        throw new DecoderException("Buffer size " + size + " is larger than allowed limit of " + maxSize);
                    }
                    int index = input.readerIndex();
                    ByteBuf byteBuf = (ByteBuf) decorator.apply(input, input.slice(index, size));
                    input.readerIndex(index + size);
                    return original.decode(byteBuf);
                }

                /* JADX WARN: Incorrect types in method signature: (TB;TV;)V */
                @Override // net.minecraft.network.codec.StreamEncoder
                public void encode(final ByteBuf output, final Object value) {
                    ByteBuf byteBuf = (ByteBuf) decorator.apply(output, output.alloc().buffer());
                    try {
                        original.encode(byteBuf, value);
                        int size = byteBuf.readableBytes();
                        if (size > maxSize) {
                            throw new EncoderException("Buffer size " + size + " is  larger than allowed limit of " + maxSize);
                        }
                        VarInt.write(output, size);
                        output.writeBytes(byteBuf);
                        byteBuf.release();
                    } catch (Throwable th) {
                        byteBuf.release();
                        throw th;
                    }
                }
            };
        };
    }

    static <V> StreamCodec.CodecOperation<ByteBuf, V, V> lengthPrefixed(final int maxSize) {
        return lengthPrefixed(maxSize, byteBuf, child -> {
            return child;
        });
    }

    static <V> StreamCodec.CodecOperation<RegistryFriendlyByteBuf, V, V> registryFriendlyLengthPrefixed(final int maxSize) {
        return lengthPrefixed(maxSize, parent, child -> {
            return new RegistryFriendlyByteBuf(child, parent.registries(), parent.ids());
        });
    }

    static <T> StreamCodec<ByteBuf, T> idMapper(final IntFunction<T> byId, final ToIntFunction<T> toId) {
        return new StreamCodec<ByteBuf, T>() { // from class: net.minecraft.network.codec.ByteBufCodecs.32
            /* JADX WARN: Multi-variable type inference failed */
            @Override // net.minecraft.network.codec.StreamEncoder
            public /* bridge */ /* synthetic */ void encode(final Object output, final Object value) {
                encode((ByteBuf) output, (ByteBuf) value);
            }

            @Override // net.minecraft.network.codec.StreamDecoder
            public T decode(final ByteBuf input) {
                int id = VarInt.read(input);
                return (T) byId.apply(id);
            }

            public void encode(final ByteBuf output, final T value) {
                int id = toId.applyAsInt(value);
                VarInt.write(output, id);
            }
        };
    }

    static <T extends Enum<T>> EnumStreamCodec<T> enumCodec(final Class<T> enumClass, final ToIntFunction<T> toId) {
        return enumCodec(enumClass, toId, ByIdMap.OutOfBoundsStrategy.ZERO);
    }

    static <T extends Enum<T>> EnumStreamCodec<T> enumCodec(final Class<T> enumClass, final ToIntFunction<T> toId, final ByIdMap.OutOfBoundsStrategy strategy) {
        return EnumStreamCodec.continuous(enumClass, toId, strategy);
    }

    static <T extends Enum<T>> EnumStreamCodec<T> sparseEnumCodec(final Class<T> enumClass, final ToIntFunction<T> toId, final T defaultEntry) {
        return EnumStreamCodec.sparse(enumClass, toId, defaultEntry);
    }

    /* loaded from: client (1).jar:net/minecraft/network/codec/ByteBufCodecs$RegistryEntryStreamCodec.class */
    public static abstract class RegistryEntryStreamCodec<T> implements StreamCodec<RegistryFriendlyByteBuf, T> {
        protected abstract IdMap<T> getRegistryOrThrow(final IdMapProvider input);

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.network.codec.StreamEncoder
        public /* bridge */ /* synthetic */ void encode(final Object output, final Object value) {
            encode((RegistryFriendlyByteBuf) output, (RegistryFriendlyByteBuf) value);
        }

        @Override // net.minecraft.network.codec.StreamDecoder
        public T decode(final RegistryFriendlyByteBuf input) {
            int id = VarInt.read(input);
            return getRegistryOrThrow(input.ids()).byIdOrThrow(id);
        }

        public void encode(final RegistryFriendlyByteBuf output, final T value) {
            int id = getRegistryOrThrow(output.ids()).getIdOrThrow(value);
            VarInt.write(output, id);
        }
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, T> registry(final ResourceKey<? extends Registry<T>> registryKey) {
        return new RegistryEntryStreamCodec<T>() { // from class: net.minecraft.network.codec.ByteBufCodecs.33
            @Override // net.minecraft.network.codec.ByteBufCodecs.RegistryEntryStreamCodec
            protected IdMap<T> getRegistryOrThrow(final IdMapProvider input) {
                return input.idMapOrThrow(ResourceKey.this);
            }
        };
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderRegistry(final ResourceKey<? extends Registry<T>> registryKey) {
        return new RegistryEntryStreamCodec<Holder<T>>() { // from class: net.minecraft.network.codec.ByteBufCodecs.34
            @Override // net.minecraft.network.codec.ByteBufCodecs.RegistryEntryStreamCodec
            protected IdMap<Holder<T>> getRegistryOrThrow(final IdMapProvider input) {
                return input.idHolderMapOrThrow(ResourceKey.this);
            }
        };
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holder(final ResourceKey<? extends Registry<T>> registryKey, final StreamCodec<? super RegistryFriendlyByteBuf, T> directCodec) {
        return new StreamCodec<RegistryFriendlyByteBuf, Holder<T>>() { // from class: net.minecraft.network.codec.ByteBufCodecs.35
            private static final int DIRECT_HOLDER_ID = 0;

            @Override // net.minecraft.network.codec.StreamEncoder
            public /* bridge */ /* synthetic */ void encode(final Object output, final Object holder) {
                encode((RegistryFriendlyByteBuf) output, (Holder) ((Holder) holder));
            }

            private IdMap<Holder<T>> getRegistryOrThrow(final RegistryFriendlyByteBuf input) {
                return input.ids().idHolderMapOrThrow(ResourceKey.this);
            }

            @Override // net.minecraft.network.codec.StreamDecoder
            public Holder<T> decode(final RegistryFriendlyByteBuf input) {
                int id = VarInt.read(input);
                if (id == 0) {
                    return Holder.direct(directCodec.decode(input));
                }
                return getRegistryOrThrow(input).byIdOrThrow(id - 1);
            }

            public void encode(final RegistryFriendlyByteBuf output, final Holder<T> holder) {
                switch (AnonymousClass40.$SwitchMap$net$minecraft$core$Holder$Kind[holder.kind().ordinal()]) {
                    case 1:
                        int id = getRegistryOrThrow(output).getIdOrThrow(holder);
                        VarInt.write(output, id + 1);
                        return;
                    case 2:
                        VarInt.write(output, 0);
                        directCodec.encode(output, holder.value());
                        return;
                    default:
                        return;
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.network.codec.ByteBufCodecs$40  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/network/codec/ByteBufCodecs$40.class */
    public static /* synthetic */ class AnonymousClass40 {
        static final /* synthetic */ int[] $SwitchMap$net$minecraft$core$Holder$Kind = new int[Holder.Kind.values().length];

        static {
            try {
                $SwitchMap$net$minecraft$core$Holder$Kind[Holder.Kind.REFERENCE.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$net$minecraft$core$Holder$Kind[Holder.Kind.DIRECT.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
        }
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, HolderSet<T>> holderSet(final ResourceKey<? extends Registry<T>> registryKey) {
        return new StreamCodec<RegistryFriendlyByteBuf, HolderSet<T>>() { // from class: net.minecraft.network.codec.ByteBufCodecs.36
            private static final int NAMED_SET = -1;
            private final StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderCodec;

            {
                this.holderCodec = ByteBufCodecs.holderRegistry(ResourceKey.this);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public /* bridge */ /* synthetic */ void encode(final Object output, final Object value) {
                encode((RegistryFriendlyByteBuf) output, (HolderSet) ((HolderSet) value));
            }

            @Override // net.minecraft.network.codec.StreamDecoder
            public HolderSet<T> decode(final RegistryFriendlyByteBuf input) {
                int count = VarInt.read(input) - 1;
                if (count == -1) {
                    HolderGetter<T> registry = input.registries().lookupOrThrow(ResourceKey.this);
                    return (HolderSet) registry.get(TagKey.create(ResourceKey.this, Identifier.STREAM_CODEC.decode(input))).orElseThrow();
                }
                List<Holder<T>> holders = new ArrayList<>(Math.min(count, 65536));
                for (int i = 0; i < count; i++) {
                    holders.add(this.holderCodec.decode(input));
                }
                return HolderSet.direct(holders);
            }

            public void encode(final RegistryFriendlyByteBuf output, final HolderSet<T> value) {
                Optional<TagKey<T>> key = value.unwrapKey();
                if (key.isPresent()) {
                    VarInt.write(output, 0);
                    Identifier.STREAM_CODEC.encode(output, key.get().location());
                    return;
                }
                VarInt.write(output, value.size() + 1);
                for (T holder : value) {
                    this.holderCodec.encode(output, holder);
                }
            }
        };
    }

    static StreamCodec<ByteBuf, JsonElement> lenientJson(final int maxStringLength) {
        return new StreamCodec<ByteBuf, JsonElement>() { // from class: net.minecraft.network.codec.ByteBufCodecs.39
            private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

            @Override // net.minecraft.network.codec.StreamDecoder
            public JsonElement decode(final ByteBuf input) {
                String payload = Utf8String.read(input, maxStringLength);
                try {
                    return LenientJsonParser.parse(payload);
                } catch (JsonSyntaxException e) {
                    throw new DecoderException("Failed to parse JSON", e);
                }
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final JsonElement value) {
                String payload = GSON.toJson(value);
                Utf8String.write(output, payload, maxStringLength);
            }
        };
    }

    private static StreamCodec<ByteBuf, PublicKey> x590PublicKeyCodec(final String algorithm, final int maxKeySize) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(algorithm);
            return byteArray(256 + maxKeySize).map(bytes -> {
                try {
                    EncodedKeySpec keySpec = new X509EncodedKeySpec(bytes);
                    return keyFactory.generatePublic(keySpec);
                } catch (Exception e) {
                    throw new DecoderException("Malformed public " + keyFactory.getAlgorithm() + " key bytes", e);
                }
            }, key -> {
                String supportedAlgorithm = keyFactory.getAlgorithm();
                String actualAlgorithm = key.getAlgorithm();
                if (!actualAlgorithm.equals(supportedAlgorithm)) {
                    throw new EncoderException("Expected " + supportedAlgorithm + " key, but got " + actualAlgorithm);
                }
                String actualFormat = key.getFormat();
                if (!actualFormat.equals("X.509")) {
                    throw new EncoderException("Expected X.509-encoded key, but got " + actualFormat);
                }
                return key.getEncoded();
            });
        } catch (Exception e) {
            throw new UnsupportedOperationException(e);
        }
    }
}
