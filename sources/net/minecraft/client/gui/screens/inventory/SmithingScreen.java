package net.minecraft.client.gui.screens.inventory;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.runtime.SwitchBootstraps;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.equipment.Equippable;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/SmithingScreen.class */
public class SmithingScreen extends ItemCombinerScreen<SmithingMenu> {
    private static final int TITLE_LABEL_X = 44;
    private static final int TITLE_LABEL_Y = 15;
    private static final int ERROR_ICON_WIDTH = 28;
    private static final int ERROR_ICON_HEIGHT = 21;
    private static final int ERROR_ICON_X = 65;
    private static final int ERROR_ICON_Y = 46;
    private static final int TOOLTIP_WIDTH = 115;
    private static final int ARMOR_STAND_Y_ROT = 210;
    private static final int ARMOR_STAND_X_ROT = 25;
    private static final int ARMOR_STAND_SCALE = 25;
    private static final int ARMOR_STAND_LEFT = 121;
    private static final int ARMOR_STAND_TOP = 20;
    private static final int ARMOR_STAND_RIGHT = 161;
    private static final int ARMOR_STAND_BOTTOM = 80;
    private final CyclingSlotBackground templateIcon;
    private final CyclingSlotBackground baseIcon;
    private final CyclingSlotBackground additionalIcon;
    private final ArmorStandRenderState armorStandPreview;
    private static final Identifier ERROR_SPRITE = Identifier.withDefaultNamespace("container/smithing/error");
    private static final Identifier EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM = Identifier.withDefaultNamespace("container/slot/smithing_template_armor_trim");
    private static final Identifier EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE = Identifier.withDefaultNamespace("container/slot/smithing_template_netherite_upgrade");
    private static final Component MISSING_TEMPLATE_TOOLTIP = Component.translatable("container.upgrade.missing_template_tooltip");
    private static final Component ERROR_TOOLTIP = Component.translatable("container.upgrade.error_tooltip");
    private static final List<Identifier> EMPTY_SLOT_SMITHING_TEMPLATES = List.of(EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM, EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE);
    private static final Vector3fc ARMOR_STAND_TRANSLATION = new Vector3f(0.0f, 1.0f, 0.0f);
    private static final Quaternionfc ARMOR_STAND_ANGLE = new Quaternionf().rotationXYZ(0.43633232f, 0.0f, 3.1415927f);

