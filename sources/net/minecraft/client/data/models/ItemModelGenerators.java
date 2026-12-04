package net.minecraft.client.data.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.color.item.Dye;
import net.minecraft.client.color.item.Firework;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.Potion;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.BundleSelectedItemSpecialRenderer;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.conditional.Broken;
import net.minecraft.client.renderer.item.properties.conditional.BundleHasSelectedItem;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.conditional.FishingRodCast;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngle;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngleState;
import net.minecraft.client.renderer.item.properties.numeric.CrossbowPull;
import net.minecraft.client.renderer.item.properties.numeric.Time;
import net.minecraft.client.renderer.item.properties.numeric.UseCycle;
import net.minecraft.client.renderer.item.properties.numeric.UseDuration;
import net.minecraft.client.renderer.item.properties.select.Charge;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.client.renderer.item.properties.select.TrimMaterialProperty;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.special.TridentSpecialRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimMaterials;

/* loaded from: client (1).jar:net/minecraft/client/data/models/ItemModelGenerators.class */
public class ItemModelGenerators {
    private static final ItemTintSource BLANK_LAYER = ItemModelUtils.constantTint(-1);
    public static final Identifier TRIM_PREFIX_HELMET = prefixForSlotTrim("helmet");
    public static final Identifier TRIM_PREFIX_CHESTPLATE = prefixForSlotTrim("chestplate");
    public static final Identifier TRIM_PREFIX_LEGGINGS = prefixForSlotTrim("leggings");
    public static final Identifier TRIM_PREFIX_BOOTS = prefixForSlotTrim("boots");
    public static final List<TrimMaterialData> TRIM_MATERIAL_MODELS = List.of((Object[]) new TrimMaterialData[]{new TrimMaterialData(TrimMaterials.Palette.QUARTZ, TrimMaterials.QUARTZ), new TrimMaterialData(TrimMaterials.Palette.IRON, TrimMaterials.IRON), new TrimMaterialData(TrimMaterials.Palette.NETHERITE, TrimMaterials.NETHERITE), new TrimMaterialData(TrimMaterials.Palette.REDSTONE, TrimMaterials.REDSTONE), new TrimMaterialData(TrimMaterials.Palette.COPPER, TrimMaterials.COPPER), new TrimMaterialData(TrimMaterials.Palette.GOLD, TrimMaterials.GOLD), new TrimMaterialData(TrimMaterials.Palette.EMERALD, TrimMaterials.EMERALD), new TrimMaterialData(TrimMaterials.Palette.DIAMOND, TrimMaterials.DIAMOND), new TrimMaterialData(TrimMaterials.Palette.LAPIS, TrimMaterials.LAPIS), new TrimMaterialData(TrimMaterials.Palette.AMETHYST, TrimMaterials.AMETHYST), new TrimMaterialData(TrimMaterials.Palette.RESIN, TrimMaterials.RESIN)});
    private final ItemModelOutput itemModelOutput;
    private final BiConsumer<Identifier, ModelInstance> modelOutput;

    private static Identifier prefixForSlotTrim(final String slotName) {
        return Identifier.withDefaultNamespace("trims/items/" + slotName + "_trim");
    }

    /* loaded from: client (1).jar:net/minecraft/client/data/models/ItemModelGenerators$TrimMaterialData.class */
    public static final class TrimMaterialData extends Record {
        private final TrimMaterials.Palette palette;
        private final ResourceKey<TrimMaterial> materialKey;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.data.models.ItemModelGenerators.TrimMaterialData.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.data.models.ItemModelGenerators.TrimMaterialData.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.data.models.ItemModelGenerators.TrimMaterialData.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.data.models.ItemModelGenerators.TrimMaterialData.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.data.models.ItemModelGenerators.TrimMaterialData.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.data.models.ItemModelGenerators.TrimMaterialData.equals(java.lang.Object):boolean");
        }

        public TrimMaterialData(TrimMaterials.Palette palette, ResourceKey<TrimMaterial> materialKey) {
            this.palette = palette;
            this.materialKey = materialKey;
        }

        public TrimMaterials.Palette palette() {
            return this.palette;
        }

