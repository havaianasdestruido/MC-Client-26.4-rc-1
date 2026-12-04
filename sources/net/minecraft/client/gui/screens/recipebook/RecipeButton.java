package net.minecraft.client.gui.screens.recipebook;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeButton.class */
public class RecipeButton extends AbstractButton {
    private static final float ANIMATION_TIME = 15.0f;
    public static final int SIZE = 25;
    private RecipeCollection collection;
    private List<ResolvedEntry> selectedEntries;
    private boolean allRecipesHaveSameResultDisplay;
    private final SlotSelectTime slotSelectTime;
    private final RecipeBookComponent.RecipePlacer recipePlacer;
    private final Predicate<RecipeButton> tryOpenOverlay;
    private float animationTime;
    private static final Identifier SLOT_MANY_CRAFTABLE_SPRITE = Identifier.withDefaultNamespace("recipe_book/slot_many_craftable");
    private static final Identifier SLOT_CRAFTABLE_SPRITE = Identifier.withDefaultNamespace("recipe_book/slot_craftable");
    private static final Identifier SLOT_MANY_UNCRAFTABLE_SPRITE = Identifier.withDefaultNamespace("recipe_book/slot_many_uncraftable");
    private static final Identifier SLOT_UNCRAFTABLE_SPRITE = Identifier.withDefaultNamespace("recipe_book/slot_uncraftable");
    private static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("recipe_book/slot_highlight_back");
    private static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace("recipe_book/slot_highlight_front");
    private static final Component MORE_RECIPES_TOOLTIP_MOUSE = Component.translatable("gui.recipebook.moreRecipes");
    private static final Component MORE_RECIPES_TOOLTIP_KEYBOARD = Component.translatable("gui.recipebook.moreRecipes.keyboard");

