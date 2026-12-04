package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/TextComponentHoverAndClickEventFix.class */
public class TextComponentHoverAndClickEventFix extends DataFix {
    public TextComponentHoverAndClickEventFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<? extends Pair<String, ?>> hoverEventType = getInputSchema().getType(References.TEXT_COMPONENT).findFieldType("hoverEvent");
        return createFixer(getInputSchema().getTypeRaw(References.TEXT_COMPONENT), getOutputSchema().getType(References.TEXT_COMPONENT), hoverEventType);
    }

    private <C1, C2, H extends Pair<String, ?>> TypeRewriteRule createFixer(final Type<C1> oldRawTextComponentType, final Type<C2> newTextComponentType, final Type<H> hoverEventType) {
        Type<Pair<String, Either<Either<String, List<C1>>, Pair<Either<List<C1>, Unit>, Pair<Either<C1, Unit>, Pair<Either<H, Unit>, Dynamic<?>>>>>>> oldTextComponentType = DSL.named(References.TEXT_COMPONENT.typeName(), DSL.or(DSL.or(DSL.string(), DSL.list(oldRawTextComponentType)), DSL.and(DSL.optional(DSL.field("extra", DSL.list(oldRawTextComponentType))), DSL.optional(DSL.field("separator", oldRawTextComponentType)), DSL.optional(DSL.field("hoverEvent", hoverEventType)), DSL.remainderType())));
        if (!oldTextComponentType.equals(getInputSchema().getType(References.TEXT_COMPONENT))) {
            throw new IllegalStateException("Text component type did not match, expected " + String.valueOf(oldTextComponentType) + " but got " + String.valueOf(getInputSchema().getType(References.TEXT_COMPONENT)));
        }
        Type<?> patchedInputType = ExtraDataFixUtils.patchSubType(oldTextComponentType, oldTextComponentType, newTextComponentType);
        return fixTypeEverywhere("TextComponentHoverAndClickEventFix", oldTextComponentType, newTextComponentType, ops -> {
            return textComponent -> {
                boolean hasHoverOrClick = ((Boolean) ((Either) textComponent.getSecond()).map(simple -> {
                    return false;
                }, full -> {
                    Pair pair = (Pair) ((Pair) full.getSecond()).getSecond();
                    boolean hasHover = ((Either) pair.getFirst()).left().isPresent();
                    boolean hasClick = ((Dynamic) pair.getSecond()).get("clickEvent").result().isPresent();
                    return Boolean.valueOf(hasHover || hasClick);
                })).booleanValue();
                if (!hasHoverOrClick) {
                    return textComponent;
                }
                return ExtraDataFixUtils.writeAndReadTypedOrThrow(ExtraDataFixUtils.cast(patchedInputType, textComponent, ops), newTextComponentType, TextComponentHoverAndClickEventFix::fixTextComponent).getValue();
            };
        });
    }

    private static Dynamic<?> fixTextComponent(final Dynamic<?> dynamic) {
        return dynamic.renameAndFixField("hoverEvent", "hover_event", TextComponentHoverAndClickEventFix::fixHoverEvent).renameAndFixField("clickEvent", "click_event", TextComponentHoverAndClickEventFix::fixClickEvent);
    }

    private static Dynamic<?> copyFields(Dynamic<?> target, final Dynamic<?> source, final String... fields) {
        for (String field : fields) {
            target = Dynamic.copyField(source, field, target, field);
        }
        return target;
    }

    private static Dynamic<?> fixHoverEvent(final Dynamic<?> dynamic) {
        String action = dynamic.get("action").asString(LocalTime.ROOT_LOCALE);
        boolean z = true;
        switch (action.hashCode()) {
            case -1903644907:
                if (action.equals("show_item")) {
                    z = true;
                    break;
                }
                break;
            case -1903331025:
                if (action.equals("show_text")) {
                    z = false;
                    break;
                }
                break;
            case 133701477:
                if (action.equals("show_entity")) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case false:
                return dynamic.renameField("contents", "value");
            case true:
                Dynamic<?> contents = dynamic.get("contents").orElseEmptyMap();
                return copyFields(dynamic.remove("contents"), contents, "id", ItemInstance.FIELD_COUNT, ItemInstance.FIELD_COMPONENTS);
            case true:
                Dynamic<?> contents2 = dynamic.get("contents").orElseEmptyMap();
                return copyFields(dynamic.remove("contents"), contents2, "id", ChunkRegionIoEvent.Fields.TYPE, JigsawBlockEntity.NAME).renameField("id", "uuid").renameField(ChunkRegionIoEvent.Fields.TYPE, "id");
            default:
                return dynamic;
        }
    }

    private static <T> Dynamic<T> fixClickEvent(final Dynamic<T> dynamic) {
        String action = dynamic.get("action").asString(LocalTime.ROOT_LOCALE);
        String value = dynamic.get("value").asString(LocalTime.ROOT_LOCALE);
        boolean z = true;
        switch (action.hashCode()) {
            case -1654598210:
                if (action.equals("change_page")) {
                    z = true;
                    break;
                }
                break;
            case -504306182:
                if (action.equals("open_url")) {
                    z = false;
                    break;
                }
                break;
            case 378483088:
                if (action.equals("suggest_command")) {
                    z = true;
                    break;
                }
                break;
            case 1545922129:
                if (action.equals("open_file")) {
                    z = true;
                    break;
                }
                break;
            case 1845855639:
                if (action.equals("run_command")) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case false:
                if (!validateUri(value)) {
                    return null;
                }
                return dynamic.renameField("value", "url");
            case true:
                return dynamic.renameField("value", "path");
            case true:
            case true:
                if (!validateChat(value)) {
                    return null;
                }
                return dynamic.renameField("value", "command");
            case true:
                Integer oldPage = (Integer) dynamic.get("value").result().map(TextComponentHoverAndClickEventFix::parseOldPage).orElse(null);
                if (oldPage == null) {
                    return null;
                }
                int page = Math.max(oldPage.intValue(), 1);
                return dynamic.remove("value").set("page", dynamic.createInt(page));
            default:
                return dynamic;
        }
    }

    private static Integer parseOldPage(final Dynamic<?> value) {
        Optional<Number> numberValue = value.asNumber().result();
        if (numberValue.isPresent()) {
            return Integer.valueOf(numberValue.get().intValue());
        }
        try {
            return Integer.valueOf(Integer.parseInt(value.asString(LocalTime.ROOT_LOCALE)));
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean validateUri(final String uri) {
        try {
            URI parsedUri = new URI(uri);
            String scheme = parsedUri.getScheme();
            if (scheme == null) {
                return false;
            }
            String protocol = scheme.toLowerCase(Locale.ROOT);
            if (!"http".equals(protocol)) {
                if (!"https".equals(protocol)) {
                    return false;
                }
            }
            return true;
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private static boolean validateChat(final String string) {
        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (c == 167 || c < ' ' || c == 127) {
                return false;
            }
        }
        return true;
    }
}
