package net.minecraft.world.item.trading;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/item/trading/MerchantOffers.class */
public class MerchantOffers extends ArrayList<MerchantOffer> {
    public static final Codec<MerchantOffers> CODEC = MerchantOffer.CODEC.listOf().optionalFieldOf("Recipes", List.of()).xmap((v1) -> {
        return new MerchantOffers(v1);
    }, Function.identity()).codec();
    public static final StreamCodec<RegistryFriendlyByteBuf, MerchantOffers> STREAM_CODEC = MerchantOffer.STREAM_CODEC.apply(ByteBufCodecs.collection(MerchantOffers::new));

    public MerchantOffers() {
    }

    private MerchantOffers(final int initialCapacity) {
        super(initialCapacity);
    }

    private MerchantOffers(final Collection<MerchantOffer> offers) {
        super(offers);
    }

    public MerchantOffer getRecipeFor(final ItemStack buyA, final ItemStack buyB, final int selectionHint) {
        if (selectionHint > 0 && selectionHint < size()) {
            MerchantOffer offer = get(selectionHint);
            if (offer.satisfiedBy(buyA, buyB)) {
                return offer;
            }
            return null;
        }
        for (int i = 0; i < size(); i++) {
            MerchantOffer offer2 = get(i);
            if (offer2.satisfiedBy(buyA, buyB)) {
                return offer2;
            }
        }
        return null;
    }

    public MerchantOffers copy() {
        MerchantOffers offers = new MerchantOffers(size());
        Iterator<MerchantOffer> it = iterator();
        while (it.hasNext()) {
            MerchantOffer offer = it.next();
            offers.add(offer.copy());
        }
        return offers;
    }
}