    public RecipeButton(final SlotSelectTime slotSelectTime, final RecipeBookComponent.RecipePlacer recipePlacer, final Predicate<RecipeButton> tryOpenOverlay) {
        super(0, 0, 25, 25, CommonComponents.EMPTY);
        this.collection = RecipeCollection.EMPTY;
        this.selectedEntries = List.of();
        this.slotSelectTime = slotSelectTime;
        this.recipePlacer = recipePlacer;
        this.tryOpenOverlay = tryOpenOverlay;
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    public void onPress(final InputWithModifiers input) {
        this.recipePlacer.placeRecipe(this.collection, getCurrentRecipe(), input.hasShiftDown());
    }

    public void update(final RecipeCollection collection, final boolean isFiltering, final RecipeBookPage page, final ContextMap resolutionContext) {
        this.collection = collection;
        List<RecipeDisplayEntry> fittingRecipes = collection.getSelectedRecipes(isFiltering ? RecipeCollection.CraftableStatus.CRAFTABLE : RecipeCollection.CraftableStatus.ANY);
        this.selectedEntries = fittingRecipes.stream().map(entry -> {
            return new ResolvedEntry(entry.id(), entry.resultItems(resolutionContext));
        }).toList();
        this.allRecipesHaveSameResultDisplay = allRecipesHaveSameResultDisplay(this.selectedEntries);
        Stream<R> map = fittingRecipes.stream().map((v0) -> {
            return v0.id();
        });
        ClientRecipeBook recipeBook = page.getRecipeBook();
        Objects.requireNonNull(recipeBook);
        List<RecipeDisplayId> newlyShownRecipes = map.filter(this::willHighlight).toList();
        if (!newlyShownRecipes.isEmpty()) {
            Objects.requireNonNull(page);
            newlyShownRecipes.forEach(this::recipeShown);
            this.animationTime = 15.0f;
        }
    }

    private static boolean allRecipesHaveSameResultDisplay(final List<ResolvedEntry> entries) {
        Iterator it = entries.stream().flatMap(e -> {
            return e.displayItems().stream();
        }).iterator();
        if (!it.hasNext()) {
            return true;
        }
        ItemStack firstItem = (ItemStack) it.next();
        while (it.hasNext()) {
            ItemStack nextItem = (ItemStack) it.next();
            if (!ItemStack.isSameItemSameComponents(firstItem, nextItem)) {
                return false;
            }
        }
        return true;
    }

    public RecipeCollection getCollection() {
        return this.collection;
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    protected void extractContents(final GuiGraphicsExtractor graphics) {
        Identifier sprite;
        if (this.collection.hasCraftable()) {
            if (hasMultipleRecipes()) {
                sprite = SLOT_MANY_CRAFTABLE_SPRITE;
            } else {
                sprite = SLOT_CRAFTABLE_SPRITE;
            }
        } else if (hasMultipleRecipes()) {
            sprite = SLOT_MANY_UNCRAFTABLE_SPRITE;
        } else {
            sprite = SLOT_UNCRAFTABLE_SPRITE;
        }
        boolean shouldAnimate = this.animationTime > 0.0f;
        if (shouldAnimate) {
            float squeeze = 1.0f + (0.1f * ((float) Math.sin((this.animationTime / 15.0f) * 3.1415927f)));
            graphics.pose().pushMatrix();
            graphics.pose().translate(getX() + 8, getY() + 12);
            graphics.pose().scale(squeeze, squeeze);
            graphics.pose().translate(-(getX() + 8), -(getY() + 12));
            this.animationTime -= graphics.partialTicks();
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getX(), getY(), this.width, this.height);
        if (isHighlighted()) {
            extractHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
        }
        ItemStack currentItemStack = getDisplayStack();
        int offset = 4;
        if (hasMultipleRecipes() && this.allRecipesHaveSameResultDisplay) {
            graphics.item(currentItemStack, getX() + 4 + 1, getY() + 4 + 1, 0);
            offset = 4 - 1;
        }
        graphics.fakeItem(currentItemStack, getX() + offset, getY() + offset);
        if (isHighlighted()) {
            extractHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
        }
        if (shouldAnimate) {
            graphics.pose().popMatrix();
        }
    }

    private void extractHighlight(final GuiGraphicsExtractor graphics, final Identifier sprite) {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getX(), getY(), this.width, this.height);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics) {
        Tooltip tooltip;
        if (isHighlighted()) {
            tooltip = createTooltip(getDisplayStack(), isHovered() ? MORE_RECIPES_TOOLTIP_MOUSE : MORE_RECIPES_TOOLTIP_KEYBOARD);
        } else {
            tooltip = null;
        }
        setTooltip(tooltip);
        super.extractTooltipForNextRenderPass(graphics);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.isRightMouse() && openOverlay()) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override // net.minecraft.client.gui.components.AbstractButton, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (event.hasControlDown() && event.isSelection()) {
            return openOverlay();
        }
        return super.keyPressed(event);
    }

    private boolean openOverlay() {
        if (!this.tryOpenOverlay.test(this)) {
            return false;
        }
        playDownSound(Minecraft.getInstance().getSoundManager());
        return true;
    }

    private boolean hasMultipleRecipes() {
        return this.selectedEntries.size() > 1;
    }

    public boolean isOnlyOption() {
        return this.selectedEntries.size() == 1;
    }

    public RecipeDisplayId getCurrentRecipe() {
        int index = this.slotSelectTime.currentIndex() % this.selectedEntries.size();
        return this.selectedEntries.get(index).id;
    }

    public ItemStack getDisplayStack() {
        if (this.selectedEntries.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int currentIndex = this.slotSelectTime.currentIndex();
        int entryCount = this.selectedEntries.size();
        int offsetIndex = currentIndex / entryCount;
        int entryIndex = currentIndex - (entryCount * offsetIndex);
        return this.selectedEntries.get(entryIndex).selectItem(offsetIndex);
    }

    private Tooltip createTooltip(final ItemStack displayStack, final Component moreRecipesTooltip) {
        if (displayStack.isEmpty()) {
            return null;
        }
        List<Component> itemLines = Screen.getTooltipFromItem(Minecraft.getInstance(), displayStack);
        Component narration = itemLines.size() > 1 ? CommonComponents.joinLines(itemLines.subList(1, itemLines.size())) : null;
        List<Component> texts = new ArrayList<>(itemLines);
        if (hasMultipleRecipes()) {
            texts.add(moreRecipesTooltip);
        }
        return Tooltip.createForItem(texts, narration, displayStack);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public MutableComponent createNarrationMessage() {
        return Component.translatable("narration.recipe", getDisplayStack().getHoverName());
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
        if (!this.active) {
            return;
        }
        Component usage = Component.translatable(isFocused() ? "narration.button.usage.focused" : "narration.button.usage.hovered");
        if (hasMultipleRecipes()) {
            NarratedElementType narratedElementType = NarratedElementType.USAGE;
            Component[] componentArr = new Component[2];
            componentArr[0] = usage;
            componentArr[1] = Component.translatable(isFocused() ? "narration.recipe.usage.more.keyboard" : "narration.recipe.usage.more");
            output.add(narratedElementType, componentArr);
            return;
        }
        output.add(NarratedElementType.USAGE, usage);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
    public int getWidth() {
        return 25;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeButton$ResolvedEntry.class */
    public static final class ResolvedEntry extends Record {
        private final RecipeDisplayId id;
        private final List<ItemStack> displayItems;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.RecipeButton.ResolvedEntry.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.RecipeButton.ResolvedEntry.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.RecipeButton.ResolvedEntry.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.RecipeButton.ResolvedEntry.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.recipebook.RecipeButton.ResolvedEntry.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.recipebook.RecipeButton.ResolvedEntry.equals(java.lang.Object):boolean");
        }

        private ResolvedEntry(RecipeDisplayId id, List<ItemStack> displayItems) {
            this.id = id;
            this.displayItems = displayItems;
        }

        public RecipeDisplayId id() {
            return this.id;
        }

        public List<ItemStack> displayItems() {
            return this.displayItems;
        }

        public ItemStack selectItem(final int index) {
            if (this.displayItems.isEmpty()) {
                return ItemStack.EMPTY;
            }
            int offset = index % this.displayItems.size();
            return this.displayItems.get(offset);
        }
    }
}
