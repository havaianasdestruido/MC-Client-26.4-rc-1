package net.minecraft.commands.arguments.selector;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.CompilableString;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/selector/EntitySelector.class */
public class EntitySelector {
    public static final int INFINITE = Integer.MAX_VALUE;
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_ARBITRARY = p, c -> {
    };
    private static final EntityTypeTest<Entity, ?> ANY_TYPE = new EntityTypeTest<Entity, Entity>() { // from class: net.minecraft.commands.arguments.selector.EntitySelector.1
        @Override // net.minecraft.world.level.entity.EntityTypeTest
        public Entity tryCast(final Entity entity) {
            return entity;
        }

        @Override // net.minecraft.world.level.entity.EntityTypeTest
        public Class<? extends Entity> getBaseClass() {
            return Entity.class;
        }
    };
    public static final Codec<CompilableString<EntitySelector>> COMPILABLE_CODEC = CompilableString.codec(new CompilableString.CommandParserHelper<EntitySelector>() { // from class: net.minecraft.commands.arguments.selector.EntitySelector.2
        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.util.CompilableString.CommandParserHelper
        public EntitySelector parse(final StringReader reader) throws CommandSyntaxException {
            return new EntitySelectorParser(reader, true).parse();
        }

        @Override // net.minecraft.util.CompilableString.CommandParserHelper
        protected String errorMessage(final String original, final CommandSyntaxException exception) {
            return "Invalid selector component: " + original + ": " + exception.getMessage();
        }
    });
    private final int maxResults;
    private final boolean includesEntities;
    private final boolean worldLimited;
    private final List<Predicate<Entity>> contextFreePredicates;
    private final MinMaxBounds.Doubles range;
    private final Function<Vec3, Vec3> position;
    private final AABB aabb;
    private final BiConsumer<Vec3, List<? extends Entity>> order;
    private final boolean currentEntity;
    private final String playerName;
    private final UUID entityUUID;
    private final EntityTypeTest<Entity, ?> type;
    private final boolean usesSelector;

    public EntitySelector(final int maxResults, final boolean includesEntities, final boolean worldLimited, final List<Predicate<Entity>> contextFreePredicates, final MinMaxBounds.Doubles range, final Function<Vec3, Vec3> position, final AABB aabb, final BiConsumer<Vec3, List<? extends Entity>> order, final boolean currentEntity, final String playerName, final UUID entityUUID, final EntityType<?> type, final boolean usesSelector) {
        this.maxResults = maxResults;
        this.includesEntities = includesEntities;
        this.worldLimited = worldLimited;
        this.contextFreePredicates = contextFreePredicates;
        this.range = range;
        this.position = position;
        this.aabb = aabb;
        this.order = order;
        this.currentEntity = currentEntity;
        this.playerName = playerName;
        this.entityUUID = entityUUID;
        this.type = type == null ? ANY_TYPE : type;
        this.usesSelector = usesSelector;
    }

    public int getMaxResults() {
        return this.maxResults;
    }

    public boolean includesEntities() {
        return this.includesEntities;
    }

    public boolean isSelfSelector() {
        return this.currentEntity;
    }

    public boolean isWorldLimited() {
        return this.worldLimited;
    }

    public boolean usesSelector() {
        return this.usesSelector;
    }

