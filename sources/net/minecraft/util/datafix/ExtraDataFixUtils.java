package net.minecraft.util.datafix;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.RewriteResult;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.View;
import com.mojang.datafixers.functions.PointFreeRule;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.level.storage.LevelStorageSource;

/* loaded from: client (1).jar:net/minecraft/util/datafix/ExtraDataFixUtils.class */
public class ExtraDataFixUtils {
    public static Dynamic<?> fixBlockPos(final Dynamic<?> pos) {
        Optional<Number> x = pos.get("X").asNumber().result();
        Optional<Number> y = pos.get("Y").asNumber().result();
        Optional<Number> z = pos.get("Z").asNumber().result();
        if (x.isEmpty() || y.isEmpty() || z.isEmpty()) {
            return pos;
        }
        return createBlockPos(pos, x.get().intValue(), y.get().intValue(), z.get().intValue());
    }

    public static Dynamic<?> fixInlineBlockPos(final Dynamic<?> input, final String fieldX, final String fieldY, final String fieldZ, final String newField) {
        Optional<Number> x = input.get(fieldX).asNumber().result();
        Optional<Number> y = input.get(fieldY).asNumber().result();
        Optional<Number> z = input.get(fieldZ).asNumber().result();
        if (x.isEmpty() || y.isEmpty() || z.isEmpty()) {
            return input;
        }
        return input.remove(fieldX).remove(fieldY).remove(fieldZ).set(newField, createBlockPos(input, x.get().intValue(), y.get().intValue(), z.get().intValue()));
    }

    public static Dynamic<?> createBlockPos(final Dynamic<?> dynamic, final int x, final int y, final int z) {
        return dynamic.createIntList(IntStream.of(x, y, z));
    }

    public static <T, R> Typed<R> cast(final Type<R> type, final Typed<T> typed) {
        return new Typed<>(type, typed.getOps(), typed.getValue());
    }

    public static <T> Typed<T> cast(final Type<T> type, final Object value, final DynamicOps<?> ops) {
        return new Typed<>(type, ops, value);
    }

    public static Type<?> patchSubType(final Type<?> type, final Type<?> find, final Type<?> replace) {
        return type.all(typePatcher(find, replace), true, false).view().newType();
    }

    private static <A, B> TypeRewriteRule typePatcher(final Type<A> inputEntityType, final Type<B> outputEntityType) {
        RewriteResult<A, B> view = RewriteResult.create(View.create("Patcher", inputEntityType, outputEntityType, dynamicOps -> {
            return obj -> {
                throw new UnsupportedOperationException();
            };
        }), new BitSet());
        return TypeRewriteRule.everywhere(TypeRewriteRule.ifSame(inputEntityType, view), PointFreeRule.nop(), true, true);
    }

    @SafeVarargs
    public static Function<Typed<?>, Typed<?>> chainAllFilters(final Function<Typed<?>, Typed<?>>... fixers) {
        return typed -> {
            for (Function function : fixers) {
                typed = (Typed) function.apply(typed);
            }
            return typed;
        };
    }

    public static Dynamic<?> fixStringField(final Dynamic<?> dynamic, final String fieldName, final UnaryOperator<String> fix) {
        return dynamic.update(fieldName, field -> {
            DataResult map = field.asString().map(fix);
            Objects.requireNonNull(dynamic);
            return (Dynamic) DataFixUtils.orElse(map.map(this::createString).result(), field);
        });
    }

    public static Optional<String> getPlainTranslationKey(final Dynamic<?> textComponent) {
        return textComponent.getMapValues().result().filter(fields -> {
            return fields.size() == 1;
        }).flatMap(map -> {
            return textComponent.get("translate").asString().result();
        });
    }

    public static String dyeColorIdToName(final int id) {
        switch (id) {
            case 1:
                return "orange";
            case 2:
                return "magenta";
            case 3:
                return "light_blue";
            case 4:
                return "yellow";
            case 5:
                return "lime";
            case 6:
                return "pink";
            case 7:
                return "gray";
            case 8:
                return "light_gray";
            case 9:
                return "cyan";
            case 10:
                return "purple";
            case 11:
                return "blue";
            case 12:
                return "brown";
            case 13:
                return "green";
            case 14:
                return "red";
            case 15:
                return "black";
            default:
                return "white";
        }
    }

    public static <T> Typed<?> readAndSet(final Typed<?> target, final OpticFinder<T> optic, final Dynamic<?> value) {
        return target.set(optic, readTypedOrThrow(optic.type(), value, true));
    }