        public ResourceKey<TrimMaterial> materialKey() {
            return this.materialKey;
        }
    }

    public ItemModelGenerators(final ItemModelOutput itemModelOutput, final BiConsumer<Identifier, ModelInstance> modelOutput) {
        this.itemModelOutput = itemModelOutput;
        this.modelOutput = modelOutput;
    }

    private void declareCustomModelItem(final Item item) {
        this.itemModelOutput.accept(item, ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item)));
    }

    private Identifier createFlatItemModel(final Item item, final ModelTemplate template) {
        return template.create(ModelLocationUtils.getModelLocation(item), TextureMapping.layer0(item), this.modelOutput);
    }

    private void generateFlatItem(final Item item, final ModelTemplate template) {
        this.itemModelOutput.accept(item, ItemModelUtils.plainModel(createFlatItemModel(item, template)));
    }

    private Identifier createFlatItemModel(final Item item, final String suffix, final ModelTemplate template) {
        return template.create(ModelLocationUtils.getModelLocation(item, suffix), TextureMapping.layer0(TextureMapping.getItemTexture(item, suffix)), this.modelOutput);
    }

    private Identifier createFlatItemModel(final Item item, final Item textureDonor, final ModelTemplate template) {
        return template.create(ModelLocationUtils.getModelLocation(item), TextureMapping.layer0(textureDonor), this.modelOutput);
    }

    private void generateFlatItem(final Item item, final Item textureDonor, final ModelTemplate template) {
        this.itemModelOutput.accept(item, ItemModelUtils.plainModel(createFlatItemModel(item, textureDonor, template)));
    }

    private void generateFlatItem(final Item item, final Identifier textureId, final ModelTemplate template) {
        Identifier model = template.create(ModelLocationUtils.getModelLocation(item), TextureMapping.layer0(new Material(textureId)), this.modelOutput);
        this.itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
    }

    private void generateItemWithTintedOverlay(final Item item, final ItemTintSource overlayTint) {
        generateItemWithTintedOverlay(item, "_overlay", overlayTint);
    }

    private void generateItemWithTintedOverlay(final Item item, final String overlaySuffix, final ItemTintSource overlayTint) {
        Identifier model = generateLayeredItem(item, TextureMapping.getItemTexture(item), TextureMapping.getItemTexture(item, overlaySuffix));
        this.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, BLANK_LAYER, overlayTint));
    }

    private void generateItemWithTintedBaseLayer(final Item item, final int defaultColor) {
        Material tintedLayer = TextureMapping.getItemTexture(item);
        Material untintedLayer = TextureMapping.getItemTexture(item, "_overlay");
        Identifier model = ModelLocationUtils.getModelLocation(item);
        ModelTemplates.TWO_LAYERED_ITEM.create(model, TextureMapping.layered(tintedLayer, untintedLayer), this.modelOutput);
        this.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, new Dye(defaultColor)));
    }

    private List<RangeSelectItemModel.Entry> createCompassModels(final Item compass) {
        List<RangeSelectItemModel.Entry> overrides = new ArrayList<>();
        ItemModel.Unbaked base = ItemModelUtils.plainModel(createFlatItemModel(compass, "_16", ModelTemplates.FLAT_ITEM));
        overrides.add(ItemModelUtils.override(base, 0.0f));
        for (int i = 1; i < 32; i++) {
            int textureIndex = Mth.positiveModulo(i - 16, 32);
            ItemModel.Unbaked overrideModel = ItemModelUtils.plainModel(createFlatItemModel(compass, String.format(Locale.ROOT, "_%02d", Integer.valueOf(textureIndex)), ModelTemplates.FLAT_ITEM));
            overrides.add(ItemModelUtils.override(overrideModel, i - 0.5f));
        }
        overrides.add(ItemModelUtils.override(base, 31.5f));
        return overrides;
    }

    private void generateStandardCompassItem(final Item compass) {
        List<RangeSelectItemModel.Entry> overrides = createCompassModels(compass);
        this.itemModelOutput.accept(compass, ItemModelUtils.conditional(ItemModelUtils.hasComponent(DataComponents.LODESTONE_TRACKER), ItemModelUtils.rangeSelect(new CompassAngle(true, CompassAngleState.CompassTarget.LODESTONE), 32.0f, overrides), ItemModelUtils.rangeSelect(new CompassAngle(true, CompassAngleState.CompassTarget.SPAWN), 32.0f, overrides)));
    }

    private void generateRecoveryCompassItem(final Item compass) {
        this.itemModelOutput.accept(compass, ItemModelUtils.rangeSelect(new CompassAngle(true, CompassAngleState.CompassTarget.RECOVERY), 32.0f, createCompassModels(compass)));
    }

    private void generateClockItem(final Item clock) {
        List<RangeSelectItemModel.Entry> overrides = new ArrayList<>();
        ItemModel.Unbaked base = ItemModelUtils.plainModel(createFlatItemModel(clock, "_00", ModelTemplates.FLAT_ITEM));
        overrides.add(ItemModelUtils.override(base, 0.0f));
        for (int i = 1; i < 64; i++) {
            ItemModel.Unbaked overrideModel = ItemModelUtils.plainModel(createFlatItemModel(clock, String.format(Locale.ROOT, "_%02d", Integer.valueOf(i)), ModelTemplates.FLAT_ITEM));
            overrides.add(ItemModelUtils.override(overrideModel, i - 0.5f));
        }
        overrides.add(ItemModelUtils.override(base, 63.5f));
        this.itemModelOutput.accept(clock, ItemModelUtils.inOverworld(ItemModelUtils.rangeSelect(new Time(true, Time.TimeSource.DAYTIME), 64.0f, overrides), ItemModelUtils.rangeSelect(new Time(true, Time.TimeSource.RANDOM), 64.0f, overrides)));
    }

    private Identifier generateLayeredItem(final Item target, final Material layer0, final Material layer1) {
        return ModelTemplates.TWO_LAYERED_ITEM.create(target, TextureMapping.layered(layer0, layer1), this.modelOutput);
    }

    private Identifier generateLayeredItem(final Identifier target, final Material layer0, final Material layer1) {
        return ModelTemplates.TWO_LAYERED_ITEM.create(target, TextureMapping.layered(layer0, layer1), this.modelOutput);
    }

    private void generateLayeredItem(final Identifier target, final Material layer0, final Material layer1, final Material layer2) {
        ModelTemplates.THREE_LAYERED_ITEM.create(target, TextureMapping.layered(layer0, layer1, layer2), this.modelOutput);
    }

    private void generateTrimmableArmorSet(final Item helmet, final Item chestplate, final Item leggings, final Item boots, final boolean hasDyedLayer, final Map<TrimMaterials.Palette, TrimMaterials.Palette> trimPaletteReplacements) {
        generateTrimmableItem(helmet, TRIM_PREFIX_HELMET, hasDyedLayer, trimPaletteReplacements);
        generateTrimmableItem(chestplate, TRIM_PREFIX_CHESTPLATE, hasDyedLayer, trimPaletteReplacements);
        generateTrimmableItem(leggings, TRIM_PREFIX_LEGGINGS, hasDyedLayer, trimPaletteReplacements);
        generateTrimmableItem(boots, TRIM_PREFIX_BOOTS, hasDyedLayer, trimPaletteReplacements);
    }

    private void generateTrimmableItem(final Item armor, final Identifier slotTrimPrefix, final boolean hasDyedLayer, final Map<TrimMaterials.Palette, TrimMaterials.Palette> trimPaletteReplacements) {
        ItemModel.Unbaked untrimmedModel;
        ItemModel.Unbaked plainModel;
        Identifier modelLocation = ModelLocationUtils.getModelLocation(armor);
        Material itemTexture = TextureMapping.getItemTexture(armor);
        Material overlayTexture = TextureMapping.getItemTexture(armor, "_overlay");
        List<SelectItemModel.SwitchCase<ResourceKey<TrimMaterial>>> cases = new ArrayList<>(TRIM_MATERIAL_MODELS.size());
        for (TrimMaterialData material : TRIM_MATERIAL_MODELS) {
            Identifier trimModelLocation = modelLocation.withSuffix("_" + material.palette().suffix() + "_trim");
            TrimMaterials.Palette palette = trimPaletteReplacements.getOrDefault(material.palette(), material.palette());
            Material trimOverlayTexture = new Material(slotTrimPrefix.withSuffix("_" + palette.suffix()));
            if (hasDyedLayer) {
                generateLayeredItem(trimModelLocation, itemTexture, overlayTexture, trimOverlayTexture);
                plainModel = ItemModelUtils.tintedModel(trimModelLocation, new Dye(DyedItemColor.LEATHER_COLOR));
            } else {
                generateLayeredItem(trimModelLocation, itemTexture, trimOverlayTexture);
                plainModel = ItemModelUtils.plainModel(trimModelLocation);
            }
            ItemModel.Unbaked trimModel = plainModel;
            cases.add(ItemModelUtils.when(material.materialKey, trimModel));
        }
        if (hasDyedLayer) {
            ModelTemplates.TWO_LAYERED_ITEM.create(modelLocation, TextureMapping.layered(itemTexture, overlayTexture), this.modelOutput);
            untrimmedModel = ItemModelUtils.tintedModel(modelLocation, new Dye(DyedItemColor.LEATHER_COLOR));
        } else {
            ModelTemplates.FLAT_ITEM.create(modelLocation, TextureMapping.layer0(itemTexture), this.modelOutput);
            untrimmedModel = ItemModelUtils.plainModel(modelLocation);
        }
        this.itemModelOutput.accept(armor, ItemModelUtils.select(new TrimMaterialProperty(), untrimmedModel, cases));
    }

    private void generateBundleModels(final Item bundle) {
        ItemModel.Unbaked closedModel = ItemModelUtils.plainModel(createFlatItemModel(bundle, ModelTemplates.FLAT_ITEM));
        Identifier openBackCover = generateBundleCoverModel(bundle, ModelTemplates.BUNDLE_OPEN_BACK_INVENTORY, "_open_back");
        Identifier openFrontCover = generateBundleCoverModel(bundle, ModelTemplates.BUNDLE_OPEN_FRONT_INVENTORY, "_open_front");
        ItemModel.Unbaked openModel = ItemModelUtils.composite(ItemModelUtils.plainModel(openBackCover), new BundleSelectedItemSpecialRenderer.Unbaked(), ItemModelUtils.plainModel(openFrontCover));
        ItemModel.Unbaked inGuiModel = ItemModelUtils.conditional(new BundleHasSelectedItem(), openModel, closedModel);
        this.itemModelOutput.accept(bundle, ItemModelUtils.select(new DisplayContext(), closedModel, ItemModelUtils.when(ItemDisplayContext.GUI, inGuiModel)));
    }

    private Identifier generateBundleCoverModel(final Item item, final ModelTemplate template, final String suffix) {
        Material texture = TextureMapping.getItemTexture(item, suffix);
        return template.create(item, TextureMapping.layer0(texture), this.modelOutput);
    }

    private void generateBow(final Item item) {
        ItemModel.Unbaked bowModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item));
        ItemModel.Unbaked pulling0 = ItemModelUtils.plainModel(createFlatItemModel(item, "_pulling_0", ModelTemplates.BOW));
        ItemModel.Unbaked pulling1 = ItemModelUtils.plainModel(createFlatItemModel(item, "_pulling_1", ModelTemplates.BOW));
        ItemModel.Unbaked pulling2 = ItemModelUtils.plainModel(createFlatItemModel(item, "_pulling_2", ModelTemplates.BOW));
        this.itemModelOutput.accept(item, ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), ItemModelUtils.rangeSelect(new UseDuration(false), 0.05f, pulling0, ItemModelUtils.override(pulling1, 0.65f), ItemModelUtils.override(pulling2, 0.9f)), bowModel));
    }

    private void generateCrossbow(final Item item) {
        ItemModel.Unbaked crossbowModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item));
        ItemModel.Unbaked pulling0 = ItemModelUtils.plainModel(createFlatItemModel(item, "_pulling_0", ModelTemplates.CROSSBOW));
        ItemModel.Unbaked pulling1 = ItemModelUtils.plainModel(createFlatItemModel(item, "_pulling_1", ModelTemplates.CROSSBOW));
        ItemModel.Unbaked pulling2 = ItemModelUtils.plainModel(createFlatItemModel(item, "_pulling_2", ModelTemplates.CROSSBOW));
        ItemModel.Unbaked loadedArrow = ItemModelUtils.plainModel(createFlatItemModel(item, "_arrow", ModelTemplates.CROSSBOW));
        ItemModel.Unbaked loadedFirework = ItemModelUtils.plainModel(createFlatItemModel(item, "_firework", ModelTemplates.CROSSBOW));
        this.itemModelOutput.accept(item, ItemModelUtils.select(new Charge(), ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), ItemModelUtils.rangeSelect(new CrossbowPull(), pulling0, ItemModelUtils.override(pulling1, 0.58f), ItemModelUtils.override(pulling2, 1.0f)), crossbowModel), ItemModelUtils.when(CrossbowItem.ChargeType.ARROW, loadedArrow), ItemModelUtils.when(CrossbowItem.ChargeType.ROCKET, loadedFirework)));
    }

    private void generateBooleanDispatch(final Item item, final ConditionalItemModelProperty property, final ItemModel.Unbaked modelOnTrue, final ItemModel.Unbaked modelOnFalse) {
        this.itemModelOutput.accept(item, ItemModelUtils.conditional(property, modelOnTrue, modelOnFalse));
    }

    private void generateElytra(final Item item) {
        ItemModel.Unbaked normalElytra = ItemModelUtils.plainModel(createFlatItemModel(item, ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked brokenElytra = ItemModelUtils.plainModel(createFlatItemModel(item, "_broken", ModelTemplates.FLAT_ITEM));
        generateBooleanDispatch(item, new Broken(), brokenElytra, normalElytra);
    }

    private void generateBrush(final Item item) {
        ItemModel.Unbaked base = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item));
        ItemModel.Unbaked brushing0 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_brushing_0"));
        ItemModel.Unbaked brushing1 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_brushing_1"));
        ItemModel.Unbaked brushing2 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_brushing_2"));
        this.itemModelOutput.accept(item, ItemModelUtils.rangeSelect(new UseCycle(10.0f), 0.1f, base, ItemModelUtils.override(brushing0, 0.25f), ItemModelUtils.override(brushing1, 0.5f), ItemModelUtils.override(brushing2, 0.75f)));
    }

    private void generateFishingRod(final Item item) {
        ItemModel.Unbaked normal = ItemModelUtils.plainModel(createFlatItemModel(item, ModelTemplates.FLAT_HANDHELD_ROD_ITEM));
        ItemModel.Unbaked cast = ItemModelUtils.plainModel(createFlatItemModel(item, "_cast", ModelTemplates.FLAT_HANDHELD_ROD_ITEM));
        generateBooleanDispatch(item, new FishingRodCast(), cast, normal);
    }

    private void generateGoatHorn(final Item item) {
        ItemModel.Unbaked normal = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item));
        ItemModel.Unbaked tooting = ItemModelUtils.plainModel(ModelLocationUtils.decorateItemModelLocation("tooting_goat_horn"));
        generateBooleanDispatch(item, ItemModelUtils.isUsingItem(), tooting, normal);
    }

    private void generateShield(final Item item) {
        ItemModel.Unbaked normal = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(item), new ShieldSpecialRenderer.Unbaked());
        ItemModel.Unbaked blocking = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(item, "_blocking"), new ShieldSpecialRenderer.Unbaked());
        this.itemModelOutput.accept(item, ItemModelUtils.conditional(ShieldSpecialRenderer.DEFAULT_TRANSFORMATION, ItemModelUtils.isUsingItem(), blocking, normal));
    }

    private static ItemModel.Unbaked createFlatModelDispatch(final ItemModel.Unbaked flatModel, final ItemModel.Unbaked inHandModel) {
        return ItemModelUtils.select(new DisplayContext(), inHandModel, ItemModelUtils.when(List.of(ItemDisplayContext.GUI, ItemDisplayContext.GROUND, ItemDisplayContext.FIXED, ItemDisplayContext.ON_SHELF), flatModel));
    }

    private void generateSpyglass(final Item item) {
        ItemModel.Unbaked flatModel = ItemModelUtils.plainModel(createFlatItemModel(item, ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked inHandModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_in_hand"));
        this.itemModelOutput.accept(item, createFlatModelDispatch(flatModel, inHandModel));
    }

    private void generateTrident(final Item item) {
        ItemModel.Unbaked flatModel = ItemModelUtils.plainModel(createFlatItemModel(item, ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked inHandNormalModel = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(item, "_in_hand"), new TridentSpecialRenderer.Unbaked());
        ItemModel.Unbaked inHandThrowingModel = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(item, "_throwing"), new TridentSpecialRenderer.Unbaked());
        ItemModel.Unbaked inHandModel = ItemModelUtils.conditional(TridentSpecialRenderer.DEFAULT_TRANSFORMATION, ItemModelUtils.isUsingItem(), inHandThrowingModel, inHandNormalModel);
        this.itemModelOutput.accept(item, createFlatModelDispatch(flatModel, inHandModel));
    }

    private void generateSpear(final Item item) {
        ItemModel.Unbaked flatModel = ItemModelUtils.plainModel(createFlatItemModel(item, ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked inHandModel = ItemModelUtils.plainModel(ModelTemplates.SPEAR_IN_HAND.create(item, TextureMapping.layer0(TextureMapping.getItemTexture(item, "_in_hand")), this.modelOutput));
        this.itemModelOutput.accept(item, createFlatModelDispatch(flatModel, inHandModel), new ClientItem.Properties(true, false, 1.95f));
    }

    private void addPotionTint(final Item item, final Identifier model) {
        this.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, new Potion()));
    }

    private void generatePotion(final Item item) {
        Identifier model = generateLayeredItem(item, new Material(Identifier.withDefaultNamespace("item/potion_overlay")), TextureMapping.getItemTexture(item));
        addPotionTint(item, model);
    }

    private void generateTippedArrow(final Item item) {
        Identifier model = generateLayeredItem(item, TextureMapping.getItemTexture(item, "_head"), TextureMapping.getItemTexture(item, "_base"));
        addPotionTint(item, model);
    }

    private void generateDyedItem(final Item item, final int defaultColor) {
        Identifier model = createFlatItemModel(item, ModelTemplates.FLAT_ITEM);
        this.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, new Dye(defaultColor)));
    }

    private void generateTwoLayerDyedItem(final Item item) {
        Material baseLayer = TextureMapping.getItemTexture(item);
        Material tintedLayer = TextureMapping.getItemTexture(item, "_overlay");
        Identifier plainModel = ModelTemplates.FLAT_ITEM.create(item, TextureMapping.layer0(baseLayer), this.modelOutput);
        Identifier dyedModel = ModelLocationUtils.getModelLocation(item, "_dyed");
        ModelTemplates.TWO_LAYERED_ITEM.create(dyedModel, TextureMapping.layered(baseLayer, tintedLayer), this.modelOutput);
        this.itemModelOutput.accept(item, ItemModelUtils.conditional(ItemModelUtils.hasComponent(DataComponents.DYED_COLOR), ItemModelUtils.tintedModel(dyedModel, BLANK_LAYER, new Dye(0)), ItemModelUtils.plainModel(plainModel)));
    }

    public void run() {
        generateFlatItem(Items.ACACIA_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CHERRY_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ACACIA_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CHERRY_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.AMETHYST_SHARD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.APPLE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ARMADILLO_SCUTE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ARMOR_STAND, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ARROW, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BAKED_POTATO, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BAMBOO, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.BEEF, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BEETROOT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BEETROOT_SOUP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BIRCH_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BIRCH_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BLAZE_POWDER, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BLAZE_ROD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.BONE_MEAL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BORDURE_INDENTED_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BOOK, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BOWL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BREAD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BRICK, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BREEZE_ROD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CARROT_ON_A_STICK, ModelTemplates.FLAT_HANDHELD_ROD_ITEM);
        generateFlatItem(Items.WARPED_FUNGUS_ON_A_STICK, ModelTemplates.FLAT_HANDHELD_ROD_ITEM);
        generateFlatItem(Items.CHARCOAL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CHEST_MINECART, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CHICKEN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CHORUS_FRUIT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CLAY_BALL, ModelTemplates.FLAT_ITEM);
        generateClockItem(Items.CLOCK);
        generateFlatItem(Items.COAL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COD_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COMMAND_BLOCK_MINECART, ModelTemplates.FLAT_ITEM);
        generateStandardCompassItem(Items.COMPASS);
        generateRecoveryCompassItem(Items.RECOVERY_COMPASS);
        generateFlatItem(Items.COOKED_BEEF, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COOKED_CHICKEN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COOKED_COD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COOKED_MUTTON, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COOKED_PORKCHOP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COOKED_RABBIT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COOKED_SALMON, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COOKIE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RAW_COPPER, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COPPER_NUGGET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COPPER_INGOT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COPPER_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.COPPER_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.COPPER_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.COPPER_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.COPPER_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.COPPER_HORSE_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COPPER_NAUTILUS_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CREEPER_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DARK_OAK_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DARK_OAK_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DIAMOND, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DIAMOND_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.DIAMOND_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.DIAMOND_HORSE_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DIAMOND_NAUTILUS_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DIAMOND_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.DIAMOND_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.DIAMOND_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.DRAGON_BREATH, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DRIED_KELP, ModelTemplates.FLAT_ITEM);
        Items.DYE.forEach(item -> {
            generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        });
        generateFlatItem(Items.EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BLUE_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BROWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.EMERALD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ENCHANTED_BOOK, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ENDER_EYE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ENDER_PEARL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.END_CRYSTAL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.EXPERIENCE_BOTTLE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FERMENTED_SPIDER_EYE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FIELD_MASONED_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FIREWORK_ROCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FIRE_CHARGE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FLINT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FLINT_AND_STEEL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FLOW_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FLOWER_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FURNACE_MINECART, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GHAST_TEAR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GLASS_BOTTLE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GLISTERING_MELON_SLICE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GLOBE_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GLOW_BERRIES, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GLOWSTONE_DUST, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GLOW_INK_SAC, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GLOW_ITEM_FRAME, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RAW_GOLD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GOLDEN_APPLE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GOLDEN_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.GOLDEN_CARROT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GOLDEN_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.GOLDEN_HORSE_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GOLDEN_NAUTILUS_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GOLDEN_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.GOLDEN_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.GOLDEN_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.GOLD_INGOT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GOLD_NUGGET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GUNPOWDER, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GUSTER_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HEART_OF_THE_SEA, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HONEYCOMB, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HONEY_BOTTLE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HOPPER_MINECART, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.INK_SAC, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RAW_IRON, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.IRON_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.IRON_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.IRON_HORSE_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.IRON_NAUTILUS_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.IRON_INGOT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.IRON_NUGGET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.IRON_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.IRON_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.IRON_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.ITEM_FRAME, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.JUNGLE_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.JUNGLE_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.KNOWLEDGE_BOOK, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.LAPIS_LAZULI, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.LAVA_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.LEATHER, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MAGMA_CREAM, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MANGROVE_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MANGROVE_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BAMBOO_RAFT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BAMBOO_CHEST_RAFT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MELON_SLICE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MILK_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MINECART, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MOJANG_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MUSHROOM_STEW, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DISC_FRAGMENT_5, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MUSIC_DISC_11, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_13, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_BLOCKS, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_BOUNCE, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_CAT, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_CHIRP, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_CREATOR, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_CREATOR_MUSIC_BOX, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_FAR, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_FLURRY, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_LAVA_CHICKEN, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_MALL, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_MELLOHI, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_PIGSTEP, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_PRECIPICE, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_STAL, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_STRAD, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_WAIT, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_WARD, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_OTHERSIDE, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_RELIC, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_5, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUSIC_DISC_TEARS, ModelTemplates.MUSIC_DISC);
        generateFlatItem(Items.MUTTON, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NAME_TAG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NAUTILUS_SHELL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NETHERITE_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.NETHERITE_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.NETHERITE_INGOT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NETHERITE_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.NETHERITE_SCRAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NETHERITE_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.NETHERITE_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.NETHERITE_NAUTILUS_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NETHERITE_HORSE_ARMOR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NETHER_BRICK, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RESIN_BRICK, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NETHER_STAR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.OAK_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.OAK_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PAINTING, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PALE_OAK_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PALE_OAK_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PAPER, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PHANTOM_MEMBRANE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PIGLIN_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.POISONOUS_POTATO, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.POPLAR_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.POPLAR_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.POPPED_CHORUS_FRUIT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PORKCHOP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.POWDER_SNOW_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PRISMARINE_CRYSTALS, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PRISMARINE_SHARD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PUFFERFISH, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PUFFERFISH_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PUMPKIN_PIE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.QUARTZ, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RABBIT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RABBIT_FOOT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RABBIT_HIDE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RABBIT_STEW, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ROTTEN_FLESH, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SADDLE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SALMON, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SALMON_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TURTLE_SCUTE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SHEARS, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SHULKER_SHELL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SKULL_BANNER_PATTERN, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SLIME_BALL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SNOWBALL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ICE_BALL, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ECHO_SHARD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SPECTRAL_ARROW, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SPIDER_EYE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SPRUCE_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SPRUCE_CHEST_BOAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.STICK, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.STONE_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.STONE_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.STONE_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.STONE_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.STONE_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.SUGAR, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SUSPICIOUS_STEW, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TNT_MINECART, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TOTEM_OF_UNDYING, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TROPICAL_FISH, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TROPICAL_FISH_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.AXOLOTL_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TADPOLE_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SULFUR_CUBE_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WATER_BUCKET, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WHEAT, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WIND_CHARGE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MACE, ModelTemplates.FLAT_HANDHELD_MACE_ITEM);
        generateFlatItem(Items.WOODEN_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.WOODEN_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.WOODEN_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.WOODEN_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.WOODEN_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.WRITABLE_BOOK, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WRITTEN_BOOK, ModelTemplates.FLAT_ITEM);
        Items.CUSHION.forEach(name -> {
            generateFlatItem(name, ModelTemplates.FLAT_ITEM);
        });
        generateFlatItem(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WILD_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WARD_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RIB_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DEBUG_STICK, Items.STICK, ModelTemplates.FLAT_HANDHELD_ITEM);
        generateFlatItem(Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_APPLE, ModelTemplates.FLAT_ITEM);
        generateTrimmableItem(Items.TURTLE_HELMET, TRIM_PREFIX_HELMET, false, Map.of());
        generateTrimmableArmorSet(Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS, true, Map.of());
        generateTrimmableArmorSet(Items.COPPER_HELMET, Items.COPPER_CHESTPLATE, Items.COPPER_LEGGINGS, Items.COPPER_BOOTS, false, Map.of(TrimMaterials.Palette.COPPER, TrimMaterials.Palette.COPPER_DARKER));
        generateTrimmableArmorSet(Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS, false, Map.of());
        generateTrimmableArmorSet(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, false, Map.of(TrimMaterials.Palette.IRON, TrimMaterials.Palette.IRON_DARKER));
        generateTrimmableArmorSet(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, false, Map.of(TrimMaterials.Palette.DIAMOND, TrimMaterials.Palette.DIAMOND_DARKER));
        generateTrimmableArmorSet(Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS, false, Map.of(TrimMaterials.Palette.GOLD, TrimMaterials.Palette.GOLD_DARKER));
        generateTrimmableArmorSet(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, false, Map.of(TrimMaterials.Palette.NETHERITE, TrimMaterials.Palette.NETHERITE_DARKER));
        generateItemWithTintedBaseLayer(Items.LEATHER_HORSE_ARMOR, DyedItemColor.LEATHER_COLOR);
        generateFlatItem(Items.ANGLER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ARCHER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ARMS_UP_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BLADE_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BREWER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BURN_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DANGER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.EXPLORER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FLOW_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FRIEND_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GUSTER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HEART_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HEARTBREAK_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HOWL_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MINER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MOURNER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PLENTY_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PRIZE_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SCRAPE_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SHEAF_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SHELTER_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SKULL_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SNORT_POTTERY_SHERD, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TRIAL_KEY, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.OMINOUS_TRIAL_KEY, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.OMINOUS_BOTTLE, ModelTemplates.FLAT_ITEM);
        generateItemWithTintedOverlay(Items.FIREWORK_STAR, new Firework());
        generateFlatItem(Items.FILLED_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.OCEAN_MONUMENT_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WOODLAND_MANSION_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BURIED_TRIAL_CHAMBERS_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.JUNGLE_PYRAMID_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SWAMP_HUT_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DESERT_VILLAGE_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PLAINS_VILLAGE_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SAVANNA_VILLAGE_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SNOWY_VILLAGE_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TAIGA_VILLAGE_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BURIED_TREASURE_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BURIED_ANCIENT_CITY_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BURIED_MINESHAFT_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DESERT_PYRAMID_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ABANDONED_CAMP_MAP, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WARM_OCEAN_RUINS_MAP, ModelTemplates.FLAT_ITEM);
        generateBundleModels(Items.BUNDLE);
        Items.DYED_BUNDLE.forEach(this::generateBundleModels);
        generateSpyglass(Items.SPYGLASS);
        generateTrident(Items.TRIDENT);
        generateTwoLayerDyedItem(Items.WOLF_ARMOR);
        Items.HARNESS.forEach(item2 -> {
            generateFlatItem(item2, ModelTemplates.FLAT_ITEM);
        });
        generateBow(Items.BOW);
        generateCrossbow(Items.CROSSBOW);
        generateElytra(Items.ELYTRA);
        generateBrush(Items.BRUSH);
        generateFishingRod(Items.FISHING_ROD);
        generateGoatHorn(Items.GOAT_HORN);
        generateShield(Items.SHIELD);
        generateSpear(Items.WOODEN_SPEAR);
        generateSpear(Items.STONE_SPEAR);
        generateSpear(Items.COPPER_SPEAR);
        generateSpear(Items.GOLDEN_SPEAR);
        generateSpear(Items.IRON_SPEAR);
        generateSpear(Items.DIAMOND_SPEAR);
        generateSpear(Items.NETHERITE_SPEAR);
        generateTippedArrow(Items.TIPPED_ARROW);
        generatePotion(Items.POTION);
        generatePotion(Items.SPLASH_POTION);
        generatePotion(Items.LINGERING_POTION);
        generateFlatItem(Items.CHICKEN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COW_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PIG_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SHEEP_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CAMEL_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DONKEY_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HORSE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MULE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CAT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PARROT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WOLF_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ARMADILLO_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BAT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BEE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FOX_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GOAT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.LLAMA_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.OCELOT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PANDA_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.POLAR_BEAR_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RABBIT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.AXOLOTL_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COD_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DOLPHIN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FROG_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GLOW_SQUID_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.NAUTILUS_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PUFFERFISH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SALMON_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SQUID_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TADPOLE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TROPICAL_FISH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TURTLE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ALLAY_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MOOSHROOM_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SNIFFER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SULFUR_CUBE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.COPPER_GOLEM_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.IRON_GOLEM_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SNOW_GOLEM_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.TRADER_LLAMA_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.VILLAGER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WANDERING_TRADER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BOGGED_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CAMEL_HUSK_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.DROWNED_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.FROSTBITE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HUSK_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PARCHED_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SKELETON_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SKELETON_HORSE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.STRAY_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WITHER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WITHER_SKELETON_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ZOMBIE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ZOMBIE_HORSE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ZOMBIE_NAUTILUS_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ZOMBIE_VILLAGER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CAVE_SPIDER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SPIDER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BREEZE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CREAKING_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.CREEPER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ELDER_GUARDIAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GUARDIAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PHANTOM_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SILVERFISH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SLIME_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WARDEN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.WITCH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.EVOKER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PILLAGER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.RAVAGER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.VEX_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.VINDICATOR_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.BLAZE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.GHAST_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HAPPY_GHAST_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.HOGLIN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.MAGMA_CUBE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PIGLIN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.PIGLIN_BRUTE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.STRIDER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ZOGLIN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ZOMBIFIED_PIGLIN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ENDER_DRAGON_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ENDERMAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.ENDERMITE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        generateFlatItem(Items.SHULKER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        declareCustomModelItem(Items.AIR);
        declareCustomModelItem(Items.AMETHYST_CLUSTER);
        declareCustomModelItem(Items.SMALL_AMETHYST_BUD);
        declareCustomModelItem(Items.MEDIUM_AMETHYST_BUD);
        declareCustomModelItem(Items.LARGE_AMETHYST_BUD);
        declareCustomModelItem(Items.SMALL_DRIPLEAF);
        declareCustomModelItem(Items.BIG_DRIPLEAF);
        declareCustomModelItem(Items.HANGING_ROOTS);
        declareCustomModelItem(Items.ICICLE);
        declareCustomModelItem(Items.POINTED_DRIPSTONE);
        declareCustomModelItem(Items.SULFUR_SPIKE);
        declareCustomModelItem(Items.BONE);
        declareCustomModelItem(Items.COD);
        declareCustomModelItem(Items.FEATHER);
        declareCustomModelItem(Items.LEAD);
    }
}
