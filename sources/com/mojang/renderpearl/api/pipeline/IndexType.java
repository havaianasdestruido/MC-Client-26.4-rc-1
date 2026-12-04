package com.mojang.renderpearl.api.pipeline;

import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/IndexType.class */
public enum IndexType {
    SHORT(2),
    INT(4);
    
    public final int bytes;

    IndexType(final int bytes) {
        this.bytes = bytes;
    }

    public static IndexType least(final int length) {
        if ((length & CommonColors.RED) != 0) {
            return INT;
        }
        return SHORT;
    }
}
