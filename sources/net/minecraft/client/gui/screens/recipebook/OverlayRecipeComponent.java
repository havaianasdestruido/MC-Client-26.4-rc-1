package net.minecraft.client.gui.screens.recipebook;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/OverlayRecipeComponent.class */
public class OverlayRecipeComponent extends AbstractContainerWidget {
    private static final int BORDER_PADDING = 4;
    private static final int MAX_ROW = 4;
    private static final int MAX_ROW_LARGE = 5;
    private static final float ITEM_RENDER_SCALE = 0.375f;
    public static final int BUTTON_SIZE = 25;
    private static final int CRAFTING_GRID_WIDTH = 3;
    private static final int CRAFTING_GRID_HEIGHT = 3;
    private final List<OverlayRecipeButton> recipeButtons;
    private RecipeCollection collection;
    private RecipeButton opener;
    private int columns;
    private final SlotSelectTime slotSelectTime;
    private final boolean isFurnaceMenu;
    private final RecipeBookComponent.RecipePlacer recipePlacer;
    private static final Identifier OVERLAY_RECIPE_SPRITE = Identifier.withDefaultNamespace("recipe_book/overlay_recipe");
    private static final WidgetSprites FURNACE_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/furnace_overlay"), Identifier.withDefaultNamespace("recipe_book/furnace_overlay_disabled"), Identifier.withDefaultNamespace("recipe_book/furnace_overlay_highlighted"), Identifier.withDefaultNamespace("recipe_book/furnace_overlay_disabled_highlighted"));
    private static final WidgetSprites CRAFTING_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/crafting_overlay"), Identifier.withDefaultNamespace("recipe_book/crafting_overlay_disabled"), Identifier.withDefaultNamespace("recipe_book/crafting_overlay_highlighted"), Identifier.withDefaultNamespace("recipe_book/crafting_overlay_disabled_highlighted"));

