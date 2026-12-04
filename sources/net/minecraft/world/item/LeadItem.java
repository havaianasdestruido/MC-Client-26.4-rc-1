package net.minecraft.world.item;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/item/LeadItem.class */
public class LeadItem extends Item {
    public LeadItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.Item
    public InteractionResult useOn(final UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.is((TagKey) BlockTags.FENCES)) {
            Player player = context.getPlayer();
            if (!level.isClientSide() && player != null) {
                return bindPlayerMobs(player, level, pos);
            }
        }
        return InteractionResult.PASS;
    }

    public static InteractionResult bindPlayerMobs(final Player player, final Level level, final BlockPos pos) {
        List<Leashable> entitiesToLeash = Leashable.leashableInArea(level, Vec3.atCenterOf(pos), l -> {
            return l.getLeashHolder() == player;
        });
        if (entitiesToLeash.isEmpty()) {
            return InteractionResult.PASS;
        }
        Optional<LeashFenceKnotEntity> existingKnot = LeashFenceKnotEntity.getKnot(level, pos);
        LeashFenceKnotEntity activeKnot = existingKnot.orElseGet(() -> {
            return LeashFenceKnotEntity.createKnot(level, pos);
        });
        boolean anyLeashed = false;
        for (Leashable leashable : entitiesToLeash) {
            if (leashable.canHaveALeashAttachedTo(activeKnot)) {
                leashable.setLeashedTo(activeKnot, true);
                anyLeashed = true;
            }
        }
        if (anyLeashed) {
            activeKnot.playPlacementSound();
            level.gameEvent(GameEvent.BLOCK_ATTACH, pos, GameEvent.Context.of(player));
            return InteractionResult.SUCCESS_SERVER;
        }
        if (existingKnot.isEmpty()) {
            activeKnot.discard();
        }
        return InteractionResult.PASS;
    }
}
