package net.minecraft.client.gui.components.debug;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugScreenEntryStatus.class */
public enum DebugScreenEntryStatus implements StringRepresentable {
    ALWAYS_ON("alwaysOn"),
    IN_OVERLAY("inOverlay"),
    NEVER("never");
    
    public static final Codec<DebugScreenEntryStatus> CODEC = StringRepresentable.fromEnum(DebugScreenEntryStatus::values);
    private final String name;

    DebugScreenEntryStatus(final String name) {
        this.name = name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
