package net.minecraft.world.attribute;

import com.mojang.serialization.JavaOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.sounds.Music;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;

/* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeDebugFormat.class */
public final class EnvironmentAttributeDebugFormat {
    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.world.attribute.EnvironmentAttributeDebugFormat.describeValue(java.lang.Object):java.lang.String, file: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeDebugFormat.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException
        */
    public static java.lang.String describeValue(java.lang.Object r0) {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.world.attribute.EnvironmentAttributeDebugFormat.describeValue(java.lang.Object):java.lang.String, file: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeDebugFormat.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeDebugFormat.describeValue(java.lang.Object):java.lang.String");
    }

    private EnvironmentAttributeDebugFormat() {
    }

    public static <Value> String describeModifier(final AttributeType<Value> type, final AttributeModifier<?, ?> modifier, final Object argument) {
        Object operation = type.modifierCodec().encodeStart(JavaOps.INSTANCE, modifier).getOrThrow();
        return String.valueOf(operation) + "(" + describeValue(argument) + ")";
    }

    private static String formatFixed(final double value) {
        return String.format(Locale.ROOT, "%.4f", Double.valueOf(value));
    }

    private static String describeAmbientParticle(final AmbientParticle particle) {
        return String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(particle.particle().getType())) + ", " + particle.probability();
    }

    private static String describeAmbientSounds(final AmbientSounds sounds) {
        List<String> values = new ArrayList<>();
        sounds.loop().ifPresent(sound -> {
            values.add("loop: " + sound.getRegisteredName());
        });
        sounds.mood().ifPresent(settings -> {
            values.add("mood: " + settings.soundEvent().getRegisteredName() + " (delay: " + settings.tickDelay() + ", search: " + settings.blockSearchExtent() + ", offset: " + settings.soundPositionOffset() + ")");
        });
        for (AmbientAdditionsSettings settings2 : sounds.additions()) {
            values.add("addition: " + settings2.soundEvent().getRegisteredName() + " (chance: " + settings2.tickChance() + ")");
        }
        return values.isEmpty() ? "none" : String.join("; ", values);
    }

    private static String describeBackgroundMusic(final BackgroundMusic music) {
        List<String> values = new ArrayList<>();
        music.defaultMusic().ifPresent(value -> {
            values.add(describeMusic("default", value));
        });
        music.creativeMusic().ifPresent(value2 -> {
            values.add(describeMusic("creative", value2));
        });
        music.underwaterMusic().ifPresent(value3 -> {
            values.add(describeMusic("underwater", value3));
        });
        return values.isEmpty() ? "none" : String.join("; ", values);
    }

    private static String describeMusic(final String label, final Music music) {
        return label + ": " + music.sound().getRegisteredName() + " (delay: " + music.minDelay() + "-" + music.maxDelay() + ", replace: " + music.replaceCurrentMusic() + ")";
    }

    private static String describeBedRule(final BedRule bedRule) {
        StringBuilder value = new StringBuilder().append("sleep: ").append(bedRule.canSleep().getSerializedName()).append(", set spawn: ").append(bedRule.canSetSpawn().getSerializedName()).append(", destroy on use: ").append(bedRule.destroyOnUse()).append(", destroy on leave: ").append(bedRule.destroyOnLeave());
        bedRule.errorMessage().ifPresent(message -> {
            value.append(", error: ").append(message.getString());
        });
        return value.toString();
    }

    private static String describeMobSpawnSettings(final MobSpawnSettings spawnSettings) {
        if (spawnSettings.definedCategories().isEmpty()) {
            return "no spawns";
        }
        StringBuilder builder = new StringBuilder();
        for (MobCategory category : spawnSettings.definedCategories()) {
            if (!builder.isEmpty()) {
                builder.append("; ");
            }
            List<Weighted<MobSpawnSettings.SpawnerData>> entries = spawnSettings.getMobsToSpawn(category).unwrap();
            int totalWeight = entries.stream().mapToInt((v0) -> {
                return v0.weight();
            }).sum();
            builder.append(category.getSerializedName()).append(": [");
            boolean first = true;
            for (Weighted<MobSpawnSettings.SpawnerData> weighted : entries) {
                if (!first) {
                    builder.append(ComponentUtils.DEFAULT_SEPARATOR_TEXT);
                }
                int share = totalWeight == 0 ? 0 : Math.round((100.0f * weighted.weight()) / totalWeight);
                builder.append(weighted.value()).append(" x").append(weighted.weight()).append(" (").append(share).append("%)");
                first = false;
            }
            builder.append(']');
        }
        spawnSettings.allSpawnCosts().forEach(type, cost -> {
            builder.append("; cost/").append(EntityType.getKey(type)).append(": energy ").append(cost.energyBudget()).append(", charge ").append(cost.charge());
        });
        return builder.toString();
    }
}
