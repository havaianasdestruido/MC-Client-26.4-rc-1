package net.minecraft.util.datafix.fixes;

import com.google.gson.JsonElement;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.world.entity.Display;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LegacyHoverEventFix.class */
public class LegacyHoverEventFix extends DataFix {
    public LegacyHoverEventFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<? extends Pair<String, ?>> hoverEventType = getInputSchema().getType(References.TEXT_COMPONENT).findFieldType("hoverEvent");
        return createFixer(getInputSchema().getTypeRaw(References.TEXT_COMPONENT), hoverEventType);
    }

    private <C, H extends Pair<String, ?>> TypeRewriteRule createFixer(final Type<C> rawTextComponentType, final Type<H> hoverEventType) {
        Type<Pair<String, Either<Either<String, List<C>>, Pair<Either<List<C>, Unit>, Pair<Either<C, Unit>, Pair<Either<H, Unit>, Dynamic<?>>>>>>> textComponentType = DSL.named(References.TEXT_COMPONENT.typeName(), DSL.or(DSL.or(DSL.string(), DSL.list(rawTextComponentType)), DSL.and(DSL.optional(DSL.field("extra", DSL.list(rawTextComponentType))), DSL.optional(DSL.field("separator", rawTextComponentType)), DSL.optional(DSL.field("hoverEvent", hoverEventType)), DSL.remainderType())));
        if (!textComponentType.equals(getInputSchema().getType(References.TEXT_COMPONENT))) {
            throw new IllegalStateException("Text component type did not match, expected " + String.valueOf(textComponentType) + " but got " + String.valueOf(getInputSchema().getType(References.TEXT_COMPONENT)));
        }
        return fixTypeEverywhere("LegacyHoverEventFix", textComponentType, ops -> {
            return named -> {
                return named.mapSecond(simpleOrFull -> {
                    return simpleOrFull.mapRight(full -> {
                        return full.mapSecond(separatorHoverRemainder -> {
                            return separatorHoverRemainder.mapSecond(hoverAndRemainder -> {
                                Dynamic<?> remainder = (Dynamic) hoverAndRemainder.getSecond();
                                Optional<? extends Dynamic<?>> hoverEvent = remainder.get("hoverEvent").result();
                                if (hoverEvent.isEmpty()) {
                                    return hoverAndRemainder;
                                }
                                Optional<? extends Dynamic<?>> legacyHoverValue = ((Dynamic) hoverEvent.get()).get("value").result();
                                if (legacyHoverValue.isEmpty()) {
                                    return hoverAndRemainder;
                                }
                                String hoverAction = (String) ((Either) hoverAndRemainder.getFirst()).left().map((v0) -> {
                                    return v0.getFirst();
                                }).orElse(LocalTime.ROOT_LOCALE);
                                Pair pair = (Pair) fixHoverEvent(hoverEventType, hoverAction, (Dynamic) hoverEvent.get());
                                return hoverAndRemainder.mapFirst(ignored -> {
                                    return Either.left(pair);
                                });
                            });
                        });
                    });
                });
            };
        });
    }

    private <H> H fixHoverEvent(final Type<H> hoverEventType, final String action, final Dynamic<?> oldHoverEvent) {
        if ("show_text".equals(action)) {
            return (H) fixShowTextHover(hoverEventType, oldHoverEvent);
        }
        return (H) createPlaceholderHover(hoverEventType, oldHoverEvent);
    }

    private static <H> H fixShowTextHover(final Type<H> hoverEventType, final Dynamic<?> oldHoverEvent) {
        Dynamic<?> newHoverEvent = oldHoverEvent.renameField("value", "contents");
        return (H) ExtraDataFixUtils.readTypedOrThrow(hoverEventType, newHoverEvent).getValue();
    }

    private static <H> H createPlaceholderHover(final Type<H> hoverEventType, final Dynamic<?> oldHoverEvent) {
        JsonElement oldJson = (JsonElement) oldHoverEvent.convert(JsonOps.INSTANCE).getValue();
        Dynamic<?> placeholderHoverEvent = new Dynamic<>(JavaOps.INSTANCE, Map.of("action", "show_text", "contents", Map.of(Display.TextDisplay.TAG_TEXT, "Legacy hoverEvent: " + GsonHelper.toStableString(oldJson))));
        return (H) ExtraDataFixUtils.readTypedOrThrow(hoverEventType, placeholderHoverEvent).getValue();
    }
}
