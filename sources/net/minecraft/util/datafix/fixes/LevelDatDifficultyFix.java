package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LevelDatDifficultyFix.class */
public class LevelDatDifficultyFix extends DataFix {
    public LevelDatDifficultyFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("LevelDatDifficultyFix", getInputSchema().getType(References.LIGHTWEIGHT_LEVEL), input -> {
            return input.update(DSL.remainderFinder(), levelData -> {
                String str;
                int difficulty = levelData.get("Difficulty").asInt(2);
                switch (difficulty) {
                    case 0:
                        str = "peaceful";
                        break;
                    case 1:
                        str = "easy";
                        break;
                    case 2:
                    default:
                        str = "normal";
                        break;
                    case 3:
                        str = "hard";
                        break;
                }
                String newDifficulty = str;
                Dynamic<?> difficultySettings = levelData.emptyMap().set("difficulty", levelData.createString(newDifficulty)).set("hardcore", levelData.createBoolean(levelData.get("hardcore").asBoolean(false))).set("locked", levelData.createBoolean(levelData.get("DifficultyLocked").asBoolean(false)));
                return levelData.set("difficulty_settings", difficultySettings).remove("Difficulty").remove("hardcore").remove("DifficultyLocked");
            });
        });
    }
}
