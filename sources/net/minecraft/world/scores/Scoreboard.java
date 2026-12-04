package net.minecraft.world.scores;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/scores/Scoreboard.class */
public class Scoreboard {
    public static final String HIDDEN_SCORE_PREFIX = "#";
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Object2ObjectMap<String, Objective> objectivesByName = new Object2ObjectOpenHashMap(16, 0.5f);
    private final Reference2ObjectMap<ObjectiveCriteria, List<Objective>> objectivesByCriteria = new Reference2ObjectOpenHashMap();
    private final Map<String, PlayerScores> playerScores = new Object2ObjectOpenHashMap(16, 0.5f);
    private final Map<DisplaySlot, Objective> displayObjectives = new EnumMap(DisplaySlot.class);
    private final Object2ObjectMap<String, PlayerTeam> teamsByName = new Object2ObjectOpenHashMap();
    private final Object2ObjectMap<String, PlayerTeam> teamsByPlayer = new Object2ObjectOpenHashMap();

    public Objective getObjective(final String name) {
        return (Objective) this.objectivesByName.get(name);
    }

    public Objective addObjective(final String name, final ObjectiveCriteria criteria, final Component displayName, final ObjectiveCriteria.RenderType renderType, final boolean displayAutoUpdate, final NumberFormat numberFormat) {
        if (this.objectivesByName.containsKey(name)) {
            throw new IllegalArgumentException("An objective with the name '" + name + "' already exists!");
        }
        Objective objective = new Objective(this, name, criteria, displayName, renderType, displayAutoUpdate, numberFormat);
        ((List) this.objectivesByCriteria.computeIfAbsent(criteria, k -> {
            return new ArrayList();
        })).add(objective);
        this.objectivesByName.put(name, objective);
        onObjectiveAdded(objective);
        return objective;
    }

    public final void forAllObjectives(final ObjectiveCriteria criteria, final ScoreHolder name, final Consumer<ScoreAccess> operation) {
        ((List) this.objectivesByCriteria.getOrDefault(criteria, Collections.emptyList())).forEach(o -> {
            operation.accept(getOrCreatePlayerScore(name, o, true));
        });
    }

    private PlayerScores getOrCreatePlayerInfo(final String name) {
        return this.playerScores.computeIfAbsent(name, k -> {
            return new PlayerScores();
        });
    }

    public ScoreAccess getOrCreatePlayerScore(final ScoreHolder holder, final Objective objective) {
        return getOrCreatePlayerScore(holder, objective, false);
    }

    public ScoreAccess getOrCreatePlayerScore(final ScoreHolder scoreHolder, final Objective objective, final boolean forceWritable) {
        final boolean canModify = forceWritable || !objective.getCriteria().isReadOnly();
        PlayerScores playerScore = getOrCreatePlayerInfo(scoreHolder.getScoreboardName());
        final MutableBoolean requiresSync = new MutableBoolean();
        final Score score = playerScore.getOrCreate(objective, newScore -> {
            requiresSync.setTrue();
        });
        return new ScoreAccess(this) { // from class: net.minecraft.world.scores.Scoreboard.1
            final /* synthetic */ Scoreboard this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.scores.ScoreAccess
            public int get() {
                return score.value();
            }

            @Override // net.minecraft.world.scores.ScoreAccess
            public void set(final int value) {
                Component newDisplay;
                if (!canModify) {
                    throw new IllegalStateException("Cannot modify read-only score");
                }
                boolean hasChanged = requiresSync.isTrue();
                if (objective.displayAutoUpdate() && (newDisplay = scoreHolder.getDisplayName()) != null && !newDisplay.equals(score.display())) {
                    score.display(newDisplay);
                    hasChanged = true;
                }
                if (value != score.value()) {
                    score.value(value);
                    hasChanged = true;
                }
                if (hasChanged) {
                    sendScoreToPlayers();
                }
            }

            @Override // net.minecraft.world.scores.ScoreAccess
            public Component display() {
                return score.display();
            }

            @Override // net.minecraft.world.scores.ScoreAccess
            public void display(final Component display) {
                if (requiresSync.isTrue() || !Objects.equals(display, score.display())) {
                    score.display(display);
                    sendScoreToPlayers();
                }
            }

            @Override // net.minecraft.world.scores.ScoreAccess
            public void numberFormatOverride(final NumberFormat numberFormat) {
                score.numberFormat(numberFormat);
                sendScoreToPlayers();
            }

            @Override // net.minecraft.world.scores.ScoreAccess
            public boolean locked() {
                return score.isLocked();
            }

            @Override // net.minecraft.world.scores.ScoreAccess
            public void unlock() {
                setLocked(false);
            }

            @Override // net.minecraft.world.scores.ScoreAccess
            public void lock() {
                setLocked(true);
            }

            private void setLocked(final boolean locked) {
                score.setLocked(locked);
                if (requiresSync.isTrue()) {
                    sendScoreToPlayers();
                }
                this.this$0.onScoreLockChanged(scoreHolder, objective);
            }

            private void sendScoreToPlayers() {
                this.this$0.onScoreChanged(scoreHolder, objective, score);
                requiresSync.setFalse();
            }
        };
    }

