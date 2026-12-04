package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BeaconScreen.class */
public class BeaconScreen extends AbstractContainerScreen<BeaconMenu> {
    private static final Identifier BEACON_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/beacon.png");
    private static final Identifier BUTTON_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/beacon/button_disabled");
    private static final Identifier BUTTON_SELECTED_SPRITE = Identifier.withDefaultNamespace("container/beacon/button_selected");
    private static final Identifier BUTTON_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("container/beacon/button_highlighted");
    private static final Identifier BUTTON_SPRITE = Identifier.withDefaultNamespace("container/beacon/button");
    private static final Identifier CONFIRM_SPRITE = Identifier.withDefaultNamespace("container/beacon/confirm");
    private static final Identifier CANCEL_SPRITE = Identifier.withDefaultNamespace("container/beacon/cancel");
    private static final Component PRIMARY_EFFECT_LABEL = Component.translatable("block.minecraft.beacon.primary");
    private static final Component SECONDARY_EFFECT_LABEL = Component.translatable("block.minecraft.beacon.secondary");
    private final List<BeaconButton> beaconButtons;
    private Holder<MobEffect> primary;
    private Holder<MobEffect> secondary;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconButton.class */
    public interface BeaconButton {
        void updateStatus(final int levels);
    }

    public BeaconScreen(final BeaconMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title, InputConstants.KEY_RALT, 219);
        this.beaconButtons = new ArrayList();
        menu.addSlotListener(new ContainerListener(this) { // from class: net.minecraft.client.gui.screens.inventory.BeaconScreen.1
            final /* synthetic */ BeaconScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.ContainerListener
            public void slotChanged(final AbstractContainerMenu container, final int slotIndex, final ItemStack itemStack) {
            }

            @Override // net.minecraft.world.inventory.ContainerListener
            public void dataChanged(final AbstractContainerMenu container, final int id, final int value) {
                this.this$0.primary = menu.getPrimaryEffect();
                this.this$0.secondary = menu.getSecondaryEffect();
            }
        });
    }

    private <T extends AbstractWidget & BeaconButton> void addBeaconButton(final T beaconButton) {
        addRenderableWidget(beaconButton);
        this.beaconButtons.add(beaconButton);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen
    protected void init() {
        super.init();
        this.beaconButtons.clear();
        for (int tier = 0; tier <= 2; tier++) {
            int count = BeaconBlockEntity.BEACON_EFFECTS.get(tier).size();
            int totalWidth = (count * 22) + ((count - 1) * 2);
            for (int c = 0; c < count; c++) {
                Holder<MobEffect> effect = BeaconBlockEntity.BEACON_EFFECTS.get(tier).get(c);
                BeaconPowerButton beaconPowerButton = new BeaconPowerButton(this, ((this.leftPos + 76) + (c * 24)) - (totalWidth / 2), this.topPos + 22 + (tier * 25), effect, true, tier);
                beaconPowerButton.active = false;
                addBeaconButton(beaconPowerButton);
            }
        }
        int count2 = BeaconBlockEntity.BEACON_EFFECTS.get(3).size() + 1;
        int totalWidth2 = (count2 * 22) + ((count2 - 1) * 2);
        for (int c2 = 0; c2 < count2 - 1; c2++) {
            Holder<MobEffect> effect2 = BeaconBlockEntity.BEACON_EFFECTS.get(3).get(c2);
            BeaconPowerButton beaconPowerButton2 = new BeaconPowerButton(this, ((this.leftPos + ChatFormatting.PREFIX_CODE) + (c2 * 24)) - (totalWidth2 / 2), this.topPos + 47, effect2, false, 3);
            beaconPowerButton2.active = false;
            addBeaconButton(beaconPowerButton2);
        }
        Holder<MobEffect> dummyEffect = BeaconBlockEntity.BEACON_EFFECTS.get(0).get(0);
        BeaconUpgradePowerButton beaconUpgradePowerButton = new BeaconUpgradePowerButton(this, ((this.leftPos + ChatFormatting.PREFIX_CODE) + ((count2 - 1) * 24)) - (totalWidth2 / 2), this.topPos + 47, dummyEffect);
        beaconUpgradePowerButton.setVisible(false);
        addBeaconButton(beaconUpgradePowerButton);
        addBeaconButton(new BeaconConfirmButton(this, this.leftPos + 164, this.topPos + InputConstants.KEY_F16));
        addBeaconButton(new BeaconCancelButton(this, this.leftPos + 190, this.topPos + InputConstants.KEY_F16));
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void containerTick() {
        super.containerTick();
        updateButtons();
    }

    private void updateButtons() {
        int levels = ((BeaconMenu) this.menu).getLevels();
        this.beaconButtons.forEach(b -> {
            b.updateStatus(levels);
        });
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    protected void extractLabels(final GuiGraphicsExtractor graphics) {
        graphics.centeredText(this.font, PRIMARY_EFFECT_LABEL, 62, 10, -2039584);
        graphics.centeredText(this.font, SECONDARY_EFFECT_LABEL, 169, 10, -2039584);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        graphics.blit(GuiPipeline.TEXTURED, BEACON_LOCATION, xo, yo, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);
        graphics.item(new ItemStack(Items.NETHERITE_INGOT), xo + 20, yo + 109);
        graphics.item(new ItemStack(Items.EMERALD), xo + 41, yo + 109);
        graphics.item(new ItemStack(Items.DIAMOND), xo + 41 + 22, yo + 109);
        graphics.item(new ItemStack(Items.GOLD_INGOT), xo + 42 + 44, yo + 109);
        graphics.item(new ItemStack(Items.IRON_INGOT), xo + 42 + 66, yo + 109);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconScreenButton.class */
    public static abstract class BeaconScreenButton extends AbstractButton implements BeaconButton {
        private boolean selected;

        protected abstract void extractIcon(final GuiGraphicsExtractor graphics);

        protected BeaconScreenButton(final int x, final int y) {
            super(x, y, 22, 22, CommonComponents.EMPTY);
        }

        protected BeaconScreenButton(final int x, final int y, final Component component) {
            super(x, y, 22, 22, component);
        }

        @Override // net.minecraft.client.gui.components.AbstractButton
        public void extractContents(final GuiGraphicsExtractor graphics) {
            Identifier sprite;
            if (!this.active) {
                sprite = BeaconScreen.BUTTON_DISABLED_SPRITE;
            } else if (this.selected) {
                sprite = BeaconScreen.BUTTON_SELECTED_SPRITE;
            } else if (isHighlighted()) {
                sprite = BeaconScreen.BUTTON_HIGHLIGHTED_SPRITE;
            } else {
                sprite = BeaconScreen.BUTTON_SPRITE;
            }
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getX(), getY(), this.width, this.height);
            extractIcon(graphics);
        }

        public boolean isSelected() {
            return this.selected;
        }

        public void setSelected(final boolean selected) {
            this.selected = selected;
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        public void updateWidgetNarration(final NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconPowerButton.class */
    private class BeaconPowerButton extends BeaconScreenButton {
        private final boolean isPrimary;
        protected final int tier;
        private Holder<MobEffect> effect;
        private Identifier sprite;
        final /* synthetic */ BeaconScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeaconPowerButton(final BeaconScreen this$0, final int x, final int y, final Holder<MobEffect> effect, final boolean isPrimary, final int tier) {
            super(x, y);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.isPrimary = isPrimary;
            this.tier = tier;
            setEffect(effect);
            setTabOrderGroup(3);
        }

        protected void setEffect(final Holder<MobEffect> effect) {
            this.effect = effect;
            this.sprite = Hud.getMobEffectSprite(effect);
            setTooltip(Tooltip.create(createEffectDescription(effect), null));
        }

        protected MutableComponent createEffectDescription(final Holder<MobEffect> effect) {
            return Component.translatable(effect.value().getDescriptionId());
        }

        @Override // net.minecraft.client.gui.components.AbstractButton
        public void onPress(final InputWithModifiers input) {
            if (isSelected()) {
                return;
            }
            if (this.isPrimary) {
                this.this$0.primary = this.effect;
                if (!Objects.equals(this.this$0.secondary, this.effect)) {
                    this.this$0.secondary = null;
                }
            } else {
                this.this$0.secondary = this.effect;
            }
            this.this$0.updateButtons();
        }

        @Override // net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconScreenButton
        protected void extractIcon(final GuiGraphicsExtractor graphics) {
            graphics.blitSprite(GuiPipeline.TEXTURED, this.sprite, getX() + 2, getY() + 2, 18, 18);
        }

        @Override // net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconButton
        public void updateStatus(final int levels) {
            this.active = this.tier < levels;
            setSelected(this.effect.equals(this.isPrimary ? this.this$0.primary : this.this$0.secondary));
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.AbstractWidget
        public MutableComponent createNarrationMessage() {
            return createEffectDescription(this.effect);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconUpgradePowerButton.class */
    private class BeaconUpgradePowerButton extends BeaconPowerButton {
        final /* synthetic */ BeaconScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeaconUpgradePowerButton(final BeaconScreen this$0, final int x, final int y, final Holder<MobEffect> effect) {
            super(this$0, x, y, effect, false, 3);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconPowerButton
        protected MutableComponent createEffectDescription(final Holder<MobEffect> effect) {
            return Component.translatable(effect.value().getDescriptionId()).append(" II");
        }

        @Override // net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconPowerButton, net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconButton
        public void updateStatus(final int levels) {
            if (this.this$0.primary != null) {
                setVisible(true);
                setEffect(this.this$0.primary);
                super.updateStatus(levels);
                return;
            }
            setVisible(false);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconSpriteScreenButton.class */
    private static abstract class BeaconSpriteScreenButton extends BeaconScreenButton {
        private final Identifier sprite;

        protected BeaconSpriteScreenButton(final int x, final int y, final Identifier sprite, final Component label) {
            super(x, y, label);
            setTooltip(Tooltip.create(label));
            setTabOrderGroup(7);
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconScreenButton
        protected void extractIcon(final GuiGraphicsExtractor graphics) {
            graphics.blitSprite(GuiPipeline.TEXTURED, this.sprite, getX() + 2, getY() + 2, 18, 18);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconConfirmButton.class */
    private class BeaconConfirmButton extends BeaconSpriteScreenButton {
        final /* synthetic */ BeaconScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeaconConfirmButton(final BeaconScreen this$0, final int x, final int y) {
            super(x, y, BeaconScreen.CONFIRM_SPRITE, CommonComponents.GUI_DONE);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.components.AbstractButton
        public void onPress(final InputWithModifiers input) {
            this.this$0.minecraft.getConnection().send(new ServerboundSetBeaconPacket(Optional.ofNullable(this.this$0.primary), Optional.ofNullable(this.this$0.secondary)));
            this.this$0.minecraft.player.closeContainer();
        }

        @Override // net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconButton
        public void updateStatus(final int levels) {
            this.active = ((BeaconMenu) this.this$0.menu).hasPayment() && this.this$0.primary != null;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconCancelButton.class */
    private class BeaconCancelButton extends BeaconSpriteScreenButton {
        final /* synthetic */ BeaconScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeaconCancelButton(final BeaconScreen this$0, final int x, final int y) {
            super(x, y, BeaconScreen.CANCEL_SPRITE, CommonComponents.GUI_CANCEL);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.components.AbstractButton
        public void onPress(final InputWithModifiers input) {
            this.this$0.minecraft.player.closeContainer();
        }

        @Override // net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconButton
        public void updateStatus(final int levels) {
        }
    }
}
