package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/FillPlayerHead.class */
public class FillPlayerHead extends LootItemConditionalFunction.ContextUser {
    public static final MapCodec<FillPlayerHead> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(LootContext.EntityTarget.CODEC.fieldOf(SpawnData.ENTITY_TAG).forGetter(f -> {
            return f.entityTarget;
        })).apply(i, FillPlayerHead::new);
    });
    private final LootContext.EntityTarget entityTarget;

    public FillPlayerHead(final Optional<Holder<LootItemCondition>> condition, final LootContext.EntityTarget entityTarget) {
        super(condition);
        this.entityTarget = entityTarget;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.ContextUser, net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<FillPlayerHead> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.LootContextUser
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(this.entityTarget.contextParam());
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        if (itemStack.is((ItemStack) Items.PLAYER_HEAD)) {
            Object optional = context.getOptional(this.entityTarget.contextParam());
            if (optional instanceof Player) {
                Player dataDonor = (Player) optional;
                itemStack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(dataDonor.getGameProfile()));
            }
        }
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> fillPlayerHead(final LootContext.EntityTarget entityTarget) {
        return simpleBuilder(conditions -> {
            return new FillPlayerHead(conditions, entityTarget);
        });
    }
}
