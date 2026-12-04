package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/HangingSignBlock.class */
public interface HangingSignBlock {
    Attachment attachmentPoint(BlockState state);

    static Attachment getAttachmentPoint(final BlockState blockState) {
        Block block = blockState.getBlock();
        if (block instanceof HangingSignBlock) {
            HangingSignBlock hangingSignBlock = (HangingSignBlock) block;
            return hangingSignBlock.attachmentPoint(blockState);
        }
        return Attachment.CEILING;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/HangingSignBlock$Attachment.class */
    public enum Attachment implements StringRepresentable {
        WALL("wall"),
        CEILING("ceiling"),
        CEILING_MIDDLE("ceiling_middle");
        
        public static final Codec<Attachment> CODEC = StringRepresentable.fromEnum(Attachment::values);
        private final String name;

        Attachment(final String name) {
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}
