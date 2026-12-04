package net.minecraft.commands.arguments.selector;

import com.google.common.primitives.Doubles;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;
import net.minecraft.commands.arguments.selector.options.InvertableSetOptionState;
import net.minecraft.commands.arguments.selector.options.SetOnceOptionState;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/selector/EntitySelectorParser.class */
public class EntitySelectorParser {
    public static final char SYNTAX_SELECTOR_START = '@';
    private static final char SYNTAX_OPTIONS_START = '[';
    private static final char SYNTAX_OPTIONS_END = ']';
    public static final char SYNTAX_OPTIONS_KEY_VALUE_SEPARATOR = '=';
    private static final char SYNTAX_OPTIONS_SEPARATOR = ',';
    public static final char SYNTAX_NOT = '!';
    public static final char SYNTAX_TAG = '#';
    private static final char SELECTOR_NEAREST_PLAYER = 'p';
    private static final char SELECTOR_ALL_PLAYERS = 'a';
    private static final char SELECTOR_RANDOM_PLAYERS = 'r';
    private static final char SELECTOR_CURRENT_ENTITY = 's';
    private static final char SELECTOR_ALL_ENTITIES = 'e';
    private static final char SELECTOR_NEAREST_ENTITY = 'n';
    public static final SimpleCommandExceptionType ERROR_INVALID_NAME_OR_UUID = new SimpleCommandExceptionType(Component.translatable("argument.entity.invalid"));
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_SELECTOR_TYPE = new DynamicCommandExceptionType(type -> {
        return Component.translatableEscape("argument.entity.selector.unknown", type);
    });
    public static final SimpleCommandExceptionType ERROR_SELECTORS_NOT_ALLOWED = new SimpleCommandExceptionType(Component.translatable("argument.entity.selector.not_allowed"));
    public static final SimpleCommandExceptionType ERROR_MISSING_SELECTOR_TYPE = new SimpleCommandExceptionType(Component.translatable("argument.entity.selector.missing"));
    public static final SimpleCommandExceptionType ERROR_EXPECTED_END_OF_OPTIONS = new SimpleCommandExceptionType(Component.translatable("argument.entity.options.unterminated"));
    public static final DynamicCommandExceptionType ERROR_EXPECTED_OPTION_VALUE = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("argument.entity.options.valueless", name);
    });
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_NEAREST = p, c -> {
        c.sort(a, b -> {
            return Doubles.compare(a.distanceToSqr(p), b.distanceToSqr(p));
        });
    };
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_FURTHEST = p, c -> {
        c.sort(a, b -> {
            return Doubles.compare(b.distanceToSqr(p), a.distanceToSqr(p));
        });
    };
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_RANDOM = p, c -> {
        Collections.shuffle(c);
    };
    public static final BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> SUGGEST_NOTHING = b, s -> {
        return b.buildFuture();
    };
    private final StringReader reader;
    private final boolean allowSelectors;
    private int maxResults;
    private boolean includesEntities;
    private boolean worldLimited;
    private MinMaxBounds.Doubles distance;
    private MinMaxBounds.Ints level;
    private Double x;
    private Double y;
    private Double z;
    private Double deltaX;
    private Double deltaY;
    private Double deltaZ;
    private MinMaxBounds.FloatDegrees rotX;
    private MinMaxBounds.FloatDegrees rotY;
    private boolean currentEntity;
    private String playerName;
    private int startPosition;
    private UUID entityUUID;
    private EntityType<?> type;
    private boolean usesSelectors;
    private final List<Predicate<Entity>> predicates = new ArrayList();
    private BiConsumer<Vec3, List<? extends Entity>> order = EntitySelector.ORDER_ARBITRARY;
    private BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> suggestions = SUGGEST_NOTHING;
    private final InvertableSetOptionState nameOption = new InvertableSetOptionState();
    private final SetOnceOptionState limitedOption = new SetOnceOptionState();
    private final SetOnceOptionState sortedOption = new SetOnceOptionState();
    private final InvertableSetOptionState gamemodeOption = new InvertableSetOptionState();
    private final InvertableSetOptionState teamOption = new InvertableSetOptionState();
    private final InvertableSetOptionState typeOption = new InvertableSetOptionState();
    private final SetOnceOptionState scoresOption = new SetOnceOptionState();
    private final SetOnceOptionState advancementsOption = new SetOnceOptionState();

    public EntitySelectorParser(final StringReader reader, final boolean allowSelectors) {
        this.reader = reader;
        this.allowSelectors = allowSelectors;
    }

    public EntitySelector getSelector() {
        AABB aabb;
        Function<Vec3, Vec3> position;
        if (this.deltaX != null || this.deltaY != null || this.deltaZ != null) {
            aabb = createAabb(this.deltaX == null ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : this.deltaX.doubleValue(), this.deltaY == null ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : this.deltaY.doubleValue(), this.deltaZ == null ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : this.deltaZ.doubleValue());
        } else if (this.distance != null && this.distance.max().isPresent()) {
            double maxRange = this.distance.max().get().doubleValue();
            aabb = new AABB(-maxRange, -maxRange, -maxRange, maxRange + 1.0d, maxRange + 1.0d, maxRange + 1.0d);
        } else {
            aabb = null;
        }
        if (this.x == null && this.y == null && this.z == null) {
            position = o -> {
                return o;
            };
        } else {
            position = o2 -> {
                return new Vec3(this.x == null ? o2.x : this.x.doubleValue(), this.y == null ? o2.y : this.y.doubleValue(), this.z == null ? o2.z : this.z.doubleValue());
            };
        }
        return new EntitySelector(this.maxResults, this.includesEntities, this.worldLimited, List.copyOf(this.predicates), this.distance, position, aabb, this.order, this.currentEntity, this.playerName, this.entityUUID, this.type, this.usesSelectors);
    }

    private AABB createAabb(final double x, final double y, final double z) {
        boolean xNeg = x < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        boolean yNeg = y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        boolean zNeg = z < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        double xMin = xNeg ? x : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        double yMin = yNeg ? y : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        double zMin = zNeg ? z : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        double xMax = (xNeg ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : x) + 1.0d;
        double yMax = (yNeg ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : y) + 1.0d;
        double zMax = (zNeg ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : z) + 1.0d;
        return new AABB(xMin, yMin, zMin, xMax, yMax, zMax);
    }

    private void finalizePredicates() {
        if (this.rotX != null) {
            this.predicates.add(createRotationPredicate(this.rotX, (v0) -> {
                return v0.getXRot();
            }));
        }
        if (this.rotY != null) {
            this.predicates.add(createRotationPredicate(this.rotY, (v0) -> {
                return v0.getYRot();
            }));
        }
        if (this.level != null) {
            this.predicates.add(e -> {
                if (e instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) e;
                    if (this.level.matches(serverPlayer.experienceLevel)) {
                        return true;
                    }
                }
                return false;
            });
        }
    }

    private Predicate<Entity> createRotationPredicate(final MinMaxBounds.FloatDegrees range, final ToFloatFunction<Entity> function) {
        float min = Mth.wrapDegrees(range.min().orElse(Float.valueOf(0.0f)).floatValue());
        float max = Mth.wrapDegrees(range.max().orElse(Float.valueOf(359.0f)).floatValue());
        return e -> {
            float rotation = Mth.wrapDegrees(function.applyAsFloat(e));
            return min > max ? rotation >= min || rotation <= max : rotation >= min && rotation <= max;
        };
    }

    protected void parseSelector() throws CommandSyntaxException {
        boolean selectOnlyAlive;
        this.usesSelectors = true;
        this.suggestions = this::suggestSelector;
        if (!this.reader.canRead()) {
            throw ERROR_MISSING_SELECTOR_TYPE.createWithContext(this.reader);
        }
        int start = this.reader.getCursor();
        char type = this.reader.read();
        switch (type) {
            case 'a':
                this.maxResults = Integer.MAX_VALUE;
                this.includesEntities = false;
                this.order = EntitySelector.ORDER_ARBITRARY;
                limitToType(EntityTypes.PLAYER);
                selectOnlyAlive = false;
                break;
            case 'b':
            case 'c':
            case 'd':
            case 'f':
            case 'g':
            case 'h':
            case 'i':
            case 'j':
            case InputConstants.KEY_F16 /* 107 */:
            case 'l':
            case 'm':
            case 'o':
            case 'q':
            default:
                this.reader.setCursor(start);
                throw ERROR_UNKNOWN_SELECTOR_TYPE.createWithContext(this.reader, "@" + String.valueOf(type));
            case 'e':
                this.maxResults = Integer.MAX_VALUE;
                this.includesEntities = true;
                this.order = EntitySelector.ORDER_ARBITRARY;
                selectOnlyAlive = true;
                break;
            case 'n':
                this.maxResults = 1;
                this.includesEntities = true;
                this.order = ORDER_NEAREST;
                selectOnlyAlive = true;
                break;
            case 'p':
                this.maxResults = 1;
                this.includesEntities = false;
                this.order = ORDER_NEAREST;
                limitToType(EntityTypes.PLAYER);
                selectOnlyAlive = false;
                break;
            case 'r':
                this.maxResults = 1;
                this.includesEntities = false;
                this.order = ORDER_RANDOM;
                limitToType(EntityTypes.PLAYER);
                selectOnlyAlive = false;
                break;
            case 's':
                this.maxResults = 1;
                this.includesEntities = true;
                this.currentEntity = true;
                selectOnlyAlive = false;
                break;
        }
        if (selectOnlyAlive) {
            this.predicates.add((v0) -> {
                return v0.isAlive();
            });
        }
        this.suggestions = this::suggestOpenOptions;
        if (this.reader.canRead() && this.reader.peek() == '[') {
            this.reader.skip();
            this.suggestions = this::suggestOptionsKeyOrClose;
            parseOptions();
        }
    }

    protected void parseNameOrUUID() throws CommandSyntaxException {
        if (this.reader.canRead()) {
            this.suggestions = this::suggestName;
        }
        int start = this.reader.getCursor();
        String name = this.reader.readString();
        try {
            this.entityUUID = UUID.fromString(name);
            this.includesEntities = true;
        } catch (IllegalArgumentException e) {
            if (name.isEmpty() || name.length() > 16) {
                this.reader.setCursor(start);
                throw ERROR_INVALID_NAME_OR_UUID.createWithContext(this.reader);
            } else {
                this.includesEntities = false;
                this.playerName = name;
            }
        }
        this.maxResults = 1;
    }

    /* JADX WARN: Code restructure failed: missing block: B:25:0x00f1, code lost:
        if (r4.reader.canRead() == false) goto L28;
     */
    /* JADX WARN: Code restructure failed: missing block: B:26:0x00f4, code lost:
        r4.reader.skip();
        r4.suggestions = net.minecraft.commands.arguments.selector.EntitySelectorParser.SUGGEST_NOTHING;
     */
    /* JADX WARN: Code restructure failed: missing block: B:28:0x010f, code lost:
        throw net.minecraft.commands.arguments.selector.EntitySelectorParser.ERROR_EXPECTED_END_OF_OPTIONS.createWithContext(r4.reader);
     */
    /* JADX WARN: Code restructure failed: missing block: B:29:0x0110, code lost:
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void parseOptions() throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        /*
            Method dump skipped, instructions count: 273
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.arguments.selector.EntitySelectorParser.parseOptions():void");
    }

    public boolean shouldInvertValue() {
        this.reader.skipWhitespace();
        if (this.reader.canRead() && this.reader.peek() == '!') {
            this.reader.skip();
            this.reader.skipWhitespace();
            return true;
        }
        return false;
    }

    public boolean isTag() {
        this.reader.skipWhitespace();
        if (this.reader.canRead() && this.reader.peek() == '#') {
            this.reader.skip();
            this.reader.skipWhitespace();
            return true;
        }
        return false;
    }

    public StringReader getReader() {
        return this.reader;
    }

    public void addPredicate(final Predicate<Entity> predicate) {
        this.predicates.add(predicate);
    }

    public void setWorldLimited() {
        this.worldLimited = true;
    }

    public MinMaxBounds.Doubles getDistance() {
        return this.distance;
    }

    public void setDistance(final MinMaxBounds.Doubles distance) {
        this.distance = distance;
    }

    public MinMaxBounds.Ints getLevel() {
        return this.level;
    }

    public void setLevel(final MinMaxBounds.Ints level) {
        this.level = level;
    }

    public MinMaxBounds.FloatDegrees getRotX() {
        return this.rotX;
    }

    public void setRotX(final MinMaxBounds.FloatDegrees rotX) {
        this.rotX = rotX;
    }

    public MinMaxBounds.FloatDegrees getRotY() {
        return this.rotY;
    }

    public void setRotY(final MinMaxBounds.FloatDegrees rotY) {
        this.rotY = rotY;
    }

    public Double getX() {
        return this.x;
    }

    public Double getY() {
        return this.y;
    }

    public Double getZ() {
        return this.z;
    }

    public void setX(final double x) {
        this.x = Double.valueOf(x);
    }

    public void setY(final double y) {
        this.y = Double.valueOf(y);
    }

    public void setZ(final double z) {
        this.z = Double.valueOf(z);
    }

    public void setDeltaX(final double deltaX) {
        this.deltaX = Double.valueOf(deltaX);
    }

    public void setDeltaY(final double deltaY) {
        this.deltaY = Double.valueOf(deltaY);
    }

    public void setDeltaZ(final double deltaZ) {
        this.deltaZ = Double.valueOf(deltaZ);
    }

    public Double getDeltaX() {
        return this.deltaX;
    }

    public Double getDeltaY() {
        return this.deltaY;
    }

    public Double getDeltaZ() {
        return this.deltaZ;
    }

    public void setMaxResults(final int maxResults) {
        this.maxResults = maxResults;
    }

    public void setIncludesEntities(final boolean includesEntities) {
        this.includesEntities = includesEntities;
    }

    public BiConsumer<Vec3, List<? extends Entity>> getOrder() {
        return this.order;
    }

    public void setOrder(final BiConsumer<Vec3, List<? extends Entity>> order) {
        this.order = order;
    }

    public EntitySelector parse() throws CommandSyntaxException {
        this.startPosition = this.reader.getCursor();
        this.suggestions = this::suggestNameOrSelector;
        if (this.reader.canRead() && this.reader.peek() == '@') {
            if (!this.allowSelectors) {
                throw ERROR_SELECTORS_NOT_ALLOWED.createWithContext(this.reader);
            }
            this.reader.skip();
            parseSelector();
        } else {
            parseNameOrUUID();
        }
        finalizePredicates();
        return getSelector();
    }

    private static void fillSelectorSuggestions(final SuggestionsBuilder builder) {
        builder.suggest("@p", Component.translatable("argument.entity.selector.nearestPlayer"));
        builder.suggest("@a", Component.translatable("argument.entity.selector.allPlayers"));
        builder.suggest("@r", Component.translatable("argument.entity.selector.randomPlayer"));
        builder.suggest("@s", Component.translatable("argument.entity.selector.self"));
        builder.suggest("@e", Component.translatable("argument.entity.selector.allEntities"));
        builder.suggest("@n", Component.translatable("argument.entity.selector.nearestEntity"));
    }

    private CompletableFuture<Suggestions> suggestNameOrSelector(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        names.accept(builder);
        if (this.allowSelectors) {
            fillSelectorSuggestions(builder);
        }
        return builder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestName(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        SuggestionsBuilder sub = builder.createOffset(this.startPosition);
        names.accept(sub);
        return builder.add(sub).buildFuture();
    }

    private CompletableFuture<Suggestions> suggestSelector(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        SuggestionsBuilder sub = builder.createOffset(builder.getStart() - 1);
        fillSelectorSuggestions(sub);
        builder.add(sub);
        return builder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOpenOptions(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        builder.suggest(String.valueOf('['));
        return builder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOptionsKeyOrClose(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        builder.suggest(String.valueOf(']'));
        EntitySelectorOptions.suggestNames(this, builder);
        return builder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOptionsKey(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        EntitySelectorOptions.suggestNames(this, builder);
        return builder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOptionsNextOrClose(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        builder.suggest(String.valueOf(','));
        builder.suggest(String.valueOf(']'));
        return builder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestEquals(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        builder.suggest(String.valueOf('='));
        return builder.buildFuture();
    }

    public boolean isCurrentEntity() {
        return this.currentEntity;
    }

    public void setSuggestions(final BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> suggestions) {
        this.suggestions = suggestions;
    }

    public CompletableFuture<Suggestions> fillSuggestions(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> names) {
        return this.suggestions.apply(builder.createOffset(this.reader.getCursor()), names);
    }

    public InvertableSetOptionState nameOption() {
        return this.nameOption;
    }

    public SetOnceOptionState limitedOption() {
        return this.limitedOption;
    }

    public SetOnceOptionState sortedOption() {
        return this.sortedOption;
    }

    public InvertableSetOptionState gamemodeOption() {
        return this.gamemodeOption;
    }

    public InvertableSetOptionState teamOption() {
        return this.teamOption;
    }

    public void limitToType(final EntityType<?> type) {
        this.type = type;
    }

    public InvertableSetOptionState typeOption() {
        return this.typeOption;
    }

    public SetOnceOptionState scoresOption() {
        return this.scoresOption;
    }

    public SetOnceOptionState advancementsOption() {
        return this.advancementsOption;
    }
}
