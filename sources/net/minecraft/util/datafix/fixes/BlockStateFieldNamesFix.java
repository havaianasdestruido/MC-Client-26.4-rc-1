package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.state.StateHolder;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlockStateFieldNamesFix.class */
public class BlockStateFieldNamesFix extends DataFix {
    public BlockStateFieldNamesFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("BlockStateFieldNamesFix", getInputSchema().getType(References.BLOCK_STATE), input -> {
            return input.update(DSL.remainderFinder(), remainder -> {
                return remainder.renameField(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, "id").renameField(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, StateHolder.PROPERTIES_TAG);
            });
        });
    }
}
