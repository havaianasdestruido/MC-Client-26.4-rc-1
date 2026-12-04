package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.SinglePieceStructure;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/JungleTempleStructure.class */
public class JungleTempleStructure extends SinglePieceStructure {
    public static final MapCodec<JungleTempleStructure> CODEC = simpleCodec(JungleTempleStructure::new);

    public JungleTempleStructure(final Structure.StructureSettings settings) {
        super((v1, v2, v3) -> {
            return new JungleTemplePiece(v1, v2, v3);
        }, 12, 15, settings);
    }

    @Override // net.minecraft.world.level.levelgen.structure.Structure
    public StructureType<?> type() {
        return StructureType.JUNGLE_TEMPLE;
    }
}
