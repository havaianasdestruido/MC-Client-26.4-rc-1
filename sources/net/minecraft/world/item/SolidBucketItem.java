package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/world/item/SolidBucketItem.class */
public class SolidBucketItem extends BlockItem implements DispensibleContainerItem {
    private final Holder<SoundEvent> placeSound;

    public SolidBucketItem(final Block content, final Holder<SoundEvent> placeSound, final Item.Properties properties) {
        super(content, properties);
        this.placeSound = placeSound;
    }

    @Override // net.minecraft.world.item.BlockItem, net.minecraft.world.item.Item
    public InteractionResult useOn(final UseOnContext context) {
        InteractionResult placeResult = super.useOn(context);
        Player player = context.getPlayer();
        if (placeResult.consumesAction() && player != null) {
            player.setItemInHand(context.getHand(), BucketItem.getEmptySuccessItem(context.getItemInHand(), player));
        }
        return placeResult;
    }

    @Override // net.minecraft.world.item.BlockItem
    protected Holder<SoundEvent> getPlaceSound(final BlockSoundSet blockSoundSet) {
        return this.placeSound;
    }

    @Override // net.minecraft.world.item.DispensibleContainerItem
    public boolean emptyContents(final LivingEntity user, final Level level, final BlockPos pos, final BlockHitResult hitResult) {
        if (level.isInWorldBounds(pos) && level.isEmptyBlock(pos)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, getBlock().defaultBlockState());
            }
            level.gameEvent(user, GameEvent.FLUID_PLACE, pos);
            level.playSound(user, pos, this.placeSound, SoundSource.BLOCKS);
            return true;
        }
        return false;
    }
}