    private void checkPermissions(final PermissionSetSupplier sender) throws CommandSyntaxException {
        if (this.usesSelector && !sender.permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS)) {
            throw EntityArgument.ERROR_SELECTORS_NOT_ALLOWED.create();
        }
    }

    public Stream<? extends Entity> findSuggestions(final MinecraftServer server, final SuggestionContext sender) throws CommandSyntaxException {
        Stream<? extends Entity> entities = findEntitySuggestions(server, sender);
        return this.includesEntities ? entities : entities.filter(e -> {
            return e instanceof Player;
        });
    }

    private Stream<? extends Entity> findEntitySuggestions(final MinecraftServer server, final SuggestionContext sender) throws CommandSyntaxException {
        checkPermissions(sender);
        if (this.playerName != null) {
            ServerPlayer result = server.getPlayerList().getPlayerByName(this.playerName);
            if (result == null) {
                return Stream.of((Object[]) new Entity[0]);
            }
            return Stream.of(result);
        } else if (this.entityUUID != null) {
            Iterator<ServerLevel> it = server.getAllLevels().iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                ServerLevel level = it.next();
                Entity entity = level.getEntity(this.entityUUID);
                if (entity != null) {
                    if (entity.getType().isEnabled(sender.enabledFeatures())) {
                        return Stream.of(entity);
                    }
                }
            }
            return Stream.of((Object[]) new Entity[0]);
        } else {
            Vec3 pos = this.position.apply(sender.position());
            AABB absoluteAabb = getAbsoluteAabb(pos);
            if (this.currentEntity) {
                Predicate<Entity> predicate = getPredicate(pos, absoluteAabb, null);
                Entity currentEntity = sender.entity();
                if (currentEntity != null && predicate.test(currentEntity)) {
                    return Stream.of(currentEntity);
                }
                return Stream.of((Object[]) new Entity[0]);
            }
            Predicate<Entity> predicate2 = getPredicate(pos, absoluteAabb, sender.enabledFeatures());
            ObjectArrayList objectArrayList = new ObjectArrayList();
            if (isWorldLimited()) {
                Level level2 = sender.level();
                if (level2 instanceof ServerLevel) {
                    ServerLevel serverLevel = (ServerLevel) level2;
                    addEntities(objectArrayList, serverLevel, absoluteAabb, predicate2);
                } else {
                    return Stream.of((Object[]) new Entity[0]);
                }
            } else {
                for (ServerLevel level3 : server.getAllLevels()) {
                    addEntities(objectArrayList, level3, absoluteAabb, predicate2);
                }
            }
            List<Entity> entities = sortAndLimit(pos, objectArrayList);
            return entities.stream();
        }
    }

    public Entity findSingleEntity(final CommandSourceStack sender) throws CommandSyntaxException {
        checkPermissions(sender);
        List<? extends Entity> entities = findEntities(sender);
        if (entities.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
        }
        if (entities.size() > 1) {
            throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.create();
        }
        return (Entity) entities.getFirst();
    }

    public List<? extends Entity> findEntities(final CommandSourceStack sender) throws CommandSyntaxException {
        checkPermissions(sender);
        if (!this.includesEntities) {
            return findPlayers(sender);
        }
        MinecraftServer server = sender.getServer();
        if (this.playerName != null) {
            ServerPlayer result = server.getPlayerList().getPlayerByName(this.playerName);
            if (result == null) {
                return List.of();
            }
            return List.of(result);
        } else if (this.entityUUID != null) {
            Iterator<ServerLevel> it = server.getAllLevels().iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                ServerLevel level = it.next();
                Entity entity = level.getEntity(this.entityUUID);
                if (entity != null) {
                    if (entity.getType().isEnabled(sender.enabledFeatures())) {
                        return List.of(entity);
                    }
                }
            }
            return List.of();
        } else {
            Vec3 pos = this.position.apply(sender.getPosition());
            AABB absoluteAabb = getAbsoluteAabb(pos);
            if (this.currentEntity) {
                Predicate<Entity> predicate = getPredicate(pos, absoluteAabb, null);
                if (sender.getEntity() != null && predicate.test(sender.getEntity())) {
                    return List.of(sender.getEntity());
                }
                return List.of();
            }
            Predicate<Entity> predicate2 = getPredicate(pos, absoluteAabb, sender.enabledFeatures());
            ObjectArrayList objectArrayList = new ObjectArrayList();
            if (isWorldLimited()) {
                addEntities(objectArrayList, sender.getLevel(), absoluteAabb, predicate2);
            } else {
                for (ServerLevel level2 : server.getAllLevels()) {
                    addEntities(objectArrayList, level2, absoluteAabb, predicate2);
                }
            }
            return sortAndLimit(pos, objectArrayList);
        }
    }

    private void addEntities(final List<Entity> result, final ServerLevel level, final AABB absoluteAABB, final Predicate<Entity> predicate) {
        int limit = getResultLimit();
        if (result.size() >= limit) {
            return;
        }
        if (absoluteAABB != null) {
            level.getEntities(this.type, absoluteAABB, predicate, result, limit);
        } else {
            level.getEntities(this.type, predicate, result, limit);
        }
    }

    private int getResultLimit() {
        if (this.order == ORDER_ARBITRARY) {
            return this.maxResults;
        }
        return Integer.MAX_VALUE;
    }

    public ServerPlayer findSinglePlayer(final CommandSourceStack sender) throws CommandSyntaxException {
        checkPermissions(sender);
        List<ServerPlayer> players = findPlayers(sender);
        if (players.size() != 1) {
            throw EntityArgument.NO_PLAYERS_FOUND.create();
        }
        return (ServerPlayer) players.getFirst();
    }

    public List<ServerPlayer> findPlayers(final CommandSourceStack sender) throws CommandSyntaxException {
        List<ServerPlayer> result;
        checkPermissions(sender);
        MinecraftServer server = sender.getServer();
        if (this.playerName != null) {
            ServerPlayer result2 = server.getPlayerList().getPlayerByName(this.playerName);
            if (result2 == null) {
                return List.of();
            }
            return List.of(result2);
        } else if (this.entityUUID != null) {
            ServerPlayer result3 = server.getPlayerList().getPlayer(this.entityUUID);
            if (result3 == null) {
                return List.of();
            }
            return List.of(result3);
        } else {
            Vec3 pos = this.position.apply(sender.getPosition());
            AABB absoluteAabb = getAbsoluteAabb(pos);
            Predicate<Entity> predicate = getPredicate(pos, absoluteAabb, null);
            if (this.currentEntity) {
                Entity entity = sender.getEntity();
                if (entity instanceof ServerPlayer) {
                    ServerPlayer player = (ServerPlayer) entity;
                    if (predicate.test(player)) {
                        return List.of(player);
                    }
                }
                return List.of();
            }
            int limit = getResultLimit();
            if (isWorldLimited()) {
                result = sender.getLevel().getPlayers(predicate, limit);
            } else {
                result = new ObjectArrayList<>();
                for (ServerPlayer player2 : server.getPlayerList().getPlayers()) {
                    if (predicate.test(player2)) {
                        result.add(player2);
                        if (result.size() >= limit) {
                            return result;
                        }
                    }
                }
            }
            return sortAndLimit(pos, result);
        }
    }

    private AABB getAbsoluteAabb(final Vec3 pos) {
        if (this.aabb != null) {
            return this.aabb.move(pos);
        }
        return null;
    }

    private Predicate<Entity> getPredicate(final Vec3 pos, final AABB absoluteAabb, final FeatureFlagSet enabledFeatures) {
        ObjectArrayList objectArrayList;
        boolean filterFeatures = enabledFeatures != null;
        boolean filterAabb = absoluteAabb != null;
        boolean filterRange = this.range != null;
        int extraCount = (filterFeatures ? 1 : 0) + (filterAabb ? 1 : 0) + (filterRange ? 1 : 0);
        if (extraCount == 0) {
            objectArrayList = this.contextFreePredicates;
        } else {
            ObjectArrayList objectArrayList2 = new ObjectArrayList(this.contextFreePredicates.size() + extraCount);
            objectArrayList2.addAll(this.contextFreePredicates);
            if (filterFeatures) {
                objectArrayList2.add(e -> {
                    return e.getType().isEnabled(enabledFeatures);
                });
            }
            if (filterAabb) {
                objectArrayList2.add(e2 -> {
                    return absoluteAabb.intersects(e2.getBoundingBox());
                });
            }
            if (filterRange) {
                objectArrayList2.add(e3 -> {
                    return this.range.matchesSqr(e3.distanceToSqr(pos));
                });
            }
            objectArrayList = objectArrayList2;
        }
        return Util.allOf((List) objectArrayList);
    }

    private <T extends Entity> List<T> sortAndLimit(final Vec3 pos, final List<T> result) {
        if (result.size() > 1) {
            this.order.accept(pos, result);
        }
        return result.subList(0, Math.min(this.maxResults, result.size()));
    }

    public static Component joinNames(final List<? extends Entity> entities) {
        return ComponentUtils.formatList(entities, (v0) -> {
            return v0.getDisplayName();
        });
    }
}