    public ReadOnlyScoreInfo getPlayerScoreInfo(final ScoreHolder name, final Objective objective) {
        PlayerScores playerScore = this.playerScores.get(name.getScoreboardName());
        if (playerScore != null) {
            return playerScore.get(objective);
        }
        return null;
    }

    public Collection<PlayerScoreEntry> listPlayerScores(final Objective objective) {
        List<PlayerScoreEntry> result = new ArrayList<>();
        this.playerScores.forEach(player, scores -> {
            Score score = scores.get(objective);
            if (score != null) {
                result.add(new PlayerScoreEntry(player, score.value(), score.display(), score.numberFormat()));
            }
        });
        return result;
    }

    public Collection<Objective> getObjectives() {
        return this.objectivesByName.values();
    }

    public Collection<String> getObjectiveNames() {
        return this.objectivesByName.keySet();
    }

    public Collection<ScoreHolder> getTrackedPlayers() {
        return this.playerScores.keySet().stream().map(ScoreHolder::forNameOnly).toList();
    }

    public void resetAllPlayerScores(final ScoreHolder player) {
        PlayerScores removed = this.playerScores.remove(player.getScoreboardName());
        if (removed != null) {
            onPlayerRemoved(player);
        }
    }

    public void resetSinglePlayerScore(final ScoreHolder player, final Objective objective) {
        PlayerScores scores = this.playerScores.get(player.getScoreboardName());
        if (scores != null) {
            boolean hasRemoved = scores.remove(objective);
            if (scores.hasScores()) {
                if (hasRemoved) {
                    onPlayerScoreRemoved(player, objective);
                    return;
                }
                return;
            }
            PlayerScores removedPlayer = this.playerScores.remove(player.getScoreboardName());
            if (removedPlayer != null) {
                onPlayerRemoved(player);
            }
        }
    }

    public Object2IntMap<Objective> listPlayerScores(final ScoreHolder player) {
        PlayerScores scores = this.playerScores.get(player.getScoreboardName());
        return scores != null ? scores.listScores() : Object2IntMaps.emptyMap();
    }

    public void removeObjective(final Objective objective) {
        DisplaySlot[] values;
        this.objectivesByName.remove(objective.getName());
        for (DisplaySlot value : DisplaySlot.values()) {
            if (getDisplayObjective(value) == objective) {
                setDisplayObjective(value, null);
            }
        }
        List<Objective> objectives = (List) this.objectivesByCriteria.get(objective.getCriteria());
        if (objectives != null) {
            objectives.remove(objective);
        }
        for (PlayerScores playerScore : this.playerScores.values()) {
            playerScore.remove(objective);
        }
        onObjectiveRemoved(objective);
    }

    public void setDisplayObjective(final DisplaySlot slot, final Objective objective) {
        this.displayObjectives.put(slot, objective);
    }

    public Objective getDisplayObjective(final DisplaySlot slot) {
        return this.displayObjectives.get(slot);
    }

    public PlayerTeam getPlayerTeam(final String name) {
        return (PlayerTeam) this.teamsByName.get(name);
    }

    public PlayerTeam addPlayerTeam(final String name) {
        PlayerTeam team = getPlayerTeam(name);
        if (team != null) {
            LOGGER.warn("Requested creation of existing team '{}'", name);
            return team;
        }
        PlayerTeam team2 = new PlayerTeam(this, name);
        this.teamsByName.put(name, team2);
        onTeamAdded(team2);
        return team2;
    }

    public void removePlayerTeam(final PlayerTeam team) {
        this.teamsByName.remove(team.getName());
        for (String player : team.getPlayers()) {
            this.teamsByPlayer.remove(player);
        }
        onTeamRemoved(team);
    }

    public boolean addPlayerToTeam(final String player, final PlayerTeam team) {
        if (getPlayersTeam(player) != null) {
            removePlayerFromTeam(player);
        }
        this.teamsByPlayer.put(player, team);
        return team.getPlayers().add(player);
    }

    public boolean removePlayerFromTeam(final String player) {
        PlayerTeam team = getPlayersTeam(player);
        if (team != null) {
            removePlayerFromTeam(player, team);
            return true;
        }
        return false;
    }

