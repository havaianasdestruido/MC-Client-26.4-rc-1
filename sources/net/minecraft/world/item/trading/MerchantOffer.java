package net.minecraft.world.item.trading;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/item/trading/MerchantOffer.class */
public class MerchantOffer {
    public static final Codec<MerchantOffer> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(ItemCost.CODEC.fieldOf("buy").forGetter(o -> {
            return o.baseCostA;
        }), ItemCost.CODEC.lenientOptionalFieldOf("buyB").forGetter(o2 -> {
            return o2.costB;
        }), ItemStack.CODEC.fieldOf("sell").forGetter(o3 -> {
            return o3.result;
        }), Codec.INT.lenientOptionalFieldOf("uses", 0).forGetter(o4 -> {
            return Integer.valueOf(o4.uses);
        }), Codec.INT.lenientOptionalFieldOf("maxUses", 4).forGetter(o5 -> {
            return Integer.valueOf(o5.maxUses);
        }), Codec.BOOL.lenientOptionalFieldOf("rewardExp", true).forGetter(o6 -> {
            return Boolean.valueOf(o6.rewardExp);
        }), Codec.INT.lenientOptionalFieldOf("specialPrice", 0).forGetter(o7 -> {
            return Integer.valueOf(o7.specialPriceDiff);
        }), Codec.INT.lenientOptionalFieldOf("demand", 0).forGetter(o8 -> {
            return Integer.valueOf(o8.demand);
        }), Codec.FLOAT.lenientOptionalFieldOf("priceMultiplier", Float.valueOf(0.0f)).forGetter(o9 -> {
            return Float.valueOf(o9.priceMultiplier);
        }), Codec.INT.lenientOptionalFieldOf("xp", 1).forGetter(o10 -> {
            return Integer.valueOf(o10.xp);
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10) -> {
            return new MerchantOffer(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10);
        });
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, MerchantOffer> STREAM_CODEC = StreamCodec.of(MerchantOffer::writeToStream, MerchantOffer::createFromStream);
    private final ItemCost baseCostA;
    private final Optional<ItemCost> costB;
    private final ItemStack result;
    private int uses;
    private final int maxUses;
    private final boolean rewardExp;
    private int specialPriceDiff;
    private int demand;
    private final float priceMultiplier;
    private final int xp;

    private MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int uses, final int maxUses, final boolean rewardExp, final int specialPriceDiff, final int demand, final float priceMultiplier, final int xp) {
        this.baseCostA = baseCostA;
        this.costB = costB;
        this.result = result;
        this.uses = uses;
        this.maxUses = maxUses;
        this.rewardExp = rewardExp;
        this.specialPriceDiff = specialPriceDiff;
        this.demand = demand;
        this.priceMultiplier = priceMultiplier;
        this.xp = xp;
    }

    public MerchantOffer(final ItemCost buy, final ItemStack result, final int maxUses, final int xp, final float priceMultiplier) {
        this(buy, Optional.empty(), result, maxUses, xp, priceMultiplier);
    }

