package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/PlainSignBlock.class */
public interface PlainSignBlock {
    Attachment attachmentPoint(BlockState state);

    static Attachment getAttachmentPoint(final BlockState blockState) {
        Block block = blockState.getBlock();
        if (block instanceof PlainSignBlock) {
            PlainSignBlock plainSignBlock = (PlainSignBlock) block;
            return plainSignBlock.attachmentPoint(blockState);
        }
        return Attachment.GROUND;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/PlainSignBlock$Attachment.class */
    public enum Attachment implements StringRepresentable {
        WALL("wall"),
        GROUND("ground");
        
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
