package net.minecraft.world.inventory;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.ClientSideMerchant;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/* loaded from: client (1).jar:net/minecraft/world/inventory/MerchantMenu.class */
public class MerchantMenu extends AbstractContainerMenu {
    protected static final int PAYMENT1_SLOT = 0;
    protected static final int PAYMENT2_SLOT = 1;
    protected static final int RESULT_SLOT = 2;
    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int USE_ROW_SLOT_START = 30;
    private static final int USE_ROW_SLOT_END = 39;
    private static final int SELLSLOT1_X = 136;
    private static final int SELLSLOT2_X = 162;
    private static final int BUYSLOT_X = 220;
    private static final int ROW_Y = 37;
    private final Merchant trader;
    private final MerchantContainer tradeContainer;
    private int merchantLevel;
    private boolean showProgressBar;
    private boolean canRestock;
    private Runnable onTradesChanged;

    public MerchantMenu(final int containerId, final Inventory inventory) {
        this(containerId, inventory, new ClientSideMerchant(inventory.player));
    }

    public MerchantMenu(final int containerId, final Inventory inventory, final Merchant merchant) {
        super(MenuType.MERCHANT, containerId);
        this.onTradesChanged = () -> {
        };
        this.trader = merchant;
        this.tradeContainer = new MerchantContainer(merchant);
        addSlot(new Slot(this.tradeContainer, 0, SELLSLOT1_X, 37, Slot.Section.INPUT));
        addSlot(new Slot(this.tradeContainer, 1, SELLSLOT2_X, 37, Slot.Section.INPUT));
        addSlot(new MerchantResultSlot(inventory.player, merchant, this.tradeContainer, 2, 220, 37));
        addStandardInventorySlots(inventory, 108, 84);
    }

