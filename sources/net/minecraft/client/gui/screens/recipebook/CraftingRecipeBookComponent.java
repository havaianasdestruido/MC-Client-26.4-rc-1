package net.minecraft.client.gui.screens.recipebook;

import java.util.List;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeBookCategories;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/CraftingRecipeBookComponent.class */
public class CraftingRecipeBookComponent extends RecipeBookComponent<AbstractCraftingMenu> {
    private static final WidgetSprites FILTER_BUTTON_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/filter_enabled"), Identifier.withDefaultNamespace("recipe_book/filter_disabled"), Identifier.withDefaultNamespace("recipe_book/filter_enabled_highlighted"), Identifier.withDefaultNamespace("recipe_book/filter_disabled_highlighted"));
    private static final Component ONLY_CRAFTABLES_TOOLTIP = Component.translatable("gui.recipebook.toggleRecipes.craftable");
    private static final List<RecipeBookComponent.TabInfo> TABS = List.of(new RecipeBookComponent.TabInfo(SearchRecipeBookCategory.CRAFTING), new RecipeBookComponent.TabInfo(Items.IRON_AXE, Items.GOLDEN_SWORD, RecipeBookCategories.CRAFTING_EQUIPMENT), new RecipeBookComponent.TabInfo(Items.BRICKS, RecipeBookCategories.CRAFTING_BUILDING_BLOCKS), new RecipeBookComponent.TabInfo(Items.LAVA_BUCKET, Items.APPLE, RecipeBookCategories.CRAFTING_MISC), new RecipeBookComponent.TabInfo(Items.REDSTONE, RecipeBookCategories.CRAFTING_REDSTONE));

