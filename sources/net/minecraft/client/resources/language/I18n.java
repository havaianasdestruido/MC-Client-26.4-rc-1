package net.minecraft.client.resources.language;

import java.util.IllegalFormatException;
import java.util.Locale;
import net.minecraft.locale.Language;

/* loaded from: client (1).jar:net/minecraft/client/resources/language/I18n.class */
public class I18n {
    private I18n() {
    }

    public static String get(final String id, final Object... args) {
        String value = Language.getInstance().getOrDefault(id);
        try {
            return String.format(Locale.ROOT, value, args);
        } catch (IllegalFormatException e) {
            return "Format error: " + value;
        }
    }
}
