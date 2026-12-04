package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix.class */
public class ScoreboardDisplayNameFix extends DataFix {
    private final String name;
    private final DSL.TypeReference type;

    public ScoreboardDisplayNameFix(final Schema outputSchema, final String name, final DSL.TypeReference type) {
        super(outputSchema, false);
        this.name = name;
        this.type = type;
    }

    protected TypeRewriteRule makeRule() {
        Type<?> inputType = getInputSchema().getType(this.type);
        OpticFinder<?> displayNameF = inputType.findField("DisplayName");
        OpticFinder<Pair<String, String>> textComponentF = DSL.typeFinder(getInputSchema().getType(References.TEXT_COMPONENT));
        return fixTypeEverywhereTyped(this.name, inputType, team -> {
            return team.updateTyped(displayNameF, displayName -> {
                return displayName.update(textComponentF, textComponent -> {
                    return textComponent.mapSecond(LegacyComponentDataFixUtils::createTextComponentJson);
                });
            });
        });
    }
}