    public SmithingScreen(final SmithingMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title, Identifier.withDefaultNamespace("textures/gui/container/smithing.png"));
        this.templateIcon = new CyclingSlotBackground(0);
        this.baseIcon = new CyclingSlotBackground(1);
        this.additionalIcon = new CyclingSlotBackground(2);
        this.armorStandPreview = new ArmorStandRenderState();
        this.titleLabelX = 44;
        this.titleLabelY = 15;
        this.armorStandPreview.entityType = EntityTypes.ARMOR_STAND;
        this.armorStandPreview.showBasePlate = false;
        this.armorStandPreview.showArms = true;
        this.armorStandPreview.xRot = 25.0f;
        this.armorStandPreview.bodyRot = 210.0f;
    }

    @Override // net.minecraft.client.gui.screens.inventory.ItemCombinerScreen
    protected void subInit() {
        updateArmorStandPreview(((SmithingMenu) this.menu).getSlot(3).getItem());
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        Iterator<Slot> it = ((SmithingMenu) this.menu).slots.iterator();
        while (it.hasNext()) {
            Slot slot = it.next();
            widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltipWithCustomEmpty(this.minecraft, this::createEmptySlotTooltip)));
        }
        setSlotWidgets(widgets);
    }

    private Tooltip createEmptySlotTooltip(final Slot slot) {
        if (slot.index == 0) {
            return Tooltip.create(MISSING_TEMPLATE_TOOLTIP);
        }
        SmithingTemplateItem template = getTemplateItem().orElse(null);
        if (template == null) {
            return null;
        }
        if (slot.index == 1) {
            return Tooltip.create(template.getBaseSlotDescription());
        }
        if (slot.index == 2) {
            return Tooltip.create(template.getAdditionSlotDescription());
        }
        return null;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void containerTick() {
        super.containerTick();
        Optional<SmithingTemplateItem> template = getTemplateItem();
        this.templateIcon.tick(EMPTY_SLOT_SMITHING_TEMPLATES);
        this.baseIcon.tick((List) template.map((v0) -> {
            return v0.getBaseSlotEmptyIcons();
        }).orElse(List.of()));
        this.additionalIcon.tick((List) template.map((v0) -> {
            return v0.getAdditionalSlotEmptyIcons();
        }).orElse(List.of()));
    }

    private Optional<SmithingTemplateItem> getTemplateItem() {
        ItemStack templateSlotItem = ((SmithingMenu) this.menu).getSlot(0).getItem();
        if (!templateSlotItem.isEmpty()) {
            Item item = templateSlotItem.getItem();
            if (item instanceof SmithingTemplateItem) {
                SmithingTemplateItem templateItem = (SmithingTemplateItem) item;
                return Optional.of(templateItem);
            }
        }
        return Optional.empty();
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractErrorTooltip(graphics);
    }

    @Override // net.minecraft.client.gui.screens.inventory.ItemCombinerScreen, net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        this.templateIcon.extractRenderState(this.menu, graphics, this.leftPos, this.topPos);
        this.baseIcon.extractRenderState(this.menu, graphics, this.leftPos, this.topPos);
        this.additionalIcon.extractRenderState(this.menu, graphics, this.leftPos, this.topPos);
        int x0 = this.leftPos + 121;
        int y0 = this.topPos + 20;
        int x1 = this.leftPos + ARMOR_STAND_RIGHT;
        int y1 = this.topPos + 80;
        graphics.entity(this.armorStandPreview, 25.0f, ARMOR_STAND_TRANSLATION, ARMOR_STAND_ANGLE, null, x0, y0, x1, y1);
    }

    @Override // net.minecraft.client.gui.screens.inventory.ItemCombinerScreen, net.minecraft.world.inventory.ContainerListener
    public void slotChanged(final AbstractContainerMenu container, final int slotIndex, final ItemStack itemStack) {
        if (slotIndex == 3) {
            updateArmorStandPreview(itemStack);
        }
    }

    private void updateArmorStandPreview(final ItemStack itemStack) {
        this.armorStandPreview.leftHandItemStack = ItemStack.EMPTY;
        this.armorStandPreview.leftHandItemState.clear();
        this.armorStandPreview.headEquipment = ItemStack.EMPTY;
        this.armorStandPreview.headItem.clear();
        this.armorStandPreview.chestEquipment = ItemStack.EMPTY;
        this.armorStandPreview.legsEquipment = ItemStack.EMPTY;
        this.armorStandPreview.feetEquipment = ItemStack.EMPTY;
        if (!itemStack.isEmpty()) {
            Equippable equippable = (Equippable) itemStack.get(DataComponents.EQUIPPABLE);
            EquipmentSlot slot = equippable != null ? equippable.slot() : null;
            ItemModelResolver itemModelResolver = this.minecraft.getItemModelResolver();
            switch ((int) SwitchBootstraps.enumSwitch(MethodHandles.lookup(), "enumSwitch", MethodType.methodType(Integer.TYPE, EquipmentSlot.class, Integer.TYPE), "HEAD", "CHEST", "LEGS", "FEET").dynamicInvoker().invoke(slot, 0) /* invoke-custom */) {
                case -1:
                default:
                    this.armorStandPreview.leftHandItemStack = itemStack.copy();
                    itemModelResolver.updateForTopItem(this.armorStandPreview.leftHandItemState, itemStack, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, this.minecraft.level, null, 0);
                    return;
                case 0:
                    if (HumanoidArmorLayer.shouldRender(itemStack, EquipmentSlot.HEAD)) {
                        this.armorStandPreview.headEquipment = itemStack.copy();
                        return;
                    } else {
                        itemModelResolver.updateForTopItem(this.armorStandPreview.headItem, itemStack, ItemDisplayContext.HEAD, this.minecraft.level, null, 0);
                        return;
                    }
                case 1:
                    this.armorStandPreview.chestEquipment = itemStack.copy();
                    return;
                case 2:
                    this.armorStandPreview.legsEquipment = itemStack.copy();
                    return;
                case 3:
                    this.armorStandPreview.feetEquipment = itemStack.copy();
                    return;
            }
        }
    }

    @Override // net.minecraft.client.gui.screens.inventory.ItemCombinerScreen
    protected void extractErrorIcon(final GuiGraphicsExtractor graphics, final int xo, final int yo) {
        if (hasRecipeError()) {
            graphics.blitSprite(GuiPipeline.TEXTURED, ERROR_SPRITE, xo + 65, yo + 46, 28, 21);
        }
    }

    private void extractErrorTooltip(final GuiGraphicsExtractor graphics) {
        if (hasRecipeError() && isHovering(65, 46, 28, 21, graphics.mouseX(), graphics.mouseY())) {
            graphics.setTooltipForNextFrame(this.font, this.font.split(ERROR_TOOLTIP, 115), graphics.mouseX(), graphics.mouseY());
        }
    }

    private boolean hasRecipeError() {
        return ((SmithingMenu) this.menu).hasRecipeError();
    }
}