    /*  JADX ERROR: Dependency scan failed at insn: 0x0015: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x0015: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.calculateCraftingIngredientPositions(net.minecraft.world.item.crafting.display.RecipeDisplay, net.minecraft.util.context.ContextMap):java.util.List<net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$Pos>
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
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    private static java.util.List<net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.Pos> calculateCraftingIngredientPositions(net.minecraft.world.item.crafting.display.RecipeDisplay r8, net.minecraft.util.context.ContextMap r9) {
        /*
            java.util.ArrayList r0 = new java.util.ArrayList
            r1 = r0
            r1.<init>()
            r10 = r0
            r0 = r8
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r11 = r0
            r0 = 0
            r12 = r0
            r0 = r11
            r1 = r12
            // decode failed: Can't encode constant CLASS as encoded value
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            r1 = -1
            r2 = r8
            r3 = 0
            r11 = r3
            r3 = r11
            net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay r3 = (net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay) r3
            r13 = r3
            r3 = 3
            r4 = 3
            r5 = r13
            int r5 = r5.width()
            r6 = r13
            int r6 = r6.height()
            r7 = r13
            java.util.List r7 = r7.ingredients()
            r8 = r9
            r9 = r10
            java.util.List<net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$Pos> r8 = (v2, v3, v4, v5) -> { // net.minecraft.recipebook.PlaceRecipeHelper.Output.addItemToSlot(java.lang.Object, int, int, int):void
                lambda$calculateCraftingIngredientPositions$0(r8, r9, v2, v3, v4, v5);
            }
            net.minecraft.recipebook.PlaceRecipeHelper.placeRecipe(r3, r4, r5, r6, r7, r8)
            goto Lab
            r3 = r11
            net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay r3 = (net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay) r3
            r14 = r3
            r3 = r14
            java.util.List r3 = r3.ingredients()
            r15 = r3
            r3 = 0
            r16 = r3
            r3 = r16
            r4 = r15
            int r4 = r4.size()
            if (r3 >= r4) goto La8
            r3 = r15
            r4 = r16
            java.lang.Object r3 = r3.get(r4)
            net.minecraft.world.item.crafting.display.SlotDisplay r3 = (net.minecraft.world.item.crafting.display.SlotDisplay) r3
            r4 = r9
            java.util.List r3 = r3.resolveForStacks(r4)
            r17 = r3
            r3 = r17
            boolean r3 = r3.isEmpty()
            if (r3 != 0) goto La2
            r3 = r10
            r4 = r16
            r5 = 3
            int r4 = r4 % r5
            r5 = r16
            r6 = 3
            int r5 = r5 / r6
            r6 = r17
            net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$Pos r4 = createGridPos(r4, r5, r6)
            boolean r3 = r3.add(r4)
            int r16 = r16 + 1
            goto L64
            goto Lab
            r3 = r10
            return r3
            r3 = 1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.calculateCraftingIngredientPositions(net.minecraft.world.item.crafting.display.RecipeDisplay, net.minecraft.util.context.ContextMap):java.util.List");
    }

    public OverlayRecipeComponent(final SlotSelectTime slotSelectTime, final boolean isFurnaceMenu, final RecipeBookComponent.RecipePlacer recipePlacer) {
        super(0, 0, 0, 0, CommonComponents.EMPTY);
        this.recipeButtons = new ArrayList();
        this.collection = RecipeCollection.EMPTY;
        this.columns = 4;
        this.slotSelectTime = slotSelectTime;
        this.isFurnaceMenu = isFurnaceMenu;
        this.recipePlacer = recipePlacer;
        allowTabNavigationInside(false);
        setVisible(false);
    }

    public void init(final RecipeButton opener, final ContextMap context, final boolean isFiltering, final int centerX, final int centerY) {
        this.opener = opener;
        this.collection = opener.getCollection();
        float buttonWidth = opener.getWidth();
        List<RecipeDisplayEntry> craftable = this.collection.getSelectedRecipes(RecipeCollection.CraftableStatus.CRAFTABLE);
        List<RecipeDisplayEntry> unCraftable = isFiltering ? Collections.emptyList() : this.collection.getSelectedRecipes(RecipeCollection.CraftableStatus.NOT_CRAFTABLE);
        int craftables = craftable.size();
        int total = craftables + unCraftable.size();
        int maxRow = total <= 16 ? 4 : 5;
        this.columns = maxRow;
        int rows = (int) Math.ceil(total / maxRow);
        int x = opener.getX();
        int y = opener.getY();
        float rightPos = x + (Math.min(total, maxRow) * 25);
        float maxLeftPos = centerX + 50;
        if (rightPos > maxLeftPos) {
            x = (int) (x - (buttonWidth * ((int) ((rightPos - maxLeftPos) / buttonWidth))));
        }
        float bottomPos = y + (rows * 25);
        float maxBottomPos = centerY + 50;
        if (bottomPos > maxBottomPos) {
            y = (int) (y - (buttonWidth * Mth.ceil((bottomPos - maxBottomPos) / buttonWidth)));
        }
        float topPos = y;
        float maxTopPos = centerY - 100;
        if (topPos < maxTopPos) {
            y = (int) (y - (buttonWidth * Mth.ceil((topPos - maxTopPos) / buttonWidth)));
        }
        setVisible(true);
        setRectangle((Math.min(total, maxRow) * 25) + 8, (rows * 25) + 8, x, y);
        this.recipeButtons.clear();
        int i = 0;
        while (i < total) {
            boolean canCraft = i < craftables;
            RecipeDisplayEntry recipe = canCraft ? craftable.get(i) : unCraftable.get(i - craftables);
            int overlayButtonX = getX() + 4 + (25 * (i % maxRow));
            int overlayButtonY = getY() + 4 + 1 + (25 * (i / maxRow));
            ItemStack result = recipe.display().result().resolveForFirstStack(context);
            if (this.isFurnaceMenu) {
                this.recipeButtons.add(new OverlayRecipeButton(this, overlayButtonX, overlayButtonY, recipe.id(), result, canCraft, FURNACE_SPRITES, calculateSmeltingIngredientPositions(recipe.display(), context), this.slotSelectTime));
            } else {
                this.recipeButtons.add(new OverlayRecipeButton(this, overlayButtonX, overlayButtonY, recipe.id(), result, canCraft, CRAFTING_SPRITES, calculateCraftingIngredientPositions(recipe.display(), context), this.slotSelectTime));
            }
            i++;
        }
    }

    public void focusFirstButton() {
        setFocused(this.recipeButtons.isEmpty() ? null : (GuiEventListener) this.recipeButtons.getFirst());
    }

    public RecipeButton getOpener() {
        return this.opener;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public List<? extends GuiEventListener> children() {
        return this.recipeButtons;
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        ComponentPath focusPath = super.nextFocusPath(navigationEvent);
        if (focusPath == null && (navigationEvent instanceof FocusNavigationEvent.ArrowNavigation) && isFocused()) {
            return getCurrentFocusPath();
        }
        return focusPath;
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (!event.isLeftMouse()) {
            return false;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, OVERLAY_RECIPE_SPRITE, getX(), getY(), getWidth(), getHeight());
        for (OverlayRecipeButton component : this.recipeButtons) {
            component.extractRenderState(graphics);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public NarratableEntry.NarrationPriority narrationPriority(final NarrationTrigger narrationTrigger) {
        return NarratableEntry.NarrationPriority.of(isFocused(), getHoveredButton() != null, narrationTrigger);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
        OverlayRecipeButton narrated = (OverlayRecipeButton) getNarratedChild(output.narrationTrigger(), getHoveredButton(), getFocusedButton());
        GroupNarration groupNarration = GroupNarration.grid(this.columns, "narration.group_navigation.usage.recipe");
        if (narrated != null) {
            narrated.updateNarration(output.nest());
            groupNarration.narratePosition(output, this.recipeButtons, narrated);
        }
        if (isFocused()) {
            Component close = Component.translatable("narration.recipe.usage.close");
            Component usage = groupNarration.usage(this.recipeButtons.size());
            if (usage != null) {
                output.add(NarratedElementType.USAGE, usage, close);
            } else {
                output.add(NarratedElementType.USAGE, close);
            }
        }
    }

    private OverlayRecipeButton getHoveredButton() {
        for (OverlayRecipeButton button : this.recipeButtons) {
            if (button.isHovered()) {
                return button;
            }
        }
        return null;
    }

    private OverlayRecipeButton getFocusedButton() {
        GuiEventListener focused = getFocused();
        if (focused instanceof OverlayRecipeButton) {
            OverlayRecipeButton button = (OverlayRecipeButton) focused;
            return button;
        }
        return null;
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        return this.height;
    }

    private static List<Pos> calculateSmeltingIngredientPositions(final RecipeDisplay recipe, final ContextMap context) {
        if (recipe instanceof FurnaceRecipeDisplay) {
            FurnaceRecipeDisplay furnaceRecipe = (FurnaceRecipeDisplay) recipe;
            List<ItemStack> items = furnaceRecipe.ingredient().resolveForStacks(context);
            if (!items.isEmpty()) {
                return List.of(createGridPos(1, 1, items));
            }
        }
        return List.of();
    }

    private static Pos createGridPos(final int gridXPos, final int gridYPos, final List<ItemStack> itemStacks) {
        return new Pos(3 + (gridXPos * 7), 3 + (gridYPos * 7), itemStacks);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/OverlayRecipeComponent$OverlayRecipeButton.class */
    public class OverlayRecipeButton extends AbstractButton {
        private final RecipeDisplayId recipe;
        private final ItemStack result;
        private final boolean isCraftable;
        private final WidgetSprites sprites;
        private final List<Pos> slots;
        private final SlotSelectTime slotSelectTime;
        final /* synthetic */ OverlayRecipeComponent this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public OverlayRecipeButton(final OverlayRecipeComponent this$0, final int x, final int y, final RecipeDisplayId recipe, final ItemStack result, final boolean isCraftable, final WidgetSprites sprites, final List<Pos> slots, final SlotSelectTime slotSelectTime) {
            super(x, y, 24, 24, CommonComponents.EMPTY);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.slots = slots;
            this.recipe = recipe;
            this.result = result;
            this.isCraftable = isCraftable;
            this.sprites = sprites;
            this.slotSelectTime = slotSelectTime;
        }