    public static <A, B> Typed<B> writeAndReadTypedOrThrow(final Typed<A> typed, final Type<B> newType, final UnaryOperator<Dynamic<?>> function) {
        Dynamic<?> dynamic = (Dynamic) typed.write().getOrThrow();
        return readTypedOrThrow(newType, (Dynamic) function.apply(dynamic), true);
    }

    public static <T> Typed<T> readTypedOrThrow(final Type<T> type, final Dynamic<?> dynamic) {
        return readTypedOrThrow(type, dynamic, false);
    }

    public static <T> Typed<T> readTypedOrThrow(final Type<T> type, final Dynamic<?> dynamic, final boolean acceptPartial) {
        DataResult<Typed<T>> result = type.readTyped(dynamic).map((v0) -> {
            return v0.getFirst();
        });
        try {
            if (acceptPartial) {
                return (Typed) result.getPartialOrThrow(IllegalStateException::new);
            }
            return (Typed) result.getOrThrow(IllegalStateException::new);
        } catch (IllegalStateException e) {
            CrashReport report = CrashReport.forThrowable(e, "Reading type");
            CrashReportCategory category = report.addCategory("Info");
            category.setDetail(LevelStorageSource.TAG_DATA, dynamic);
            category.setDetail("Type", type);
            throw new ReportedException(report);
        }
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/datafix/ExtraDataFixUtils$ComponentIdManipulator.class */
    public interface ComponentIdManipulator {
        Stream<String> apply(String componentName);

        static ComponentIdManipulator rename(final String from, final String to) {
            return name -> {
                return name.equals(from) ? Stream.of(to) : Stream.of(name);
            };
        }

        static ComponentIdManipulator remove(final String id) {
            return name -> {
                return name.equals(id) ? Stream.empty() : Stream.of(name);
            };
        }
    }

    public static <T> Dynamic<T> fixComponentsIds(Dynamic<T> remainder, final ComponentIdManipulator manipulator, final boolean renameValuesInRemainder) {
        return fixRemovedComponentIds(remainder.update("minecraft:tooltip_display", tooltipDisplay -> {
            return fixComponentIdsInTooltipDisplay(tooltipDisplay, manipulator);
        }), manipulator, renameValuesInRemainder);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> Dynamic<T> fixComponentIdsInTooltipDisplay(final Dynamic<T> tooltipDisplay, final ComponentIdManipulator manipulator) {
        return tooltipDisplay.update("hidden_components", hiddenComponents -> {
            return (Dynamic) DataFixUtils.orElse(hiddenComponents.asStreamOpt().result().map(stream -> {
                return hiddenComponents.createList(stream.flatMap(id -> {
                    Optional<String> maybeId = id.asString().result();
                    if (maybeId.isPresent()) {
                        Stream<String> apply = manipulator.apply(NamespacedSchema.ensureNamespaced(maybeId.get()));
                        Objects.requireNonNull(id);
                        return apply.map(this::createString);
                    }
                    return Stream.of(id);
                }));
            }), hiddenComponents);
        });
    }

    private static <T> Dynamic<T> fixRemovedComponentIds(final Dynamic<T> remainder, final ComponentIdManipulator manipulator, final boolean renameValuesInRemainder) {
        Optional<Map<Dynamic<T>, Dynamic<T>>> maybeRemainderMap = remainder.getMapValues().result();
        if (maybeRemainderMap.isPresent()) {
            Map<Dynamic<T>, Dynamic<T>> newRemainderMap = new HashMap<>();
            maybeRemainderMap.get().forEach(key, value -> {
                Optional<String> maybeStringKey = key.asString().result();
                if (maybeStringKey.isPresent()) {
                    String stringKey = maybeStringKey.get();
                    if (stringKey.startsWith("!")) {
                        String componentId = stringKey.substring(1);
                        manipulator.apply(NamespacedSchema.ensureNamespaced(componentId)).forEach(newId -> {
                            newRemainderMap.put(key.createString("!" + newId), value);
                        });
                        return;
                    } else if (renameValuesInRemainder) {
                        manipulator.apply(NamespacedSchema.ensureNamespaced(stringKey)).forEach(newId2 -> {
                            newRemainderMap.put(key.createString(newId2), value);
                        });
                        return;
                    } else {
                        newRemainderMap.put(key, value);
                        return;
                    }
                }
                newRemainderMap.put(key, value);
            });
            return remainder.createMap(newRemainderMap);
        }
        return remainder;
    }
}