    public void removePlayerFromTeam(final String player, final PlayerTeam team) {
        if (getPlayersTeam(player) != team) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + team.getName() + "'.");
        }
        this.teamsByPlayer.remove(player);
        team.getPlayers().remove(player);
    }

    public Collection<String> getTeamNames() {
        return this.teamsByName.keySet();
    }

    public Collection<PlayerTeam> getPlayerTeams() {
        return this.teamsByName.values();
    }

    public PlayerTeam getPlayersTeam(final String name) {
        return (PlayerTeam) this.teamsByPlayer.get(name);
    }

    public void onObjectiveAdded(final Objective objective) {
    }

    public void onObjectiveChanged(final Objective objective) {
    }

    public void onObjectiveRemoved(final Objective objective) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onScoreChanged(final ScoreHolder owner, final Objective objective, final Score score) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onScoreLockChanged(final ScoreHolder owner, final Objective objective) {
    }

    public void onPlayerRemoved(final ScoreHolder player) {
    }

    public void onPlayerScoreRemoved(final ScoreHolder player, final Objective objective) {
    }

    public void onTeamAdded(final PlayerTeam team) {
    }

    public void onTeamChanged(final PlayerTeam team) {
    }

    public void onTeamRemoved(final PlayerTeam team) {
    }

    public void entityRemoved(final Entity entity) {
        if ((entity instanceof Player) || entity.isAlive()) {
            return;
        }
        resetAllPlayerScores(entity);
        removePlayerFromTeam(entity.getScoreboardName());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<PackedScore> packPlayerScores() {
        return this.playerScores.entrySet().stream().flatMap(playerEntry -> {
            String player = (String) playerEntry.getKey();
            return ((PlayerScores) playerEntry.getValue()).listRawScores().entrySet().stream().map(entry -> {
                return new PackedScore(player, ((Objective) entry.getKey()).getName(), ((Score) entry.getValue()).pack());
            });
        }).toList();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void loadPlayerScore(final PackedScore score) {
        Objective objective = getObjective(score.objective);
        if (objective == null) {
            LOGGER.error("Unknown objective {} for name {}, ignoring", score.objective, score.owner);
        } else {
            getOrCreatePlayerInfo(score.owner).setScore(objective, new Score(score.score));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<PlayerTeam.Packed> packPlayerTeams() {
        return getPlayerTeams().stream().map((v0) -> {
            return v0.pack();
        }).toList();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void loadPlayerTeam(final PlayerTeam.Packed packed) {
        PlayerTeam team = addPlayerTeam(packed.name());
        Optional<Component> displayName = packed.displayName();
        Objects.requireNonNull(team);
        displayName.ifPresent(this::setDisplayName);
        team.setColor(packed.color());
        team.setAllowFriendlyFire(packed.allowFriendlyFire());
        team.setSeeFriendlyInvisibles(packed.seeFriendlyInvisibles());
        team.setPlayerPrefix(packed.memberNamePrefix());
        team.setPlayerSuffix(packed.memberNameSuffix());
        team.setNameTagVisibility(packed.nameTagVisibility());
        team.setDeathMessageVisibility(packed.deathMessageVisibility());
        team.setCollisionRule(packed.collisionRule());
        for (String player : packed.players()) {
            addPlayerToTeam(player, team);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<Objective.Packed> packObjectives() {
        return getObjectives().stream().map((v0) -> {
            return v0.pack();
        }).toList();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void loadObjective(final Objective.Packed objective) {
        addObjective(objective.name(), objective.criteria(), objective.displayName(), objective.renderType(), objective.displayAutoUpdate(), objective.numberFormat().orElse(null));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Map<DisplaySlot, String> packDisplaySlots() {
        DisplaySlot[] values;
        Map<DisplaySlot, String> displaySlots = new EnumMap<>(DisplaySlot.class);
        for (DisplaySlot slot : DisplaySlot.values()) {
            Objective objective = getDisplayObjective(slot);
            if (objective != null) {
                displaySlots.put(slot, objective.getName());
            }
        }
        return displaySlots;
    }

    /* loaded from: client (1).jar:net/minecraft/world/scores/Scoreboard$PackedScore.class */
    public static final class PackedScore extends Record {
        private final String owner;
        private final String objective;
        private final Score.Packed score;
        public static final Codec<PackedScore> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.STRING.fieldOf(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).forGetter((v0) -> {
                return v0.owner();
            }), Codec.STRING.fieldOf("Objective").forGetter((v0) -> {
                return v0.objective();
            }), Score.Packed.MAP_CODEC.forGetter((v0) -> {
                return v0.score();
            })).apply(i, PackedScore::new);
        });

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.scores.Scoreboard.PackedScore.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.scores.Scoreboard.PackedScore.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.scores.Scoreboard.PackedScore.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.scores.Scoreboard.PackedScore.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.scores.Scoreboard.PackedScore.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.scores.Scoreboard.PackedScore.equals(java.lang.Object):boolean");
        }

        public PackedScore(String owner, String objective, Score.Packed score) {
            this.owner = owner;
            this.objective = objective;
            this.score = score;
        }

        public String owner() {
            return this.owner;
        }

        public String objective() {
            return this.objective;
        }

        public Score.Packed score() {
            return this.score;
        }
    }
}