    public void setShowProgressBar(final boolean show) {
        this.showProgressBar = show;
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void slotsChanged(final Container container) {
        this.tradeContainer.updateSellItem();
        super.slotsChanged(container);
    }

    public void updateSellItem() {
        this.tradeContainer.updateSellItem();
    }

    public void setSelectionHint(final int hint) {
        this.tradeContainer.setSelectionHint(hint);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return this.trader.stillValid(player);
    }

    public int getTraderXp() {
        return this.trader.getVillagerXp();
    }

    public int getFutureTraderXp() {
        return this.tradeContainer.getFutureXp();
    }

    public void setXp(final int xp) {
        this.trader.overrideXp(xp);
    }

    public int getTraderLevel() {
        return this.merchantLevel;
    }

    public void setMerchantLevel(final int level) {
        this.merchantLevel = level;
    }

    public void setCanRestock(final boolean canRestock) {
        this.canRestock = canRestock;
    }

    public boolean canRestock() {
        return this.canRestock;
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
        return false;
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == 2) {
                if (!moveItemStackTo(stack, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, clicked);
                playTradeSound();
            } else if (slotIndex == 0 || slotIndex == 1) {
                if (!moveItemStackTo(stack, 3, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 3 && slotIndex < 30) {
                if (!moveItemStackTo(stack, 30, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 30 && slotIndex < 39 && !moveItemStackTo(stack, 3, 30, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == clicked.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return clicked;
    }

    private void playTradeSound() {
        if (!this.trader.isClientSide()) {
            Entity entity = (Entity) this.trader;
            entity.level().playLocalSound(entity.getX(), entity.getY(), entity.getZ(), this.trader.getNotifyTradeSound(), SoundSource.NEUTRAL, 1.0f, 1.0f, false);
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:10:0x0033, code lost:
        if (r0.hasDisconnected() != false) goto L16;
     */
    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void removed(final net.minecraft.world.entity.player.Player r6) {
        /*
            r5 = this;
            r0 = r5
            r1 = r6
            super.removed(r1)
            r0 = r5
            net.minecraft.world.item.trading.Merchant r0 = r0.trader
            r1 = 0
            r0.setTradingPlayer(r1)
            r0 = r5
            net.minecraft.world.item.trading.Merchant r0 = r0.trader
            boolean r0 = r0.isClientSide()
            if (r0 == 0) goto L1c
            return
        L1c:
            r0 = r6
            boolean r0 = r0.isAlive()
            if (r0 == 0) goto L36
            r0 = r6
            boolean r0 = r0 instanceof net.minecraft.server.level.ServerPlayer
            if (r0 == 0) goto L6d
            r0 = r6
            net.minecraft.server.level.ServerPlayer r0 = (net.minecraft.server.level.ServerPlayer) r0
            r7 = r0
            r0 = r7
            boolean r0 = r0.hasDisconnected()
            if (r0 == 0) goto L6d
        L36:
            r0 = r5
            net.minecraft.world.inventory.MerchantContainer r0 = r0.tradeContainer
            r1 = 0
            net.minecraft.world.item.ItemStack r0 = r0.removeItemNoUpdate(r1)
            r8 = r0
            r0 = r8
            boolean r0 = r0.isEmpty()
            if (r0 != 0) goto L50
            r0 = r6
            r1 = r8
            r2 = 0
            net.minecraft.util.Prediction r3 = net.minecraft.util.Prediction.SERVER_ONLY
            net.minecraft.world.entity.item.ItemEntity r0 = r0.drop(r1, r2, r3)
        L50:
            r0 = r5
            net.minecraft.world.inventory.MerchantContainer r0 = r0.tradeContainer
            r1 = 1
            net.minecraft.world.item.ItemStack r0 = r0.removeItemNoUpdate(r1)
            r8 = r0
            r0 = r8
            boolean r0 = r0.isEmpty()
            if (r0 != 0) goto L6a
            r0 = r6
            r1 = r8
            r2 = 0
            net.minecraft.util.Prediction r3 = net.minecraft.util.Prediction.SERVER_ONLY
            net.minecraft.world.entity.item.ItemEntity r0 = r0.drop(r1, r2, r3)
        L6a:
            goto L98
        L6d:
            r0 = r6
            boolean r0 = r0 instanceof net.minecraft.server.level.ServerPlayer
            if (r0 == 0) goto L98
            r0 = r6
            net.minecraft.world.entity.player.Inventory r0 = r0.getInventory()
            r1 = r5
            net.minecraft.world.inventory.MerchantContainer r1 = r1.tradeContainer
            r2 = 0
            net.minecraft.world.item.ItemStack r1 = r1.removeItemNoUpdate(r2)
            net.minecraft.util.Prediction r2 = net.minecraft.util.Prediction.SERVER_ONLY
            r0.placeItemBackInInventory(r1, r2)
            r0 = r6
            net.minecraft.world.entity.player.Inventory r0 = r0.getInventory()
            r1 = r5
            net.minecraft.world.inventory.MerchantContainer r1 = r1.tradeContainer
            r2 = 1
            net.minecraft.world.item.ItemStack r1 = r1.removeItemNoUpdate(r2)
            net.minecraft.util.Prediction r2 = net.minecraft.util.Prediction.SERVER_ONLY
            r0.placeItemBackInInventory(r1, r2)
        L98:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.inventory.MerchantMenu.removed(net.minecraft.world.entity.player.Player):void");
    }

    public void tryMoveItems(final int newTradeIndex) {
        if (newTradeIndex < 0 || getOffers().size() <= newTradeIndex) {
            return;
        }
        ItemStack oldCostA = this.tradeContainer.getItem(0);
        if (!oldCostA.isEmpty()) {
            if (!moveItemStackTo(oldCostA, 3, 39, true)) {
                return;
            }
            this.tradeContainer.setItem(0, oldCostA);
        }
        ItemStack oldCostB = this.tradeContainer.getItem(1);
        if (!oldCostB.isEmpty()) {
            if (!moveItemStackTo(oldCostB, 3, 39, true)) {
                return;
            }
            this.tradeContainer.setItem(1, oldCostB);
        }
        if (this.tradeContainer.getItem(0).isEmpty() && this.tradeContainer.getItem(1).isEmpty()) {
            MerchantOffer merchantOffer = getOffers().get(newTradeIndex);
            moveFromInventoryToPaymentSlot(0, merchantOffer.getItemCostA());
            merchantOffer.getItemCostB().ifPresent(costB -> {
                moveFromInventoryToPaymentSlot(1, costB);
            });
        }
    }

    private void moveFromInventoryToPaymentSlot(final int paymentSlot, final ItemCost cost) {
        for (int i = 3; i < 39; i++) {
            ItemStack inventoryItem = this.slots.get(i).getItem();
            if (!inventoryItem.isEmpty() && cost.test(inventoryItem)) {
                ItemStack currentPaymentItem = this.tradeContainer.getItem(paymentSlot);
                if (currentPaymentItem.isEmpty() || ItemStack.isSameItemSameComponents(inventoryItem, currentPaymentItem)) {
                    int maxStackSize = inventoryItem.getMaxStackSize();
                    int moveCount = Math.min(maxStackSize - currentPaymentItem.getCount(), inventoryItem.getCount());
                    ItemStack newPaymentItem = inventoryItem.copyWithCount(currentPaymentItem.getCount() + moveCount);
                    inventoryItem.shrink(moveCount);
                    this.tradeContainer.setItem(paymentSlot, newPaymentItem);
                    if (newPaymentItem.getCount() >= maxStackSize) {
                        return;
                    }
                }
            }
        }
    }

    public void setOffers(final MerchantOffers offers) {
        this.trader.overrideOffers(offers);
        this.onTradesChanged.run();
    }

    public MerchantOffers getOffers() {
        return this.trader.getOffers();
    }

    public boolean showProgressBar() {
        return this.showProgressBar;
    }

    public void registerUpdateListener(final Runnable onTradesChanged) {
        this.onTradesChanged = onTradesChanged;
    }
}
