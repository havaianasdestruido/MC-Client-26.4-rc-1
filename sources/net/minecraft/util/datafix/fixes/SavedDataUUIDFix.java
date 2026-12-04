package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/SavedDataUUIDFix.class */
public class SavedDataUUIDFix extends AbstractUUIDFix {
    private static final Logger LOGGER = LogUtils.getLogger();

    public SavedDataUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.SAVED_DATA_RAIDS);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("SavedDataUUIDFix", getInputSchema().getType(this.typeReference), input -> {
            return input.update(DSL.remainderFinder(), container -> {
                return container.update("data", tag -> {
                    return tag.update("Raids", raids -> {
                        return raids.createList(raids.asStream().map(raid -> {
                            return raid.update("HeroesOfTheVillage", heros -> {
                                return heros.createList(heros.asStream().map(hero -> {
                                    return createUUIDFromLongs(hero, "UUIDMost", "UUIDLeast").orElseGet(() -> {
                                        LOGGER.warn("HeroesOfTheVillage contained invalid UUIDs.");
                                        return hero;
                                    });
                                }));
                            });
                        }));
                    });
                });
            });
        });
    }
}