        @Override // net.minecraft.client.gui.components.AbstractButton
        public void onPress(final InputWithModifiers input) {
            this.this$0.recipePlacer.placeRecipe(this.this$0.collection, this.recipe, input.hasShiftDown());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.AbstractWidget
        public MutableComponent createNarrationMessage() {
            return Component.translatable("narration.recipe", this.result.getHoverName());
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        protected void updateWidgetNarration(final NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }

        @Override // net.minecraft.client.gui.components.AbstractButton
        protected void extractContents(final GuiGraphicsExtractor graphics) {
            graphics.blitSprite(GuiPipeline.TEXTURED, this.sprites.get(this.isCraftable, isHighlighted()), getX(), getY(), this.width, this.height);
            float gridPosX = getX() + 2;
            float gridPosY = getY() + 2;
            for (Pos pos : this.slots) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(gridPosX + pos.x, gridPosY + pos.y);
                graphics.pose().scale((float) OverlayRecipeComponent.ITEM_RENDER_SCALE, (float) OverlayRecipeComponent.ITEM_RENDER_SCALE);
                graphics.pose().translate(-8.0f, -8.0f);
                graphics.item(pos.selectIngredient(this.slotSelectTime.currentIndex()), 0, 0);
                graphics.pose().popMatrix();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/OverlayRecipeComponent$Pos.class */
    public static final class Pos extends Record {
        private final int x;
        private final int y;
        private final List<ItemStack> ingredients;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.Pos.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.Pos.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.Pos.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.Pos.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.Pos.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.Pos.equals(java.lang.Object):boolean");
        }

        public int x() {
            return this.x;
        }

        public int y() {
            return this.y;
        }

        public List<ItemStack> ingredients() {
            return this.ingredients;
        }

        public Pos(int x, int y, List<ItemStack> ingredients) {
            if (!ingredients.isEmpty()) {
                this.x = x;
                this.y = y;
                this.ingredients = ingredients;
                return;
            }
            throw new IllegalArgumentException("Ingredient list must be non-empty");
        }

        public ItemStack selectIngredient(final int currentIndex) {
            return this.ingredients.get(currentIndex % this.ingredients.size());
        }
    }
}
