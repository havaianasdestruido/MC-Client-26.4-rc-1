package net.minecraft.server.dialog.action;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.functions.StringTemplate;

/* loaded from: client (1).jar:net/minecraft/server/dialog/action/ParsedTemplate.class */
public class ParsedTemplate {
    public static final Codec<ParsedTemplate> CODEC = Codec.STRING.comapFlatMap(ParsedTemplate::parse, t -> {
        return t.raw;
    });
    public static final Codec<String> VARIABLE_CODEC = Codec.STRING.validate(s -> {
        return StringTemplate.isValidVariableName(s) ? DataResult.success(s) : DataResult.error(() -> {
            return s + " is not a valid input name";
        });
    });
    private final String raw;
    private final StringTemplate parsed;

    private ParsedTemplate(final String raw, final StringTemplate parsed) {
        this.raw = raw;
        this.parsed = parsed;
    }

    private static DataResult<ParsedTemplate> parse(final String value) {
        try {
            StringTemplate template = StringTemplate.fromString(value);
            return DataResult.success(new ParsedTemplate(value, template));
        } catch (Exception e) {
            return DataResult.error(() -> {
                return "Failed to parse template " + value + ": " + e.getMessage();
            });
        }
    }

    public String instantiate(final Map<String, String> arguments) {
        List<String> values = this.parsed.variables().stream().map(k -> {
            return (String) arguments.getOrDefault(k, LocalTime.ROOT_LOCALE);
        }).toList();
        return this.parsed.substitute(values);
    }
}
