package net.minecraft.client.gui.font;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/FontOption.class */
public enum FontOption implements StringRepresentable {
    UNIFORM("uniform"),
    JAPANESE_VARIANTS("jp");
    
    public static final Codec<FontOption> CODEC = StringRepresentable.fromEnum(FontOption::values);
    private final String name;

    FontOption(final String name) {
        this.name = name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/font/FontOption$Filter.class */
    public static class Filter {
        private final Map<FontOption, Boolean> values;
        public static final Codec<Filter> CODEC = Codec.unboundedMap(FontOption.CODEC, Codec.BOOL).xmap(Filter::new, p -> {
            return p.values;
        });
        public static final Filter ALWAYS_PASS = new Filter(Map.of());

        public Filter(final Map<FontOption, Boolean> values) {
            this.values = values;
        }

        public boolean apply(final Set<FontOption> options) {
            for (Map.Entry<FontOption, Boolean> e : this.values.entrySet()) {
                if (options.contains(e.getKey()) != e.getValue().booleanValue()) {
                    return false;
                }
            }
            return true;
        }

        public Filter merge(final Filter other) {
            Map<FontOption, Boolean> options = new HashMap<>(other.values);
            options.putAll(this.values);
            return new Filter(Map.copyOf(options));
        }
    }
}
