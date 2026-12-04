package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RemoveBlockEntityTagFix.class */
public class RemoveBlockEntityTagFix extends DataFix {
    private final Set<String> blockEntityIdsToDrop;
    private final boolean useLegacyDataStructure;

    public RemoveBlockEntityTagFix(final Schema outputSchema, final Set<String> blockEntityIdsToDrop) {
        this(outputSchema, false, blockEntityIdsToDrop);
    }

    public RemoveBlockEntityTagFix(final Schema outputSchema, final boolean useLegacyDataStructure, final Set<String> blockEntityIdsToDrop) {
        super(outputSchema, true);
        this.blockEntityIdsToDrop = blockEntityIdsToDrop;
        this.useLegacyDataStructure = useLegacyDataStructure;
    }

    public TypeRewriteRule makeRule() {
        OpticFinder<String> blockEntityIdF = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        if (this.useLegacyDataStructure) {
            return TypeRewriteRule.seq(createItemBlockEntityRemover(blockEntityIdF, "tag", "BlockEntityTag"), new TypeRewriteRule[]{createFallingBlockBlockEntityRemover(blockEntityIdF), createStructureBlockEntityRemover(blockEntityIdF), createUncheckedConverterHack()});
        }
        return TypeRewriteRule.seq(createItemBlockEntityRemover(blockEntityIdF, ItemInstance.FIELD_COMPONENTS, "minecraft:block_entity_data"), new TypeRewriteRule[]{createFallingBlockBlockEntityRemover(blockEntityIdF), createStructureBlockEntityRemover(blockEntityIdF), createChunkBlockEntityRemover(blockEntityIdF), createUncheckedConverterHack()});
    }

    private TypeRewriteRule createItemBlockEntityRemover(final OpticFinder<String> blockEntityIdF, final String itemTagOrComponentKey, final String itemBlockEntityDataKey) {
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<?> itemTagF = itemStackType.findField(itemTagOrComponentKey);
        OpticFinder<?> itemBlockEntityF = itemTagF.type().findField(itemBlockEntityDataKey);
        return fixTypeEverywhereTyped("ItemRemoveBlockEntityTagFix" + getOutputSchema().getVersionKey(), itemStackType, input -> {
            return input.updateTyped(itemTagF, tag -> {
                return removeBlockEntity(tag, itemBlockEntityF, blockEntityIdF, itemBlockEntityDataKey);
            });
        });
    }

    private TypeRewriteRule createFallingBlockBlockEntityRemover(final OpticFinder<String> blockEntityIdF) {
        Type<?> entityType = getInputSchema().getType(References.ENTITY);
        OpticFinder<?> fallingBlockF = DSL.namedChoice("minecraft:falling_block", getInputSchema().getChoiceType(References.ENTITY, "minecraft:falling_block"));
        OpticFinder<?> fallingBlockEntityTagF = fallingBlockF.type().findField("TileEntityData");
        return fixTypeEverywhereTyped("FallingBlockEntityRemoveBlockEntityTagFix" + getOutputSchema().getVersionKey(), entityType, input -> {
            return input.updateTyped(fallingBlockF, tag -> {
                return removeBlockEntity(tag, fallingBlockEntityTagF, blockEntityIdF, "TileEntityData");
            });
        });
    }

    private TypeRewriteRule createStructureBlockEntityRemover(final OpticFinder<String> blockEntityIdF) {
        Type<?> structureType = getInputSchema().getType(References.STRUCTURE);
        OpticFinder<?> blocksF = structureType.findField(StructureTemplate.BLOCKS_TAG);
        OpticFinder<?> blockTypeF = DSL.typeFinder(blocksF.type().getElement());
        OpticFinder<?> blockNbtF = blockTypeF.type().findField("nbt");
        return fixTypeEverywhereTyped("StructureRemoveBlockEntityTagFix" + getOutputSchema().getVersionKey(), structureType, input -> {
            return input.updateTyped(blocksF, tag -> {
                return tag.updateTyped(blockTypeF, blockTag -> {
                    return removeBlockEntity(blockTag, blockNbtF, blockEntityIdF, "nbt");
                });
            });
        });
    }

    private TypeRewriteRule createChunkBlockEntityRemover(final OpticFinder<String> blockEntityIdF) {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        OpticFinder<? extends List<?>> blockEntitiesF = chunkType.findField("block_entities");
        Type<?> blockEntityElementsType = blockEntitiesF.type().getElement();
        OpticFinder<?> blockEntityTypeFinder = getInputSchema().getType(References.BLOCK_ENTITY).finder();
        Type<?> chunkTypeOut = getOutputSchema().getType(References.CHUNK);
        Type<List<?>> blockEntitiesTypeOut = chunkType.findField("block_entities").type();
        return fixTypeEverywhereTyped("BlockEntityChunkRemover" + getOutputSchema().getVersionKey(), chunkType, chunkTypeOut, input -> {
            return input.update(blockEntitiesF, blockEntitiesTypeOut, listTag -> {
                ArrayList<Object> keptBlockEntities = new ArrayList<>();
                for (Object untypedBlockEntity : listTag) {
                    Typed<?> typedBlockEntity = ExtraDataFixUtils.cast(blockEntityElementsType, untypedBlockEntity, input.getOps());
                    Typed<?> typedBlockEntityUnwrapped = typedBlockEntity.getOrCreateTyped(blockEntityTypeFinder);
                    String blockEntityId = (String) typedBlockEntityUnwrapped.getOptional(blockEntityIdF).orElse(LocalTime.ROOT_LOCALE);
                    if (!this.blockEntityIdsToDrop.contains(blockEntityId)) {
                        keptBlockEntities.add(untypedBlockEntity);
                    }
                }
                return List.copyOf(keptBlockEntities);
            });
        });
    }

    private TypeRewriteRule createUncheckedConverterHack() {
        return convertUnchecked("ItemRemoveBlockEntityTagFix - update block entity type" + getOutputSchema().getVersionKey(), getInputSchema().getType(References.BLOCK_ENTITY), getOutputSchema().getType(References.BLOCK_ENTITY));
    }

    private Typed<?> removeBlockEntity(final Typed<?> tag, final OpticFinder<?> blockEntityF, final OpticFinder<String> blockEntityIdF, final String blockEntityFieldName) {
        Optional<? extends Typed<?>> maybeBlockEntity = tag.getOptionalTyped(blockEntityF);
        if (maybeBlockEntity.isEmpty()) {
            return tag;
        }
        String blockEntityId = (String) ((Typed) maybeBlockEntity.get()).getOptional(blockEntityIdF).orElse(LocalTime.ROOT_LOCALE);
        if (!this.blockEntityIdsToDrop.contains(blockEntityId)) {
            return tag;
        }
        return ExtraDataFixUtils.writeAndReadTypedOrThrow(tag, tag.getType(), tagData -> {
            return tagData.remove(blockEntityFieldName);
        });
    }
}
