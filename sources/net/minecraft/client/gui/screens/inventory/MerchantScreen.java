package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/MerchantScreen.class */
public class MerchantScreen extends AbstractContainerScreen<MerchantMenu> {
    private static final int TEXTURE_WIDTH = 512;
    private static final int TEXTURE_HEIGHT = 256;
    private static final int MERCHANT_MENU_PART_X = 99;
    private static final int PROGRESS_BAR_X = 136;
    private static final int PROGRESS_BAR_Y = 16;
    private static final int SELL_ITEM_1_X = 5;
    private static final int SELL_ITEM_2_X = 35;
    private static final int BUY_ITEM_X = 68;
    private static final int LABEL_Y = 6;
    private static final int TRADE_BUTTON_X = 5;
    private static final int TRADE_BUTTON_HEIGHT = 20;
    private static final int TRADE_BUTTON_WIDTH = 88;
    private static final int SCROLLER_HEIGHT = 27;
    private static final int SCROLLER_WIDTH = 6;
    private static final int SCROLL_BAR_HEIGHT = 139;
    private static final int SCROLL_BAR_TOP_POS_Y = 18;
    private int selectedOfferIndex;
    private boolean hasSelectedTrade;
    private ScrollableLayout tradeArea;
    private static final Identifier OUT_OF_STOCK_SPRITE = Identifier.withDefaultNamespace("container/villager/out_of_stock");
    private static final Identifier EXPERIENCE_BAR_BACKGROUND_SPRITE = Identifier.withDefaultNamespace("container/villager/experience_bar_background");
    private static final Identifier EXPERIENCE_BAR_CURRENT_SPRITE = Identifier.withDefaultNamespace("container/villager/experience_bar_current");
    private static final Identifier EXPERIENCE_BAR_RESULT_SPRITE = Identifier.withDefaultNamespace("container/villager/experience_bar_result");
    private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("container/villager/scroller");
    private static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/villager/scroller_disabled");
    private static final Identifier TRADE_ARROW_OUT_OF_STOCK_SPRITE = Identifier.withDefaultNamespace("container/villager/trade_arrow_out_of_stock");
    private static final Identifier TRADE_ARROW_SPRITE = Identifier.withDefaultNamespace("container/villager/trade_arrow");
    private static final Identifier DISCOUNT_STRIKETHRUOGH_SPRITE = Identifier.withDefaultNamespace("container/villager/discount_strikethrough");
    private static final Identifier VILLAGER_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/villager.png");
    private static final Component TRADES_LABEL = Component.translatable("merchant.trades");
    private static final Component DEPRECATED_TOOLTIP = Component.translatable("merchant.deprecated");

