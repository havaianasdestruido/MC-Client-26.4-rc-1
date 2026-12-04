package net.minecraft.world.scores.criteria;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatType;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.scores.TeamColor;

/* loaded from: client (1).jar:net/minecraft/world/scores/criteria/ObjectiveCriteria.class */
public class ObjectiveCriteria {
    private static final Map<String, ObjectiveCriteria> CUSTOM_CRITERIA = new HashMap();
    private static final Map<String, ObjectiveCriteria> CRITERIA_CACHE = new HashMap();
    public static final Codec<ObjectiveCriteria> CODEC = Codec.STRING.comapFlatMap(name -> {
        return (DataResult) byName(name).map((v0) -> {
            return DataResult.success(v0);
        }).orElse(DataResult.error(() -> {
            return "No scoreboard criteria with name: " + name;
        }));
    }, (v0) -> {
        return v0.getName();
    });
    public static final ObjectiveCriteria DUMMY = registerCustom("dummy");
    public static final ObjectiveCriteria TRIGGER = registerCustom("trigger");
    public static final ObjectiveCriteria DEATH_COUNT = registerCustom("deathCount");
    public static final ObjectiveCriteria KILL_COUNT_PLAYERS = registerCustom("playerKillCount");
    public static final ObjectiveCriteria KILL_COUNT_ALL = registerCustom("totalKillCount");
    public static final ObjectiveCriteria HEALTH = registerCustom("health", true, RenderType.HEARTS);
    public static final ObjectiveCriteria FOOD = registerCustom("food", true, RenderType.INTEGER);
    public static final ObjectiveCriteria AIR = registerCustom("air", true, RenderType.INTEGER);
    public static final ObjectiveCriteria ARMOR = registerCustom("armor", true, RenderType.INTEGER);
    public static final ObjectiveCriteria EXPERIENCE = registerCustom("xp", true, RenderType.INTEGER);
    public static final ObjectiveCriteria LEVEL = registerCustom("level", true, RenderType.INTEGER);
    public static final Map<TeamColor, ObjectiveCriteria> TEAM_KILL = registerForEveryTeamColor(format -> {
        return "teamkill." + format.getSerializedName();
    });
    public static final Map<TeamColor, ObjectiveCriteria> KILLED_BY_TEAM = registerForEveryTeamColor(format -> {
        return "killedByTeam." + format.getSerializedName();
    });
    private final String name;
    private final boolean readOnly;
    private final RenderType renderType;

    private static Map<TeamColor, ObjectiveCriteria> registerForEveryTeamColor(final Function<TeamColor, String> idFactory) {
        TeamColor[] values;
        Map<TeamColor, ObjectiveCriteria> result = new EnumMap<>(TeamColor.class);
        for (TeamColor value : TeamColor.values()) {
            String id = idFactory.apply(value);
            result.put(value, registerCustom(id));
        }
        return result;
    }

    private static ObjectiveCriteria registerCustom(final String name, final boolean readOnly, final RenderType renderType) {
        ObjectiveCriteria result = new ObjectiveCriteria(name, readOnly, renderType);
        CUSTOM_CRITERIA.put(name, result);
        return result;
    }

    private static ObjectiveCriteria registerCustom(final String name) {
        return registerCustom(name, false, RenderType.INTEGER);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ObjectiveCriteria(final String name) {
        this(name, false, RenderType.INTEGER);
    }

    protected ObjectiveCriteria(final String name, final boolean readOnly, final RenderType renderType) {
        this.name = name;
        this.readOnly = readOnly;
        this.renderType = renderType;
        CRITERIA_CACHE.put(name, this);
    }

    public static Set<String> getCustomCriteriaNames() {
        return ImmutableSet.copyOf(CUSTOM_CRITERIA.keySet());
    }

    public static Optional<ObjectiveCriteria> byName(final String name) {
        ObjectiveCriteria value = CRITERIA_CACHE.get(name);
        if (value != null) {
            return Optional.of(value);
        }
        int colonPos = name.indexOf(58);
        if (colonPos < 0) {
            return Optional.empty();
        }
        return BuiltInRegistries.STAT_TYPE.getOptional(Identifier.bySeparator(name.substring(0, colonPos), '.')).flatMap(statType -> {
            return getStat(statType, Identifier.bySeparator(name.substring(colonPos + 1), '.'));
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> Optional<ObjectiveCriteria> getStat(final StatType<T> statType, final Identifier key) {
        Optional<T> optional = statType.getRegistry().getOptional(key);
        Objects.requireNonNull(statType);
        return optional.map(this::get);
    }

    public String getName() {
        return this.name;
    }

    public boolean isReadOnly() {
        return this.readOnly;
    }

    public RenderType getDefaultRenderType() {
        return this.renderType;
    }

    /* loaded from: client (1).jar:net/minecraft/world/scores/criteria/ObjectiveCriteria$RenderType.class */
    public enum RenderType implements StringRepresentable {
        INTEGER("integer"),
        HEARTS("hearts");
        
        private final String id;
        public static final StringRepresentable.EnumCodec<RenderType> CODEC = StringRepresentable.fromEnum(RenderType::values);

        RenderType(final String id) {
            this.id = id;
        }

        public String getId() {
            return this.id;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.id;
        }

        public static RenderType byId(final String key) {
            return (RenderType) CODEC.byName(key, INTEGER);
        }
    }
}
