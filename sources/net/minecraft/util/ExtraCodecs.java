package net.minecraft.util;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Range;
import com.google.common.primitives.UnsignedBytes;
import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.BaseMapCodec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Arrays;
import java.util.Base64;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import net.minecraft.core.HolderSet;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.mutable.MutableObject;
import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector2f;
import org.joml.Vector2fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector3i;
import org.joml.Vector3ic;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/util/ExtraCodecs.class */
public class ExtraCodecs {
    private static final String HEX_COLOR_PREFIX = "#";
    public static final int MAX_PROPERTY_NAME_LENGTH = 64;
    public static final int MAX_PROPERTY_VALUE_LENGTH = 32767;
    public static final int MAX_PROPERTY_SIGNATURE_LENGTH = 1024;
    public static final int MAX_PROPERTIES = 16;
    public static final Codec<JsonElement> JSON = converter(JsonOps.INSTANCE);
    public static final Codec<Object> JAVA = converter(JavaOps.INSTANCE);
    public static final Codec<Tag> NBT = converter(NbtOps.INSTANCE);
    public static final Codec<Vector2fc> VECTOR2F = Codec.FLOAT.listOf().comapFlatMap(input -> {
        return Util.fixedSize(input, 2).map(d -> {
            return new Vector2f(((Float) d.get(0)).floatValue(), ((Float) d.get(1)).floatValue());
        });
    }, vec -> {
        return List.of(Float.valueOf(vec.x()), Float.valueOf(vec.y()));
    });
    public static final Codec<Vector3fc> VECTOR3F = Codec.FLOAT.listOf().comapFlatMap(input -> {
        return Util.fixedSize(input, 3).map(d -> {
            return new Vector3f(((Float) d.get(0)).floatValue(), ((Float) d.get(1)).floatValue(), ((Float) d.get(2)).floatValue());
        });
    }, vec -> {
        return List.of(Float.valueOf(vec.x()), Float.valueOf(vec.y()), Float.valueOf(vec.z()));
    });
    public static final Codec<Vector3ic> VECTOR3I = Codec.INT.listOf().comapFlatMap(input -> {
        return Util.fixedSize(input, 3).map(d -> {
            return new Vector3i(((Integer) d.get(0)).intValue(), ((Integer) d.get(1)).intValue(), ((Integer) d.get(2)).intValue());
        });
    }, vec -> {
        return List.of(Integer.valueOf(vec.x()), Integer.valueOf(vec.y()), Integer.valueOf(vec.z()));
    });
    public static final Codec<Vector4fc> VECTOR4F = Codec.FLOAT.listOf().comapFlatMap(input -> {
        return Util.fixedSize(input, 4).map(d -> {
            return new Vector4f(((Float) d.get(0)).floatValue(), ((Float) d.get(1)).floatValue(), ((Float) d.get(2)).floatValue(), ((Float) d.get(3)).floatValue());
        });
    }, vec -> {
        return List.of(Float.valueOf(vec.x()), Float.valueOf(vec.y()), Float.valueOf(vec.z()), Float.valueOf(vec.w()));
    });
    public static final Codec<Quaternionfc> QUATERNIONF_COMPONENTS = Codec.FLOAT.listOf().comapFlatMap(input -> {
        return Util.fixedSize(input, 4).map(d -> {
            return new Quaternionf(((Float) d.get(0)).floatValue(), ((Float) d.get(1)).floatValue(), ((Float) d.get(2)).floatValue(), ((Float) d.get(3)).floatValue()).normalize();
        });
    }, q -> {
        return List.of(Float.valueOf(q.x()), Float.valueOf(q.y()), Float.valueOf(q.z()), Float.valueOf(q.w()));
    });
    public static final Codec<AxisAngle4f> AXISANGLE4F = RecordCodecBuilder.create(i -> {
        return i.group(Codec.FLOAT.fieldOf("angle").forGetter(o -> {
            return Float.valueOf(o.angle);
        }), VECTOR3F.fieldOf("axis").forGetter(o2 -> {
            return new Vector3f(o2.x, o2.y, o2.z);
        })).apply(i, (v1, v2) -> {
            return new AxisAngle4f(v1, v2);
        });
    });
    public static final Codec<Quaternionfc> QUATERNIONF = Codec.withAlternative(QUATERNIONF_COMPONENTS, AXISANGLE4F.xmap(Quaternionf::new, (v1) -> {
        return new AxisAngle4f(v1);
    }));
    public static final Codec<Matrix4fc> MATRIX4F = Codec.FLOAT.listOf().comapFlatMap(input -> {
        return Util.fixedSize(input, 16).map(l -> {
            Matrix4f result = new Matrix4f();
            for (int i = 0; i < l.size(); i++) {
                result.setRowColumn(i >> 2, i & 3, ((Float) l.get(i)).floatValue());
            }
            return result.determineProperties();
        });
    }, m -> {
        FloatArrayList floatArrayList = new FloatArrayList(16);
        for (int i = 0; i < 16; i++) {
            floatArrayList.add(m.getRowColumn(i >> 2, i & 3));
        }
        return floatArrayList;
    });
    public static final Codec<Integer> RGB_COLOR_CODEC = Codec.withAlternative(Codec.INT, VECTOR3F, v -> {
        return Integer.valueOf(ARGB.colorFromFloat(1.0f, v.x(), v.y(), v.z()));
    });
    public static final Codec<Integer> ARGB_COLOR_CODEC = Codec.withAlternative(Codec.INT, VECTOR4F, v -> {
        return Integer.valueOf(ARGB.colorFromFloat(v.w(), v.x(), v.y(), v.z()));
    });
    public static final Codec<Vector3fc> RGB_COLOR_VEC3_CODEC = Codec.withAlternative(VECTOR3F, Codec.INT, (v0) -> {
        return ARGB.vector3fFromRGB24(v0);
    });
    public static final Codec<Vector4fc> ARGB_COLOR_VEC4_CODEC = Codec.withAlternative(VECTOR4F, Codec.INT, (v0) -> {
        return ARGB.vector4fFromARGB32(v0);
    });
    public static final Codec<Integer> STRING_RGB_COLOR = Codec.withAlternative(hexColor(6).xmap((v0) -> {
        return ARGB.opaque(v0);
    }, (v0) -> {
        return ARGB.transparent(v0);
    }), RGB_COLOR_CODEC);
    public static final Codec<Integer> STRING_ARGB_COLOR = Codec.withAlternative(hexColor(8), ARGB_COLOR_CODEC);
    public static final Codec<Vector3fc> STRING_RGB_VEC3_COLOR = Codec.withAlternative(hexColor(6).xmap((v0) -> {
        return ARGB.opaque(v0);
    }, (v0) -> {
        return ARGB.transparent(v0);
    }).xmap((v0) -> {
        return ARGB.vector3fFromRGB24(v0);
    }, ARGB::colorFromVector3f), RGB_COLOR_VEC3_CODEC);
    public static final Codec<Vector4fc> STRING_ARGB_VEC4_COLOR = Codec.withAlternative(hexColor(8).xmap((v0) -> {
        return ARGB.vector4fFromARGB32(v0);
    }, ARGB::colorFromVector4f), ARGB_COLOR_VEC4_CODEC);
    public static final Codec<Integer> UNSIGNED_BYTE = Codec.BYTE.flatComapMap((v0) -> {
        return UnsignedBytes.toInt(v0);
    }, integer -> {
        if (integer.intValue() > 255) {
            return DataResult.error(() -> {
                return "Unsigned byte was too large: " + integer + " > 255";
            });
        }
        return DataResult.success(Byte.valueOf(integer.byteValue()));
    });
    public static final Codec<Integer> NON_NEGATIVE_INT = intRangeWithMessage(0, Integer.MAX_VALUE, n -> {
        return "Value must be non-negative: " + n;
    });
    public static final Codec<Integer> POSITIVE_INT = intRangeWithMessage(1, Integer.MAX_VALUE, n -> {
        return "Value must be positive: " + n;
    });
    public static final Codec<Long> NON_NEGATIVE_LONG = longRangeWithMessage(0, DynamicGraphMinFixedPoint.SOURCE, n -> {
        return "Value must be non-negative: " + n;
    });
    public static final Codec<Long> POSITIVE_LONG = longRangeWithMessage(1, DynamicGraphMinFixedPoint.SOURCE, n -> {
        return "Value must be positive: " + n;
    });
    public static final Codec<Float> NON_NEGATIVE_FLOAT = floatRangeMinInclusiveWithMessage(0.0f, Float.MAX_VALUE, n -> {
        return "Value must be non-negative: " + n;
    });
    public static final Codec<Float> POSITIVE_FLOAT = floatRangeMinExclusiveWithMessage(0.0f, Float.MAX_VALUE, n -> {
        return "Value must be positive: " + n;
    });
    public static final Codec<Pattern> PATTERN = Codec.STRING.comapFlatMap(pattern -> {
        try {
            return DataResult.success(Pattern.compile(pattern));
        } catch (PatternSyntaxException e) {
            return DataResult.error(() -> {
                return "Invalid regex pattern '" + pattern + "': " + e.getMessage();
            });
        }
    }, (v0) -> {
        return v0.pattern();
    });
    public static final Codec<Instant> INSTANT_ISO8601 = temporalCodec(DateTimeFormatter.ISO_INSTANT).xmap(Instant::from, Function.identity());
    public static final Codec<byte[]> BASE64_STRING = Codec.STRING.comapFlatMap(string -> {
        try {
            return DataResult.success(Base64.getDecoder().decode(string));
        } catch (IllegalArgumentException e) {
            return DataResult.error(() -> {
                return "Malformed base64 string";
            });
        }
    }, bytes -> {
        return Base64.getEncoder().encodeToString(bytes);
    });
    public static final Codec<String> ESCAPED_STRING = Codec.STRING.comapFlatMap(str -> {
        return DataResult.success(StringEscapeUtils.unescapeJava(str));
    }, StringEscapeUtils::escapeJava);
    public static final Codec<TagOrElementLocation> TAG_OR_ELEMENT_ID = Codec.STRING.comapFlatMap(name -> {
        if (name.startsWith("#")) {
            return Identifier.read(name.substring(1)).map(id -> {
                return new TagOrElementLocation(id, true);
            });
        }
        return Identifier.read(name).map(id2 -> {
            return new TagOrElementLocation(id2, false);
        });
    }, (v0) -> {
        return v0.decoratedId();
    });
    public static final Function<Optional<Long>, OptionalLong> toOptionalLong = o -> {
        return (OptionalLong) o.map((v0) -> {
            return OptionalLong.of(v0);
        }).orElseGet(OptionalLong::empty);
    };
    public static final Function<OptionalLong, Optional<Long>> fromOptionalLong = l -> {
        return l.isPresent() ? Optional.of(Long.valueOf(l.getAsLong())) : Optional.empty();
    };
    public static final Codec<BitSet> BIT_SET = Codec.LONG_STREAM.xmap(longStream -> {
        return BitSet.valueOf(longStream.toArray());
    }, bitSet -> {
        return Arrays.stream(bitSet.toLongArray());
    });
    private static final Codec<Property> PROPERTY = RecordCodecBuilder.create(i -> {
        return i.group(Codec.sizeLimitedString(64).fieldOf(JigsawBlockEntity.NAME).forGetter((v0) -> {
            return v0.name();
        }), Codec.sizeLimitedString(32767).fieldOf("value").forGetter((v0) -> {
            return v0.value();
        }), Codec.sizeLimitedString(1024).optionalFieldOf("signature").forGetter(property -> {
            return Optional.ofNullable(property.signature());
        })).apply(i, name, value, signature -> {
            return new Property(name, value, (String) signature.orElse(null));
        });
    });
    public static final Codec<PropertyMap> PROPERTY_MAP = Codec.either(Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()).validate(map -> {
        if (map.size() > 16) {
            return DataResult.error(() -> {
                return "Cannot have more than 16 properties, but was " + map.size();
            });
        }
        return DataResult.success(map);
    }), PROPERTY.sizeLimitedListOf(16)).xmap(mapListEither -> {
        ImmutableMultimap.Builder<String, Property> result = ImmutableMultimap.builder();
        mapListEither.ifLeft(s -> {
            s.forEach(name, properties -> {
                Iterator i$ = properties.iterator();
                while (i$.hasNext()) {
                    String property = (String) i$.next();
                    result.put(name, new Property(name, property));
                }
            });
        }).ifRight(properties -> {
            Iterator i$ = properties.iterator();
            while (i$.hasNext()) {
                Property property = (Property) i$.next();
                result.put(property.name(), property);
            }
        });
        return new PropertyMap(result.build());
    }, propertyMap -> {
        return Either.right(List.copyOf(propertyMap.values()));
    });
    public static final Codec<String> PLAYER_NAME = Codec.string(0, 16).validate(name -> {
        if (StringUtil.isValidPlayerName(name)) {
            return DataResult.success(name);
        }
        return DataResult.error(() -> {
            return "Player name contained disallowed characters: '" + name + "'";
        });
    });
    public static final Codec<GameProfile> AUTHLIB_GAME_PROFILE = gameProfileCodec(UUIDUtil.AUTHLIB_CODEC).codec();
    public static final MapCodec<GameProfile> STORED_GAME_PROFILE = gameProfileCodec(UUIDUtil.CODEC);
    public static final Codec<String> NON_EMPTY_STRING = Codec.STRING.validate(value -> {
        return value.isEmpty() ? DataResult.error(() -> {
            return "Expected non-empty string";
        }) : DataResult.success(value);
    });
    public static final Codec<Integer> CODEPOINT = Codec.STRING.comapFlatMap(s -> {
        int[] codepoint = s.codePoints().toArray();
        if (codepoint.length != 1) {
            return DataResult.error(() -> {
                return "Expected one codepoint, got: " + s;
            });
        }
        return DataResult.success(Integer.valueOf(codepoint[0]));
    }, (v0) -> {
        return Character.toString(v0);
    });
    public static final Codec<String> RESOURCE_PATH_CODEC = Codec.STRING.validate(s -> {
        if (!Identifier.isValidPath(s)) {
            return DataResult.error(() -> {
                return "Invalid string to use as a resource path element: " + s;
            });
        }
        return DataResult.success(s);
    });
    public static final Codec<URI> UNTRUSTED_URI = Codec.STRING.comapFlatMap(string -> {
        try {
            return DataResult.success(Util.parseAndValidateUntrustedUri(string));
        } catch (URISyntaxException e) {
            Objects.requireNonNull(e);
            return DataResult.error(this::getMessage);
        }
    }, (v0) -> {
        return v0.toString();
    });
    public static final Codec<String> CHAT_STRING = Codec.STRING.validate(string -> {
        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (!StringUtil.isAllowedChatCharacter(c)) {
                return DataResult.error(() -> {
                    return "Disallowed chat character: '" + c + "'";
                });
            }
        }
        return DataResult.success(string);
    });

    public static <T> Codec<T> converter(final DynamicOps<T> ops) {
        return Codec.PASSTHROUGH.xmap(t -> {
            return t.convert(ops).getValue();
        }, t2 -> {
            return new Dynamic(ops, t2);
        });
    }

    private static Codec<Integer> hexColor(final int expectedDigits) {
        long maxValue = (1 << (expectedDigits * 4)) - 1;
        return Codec.STRING.comapFlatMap(string -> {
            if (!string.startsWith("#")) {
                return DataResult.error(() -> {
                    return "Hex color must begin with #";
                });
            }
            int digits = string.length() - "#".length();
            if (digits != expectedDigits) {
                return DataResult.error(() -> {
                    return "Hex color is wrong size, expected " + expectedDigits + " digits but got " + digits;
                });
            }
            try {
                long value = HexFormat.fromHexDigitsToLong(string, "#".length(), string.length());
                if (value < 0 || value > maxValue) {
                    return DataResult.error(() -> {
                        return "Color value out of range: " + string;
                    });
                }
                return DataResult.success(Integer.valueOf((int) value));
            } catch (NumberFormatException e) {
                return DataResult.error(() -> {
                    return "Invalid color value: " + string;
                });
            }
        }, value -> {
            return "#" + HexFormat.of().toHexDigits(value.intValue(), expectedDigits);
        });
    }

    public static <P, I> Codec<I> intervalCodec(final Codec<P> pointCodec, final String lowerBoundName, final String upperBoundName, final BiFunction<P, P, DataResult<I>> makeInterval, final Function<I, P> getMin, final Function<I, P> getMax) {
        Codec<I> arrayCodec = Codec.list(pointCodec).comapFlatMap(list -> {
            return Util.fixedSize(list, 2).flatMap(l -> {
                return (DataResult) makeInterval.apply(l.get(0), l.get(1));
            });
        }, p -> {
            return ImmutableList.of(getMin.apply(p), getMax.apply(p));
        });
        Codec<I> objectCodec = RecordCodecBuilder.create(i -> {
            return i.group(pointCodec.fieldOf(lowerBoundName).forGetter((v0) -> {
                return v0.getFirst();
            }), pointCodec.fieldOf(upperBoundName).forGetter((v0) -> {
                return v0.getSecond();
            })).apply(i, Pair::of);
        }).comapFlatMap(p2 -> {
            return (DataResult) makeInterval.apply(p2.getFirst(), p2.getSecond());
        }, i2 -> {
            return Pair.of(getMin.apply(i2), getMax.apply(i2));
        });
        Codec<I> arrayOrObjectCodec = Codec.withAlternative(arrayCodec, objectCodec);
        return Codec.either(pointCodec, arrayOrObjectCodec).comapFlatMap(either -> {
            return (DataResult) either.map(min -> {
                return (DataResult) makeInterval.apply(min, min);
            }, DataResult::success);
        }, p3 -> {
            Object apply = getMin.apply(p3);
            if (Objects.equals(apply, getMax.apply(p3))) {
                return Either.left(apply);
            }
            return Either.right(p3);
        });
    }

    public static <A> Codec.ResultFunction<A> orElsePartial(final A value) {
        return new Codec.ResultFunction<A>() { // from class: net.minecraft.util.ExtraCodecs.1
            public <T> DataResult<Pair<A, T>> apply(final DynamicOps<T> ops, final T input, final DataResult<Pair<A, T>> a) {
                MutableObject<String> message = new MutableObject<>();
                Objects.requireNonNull(message);
                Optional<Pair<A, T>> result = a.resultOrPartial((v1) -> {
                    r1.setValue(v1);
                });
                if (result.isPresent()) {
                    return a;
                }
                return DataResult.error(() -> {
                    return "(" + ((String) message.get()) + " -> using default)";
                }, Pair.of(value, input));
            }

            public <T> DataResult<T> coApply(final DynamicOps<T> ops, final A input, final DataResult<T> t) {
                return t;
            }

            public String toString() {
                return "OrElsePartial[" + String.valueOf(value) + "]";
            }
        };
    }

    public static <E> Codec<E> idResolverCodec(final ToIntFunction<E> toInt, final IntFunction<E> fromInt, final int unknownId) {
        return Codec.INT.flatXmap(id -> {
            return (DataResult) Optional.ofNullable(fromInt.apply(id.intValue())).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    return "Unknown element id: " + id;
                });
            });
        }, e -> {
            int id2 = toInt.applyAsInt(e);
            return id2 == unknownId ? DataResult.error(() -> {
                return "Element with unknown id: " + String.valueOf(e);
            }) : DataResult.success(Integer.valueOf(id2));
        });
    }

    public static <I, E> Codec<E> idResolverCodec(final Codec<I> value, final Function<I, E> fromId, final Function<E, I> toId) {
        return value.flatXmap(id -> {
            Object apply = fromId.apply(id);
            return apply == null ? DataResult.error(() -> {
                return "Unknown element id: " + String.valueOf(id);
            }) : DataResult.success(apply);
        }, e -> {
            Object apply = toId.apply(e);
            if (apply == null) {
                return DataResult.error(() -> {
                    return "Element with unknown id: " + String.valueOf(e);
                });
            }
            return DataResult.success(apply);
        });
    }

    public static <E> Codec<E> orCompressed(final Codec<E> normal, final Codec<E> compressed) {
        return new Codec<E>() { // from class: net.minecraft.util.ExtraCodecs.2
            public <T> DataResult<T> encode(final E input, final DynamicOps<T> ops, final T prefix) {
                if (ops.compressMaps()) {
                    return compressed.encode(input, ops, prefix);
                }
                return normal.encode(input, ops, prefix);
            }

            public <T> DataResult<Pair<E, T>> decode(final DynamicOps<T> ops, final T input) {
                if (ops.compressMaps()) {
                    return compressed.decode(ops, input);
                }
                return normal.decode(ops, input);
            }

            public String toString() {
                return String.valueOf(normal) + " orCompressed " + String.valueOf(compressed);
            }
        };
    }

    public static <E> MapCodec<E> orCompressed(final MapCodec<E> normal, final MapCodec<E> compressed) {
        return new MapCodec<E>() { // from class: net.minecraft.util.ExtraCodecs.3
            public <T> RecordBuilder<T> encode(final E input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                if (ops.compressMaps()) {
                    return compressed.encode(input, ops, prefix);
                }
                return normal.encode(input, ops, prefix);
            }

            public <T> DataResult<E> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                if (ops.compressMaps()) {
                    return compressed.decode(ops, input);
                }
                return normal.decode(ops, input);
            }

            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return compressed.keys(ops);
            }

            public String toString() {
                return String.valueOf(normal) + " orCompressed " + String.valueOf(compressed);
            }
        };
    }

    public static <E> Codec<E> overrideLifecycle(final Codec<E> codec, final Function<E, Lifecycle> decodeLifecycle, final Function<E, Lifecycle> encodeLifecycle) {
        return codec.mapResult(new Codec.ResultFunction<E>() { // from class: net.minecraft.util.ExtraCodecs.4
            public <T> DataResult<Pair<E, T>> apply(final DynamicOps<T> ops, final T input, final DataResult<Pair<E, T>> a) {
                Optional result = a.result();
                Function function = decodeLifecycle;
                return (DataResult) result.map(r -> {
                    return a.setLifecycle((Lifecycle) function.apply(r.getFirst()));
                }).orElse(a);
            }

            public <T> DataResult<T> coApply(final DynamicOps<T> ops, final E input, final DataResult<T> t) {
                return t.setLifecycle((Lifecycle) encodeLifecycle.apply(input));
            }

            public String toString() {
                return "WithLifecycle[" + String.valueOf(decodeLifecycle) + " " + String.valueOf(encodeLifecycle) + "]";
            }
        });
    }

    public static <E> Codec<E> overrideLifecycle(final Codec<E> codec, final Function<E, Lifecycle> lifecycleGetter) {
        return overrideLifecycle(codec, lifecycleGetter, lifecycleGetter);
    }

    public static <K, V> StrictUnboundedMapCodec<K, V> strictUnboundedMap(final Codec<K> keyCodec, final Codec<V> elementCodec) {
        return new StrictUnboundedMapCodec<>(keyCodec, elementCodec);
    }

    public static <E> Codec<List<E>> compactListCodec(final Codec<E> elementCodec) {
        return compactListCodec(elementCodec, elementCodec.listOf());
    }

    public static <E> Codec<List<E>> compactListCodec(final Codec<E> elementCodec, final Codec<List<E>> listCodec) {
        return Codec.either(listCodec, elementCodec).xmap(e -> {
            return (List) e.map(l -> {
                return l;
            }, List::of);
        }, v -> {
            return v.size() == 1 ? Either.right(v.getFirst()) : Either.left(v);
        });
    }

    /* loaded from: client (1).jar:net/minecraft/util/ExtraCodecs$StrictUnboundedMapCodec.class */
    public static final class StrictUnboundedMapCodec<K, V> extends Record implements BaseMapCodec<K, V>, Codec<Map<K, V>> {
        private final Codec<K> keyCodec;
        private final Codec<V> elementCodec;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.ExtraCodecs.StrictUnboundedMapCodec.hashCode():int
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.ExtraCodecs.StrictUnboundedMapCodec.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.ExtraCodecs.StrictUnboundedMapCodec.equals(java.lang.Object):boolean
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
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.ExtraCodecs.StrictUnboundedMapCodec.equals(java.lang.Object):boolean");
        }

        public StrictUnboundedMapCodec(Codec<K> keyCodec, Codec<V> elementCodec) {
            this.keyCodec = keyCodec;
            this.elementCodec = elementCodec;
        }

        public Codec<K> keyCodec() {
            return this.keyCodec;
        }

        public Codec<V> elementCodec() {
            return this.elementCodec;
        }

        public /* bridge */ /* synthetic */ DataResult encode(final Object input, final DynamicOps ops, final Object prefix) {
            return encode((Map) ((Map) input), (DynamicOps<DynamicOps>) ops, (DynamicOps) prefix);
        }

        public <T> DataResult<Map<K, V>> decode(final DynamicOps<T> ops, final MapLike<T> input) {
            ImmutableMap.Builder<K, V> read = ImmutableMap.builder();
            for (Pair<T, T> pair : input.entries().toList()) {
                DataResult<K> k = keyCodec().parse(ops, pair.getFirst());
                DataResult<V> v = elementCodec().parse(ops, pair.getSecond());
                DataResult<Pair<K, V>> entry = k.apply2stable(Pair::of, v);
                Optional<DataResult.Error<Pair<K, V>>> error = entry.error();
                if (error.isPresent()) {
                    String errorMessage = error.get().message();
                    return DataResult.error(() -> {
                        if (k.result().isPresent()) {
                            return "Map entry '" + String.valueOf(k.result().get()) + "' : " + errorMessage;
                        }
                        return errorMessage;
                    });
                } else if (entry.result().isPresent()) {
                    Pair<K, V> kvPair = (Pair) entry.result().get();
                    read.put(kvPair.getFirst(), kvPair.getSecond());
                } else {
                    return DataResult.error(() -> {
                        return "Empty or invalid map contents are not allowed";
                    });
                }
            }
            return DataResult.success(read.build());
        }

        public <T> DataResult<Pair<Map<K, V>, T>> decode(final DynamicOps<T> ops, final T input) {
            return ops.getMap(input).setLifecycle(Lifecycle.stable()).flatMap(map -> {
                return decode(ops, map);
            }).map(r -> {
                return Pair.of(r, input);
            });
        }

        public <T> DataResult<T> encode(final Map<K, V> input, final DynamicOps<T> ops, final T prefix) {
            return encode((Map) input, (DynamicOps) ops, ops.mapBuilder()).build(prefix);
        }

        public String toString() {
            return "StrictUnboundedMapCodec[" + String.valueOf(this.keyCodec) + " -> " + String.valueOf(this.elementCodec) + "]";
        }
    }

    private static Codec<Integer> intRangeWithMessage(final int minInclusive, final int maxInclusive, final Function<Integer, String> error) {
        return Codec.INT.validate(value -> {
            if (value.compareTo(Integer.valueOf(minInclusive)) >= 0 && value.compareTo(Integer.valueOf(maxInclusive)) <= 0) {
                return DataResult.success(value);
            }
            return DataResult.error(() -> {
                return (String) error.apply(value);
            });
        });
    }

    public static Codec<Integer> intRange(final int minInclusive, final int maxInclusive) {
        return intRangeWithMessage(minInclusive, maxInclusive, n -> {
            return "Value must be within range [" + minInclusive + ";" + maxInclusive + "]: " + n;
        });
    }

    private static Codec<Long> longRangeWithMessage(final long minInclusive, final long maxInclusive, final Function<Long, String> error) {
        return Codec.LONG.validate(value -> {
            if (value.compareTo(Long.valueOf(minInclusive)) >= 0 && value.compareTo(Long.valueOf(maxInclusive)) <= 0) {
                return DataResult.success(value);
            }
            return DataResult.error(() -> {
                return (String) error.apply(value);
            });
        });
    }

    public static Codec<Long> longRange(final int minInclusive, final int maxInclusive) {
        return longRangeWithMessage(minInclusive, maxInclusive, n -> {
            return "Value must be within range [" + minInclusive + ";" + maxInclusive + "]: " + n;
        });
    }

    private static Codec<Float> floatRangeMinInclusiveWithMessage(final float minInclusive, final float maxInclusive, final Function<Float, String> error) {
        return Codec.FLOAT.validate(value -> {
            if (value.compareTo(Float.valueOf(minInclusive)) >= 0 && value.compareTo(Float.valueOf(maxInclusive)) <= 0) {
                return DataResult.success(value);
            }
            return DataResult.error(() -> {
                return (String) error.apply(value);
            });
        });
    }

    private static Codec<Float> floatRangeMinExclusiveWithMessage(final float minExclusive, final float maxInclusive, final Function<Float, String> error) {
        return Codec.FLOAT.validate(value -> {
            if (value.compareTo(Float.valueOf(minExclusive)) > 0 && value.compareTo(Float.valueOf(maxInclusive)) <= 0) {
                return DataResult.success(value);
            }
            return DataResult.error(() -> {
                return (String) error.apply(value);
            });
        });
    }

    public static Codec<Float> floatRange(final float minInclusive, final float maxInclusive) {
        return floatRangeMinInclusiveWithMessage(minInclusive, maxInclusive, n -> {
            return "Value must be within range [" + minInclusive + ";" + maxInclusive + "]: " + n;
        });
    }

    public static <T extends Comparable<T>> Codec<T> inRange(final Codec<T> raw, final Range<T> bounds) {
        return raw.validate(value -> {
            if (bounds.contains(value)) {
                return DataResult.success(value);
            }
            return DataResult.error(() -> {
                return "Value must be within range " + String.valueOf(bounds) + ": " + String.valueOf(value);
            });
        });
    }

    public static <T> Codec<List<T>> nonEmptyList(final Codec<List<T>> listCodec) {
        return listCodec.validate(list -> {
            return list.isEmpty() ? DataResult.error(() -> {
                return "List must have contents";
            }) : DataResult.success(list);
        });
    }

    public static <T> Codec<HolderSet<T>> nonEmptyHolderSet(final Codec<HolderSet<T>> listCodec) {
        return listCodec.validate(list -> {
            if (list.unwrap().right().filter((v0) -> {
                return v0.isEmpty();
            }).isPresent()) {
                return DataResult.error(() -> {
                    return "List must have contents";
                });
            }
            return DataResult.success(list);
        });
    }

    public static <M extends Map<?, ?>> Codec<M> nonEmptyMap(final Codec<M> mapCodec) {
        return mapCodec.validate(map -> {
            return map.isEmpty() ? DataResult.error(() -> {
                return "Map must have contents";
            }) : DataResult.success(map);
        });
    }

    public static <E> MapCodec<E> retrieveContext(final Function<DynamicOps<?>, DataResult<E>> getter) {
        return new MapCodec<E>() { // from class: net.minecraft.util.ExtraCodecs.1ContextRetrievalCodec
            public <T> RecordBuilder<T> encode(final E input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                return prefix;
            }

            public <T> DataResult<E> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                return (DataResult) getter.apply(ops);
            }

            public String toString() {
                return "ContextRetrievalCodec[" + String.valueOf(getter) + "]";
            }

            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return Stream.empty();
            }
        };
    }

    public static <E, L extends Collection<E>, T> Function<L, DataResult<L>> ensureHomogenous(final Function<E, T> typeGetter) {
        return container -> {
            Iterator it = container.iterator();
            if (it.hasNext()) {
                Object apply = typeGetter.apply(it.next());
                while (it.hasNext()) {
                    Object next = it.next();
                    Object apply2 = typeGetter.apply(next);
                    if (apply2 != apply) {
                        return DataResult.error(() -> {
                            return "Mixed type list: element " + String.valueOf(next) + " had type " + String.valueOf(apply2) + ", but list is of type " + String.valueOf(apply);
                        });
                    }
                }
            }
            return DataResult.success(container, Lifecycle.stable());
        };
    }

    public static <A> Codec<A> catchDecoderException(final Codec<A> codec) {
        return Codec.of(codec, new Decoder<A>() { // from class: net.minecraft.util.ExtraCodecs.5
            public <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T input) {
                try {
                    return codec.decode(ops, input);
                } catch (Exception e) {
                    return DataResult.error(() -> {
                        return "Caught exception decoding " + String.valueOf(input) + ": " + e.getMessage();
                    });
                }
            }
        });
    }

    public static Codec<TemporalAccessor> temporalCodec(final DateTimeFormatter formatter) {
        PrimitiveCodec primitiveCodec = Codec.STRING;
        Function function = s -> {
            try {
                return DataResult.success(formatter.parse(s));
            } catch (Exception e) {
                Objects.requireNonNull(e);
                return DataResult.error(this::getMessage);
            }
        };
        Objects.requireNonNull(formatter);
        return primitiveCodec.comapFlatMap(function, this::format);
    }

    /* loaded from: client (1).jar:net/minecraft/util/ExtraCodecs$TagOrElementLocation.class */
    public static final class TagOrElementLocation extends Record {
        private final Identifier id;
        private final boolean tag;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.ExtraCodecs.TagOrElementLocation.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.ExtraCodecs.TagOrElementLocation.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.ExtraCodecs.TagOrElementLocation.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.ExtraCodecs.TagOrElementLocation.equals(java.lang.Object):boolean");
        }

        public TagOrElementLocation(Identifier id, boolean tag) {
            this.id = id;
            this.tag = tag;
        }

        public Identifier id() {
            return this.id;
        }

        public boolean tag() {
            return this.tag;
        }

        public String toString() {
            return decoratedId();
        }

        private String decoratedId() {
            return this.tag ? "#" + String.valueOf(this.id) : this.id.toString();
        }
    }

    public static MapCodec<OptionalLong> asOptionalLong(final MapCodec<Optional<Long>> fieldCodec) {
        return fieldCodec.xmap(toOptionalLong, fromOptionalLong);
    }

    private static MapCodec<GameProfile> gameProfileCodec(final Codec<UUID> uuidCodec) {
        return RecordCodecBuilder.mapCodec(i -> {
            return i.group(uuidCodec.fieldOf("id").forGetter((v0) -> {
                return v0.id();
            }), PLAYER_NAME.fieldOf(JigsawBlockEntity.NAME).forGetter((v0) -> {
                return v0.name();
            }), PROPERTY_MAP.optionalFieldOf(StateHolder.PROPERTIES_TAG, PropertyMap.EMPTY).forGetter((v0) -> {
                return v0.properties();
            })).apply(i, GameProfile::new);
        });
    }

    public static <K, V> Codec<Map<K, V>> sizeLimitedMap(final Codec<Map<K, V>> codec, final int maxSizeInclusive) {
        return codec.validate(map -> {
            if (map.size() > maxSizeInclusive) {
                return DataResult.error(() -> {
                    return "Map is too long: " + map.size() + ", expected range [0-" + maxSizeInclusive + "]";
                });
            }
            return DataResult.success(map);
        });
    }

    public static <T> Codec<Object2BooleanMap<T>> object2BooleanMap(final Codec<T> keyCodec) {
        return Codec.unboundedMap(keyCodec, Codec.BOOL).xmap(Object2BooleanOpenHashMap::new, (v1) -> {
            return new Object2ObjectOpenHashMap(v1);
        });
    }

    @Deprecated
    public static <K, V> MapCodec<V> dispatchOptionalValue(final String typeKey, final String valueKey, final Codec<K> typeCodec, final Function<? super V, ? extends K> typeGetter, final Function<? super K, ? extends Codec<? extends V>> valueCodec) {
        return new MapCodec<V>() { // from class: net.minecraft.util.ExtraCodecs.6
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return Stream.of(ops.createString(typeKey), ops.createString(valueKey));
            }

            public <T> DataResult<V> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                Object obj = input.get(typeKey);
                if (obj == null) {
                    String str = typeKey;
                    return DataResult.error(() -> {
                        return "Missing \"" + str + "\" in: " + String.valueOf(input);
                    });
                }
                DataResult decode = typeCodec.decode(ops, obj);
                String str2 = valueKey;
                Function function = valueCodec;
                return decode.flatMap(type -> {
                    Object obj2 = input.get(str2);
                    Objects.requireNonNull(ops);
                    return ((Codec) function.apply(type.getFirst())).decode(ops, Objects.requireNonNullElseGet(obj2, this::emptyMap)).map((v0) -> {
                        return v0.getFirst();
                    });
                });
            }

            /* JADX WARN: Multi-variable type inference failed */
            public <T> RecordBuilder<T> encode(final V input, final DynamicOps<T> ops, final RecordBuilder<T> builder) {
                Object apply = typeGetter.apply(input);
                builder.add(typeKey, typeCodec.encodeStart(ops, apply));
                DataResult<T> parameters = encode((Codec) valueCodec.apply(apply), (Codec<V2>) input, ops);
                if (parameters.result().isEmpty() || !Objects.equals(parameters.result().get(), ops.emptyMap())) {
                    builder.add(valueKey, parameters);
                }
                return builder;
            }

            private <T, V2 extends V> DataResult<T> encode(final Codec<V2> codec, final V input, final DynamicOps<T> ops) {
                return codec.encodeStart(ops, input);
            }
        };
    }

    public static <A> Codec<Optional<A>> optionalEmptyMap(final Codec<A> codec) {
        return new Codec<Optional<A>>() { // from class: net.minecraft.util.ExtraCodecs.7
            public /* bridge */ /* synthetic */ DataResult encode(final Object input, final DynamicOps ops, final Object prefix) {
                return encode((Optional) ((Optional) input), (DynamicOps<DynamicOps>) ops, (DynamicOps) prefix);
            }

            public <T> DataResult<Pair<Optional<A>, T>> decode(final DynamicOps<T> ops, final T input) {
                if (isEmptyMap(ops, input)) {
                    return DataResult.success(Pair.of(Optional.empty(), input));
                }
                return codec.decode(ops, input).map(pair -> {
                    return pair.mapFirst(Optional::of);
                });
            }

            private static <T> boolean isEmptyMap(final DynamicOps<T> ops, final T input) {
                Optional<MapLike<T>> map = ops.getMap(input).result();
                return map.isPresent() && map.get().entries().findAny().isEmpty();
            }

            public <T> DataResult<T> encode(final Optional<A> input, final DynamicOps<T> ops, final T prefix) {
                if (input.isEmpty()) {
                    return DataResult.success(ops.emptyMap());
                }
                return codec.encode(input.get(), ops, prefix);
            }
        };
    }

    @Deprecated
    public static <E extends Enum<E>> Codec<E> legacyEnum(final Function<String, E> valueOf) {
        return Codec.STRING.comapFlatMap(key -> {
            try {
                return DataResult.success((Enum) valueOf.apply(key));
            } catch (IllegalArgumentException e) {
                return DataResult.error(() -> {
                    return "No value with id: " + key;
                });
            }
        }, (v0) -> {
            return v0.toString();
        });
    }

    /* loaded from: client (1).jar:net/minecraft/util/ExtraCodecs$LateBoundIdMapper.class */
    public static class LateBoundIdMapper<I, V> {
        private final BiMap<I, V> idToValue = HashBiMap.create();

        public Codec<V> codec(final Codec<I> idCodec) {
            BiMap<V, I> valueToId = this.idToValue.inverse();
            BiMap<I, V> biMap = this.idToValue;
            Objects.requireNonNull(biMap);
            Function function = this::get;
            Objects.requireNonNull(valueToId);
            return ExtraCodecs.idResolverCodec(idCodec, function, this::get);
        }

        public LateBoundIdMapper<I, V> put(final I id, final V value) {
            Objects.requireNonNull(value, () -> {
                return "Value for " + String.valueOf(id) + " is null";
            });
            this.idToValue.put(id, value);
            return this;
        }

        public Set<V> values() {
            return Collections.unmodifiableSet(this.idToValue.values());
        }
    }

    public static Codec<Path> pathCodec(final Function<String, Path> pathFactory) {
        return Codec.STRING.xmap(pathFactory, path -> {
            return FilenameUtils.separatorsToUnix(path.toString());
        });
    }

    public static Codec<Path> relativeNormalizedSubPathCodec(final Function<String, Path> pathFactory) {
        return pathCodec(pathFactory).xmap((v0) -> {
            return v0.normalize();
        }, (v0) -> {
            return v0.normalize();
        }).validate(path -> {
            if (path.isAbsolute()) {
                return DataResult.error(() -> {
                    return "Illegal absolute path: " + String.valueOf(path);
                });
            }
            for (Path pathElement : path) {
                if (pathElement.startsWith("..") || pathElement.startsWith(".")) {
                    return DataResult.error(() -> {
                        return "Illegal path traversal: " + String.valueOf(path);
                    });
                }
                while (i$.hasNext()) {
                }
            }
            if (FileUtil.isEmptyPath(path)) {
                return DataResult.error(() -> {
                    return "Path is empty: " + String.valueOf(path);
                });
            }
            return DataResult.success(path);
        });
    }

    public static Codec<Path> guardedPathCodec(final Path baseFolder) {
        FileSystem fileSystem = baseFolder.getFileSystem();
        Objects.requireNonNull(fileSystem);
        Codec<Path> relativeNormalizedSubPathCodec = relativeNormalizedSubPathCodec(x$0 -> {
            return fileSystem.getPath(x$0, new String[0]);
        });
        Objects.requireNonNull(baseFolder);
        Function function = this::resolve;
        Objects.requireNonNull(baseFolder);
        return relativeNormalizedSubPathCodec.xmap(function, this::relativize).validate(path -> {
            if (!path.startsWith(baseFolder)) {
                return DataResult.error(() -> {
                    return String.format(Locale.ROOT, "Path %s does not start with base folder %s", path, baseFolder);
                });
            }
            return DataResult.success(path);
        });
    }

    public static <A> MapCodec<A> optionalAlwaysPresentFieldOf(final Codec<A> elementCodec, final String name, final A defaultValue, final boolean lenient) {
        return Codec.optionalField(name, elementCodec, lenient).xmap(o -> {
            return o.orElse(defaultValue);
        }, Optional::of);
    }

    public static <A> MapCodec<A> optionalAlwaysPresentFieldOf(final Codec<A> elementCodec, final String name, final A defaultValue) {
        return optionalAlwaysPresentFieldOf(elementCodec, name, defaultValue, false);
    }

    public static <K, V> Codec<V> singleKeyDispatch(final Codec<K> keyCodec, final Function<V, K> keyGetter, final Function<K, Codec<V>> valueCodecGetter) {
        return new Codec<V>() { // from class: net.minecraft.util.ExtraCodecs.8
            public <T> DataResult<Pair<V, T>> decode(final DynamicOps<T> ops, final T input) {
                DataResult map = ops.getMap(input);
                Codec codec = keyCodec;
                Function function = valueCodecGetter;
                return map.flatMap(map2 -> {
                    List list = map2.entries().toList();
                    if (list.size() != 1) {
                        return DataResult.error(() -> {
                            return "Expected one field, got " + list.size() + " in " + String.valueOf(input);
                        });
                    }
                    Pair pair = (Pair) list.getFirst();
                    return codec.parse(ops, pair.getFirst()).flatMap(key -> {
                        Codec<V> valueCodec = (Codec) function.apply(key);
                        return valueCodec.parse(ops, pair.getSecond()).map(value -> {
                            return Pair.of(value, input);
                        });
                    });
                });
            }

            /* JADX WARN: Multi-variable type inference failed */
            public <T> DataResult<T> encode(final V input, final DynamicOps<T> ops, final T prefix) {
                if (!Objects.equals(prefix, ops.empty())) {
                    return DataResult.error(() -> {
                        return "Cannot merge single-key dispatched value with " + String.valueOf(prefix);
                    });
                }
                Object apply = keyGetter.apply(input);
                DataResult<T> keyResult = keyCodec.encodeStart(ops, apply);
                DataResult<T> valueResult = ((Codec) valueCodecGetter.apply(apply)).encodeStart(ops, input);
                return keyResult.apply2stable(encodedKey, encodedValue -> {
                    return ops.createMap(Map.of(encodedKey, encodedValue));
                }, valueResult);
            }
        };
    }
}