    public MerchantScreen(final MerchantMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title, 276, RecipeBookComponent.IMAGE_HEIGHT);
        this.inventoryLabelX = InputConstants.KEY_F16;
        menu.registerUpdateListener(this::tradesChanged);
    }

    private void tradesChanged() {
        double scrollAmount = 0.0d;
        if (this.tradeArea != null) {
            scrollAmount = this.tradeArea.getScrollAmount();
            this.tradeArea.visitWidgets(x$0 -> {
                this.removeWidget(x$0);
            });
        }
        LinearLayout layout = LinearLayout.vertical();
        MerchantOffers menuOffers = ((MerchantMenu) this.menu).getOffers();
        for (int i = 0; i < menuOffers.size(); i++) {
            int index = i;
            layout.addChild(new TradeOfferButton(this, menuOffers.get(i), button -> {
                selectTrade(index);
            }));
        }
        this.tradeArea = createScrollableLayout(layout);
        this.tradeArea.setScrollAmount(scrollAmount);
        if (this.selectedOfferIndex >= menuOffers.size()) {
            this.selectedOfferIndex = 0;
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        updateSlotWidgets();
        if (this.tradeArea != null) {
            this.tradeArea.setPosition(this.leftPos + 5, this.topPos + 18);
            this.tradeArea.arrangeElements();
        }
    }

    private void selectTrade(final int index) {
        this.selectedOfferIndex = index;
        this.hasSelectedTrade = true;
        ((MerchantMenu) this.menu).setSelectionHint(this.selectedOfferIndex);
        ((MerchantMenu) this.menu).tryMoveItems(this.selectedOfferIndex);
        this.minecraft.getConnection().send(new ServerboundSelectTradePacket(this.selectedOfferIndex));
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.minecraft.options.keyRepeatRecipeOrTrade.matches(event) && !isInputCaptured() && tryRepeatTrade()) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.minecraft.options.keyRepeatRecipeOrTrade.matchesMouse(event) && tryRepeatTrade()) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean tryRepeatTrade() {
        if (!this.hasSelectedTrade) {
            return false;
        }
        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
        selectTrade(this.selectedOfferIndex);
        return true;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    protected void extractLabels(final GuiGraphicsExtractor graphics) {
        int traderLevel = ((MerchantMenu) this.menu).getTraderLevel();
        if (traderLevel > 0 && traderLevel <= 5 && ((MerchantMenu) this.menu).showProgressBar()) {
            Component titleAndLevel = Component.translatable("merchant.title", this.title, Component.translatable("merchant.level." + traderLevel));
            int totalWidth = this.font.width(titleAndLevel);
            int startX = (49 + (this.imageWidth / 2)) - (totalWidth / 2);
            graphics.text(this.font, titleAndLevel, startX, 6, CommonColors.DARK_GRAY, false);
        } else {
            graphics.text(this.font, this.title, (49 + (this.imageWidth / 2)) - (this.font.width(this.title) / 2), 6, CommonColors.DARK_GRAY, false);
        }
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, CommonColors.DARK_GRAY, false);
        int textWidth = this.font.width(TRADES_LABEL);
        graphics.text(this.font, TRADES_LABEL, (5 - (textWidth / 2)) + 48, 6, CommonColors.DARK_GRAY, false);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        int itemIndex;
        super.extractBackground(graphics);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        graphics.blit(GuiPipeline.TEXTURED, VILLAGER_LOCATION, xo, yo, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 512, 256);
        MerchantOffers offers = ((MerchantMenu) this.menu).getOffers();
        if (offers.isEmpty() || (itemIndex = this.selectedOfferIndex) < 0 || itemIndex >= offers.size()) {
            return;
        }
        MerchantOffer offer = offers.get(itemIndex);
        if (offer.isOutOfStock()) {
            graphics.blitSprite(GuiPipeline.TEXTURED, OUT_OF_STOCK_SPRITE, this.leftPos + 83 + 99, this.topPos + 35, 28, 21);
        }
    }

    private void extractProgressBar(final GuiGraphicsExtractor graphics, final int xo, final int yo) {
        int traderLevel = ((MerchantMenu) this.menu).getTraderLevel();
        int traderXp = ((MerchantMenu) this.menu).getTraderXp();
        if (traderLevel >= 5) {
            return;
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, EXPERIENCE_BAR_BACKGROUND_SPRITE, xo + PROGRESS_BAR_X, yo + 16, 102, 5);
        int minXp = VillagerData.getMinXpPerLevel(traderLevel);
        if (traderXp < minXp || !VillagerData.canLevelUp(traderLevel)) {
            return;
        }
        float multiplier = 102.0f / (VillagerData.getMaxXpPerLevel(traderLevel) - minXp);
        int w = Math.min(Mth.floor(multiplier * (traderXp - minXp)), 102);
        graphics.blitSprite(GuiPipeline.TEXTURED, EXPERIENCE_BAR_CURRENT_SPRITE, 102, 5, 0, 0, xo + PROGRESS_BAR_X, yo + 16, w, 5);
        int futureXp = ((MerchantMenu) this.menu).getFutureTraderXp();
        if (futureXp > 0) {
            int futureXpWidth = Math.min(Mth.floor(futureXp * multiplier), 102 - w);
            graphics.blitSprite(GuiPipeline.TEXTURED, EXPERIENCE_BAR_RESULT_SPRITE, 102, 5, w, 0, xo + PROGRESS_BAR_X + w, yo + 16, futureXpWidth, 5);
        }
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
    public void extractContents(final GuiGraphicsExtractor graphics) {
        super.extractContents(graphics);
        MerchantOffers offers = ((MerchantMenu) this.menu).getOffers();
        if (!offers.isEmpty()) {
            if (((MerchantMenu) this.menu).showProgressBar()) {
                extractProgressBar(graphics, this.leftPos, this.topPos);
            }
            if (this.selectedOfferIndex < offers.size()) {
                MerchantOffer selectedOffer = offers.get(this.selectedOfferIndex);
                if (selectedOffer.isOutOfStock() && isHovering(186, 35, 22, 21, graphics.mouseX(), graphics.mouseY()) && ((MerchantMenu) this.menu).canRestock()) {
                    graphics.setTooltipForNextFrame(this.font, DEPRECATED_TOOLTIP, graphics.mouseX(), graphics.mouseY());
                }
            }
        }
    }

    private ScrollableLayout createScrollableLayout(final Layout layout) {
        ScrollableLayout scrollableLayout = new ScrollableLayout(this.minecraft, layout, SCROLL_BAR_HEIGHT, new AbstractScrollArea.ScrollbarSettings(SCROLLER_SPRITE, SCROLLER_DISABLED_SPRITE, null, 6, 27, 20, false), 1, ScrollableLayout.ReserveStrategy.RIGHT, GroupNarration.list(GroupNarration.LIST_POSITION_KEY, "narration.group_navigation.usage.trade", ScreenAxis.VERTICAL));
        scrollableLayout.setPosition(this.leftPos + 5, this.topPos + 18);
        scrollableLayout.setMinWidth(88);
        scrollableLayout.setMinHeight(SCROLL_BAR_HEIGHT);
        scrollableLayout.arrangeElements();
        scrollableLayout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        scrollableLayout.setTabGroup(3);
        scrollableLayout.allowTabNavigationInside(false);
        return scrollableLayout;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/MerchantScreen$TradeOfferButton.class */
    private class TradeOfferButton extends Button.Plain {
        private final MerchantOffer offer;
        final /* synthetic */ MerchantScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TradeOfferButton(final MerchantScreen this$0, final MerchantOffer offer, final Button.OnPress onPress) {
            super(0, 0, 88, 20, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.offer = offer;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.Button, net.minecraft.client.gui.components.AbstractWidget
        public MutableComponent createNarrationMessage() {
            MutableComponent tradeOffer;
            Component costA = countAndItem(this.offer.getCostA());
            Component result = countAndItem(this.offer.getResult());
            if (this.offer.getCostB().isEmpty()) {
                tradeOffer = Component.translatable("narration.trade_offer.one_cost", costA, result);
            } else {
                Component costB = countAndItem(this.offer.getCostB());
                tradeOffer = Component.translatable("narration.trade_offer.two_costs", costA, costB, result);
            }
            return this.offer.isOutOfStock() ? Component.translatable("narration.trade_offer.out_of_stock", tradeOffer) : tradeOffer;
        }

        private Component countAndItem(final ItemStack itemStack) {
            return Component.translatable("narration.count_and_item", Integer.valueOf(itemStack.count()), ComponentUtils.formatList(Screen.getTooltipFromItem(this.this$0.minecraft, itemStack), CommonComponents.SPACE));
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.Button.Plain, net.minecraft.client.gui.components.AbstractButton
        public void extractContents(final GuiGraphicsExtractor graphics) {
            super.extractContents(graphics);
            ItemStack baseCostA = this.offer.getBaseCostA();
            ItemStack costA = this.offer.getCostA();
            ItemStack costB = this.offer.getCostB();
            ItemStack result = this.offer.getResult();
            int decorHeight = getY() + 1;
            int sellItem1X = getX() + 5;
            extractAndDecorateCostA(graphics, costA, baseCostA, sellItem1X, decorHeight);
            if (!costB.isEmpty()) {
                graphics.fakeItem(costB, getX() + 35, decorHeight);
                graphics.itemDecorations(this.this$0.font, costB, getX() + 35, decorHeight);
            }
            extractButtonArrows(graphics, decorHeight);
            graphics.fakeItem(result, getX() + 68, decorHeight);
            graphics.itemDecorations(this.this$0.font, result, getX() + 68, decorHeight);
            extractTooltip(graphics);
        }

        private void extractButtonArrows(final GuiGraphicsExtractor graphics, final int decorHeight) {
            if (this.offer.isOutOfStock()) {
                graphics.blitSprite(GuiPipeline.TEXTURED, MerchantScreen.TRADE_ARROW_OUT_OF_STOCK_SPRITE, getX() + 35 + 20, decorHeight + 3, 10, 9);
            } else {
                graphics.blitSprite(GuiPipeline.TEXTURED, MerchantScreen.TRADE_ARROW_SPRITE, getX() + 35 + 20, decorHeight + 3, 10, 9);
            }
        }

        private void extractAndDecorateCostA(final GuiGraphicsExtractor graphics, final ItemStack costA, final ItemStack baseCostA, final int sellItem1X, final int decorHeight) {
            graphics.fakeItem(costA, sellItem1X, decorHeight);
            if (baseCostA.getCount() == costA.getCount()) {
                graphics.itemDecorations(this.this$0.font, costA, sellItem1X, decorHeight);
                return;
            }
            graphics.itemDecorations(this.this$0.font, baseCostA, sellItem1X, decorHeight, baseCostA.getCount() == 1 ? "1" : null);
            graphics.itemDecorations(this.this$0.font, costA, sellItem1X + 14, decorHeight, costA.getCount() == 1 ? "1" : null);
            graphics.blitSprite(GuiPipeline.TEXTURED, MerchantScreen.DISCOUNT_STRIKETHRUOGH_SPRITE, sellItem1X + 7, decorHeight + 12, 9, 2);
        }

        private void extractTooltip(final GuiGraphicsExtractor graphics) {
            if (!isHighlighted()) {
                return;
            }
            if (isHovered()) {
                if (graphics.mouseX() < getX() + 20) {
                    graphics.setTooltipForNextFrame(this.this$0.font, this.offer.getCostA(), graphics.mouseX(), graphics.mouseY());
                } else if (graphics.mouseX() < getX() + 50 && graphics.mouseX() > getX() + 30) {
                    if (!this.offer.getCostB().isEmpty()) {
                        graphics.setTooltipForNextFrame(this.this$0.font, this.offer.getCostB(), graphics.mouseX(), graphics.mouseY());
                    }
                } else if (graphics.mouseX() > getX() + 65) {
                    graphics.setTooltipForNextFrame(this.this$0.font, this.offer.getResult(), graphics.mouseX(), graphics.mouseY());
                }
            } else if (isFocused()) {
                graphics.setTooltipForNextFrame(this.this$0.minecraft.font, List.of(createNarrationMessage().getVisualOrderText()), (ClientTooltipPositioner) new BelowOrAboveWidgetTooltipPositioner(getRectangle()), getX(), getY(), true);
            }
        }
    }
}
