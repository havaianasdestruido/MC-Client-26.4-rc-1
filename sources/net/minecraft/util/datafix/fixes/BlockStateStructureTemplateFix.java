package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlockStateStructureTemplateFix.class */
public class BlockStateStructureTemplateFix extends DataFix {
    public BlockStateStructureTemplateFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("BlockStateStructureTemplateFix", getInputSchema().getType(References.BLOCK_STATE), input -> {
            return input.update(DSL.remainderFinder(), BlockStateData::upgradeBlockStateTag);
        });
    }
}
