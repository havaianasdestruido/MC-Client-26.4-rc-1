package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.world.level.WorldDataConfiguration;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.class */
public class FeatureFlagRemoveFix extends DataFix {
    private final String name;
    private final Set<String> flagsToRemove;

    public FeatureFlagRemoveFix(final Schema outputSchema, final String name, final Set<String> flagsToRemove) {
        super(outputSchema, false);
        this.name = name;
        this.flagsToRemove = flagsToRemove;
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped(this.name, getInputSchema().getType(References.LIGHTWEIGHT_LEVEL), input -> {
            return input.update(DSL.remainderFinder(), this::fixTag);
        });
    }

    private <T> Dynamic<T> fixTag(final Dynamic<T> tag) {
        List<Dynamic<T>> inactiveFeatures = (List) tag.get("removed_features").asStream().collect(Collectors.toCollection(ArrayList::new));
        Dynamic<T> result = tag.update(WorldDataConfiguration.ENABLED_FEATURES_ID, features -> {
            Optional map = features.asStreamOpt().result().map(s -> {
                return s.filter(feature -> {
                    Optional<String> asString = feature.asString().result();
                    if (asString.isEmpty()) {
                        return true;
                    }
                    boolean shouldRemove = this.flagsToRemove.contains(asString.get());
                    if (shouldRemove) {
                        inactiveFeatures.add(tag.createString(asString.get()));
                    }
                    return !shouldRemove;
                });
            });
            Objects.requireNonNull(tag);
            return (Dynamic) DataFixUtils.orElse(map.map(this::createList), features);
        });
        if (!inactiveFeatures.isEmpty()) {
            result = result.set("removed_features", tag.createList(inactiveFeatures.stream()));
        }
        return result;
    }
}