    /*  JADX ERROR: Dependency scan failed at insn: 0x0025: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x0025: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent.canDisplay(net.minecraft.world.item.crafting.display.RecipeDisplay):boolean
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
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    private boolean canDisplay(net.minecraft.world.item.crafting.display.RecipeDisplay r4) {
        /*
            r3 = this;
            r0 = r3
            T extends net.minecraft.world.inventory.RecipeBookMenu r0 = r0.menu
            net.minecraft.world.inventory.AbstractCraftingMenu r0 = (net.minecraft.world.inventory.AbstractCraftingMenu) r0
            int r0 = r0.getGridWidth()
            r5 = r0
            r0 = r3
            T extends net.minecraft.world.inventory.RecipeBookMenu r0 = r0.menu
            net.minecraft.world.inventory.AbstractCraftingMenu r0 = (net.minecraft.world.inventory.AbstractCraftingMenu) r0
            int r0 = r0.getGridHeight()
            r6 = r0
            r0 = r4
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r7 = r0
            r0 = 0
            r8 = r0
            r0 = r7
            r1 = r8
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r1; r1 = r0; r0 = r2; 
            r3 = -1
            r4 = r3
            r5 = 0
            r3 = r5
            r5 = r7
            net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay r5 = (net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay) r5
            r9 = r5
            r5 = r5
            r6 = r9
            int r6 = r6.width()
            if (r5 < r6) goto L5d
            r5 = r6
            r6 = r9
            int r6 = r6.height()
            if (r5 < r6) goto L5d
            r5 = 1
            goto L81
            r5 = 0
            goto L81
            r6 = r7
            net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay r6 = (net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay) r6
            r10 = r6
            r6 = r5
            r7 = r6
            int r6 = r6 * r7
            r7 = r10
            java.util.List r7 = r7.ingredients()
            int r7 = r7.size()
            if (r6 < r7) goto L7c
            r6 = 1
            goto L81
            r6 = 0
            goto L81
            r7 = 0
            return r5
            r5 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent.canDisplay(net.minecraft.world.item.crafting.display.RecipeDisplay):boolean");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0024: INVOKE_CUSTOM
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
    /*  JADX ERROR: Dependency scan failed at insn: 0x002B: NEW_ARRAY r-5, r-5
        jadx.plugins.input.java.utils.JavaClassParseException: Unknown array type value: 0
        	at jadx.plugins.input.java.data.code.ArrayType.byValue(ArrayType.java:27)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsType(JavaInsnData.java:151)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:98)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0024: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent.fillGhostRecipe(net.minecraft.client.gui.screens.recipebook.GhostSlots, net.minecraft.world.item.crafting.display.RecipeDisplay, net.minecraft.util.context.ContextMap):void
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
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    /*  JADX ERROR: Failed to decode insn: 0x002B: NEW_ARRAY r1, r1, method: net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent.fillGhostRecipe(net.minecraft.client.gui.screens.recipebook.GhostSlots, net.minecraft.world.item.crafting.display.RecipeDisplay, net.minecraft.util.context.ContextMap):void
        jadx.plugins.input.java.utils.JavaClassParseException: Unknown array type value: 0
        	at jadx.plugins.input.java.data.code.ArrayType.byValue(ArrayType.java:27)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsType(JavaInsnData.java:151)
        	at jadx.core.dex.instructions.InsnDecoder.makeNewArray(InsnDecoder.java:516)
        	at jadx.core.dex.instructions.InsnDecoder.decode(InsnDecoder.java:469)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:53)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected void fillGhostRecipe(net.minecraft.client.gui.screens.recipebook.GhostSlots r10, net.minecraft.world.item.crafting.display.RecipeDisplay r11, net.minecraft.util.context.ContextMap r12) {
        /*
            r9 = this;
            r0 = r10
            r1 = r9
            T extends net.minecraft.world.inventory.RecipeBookMenu r1 = r1.menu
            net.minecraft.world.inventory.AbstractCraftingMenu r1 = (net.minecraft.world.inventory.AbstractCraftingMenu) r1
            net.minecraft.world.inventory.Slot r1 = r1.getResultSlot()
            r2 = r12
            r3 = r11
            net.minecraft.world.item.crafting.display.SlotDisplay r3 = r3.result()
            r0.setResult(r1, r2, r3)
            r0 = r11
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r13 = r0
            r0 = 0
            r14 = r0
            r0 = r13
            r1 = r14
            // decode failed: Can't encode constant CLASS as encoded value
            // decode failed: Unknown array type value: 0
            r2 = -1
            r3 = r10
            r4 = 0
            int r3 = r3 + r4
            r4 = r13
            net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay r4 = (net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay) r4
            r15 = r4
            r4 = r9
            T extends net.minecraft.world.inventory.RecipeBookMenu r4 = r4.menu
            net.minecraft.world.inventory.AbstractCraftingMenu r4 = (net.minecraft.world.inventory.AbstractCraftingMenu) r4
            java.util.List r4 = r4.getInputGridSlots()
            r16 = r4
            r4 = r9
            T extends net.minecraft.world.inventory.RecipeBookMenu r4 = r4.menu
            net.minecraft.world.inventory.AbstractCraftingMenu r4 = (net.minecraft.world.inventory.AbstractCraftingMenu) r4
            int r4 = r4.getGridWidth()
            r5 = r9
            T extends net.minecraft.world.inventory.RecipeBookMenu r5 = r5.menu
            net.minecraft.world.inventory.AbstractCraftingMenu r5 = (net.minecraft.world.inventory.AbstractCraftingMenu) r5
            int r5 = r5.getGridHeight()
            r6 = r15
            int r6 = r6.width()
            r7 = r15
            int r7 = r7.height()
            r8 = r15
            java.util.List r8 = r8.ingredients()
            r9 = r16
            r10 = r10
            r11 = r12
            void r9 = (v3, v4, v5, v6) -> { // net.minecraft.recipebook.PlaceRecipeHelper.Output.addItemToSlot(java.lang.Object, int, int, int):void
                lambda$fillGhostRecipe$0(r9, r10, r11, v3, v4, v5, v6);
            }
            net.minecraft.recipebook.PlaceRecipeHelper.placeRecipe(r4, r5, r6, r7, r8, r9)
            goto Le1
            r4 = r13
            net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay r4 = (net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay) r4
            r16 = r4
            r4 = r9
            T extends net.minecraft.world.inventory.RecipeBookMenu r4 = r4.menu
            net.minecraft.world.inventory.AbstractCraftingMenu r4 = (net.minecraft.world.inventory.AbstractCraftingMenu) r4
            java.util.List r4 = r4.getInputGridSlots()
            r17 = r4
            r4 = r16
            java.util.List r4 = r4.ingredients()
            int r4 = r4.size()
            r5 = r17
            int r5 = r5.size()
            int r4 = java.lang.Math.min(r4, r5)
            r18 = r4
            r4 = 0
            r19 = r4
            r4 = r19
            r5 = r18
            if (r4 >= r5) goto Lde
            r4 = r10
            r5 = r17
            r6 = r19
            java.lang.Object r5 = r5.get(r6)
            net.minecraft.world.inventory.Slot r5 = (net.minecraft.world.inventory.Slot) r5
            r6 = r12
            r7 = r16
            java.util.List r7 = r7.ingredients()
            r8 = r19
            java.lang.Object r7 = r7.get(r8)
            net.minecraft.world.item.crafting.display.SlotDisplay r7 = (net.minecraft.world.item.crafting.display.SlotDisplay) r7
            r4.setInput(r5, r6, r7)
            int r19 = r19 + 1
            goto Lb1
            goto Le1
            return
            r4 = 1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent.fillGhostRecipe(net.minecraft.client.gui.screens.recipebook.GhostSlots, net.minecraft.world.item.crafting.display.RecipeDisplay, net.minecraft.util.context.ContextMap):void");
    }

    public CraftingRecipeBookComponent(final AbstractCraftingMenu menu) {
        super(menu, TABS);
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected boolean isCraftingSlot(final Slot slot) {
        return ((AbstractCraftingMenu) this.menu).getResultSlot() == slot || ((AbstractCraftingMenu) this.menu).getInputGridSlots().contains(slot);
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected WidgetSprites getFilterButtonTextures() {
        return FILTER_BUTTON_SPRITES;
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected Component getRecipeFilterName() {
        return ONLY_CRAFTABLES_TOOLTIP;
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected void selectMatchingRecipes(final RecipeCollection collection, final StackedItemContents stackedContents) {
        collection.selectRecipes(stackedContents, this::canDisplay);
    }
}
