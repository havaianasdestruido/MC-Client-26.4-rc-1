package net.minecraft.advancements;

import io.netty.buffer.ByteBuf;
import java.time.Instant;
import java.util.Optional;
import net.minecraft.nbt.SnbtOperations;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/advancements/CriterionProgress.class */
public class CriterionProgress {
    public static final StreamCodec<ByteBuf, CriterionProgress> STREAM_CODEC = ByteBufCodecs.INSTANT.apply(ByteBufCodecs::optional).map(obtained -> {
        return new CriterionProgress((Instant) obtained.orElse(null));
    }, progress -> {
        return Optional.ofNullable(progress.obtained);
    });
    private Instant obtained;

    public CriterionProgress() {
    }

    public CriterionProgress(final Instant obtained) {
        this.obtained = obtained;
    }

    public boolean isDone() {
        return this.obtained != null;
    }

    public void grant() {
        this.obtained = Instant.now();
    }

    public void revoke() {
        this.obtained = null;
    }

    public Instant getObtained() {
        return this.obtained;
    }

    public String toString() {
        return "CriterionProgress{obtained=" + String.valueOf(this.obtained == null ? SnbtOperations.BUILTIN_FALSE : this.obtained) + "}";
    }
}
