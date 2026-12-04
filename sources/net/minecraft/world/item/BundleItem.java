package net.minecraft.world.item;

import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.math.Fraction;

/* loaded from: client (1).jar:net/minecraft/world/item/BundleItem.class */
public class BundleItem extends Item {
    public static final int MAX_SHOWN_GRID_ITEMS_X = 4;
    public static final int MAX_SHOWN_GRID_ITEMS_Y = 3;
    public static final int MAX_SHOWN_GRID_ITEMS = 12;
    public static final int OVERFLOWING_MAX_SHOWN_GRID_ITEMS = 11;
    private static final int FULL_BAR_COLOR = ARGB.colorFromFloat(1.0f, 1.0f, 0.33f, 0.33f);
    private static final int BAR_COLOR = ARGB.colorFromFloat(1.0f, 0.44f, 0.53f, 1.0f);
    private static final int TICKS_AFTER_FIRST_THROW = 10;
    private static final int TICKS_BETWEEN_THROWS = 2;
    private static final int TICKS_MAX_THROW_DURATION = 200;

    /*  JADX ERROR: Dependency scan failed at insn: 0x000E: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x000E: INVOKE_CUSTOM, method: net.minecraft.world.item.BundleItem.getWeightSafe(net.minecraft.world.item.component.BundleContents):org.apache.commons.lang3.math.Fraction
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
    private static org.apache.commons.lang3.math.Fraction getWeightSafe(net.minecraft.world.item.component.BundleContents r5) {
        /*
            r0 = r5
            com.mojang.serialization.DataResult r0 = r0.weight()
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r6 = r0
            r0 = 0
            r7 = r0
            r0 = r6
            r1 = r7
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r5
            r3 = -1
            r4 = r6
            r5 = 0
            r4 = r4[r5]
            java.lang.MatchException r5 = new java.lang.MatchException
            r6 = r5
            r7 = 0
            r8 = 0
            r6.<init>(r7, r8)
            throw r5
            r0 = r6
            com.mojang.serialization.DataResult$Success r0 = (com.mojang.serialization.DataResult.Success) r0
            r8 = r0
            r0 = r8
            java.lang.Object r0 = r0.value()
            org.apache.commons.lang3.math.Fraction r0 = (org.apache.commons.lang3.math.Fraction) r0
            goto L4a
            r1 = r6
            com.mojang.serialization.DataResult$Error r1 = (com.mojang.serialization.DataResult.Error) r1
            r9 = r1
            org.apache.commons.lang3.math.Fraction r1 = org.apache.commons.lang3.math.Fraction.ONE
            return r0
            r0 = 1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.BundleItem.getWeightSafe(net.minecraft.world.item.component.BundleContents):org.apache.commons.lang3.math.Fraction");
    }

    public BundleItem(final Item.Properties properties) {
        super(properties);
    }

    public static float getFullnessDisplay(final ItemStack itemStack) {
        BundleContents contents = (BundleContents) itemStack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return getWeightSafe(contents).floatValue();
    }

    /* JADX WARN: Type inference failed for: r0v7, types: [net.minecraft.world.item.component.BundleContents$Mutable] */
    @Override // net.minecraft.world.item.Item
    public boolean overrideStackedOnOther(final ItemStack self, final Slot slot, final ClickAction clickAction, final Player player) {
        BundleContents initialContents = (BundleContents) self.get(DataComponents.BUNDLE_CONTENTS);
        if (initialContents == null) {
            return false;
        }
        ItemStack other = slot.getItem();
        ?? asMutable2 = initialContents.asMutable2();
        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            if (asMutable2.tryTransfer(slot, player) > 0) {
                playInsertSound(player);
            } else {
                playInsertFailSound(player);
            }
            self.set(DataComponents.BUNDLE_CONTENTS, asMutable2.toImmutable());
            broadcastChangesOnContainerMenu(player);
            return true;
        } else if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            ItemStack itemStack = asMutable2.removeOne();
            if (itemStack != null) {
                ItemStack remainder = slot.safeInsert(itemStack);
                if (remainder.getCount() > 0) {
                    asMutable2.tryInsert(remainder);
                } else {
                    playRemoveOneSound(player);
                }
            }
            self.set(DataComponents.BUNDLE_CONTENTS, asMutable2.toImmutable());
            broadcastChangesOnContainerMenu(player);
            return true;
        } else {
            return false;
        }
    }

    /* JADX WARN: Type inference failed for: r0v6, types: [net.minecraft.world.item.component.BundleContents$Mutable] */
    @Override // net.minecraft.world.item.Item
    public boolean overrideOtherStackedOnMe(final ItemStack self, final ItemStack other, final Slot slot, final ClickAction clickAction, final Player player, final SlotAccess carriedItem) {
        ItemStack removed;
        if (clickAction == ClickAction.PRIMARY && other.isEmpty()) {
            toggleSelectedItem(self, -1);
            return false;
        }
        BundleContents initialContents = (BundleContents) self.get(DataComponents.BUNDLE_CONTENTS);
        if (initialContents == null) {
            return false;
        }
        ?? asMutable2 = initialContents.asMutable2();
        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            if (slot.allowModification(player) && asMutable2.tryInsert(other) > 0) {
                playInsertSound(player);
            } else {
                playInsertFailSound(player);
            }
            self.set(DataComponents.BUNDLE_CONTENTS, asMutable2.toImmutable());
            broadcastChangesOnContainerMenu(player);
            return true;
        } else if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            if (slot.allowModification(player) && (removed = asMutable2.removeOne()) != null) {
                playRemoveOneSound(player);
                carriedItem.set(removed);
            }
            self.set(DataComponents.BUNDLE_CONTENTS, asMutable2.toImmutable());
            broadcastChangesOnContainerMenu(player);
            return true;
        } else {
            toggleSelectedItem(self, -1);
            return false;
        }
    }

    @Override // net.minecraft.world.item.Item
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.SUCCESS;
    }

    private void dropContent(final Level level, final Player player, final ItemStack itemStack) {
        if (dropContent(itemStack, player)) {
            playDropContentsSound(level, player);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }

    @Override // net.minecraft.world.item.Item
    public boolean isBarVisible(final ItemStack stack) {
        BundleContents contents = (BundleContents) stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return getWeightSafe(contents).compareTo(Fraction.ZERO) > 0;
    }

    @Override // net.minecraft.world.item.Item
    public int getBarWidth(final ItemStack stack) {
        BundleContents contents = (BundleContents) stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return Math.min(1 + Mth.mulAndTruncate(getWeightSafe(contents), 12), 13);
    }

    @Override // net.minecraft.world.item.Item
    public int getBarColor(final ItemStack stack) {
        BundleContents contents = (BundleContents) stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return getWeightSafe(contents).compareTo(Fraction.ONE) >= 0 ? FULL_BAR_COLOR : BAR_COLOR;
    }

    /* JADX WARN: Type inference failed for: r0v5, types: [net.minecraft.world.item.component.BundleContents$Mutable] */
    public static void toggleSelectedItem(final ItemStack stack, final int selectedItem) {
        BundleContents initialContents = (BundleContents) stack.get(DataComponents.BUNDLE_CONTENTS);
        if (initialContents == null) {
            return;
        }
        ?? asMutable2 = initialContents.asMutable2();
        asMutable2.toggleSelectedItem(selectedItem);
        stack.set(DataComponents.BUNDLE_CONTENTS, asMutable2.toImmutable());
    }

    public static int getSelectedItemIndex(final ItemStack stack) {
        return ((BundleContents) stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)).getSelectedItemIndex();
    }

    public static ItemStackTemplate getSelectedItem(final ItemStack stack) {
        return ((BundleContents) stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)).getSelectedItem();
    }

    public static int getNumberOfItemsToShow(final ItemStack stack) {
        BundleContents contents = (BundleContents) stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return contents.getNumberOfItemsToShow();
    }

    private boolean dropContent(final ItemStack bundle, final Player player) {
        BundleContents contents = (BundleContents) bundle.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null || contents.isEmpty()) {
            return false;
        }
        Optional<ItemStack> itemStack = removeOneItemFromBundle(bundle, player, contents);
        if (itemStack.isPresent()) {
            player.drop(itemStack.get(), true, Prediction.PREDICTED);
            return true;
        }
        return false;
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [net.minecraft.world.item.component.BundleContents$Mutable] */
    private static Optional<ItemStack> removeOneItemFromBundle(final ItemStack self, final Player player, final BundleContents initialContents) {
        ?? asMutable2 = initialContents.asMutable2();
        ItemStack removed = asMutable2.removeOne();
        if (removed != null) {
            playRemoveOneSound(player);
            self.set(DataComponents.BUNDLE_CONTENTS, asMutable2.toImmutable());
            return Optional.of(removed);
        }
        return Optional.empty();
    }

    @Override // net.minecraft.world.item.Item
    public void onUseTick(final Level level, final LivingEntity livingEntity, final ItemStack itemStack, final int ticksRemaining) {
        if (livingEntity instanceof Player) {
            Player player = (Player) livingEntity;
            int useDuration = getUseDuration(itemStack, livingEntity);
            boolean isFirstTick = ticksRemaining == useDuration;
            if (isFirstTick || (ticksRemaining < useDuration - 10 && ticksRemaining % 2 == 0)) {
                dropContent(level, player, itemStack);
            }
        }
    }

    @Override // net.minecraft.world.item.Item
    public int getUseDuration(final ItemStack itemStack, final LivingEntity entity) {
        return 200;
    }

    @Override // net.minecraft.world.item.Item
    public ItemUseAnimation getUseAnimation(final ItemStack itemStack) {
        return ItemUseAnimation.BUNDLE;
    }

    @Override // net.minecraft.world.item.Item
    public Optional<TooltipComponent> getTooltipImage(final ItemStack bundle) {
        TooltipDisplay display = (TooltipDisplay) bundle.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        if (!display.shows(DataComponents.BUNDLE_CONTENTS)) {
            return Optional.empty();
        }
        return Optional.ofNullable((BundleContents) bundle.get(DataComponents.BUNDLE_CONTENTS)).map(BundleTooltip::new);
    }

    @Override // net.minecraft.world.item.Item
    public void onDestroyed(final ItemEntity entity) {
        BundleContents contents = (BundleContents) entity.getItem().get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null) {
            return;
        }
        entity.getItem().set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        ItemUtils.onContainerDestroyed(entity, contents.itemCopies());
    }

    private static void playRemoveOneSound(final Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + (entity.level().getRandom().nextFloat() * 0.4f));
    }

    private static void playInsertSound(final Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + (entity.level().getRandom().nextFloat() * 0.4f));
    }

    private static void playInsertFailSound(final Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT_FAIL);
    }

    private static void playDropContentsSound(final Level level, final Entity entity) {
        level.playSound((Entity) null, entity.blockPosition(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.PLAYERS, 0.8f, 0.8f + (entity.level().getRandom().nextFloat() * 0.4f));
    }

    private void broadcastChangesOnContainerMenu(final Player player) {
        AbstractContainerMenu containerMenu = player.containerMenu;
        if (containerMenu != null) {
            containerMenu.slotsChanged(player.getInventory());
        }
    }
}
