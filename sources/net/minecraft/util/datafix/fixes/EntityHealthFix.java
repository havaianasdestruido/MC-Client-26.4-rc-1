package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityHealthFix.class */
public class EntityHealthFix extends DataFix {
    public EntityHealthFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public Dynamic<?> fixTag(Dynamic<?> input) {
        float health;
        Optional<Number> oldHealF = input.get("HealF").asNumber().result();
        Optional<Number> oldHealth = input.get(LivingEntity.TAG_HEALTH).asNumber().result();
        if (oldHealF.isPresent()) {
            health = oldHealF.get().floatValue();
            input = input.remove("HealF");
        } else if (oldHealth.isPresent()) {
            health = oldHealth.get().floatValue();
        } else {
            return input;
        }
        return input.set(LivingEntity.TAG_HEALTH, input.createFloat(health));
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("EntityHealthFix", getInputSchema().getType(References.ENTITY), input -> {
            return input.update(DSL.remainderFinder(), this::fixTag);
        });
    }
}
