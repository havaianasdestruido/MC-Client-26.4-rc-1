package net.minecraft.world.entity.animal.pig;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/pig/PigSoundVariants.class */
public class PigSoundVariants {
    public static final ResourceKey<PigSoundVariant> CLASSIC = createKey(SoundSet.CLASSIC);
    public static final ResourceKey<PigSoundVariant> MINI = createKey(SoundSet.MINI);
    public static final ResourceKey<PigSoundVariant> BIG = createKey(SoundSet.BIG);

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/pig/PigSoundVariants$SoundSet.class */
    public enum SoundSet {
        CLASSIC("classic", "pig"),
        MINI("mini", "pig_mini"),
        BIG("big", "pig_big");
        
        private final String identifier;
        private final String soundEventIdentifier;

        SoundSet(final String identifier, final String soundEventIdentifier) {
            this.identifier = identifier;
            this.soundEventIdentifier = soundEventIdentifier;
        }

        public String getIdentifier() {
            return this.identifier;
        }

        public String getSoundEventIdentifier() {
            return this.soundEventIdentifier;
        }
    }

    private static ResourceKey<PigSoundVariant> createKey(final SoundSet pigSoundVariant) {
        return ResourceKey.create(Registries.PIG_SOUND_VARIANT, Identifier.withDefaultNamespace(pigSoundVariant.getIdentifier()));
    }

    public static void bootstrap(final BootstrapContext<PigSoundVariant> context) {
        register(context, CLASSIC, SoundSet.CLASSIC);
        register(context, BIG, SoundSet.BIG);
        register(context, MINI, SoundSet.MINI);
    }

    private static void register(final BootstrapContext<PigSoundVariant> context, final ResourceKey<PigSoundVariant> key, final SoundSet PigSoundVariant) {
        context.register(key, SoundEvents.PIG_SOUNDS.get(PigSoundVariant));
    }

    public static Holder<PigSoundVariant> pickRandomSoundVariant(final RegistryAccess registryAccess, final RandomSource random) {
        return (Holder) registryAccess.lookupOrThrow((ResourceKey) Registries.PIG_SOUND_VARIANT).getRandom(random).orElseThrow();
    }
}