    public MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int maxUses, final int xp, final float priceMultiplier) {
        this(baseCostA, costB, result, 0, maxUses, xp, priceMultiplier);
    }

    public MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int uses, final int maxUses, final int xp, final float priceMultiplier) {
        this(baseCostA, costB, result, uses, maxUses, xp, priceMultiplier, 0);
    }

    public MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int uses, final int maxUses, final int xp, final float priceMultiplier, final int demand) {
        this(baseCostA, costB, result, uses, maxUses, true, 0, demand, priceMultiplier, xp);
    }

    private MerchantOffer(final MerchantOffer offer) {
        this(offer.baseCostA, offer.costB, offer.result.copy(), offer.uses, offer.maxUses, offer.rewardExp, offer.specialPriceDiff, offer.demand, offer.priceMultiplier, offer.xp);
    }

    public ItemStack getBaseCostA() {
        return this.baseCostA.itemStack();
    }

    public ItemStack getCostA() {
        return this.baseCostA.itemStack().copyWithCount(getModifiedCostCount(this.baseCostA));
    }

    private int getModifiedCostCount(final ItemCost cost) {
        int basePrice = cost.count();
        int demandDiff = Math.max(0, Mth.floor(basePrice * this.demand * this.priceMultiplier));
        return Math.clamp(basePrice + demandDiff + this.specialPriceDiff, 1, cost.itemStack().getMaxStackSize());
    }

    public ItemStack getCostB() {
        return (ItemStack) this.costB.map((v0) -> {
            return v0.itemStack();
        }).orElse(ItemStack.EMPTY);
    }

    public ItemCost getItemCostA() {
        return this.baseCostA;
    }

    public Optional<ItemCost> getItemCostB() {
        return this.costB;
    }

    public ItemStack getResult() {
        return this.result;
    }

    public void updateDemand() {
        this.demand = (this.demand + this.uses) - (this.maxUses - this.uses);
    }

    public ItemStack assemble() {
        return this.result.copy();
    }

    public int getUses() {
        return this.uses;
    }

    public void resetUses() {
        this.uses = 0;
    }

    public int getMaxUses() {
        return this.maxUses;
    }

    public void increaseUses() {
        this.uses++;
    }

    public int getDemand() {
        return this.demand;
    }

    public void addToSpecialPriceDiff(final int add) {
        this.specialPriceDiff += add;
    }

    public void resetSpecialPriceDiff() {
        this.specialPriceDiff = 0;
    }

    public int getSpecialPriceDiff() {
        return this.specialPriceDiff;
    }

    public void setSpecialPriceDiff(final int value) {
        this.specialPriceDiff = value;
    }

    public float getPriceMultiplier() {
        return this.priceMultiplier;
    }

    public int getXp() {
        return this.xp;
    }

    public boolean isOutOfStock() {
        return this.uses >= this.maxUses;
    }

    public void setToOutOfStock() {
        this.uses = this.maxUses;
    }

    public boolean needsRestock() {
        return this.uses > 0;
    }

    public boolean shouldRewardExp() {
        return this.rewardExp;
    }

    public boolean satisfiedBy(final ItemStack buyA, final ItemStack buyB) {
        if (!this.baseCostA.test(buyA) || buyA.getCount() < getModifiedCostCount(this.baseCostA)) {
            return false;
        }
        if (this.costB.isPresent()) {
            return this.costB.get().test(buyB) && buyB.getCount() >= this.costB.get().count();
        }
        return buyB.isEmpty();
    }

    public boolean take(final ItemStack buyA, final ItemStack buyB) {
        if (!satisfiedBy(buyA, buyB)) {
            return false;
        }
        buyA.shrink(getCostA().getCount());
        if (!getCostB().isEmpty()) {
            buyB.shrink(getCostB().getCount());
            return true;
        }
        return true;
    }

    public MerchantOffer copy() {
        return new MerchantOffer(this);
    }

    private static void writeToStream(final RegistryFriendlyByteBuf output, final MerchantOffer offer) {
        ItemCost.STREAM_CODEC.encode(output, offer.getItemCostA());
        ItemStack.STREAM_CODEC.encode(output, offer.getResult());
        ItemCost.OPTIONAL_STREAM_CODEC.encode(output, offer.getItemCostB());
        output.m1854writeBoolean(offer.isOutOfStock());
        output.m1848writeInt(offer.getUses());
        output.m1848writeInt(offer.getMaxUses());
        output.m1848writeInt(offer.getXp());
        output.m1848writeInt(offer.getSpecialPriceDiff());
        output.m1843writeFloat(offer.getPriceMultiplier());
        output.m1848writeInt(offer.getDemand());
    }

    public static MerchantOffer createFromStream(final RegistryFriendlyByteBuf input) {
        ItemCost buy = ItemCost.STREAM_CODEC.decode(input);
        ItemStack sell = ItemStack.STREAM_CODEC.decode(input);
        Optional<ItemCost> buyB = ItemCost.OPTIONAL_STREAM_CODEC.decode(input);
        boolean isExhausted = input.readBoolean();
        int uses = input.readInt();
        int maxUses = input.readInt();
        int xp = input.readInt();
        int specialPriceDiff = input.readInt();
        float priceMultiplier = input.readFloat();
        int demand = input.readInt();
        MerchantOffer offer = new MerchantOffer(buy, buyB, sell, uses, maxUses, xp, priceMultiplier, demand);
        if (isExhausted) {
            offer.setToOutOfStock();
        }
        offer.setSpecialPriceDiff(specialPriceDiff);
        return offer;
    }
}
