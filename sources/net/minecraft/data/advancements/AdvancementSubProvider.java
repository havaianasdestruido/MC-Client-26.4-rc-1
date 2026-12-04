package net.minecraft.data.advancements;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.predicates.DamageSourcePredicate;
import net.minecraft.advancements.predicates.TagPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;

/* loaded from: client (1).jar:net/minecraft/data/advancements/AdvancementSubProvider.class */
public abstract class AdvancementSubProvider {
    protected final BootstrapContext<Advancement> output;
    protected final HolderGetter<DamageType> damageTypes;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/data/advancements/AdvancementSubProvider$Factory.class */
    public interface Factory {
        AdvancementSubProvider create(BootstrapContext<Advancement> output);
    }

    public abstract void generate();

    /* JADX INFO: Access modifiers changed from: protected */
    public AdvancementSubProvider(final BootstrapContext<Advancement> output) {
        this.output = output;
        this.damageTypes = output.lookup(Registries.DAMAGE_TYPE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DamageSourcePredicate.Builder isProjectile() {
        return DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(this.damageTypes, DamageTypeTags.IS_PROJECTILE));
    }
}
