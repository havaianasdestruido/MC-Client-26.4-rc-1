package net.minecraft.server.dialog.action;

import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;

/* loaded from: client (1).jar:net/minecraft/server/dialog/action/Action.class */
public interface Action {
    public static final Codec<Action> CODEC = BuiltInRegistries.DIALOG_ACTION_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });

    MapCodec<? extends Action> codec();

    Optional<ClickEvent> createAction(Map<String, ValueGetter> parameters);

    /* loaded from: client (1).jar:net/minecraft/server/dialog/action/Action$ValueGetter.class */
    public interface ValueGetter {
        String asTemplateSubstitution();

        Tag asTag();

        static Map<String, String> getAsTemplateSubstitutions(final Map<String, ValueGetter> parameters) {
            return Maps.transformValues(parameters, (v0) -> {
                return v0.asTemplateSubstitution();
            });
        }

        static ValueGetter of(final String value) {
            return new ValueGetter() { // from class: net.minecraft.server.dialog.action.Action.ValueGetter.1
                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public String asTemplateSubstitution() {
                    return value;
                }

                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public Tag asTag() {
                    return StringTag.valueOf(value);
                }
            };
        }

        static ValueGetter of(final Supplier<String> value) {
            return new ValueGetter() { // from class: net.minecraft.server.dialog.action.Action.ValueGetter.2
                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public String asTemplateSubstitution() {
                    return (String) value.get();
                }

                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public Tag asTag() {
                    return StringTag.valueOf((String) value.get());
                }
            };
        }
    }
}
