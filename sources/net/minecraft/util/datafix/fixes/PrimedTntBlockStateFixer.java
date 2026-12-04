package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Optional;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.item.PrimedTnt;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/PrimedTntBlockStateFixer.class */
public class PrimedTntBlockStateFixer extends NamedEntityWriteReadFix {
    public PrimedTntBlockStateFixer(final Schema outputSchema) {
        super(outputSchema, true, "PrimedTnt BlockState fixer", References.ENTITY, "minecraft:tnt");
    }

    private static <T> Dynamic<T> renameFuse(final Dynamic<T> input) {
        Optional<Dynamic<T>> fuseValue = input.get("Fuse").get().result();
        if (fuseValue.isPresent()) {
            return input.set(PrimedTnt.TAG_FUSE, fuseValue.get());
        }
        return input;
    }

    private static <T> Dynamic<T> insertBlockState(final Dynamic<T> input) {
        return input.set(Display.BlockDisplay.TAG_BLOCK_STATE, input.createMap(Map.of(input.createString(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG), input.createString("minecraft:tnt"))));
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityWriteReadFix
    protected <T> Dynamic<T> fix(final Dynamic<T> input) {
        return renameFuse(insertBlockState(input));
    }
}
