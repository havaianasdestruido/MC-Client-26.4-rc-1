package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/GenerationStep.class */
public class GenerationStep {

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/GenerationStep$Decoration.class */
    public enum Decoration implements StringRepresentable {
        RAW_GENERATION("raw_generation"),
        LAKES("lakes"),
        LOCAL_MODIFICATIONS("local_modifications"),
        UNDERGROUND_STRUCTURES("underground_structures"),
        SURFACE_STRUCTURES("surface_structures"),
        STRONGHOLDS("strongholds"),
        UNDERGROUND_ORES("underground_ores"),
        UNDERGROUND_DECORATION("underground_decoration"),
        FLUID_SPRINGS("fluid_springs"),
        VEGETAL_DECORATION("vegetal_decoration"),
        TOP_LAYER_MODIFICATION("top_layer_modification");
        
        public static final Codec<Decoration> CODEC = StringRepresentable.fromEnum(Decoration::values);
        private final String name;

        Decoration(final String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}
