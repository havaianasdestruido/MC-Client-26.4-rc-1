package net.minecraft.world.entity.decoration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/GlowItemFrame.class */
public class GlowItemFrame extends ItemFrame {
    public GlowItemFrame(final EntityType<? extends ItemFrame> type, final Level level) {
        super(type, level);
    }

    public GlowItemFrame(final Level level, final BlockPos pos, final Direction direction) {
        super(EntityTypes.GLOW_ITEM_FRAME, level, pos, direction);
    }

    @Override // net.minecraft.world.entity.decoration.ItemFrame
    public SoundEvent getRemoveItemSound() {
        return SoundEvents.GLOW_ITEM_FRAME_REMOVE_ITEM;
    }

    @Override // net.minecraft.world.entity.decoration.ItemFrame
    public SoundEvent getBreakSound() {
        return SoundEvents.GLOW_ITEM_FRAME_BREAK;
    }

    @Override // net.minecraft.world.entity.decoration.ItemFrame
    public SoundEvent getPlaceSound() {
        return SoundEvents.GLOW_ITEM_FRAME_PLACE;
    }

    @Override // net.minecraft.world.entity.decoration.ItemFrame
    public SoundEvent getAddItemSound() {
        return SoundEvents.GLOW_ITEM_FRAME_ADD_ITEM;
    }

    @Override // net.minecraft.world.entity.decoration.ItemFrame
    public SoundEvent getRotateItemSound() {
        return SoundEvents.GLOW_ITEM_FRAME_ROTATE_ITEM;
    }

    @Override // net.minecraft.world.entity.decoration.ItemFrame
    protected ItemStack getFrameItemStack() {
        return new ItemStack(Items.GLOW_ITEM_FRAME);
    }
}
