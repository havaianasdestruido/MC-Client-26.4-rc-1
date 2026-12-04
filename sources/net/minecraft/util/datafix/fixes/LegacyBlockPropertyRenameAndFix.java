package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.function.UnaryOperator;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LegacyBlockPropertyRenameAndFix.class */
public class LegacyBlockPropertyRenameAndFix extends LegacyAbstractBlockPropertyFix {
    private final String blockId;
    private final String oldPropertyName;
    private final String newPropertyName;
    private final UnaryOperator<String> valueFixer;

    public LegacyBlockPropertyRenameAndFix(final Schema outputSchema, final String name, final String blockId, final String oldPropertyName, final String newPropertyName, final UnaryOperator<String> valueFixer) {
        super(outputSchema, name);
        this.blockId = blockId;
        this.oldPropertyName = oldPropertyName;
        this.newPropertyName = newPropertyName;
        this.valueFixer = valueFixer;
    }

    @Override // net.minecraft.util.datafix.fixes.LegacyAbstractBlockPropertyFix
    protected boolean shouldFix(final String blockId) {
        return blockId.equals(this.blockId);
    }

    @Override // net.minecraft.util.datafix.fixes.LegacyAbstractBlockPropertyFix
    protected <T> Dynamic<T> fixProperties(final String blockId, final Dynamic<T> properties) {
        return properties.renameAndFixField(this.oldPropertyName, this.newPropertyName, dynamic -> {
            return dynamic.createString((String) this.valueFixer.apply(dynamic.asString(LocalTime.ROOT_LOCALE)));
        });
    }
}
