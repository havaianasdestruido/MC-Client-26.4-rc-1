package net.minecraft.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/advancements/AdvancementProgress.class */
public class AdvancementProgress implements Comparable<AdvancementProgress> {
    private static final DateTimeFormatter OBTAINED_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
    private static final Codec<Instant> OBTAINED_TIME_CODEC = ExtraCodecs.temporalCodec(OBTAINED_TIME_FORMAT).xmap(Instant::from, instant -> {
        return instant.atZone(ZoneId.systemDefault());
    });
    private static final Codec<Map<String, CriterionProgress>> CRITERIA_CODEC = Codec.unboundedMap(Codec.STRING, OBTAINED_TIME_CODEC).xmap(map -> {
        return Util.mapValues(map, CriterionProgress::new);
    }, map2 -> {
        return (Map) map2.entrySet().stream().filter(e -> {
            return ((CriterionProgress) e.getValue()).isDone();
        }).collect(Collectors.toMap((v0) -> {
            return v0.getKey();
        }, e2 -> {
            return (Instant) Objects.requireNonNull(((CriterionProgress) e2.getValue()).getObtained());
        }));
    });
    public static final Codec<AdvancementProgress> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(CRITERIA_CODEC.optionalFieldOf("criteria", Map.of()).forGetter(a -> {
            return a.criteria;
        }), ExtraCodecs.optionalAlwaysPresentFieldOf(Codec.BOOL, "done", true).forGetter((v0) -> {
            return v0.isDone();
        })).apply(i, criteria, done -> {
            return new AdvancementProgress(new HashMap(criteria));
        });
    });
    public static final StreamCodec<ByteBuf, AdvancementProgress> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, CriterionProgress.STREAM_CODEC), a -> {
        return a.criteria;
    }, AdvancementProgress::new);
    private final Map<String, CriterionProgress> criteria;
    private AdvancementRequirements requirements;

    private AdvancementProgress(final Map<String, CriterionProgress> criteria) {
        this.requirements = AdvancementRequirements.EMPTY;
        this.criteria = criteria;
    }

    public AdvancementProgress() {
        this.requirements = AdvancementRequirements.EMPTY;
        this.criteria = new HashMap();
    }

    public void update(final AdvancementRequirements requirements) {
        Set<String> names = requirements.names();
        this.criteria.entrySet().removeIf(entry -> {
            return !names.contains(entry.getKey());
        });
        for (String name : names) {
            this.criteria.putIfAbsent(name, new CriterionProgress());
        }
        this.requirements = requirements;
    }

    public boolean isDone() {
        return this.requirements.test(this::isCriterionDone);
    }

    public boolean hasProgress() {
        for (CriterionProgress progress : this.criteria.values()) {
            if (progress.isDone()) {
                return true;
            }
        }
        return false;
    }

    public boolean grantProgress(final String name) {
        CriterionProgress progress = this.criteria.get(name);
        if (progress != null && !progress.isDone()) {
            progress.grant();
            return true;
        }
        return false;
    }

    public boolean revokeProgress(final String name) {
        CriterionProgress progress = this.criteria.get(name);
        if (progress != null && progress.isDone()) {
            progress.revoke();
            return true;
        }
        return false;
    }

    public String toString() {
        return "AdvancementProgress{criteria=" + String.valueOf(this.criteria) + ", requirements=" + String.valueOf(this.requirements) + "}";
    }

    public CriterionProgress getCriterion(final String id) {
        return this.criteria.get(id);
    }

    private boolean isCriterionDone(final String criterion) {
        CriterionProgress progress = getCriterion(criterion);
        return progress != null && progress.isDone();
    }

    public float getPercent() {
        if (this.criteria.isEmpty()) {
            return 0.0f;
        }
        float total = this.requirements.size();
        float complete = countCompletedRequirements();
        return complete / total;
    }

    public Component getProgressText() {
        int total;
        if (this.criteria.isEmpty() || (total = this.requirements.size()) <= 1) {
            return null;
        }
        int complete = countCompletedRequirements();
        return Component.translatable("advancements.progress", Integer.valueOf(complete), Integer.valueOf(total));
    }

    private int countCompletedRequirements() {
        return this.requirements.count(this::isCriterionDone);
    }

    public Iterable<String> getRemainingCriteria() {
        List<String> remaining = new ArrayList<>();
        for (Map.Entry<String, CriterionProgress> entry : this.criteria.entrySet()) {
            if (!entry.getValue().isDone()) {
                remaining.add(entry.getKey());
            }
        }
        return remaining;
    }

    public Iterable<String> getCompletedCriteria() {
        List<String> completed = new ArrayList<>();
        for (Map.Entry<String, CriterionProgress> entry : this.criteria.entrySet()) {
            if (entry.getValue().isDone()) {
                completed.add(entry.getKey());
            }
        }
        return completed;
    }

    public Instant getFirstProgressDate() {
        return (Instant) this.criteria.values().stream().map((v0) -> {
            return v0.getObtained();
        }).filter((v0) -> {
            return Objects.nonNull(v0);
        }).min(Comparator.naturalOrder()).orElse(null);
    }

    @Override // java.lang.Comparable
    public int compareTo(final AdvancementProgress o) {
        Instant ourSmallestDate = getFirstProgressDate();
        Instant theirSmallestDate = o.getFirstProgressDate();
        if (ourSmallestDate == null && theirSmallestDate != null) {
            return 1;
        }
        if (ourSmallestDate != null && theirSmallestDate == null) {
            return -1;
        }
        if (ourSmallestDate == null && theirSmallestDate == null) {
            return 0;
        }
        return ourSmallestDate.compareTo(theirSmallestDate);
    }
}
