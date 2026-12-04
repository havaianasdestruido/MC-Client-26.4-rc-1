package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.TeamArgument;
import net.minecraft.commands.arguments.TeamColorArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.TeamColor;

/* loaded from: client (1).jar:net/minecraft/server/commands/TeamCommand.class */
public class TeamCommand {
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_EXISTS = new SimpleCommandExceptionType(Component.translatable("commands.team.add.duplicate"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_EMPTY = new SimpleCommandExceptionType(Component.translatable("commands.team.empty.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_NAME = new SimpleCommandExceptionType(Component.translatable("commands.team.option.name.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_COLOR = new SimpleCommandExceptionType(Component.translatable("commands.team.option.color.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYFIRE_ENABLED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.friendlyfire.alreadyEnabled"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYFIRE_DISABLED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.friendlyfire.alreadyDisabled"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_ENABLED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.seeFriendlyInvisibles.alreadyEnabled"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_DISABLED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.seeFriendlyInvisibles.alreadyDisabled"));
    private static final SimpleCommandExceptionType ERROR_TEAM_NAMETAG_VISIBLITY_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.nametagVisibility.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_DEATH_MESSAGE_VISIBLITY_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.deathMessageVisibility.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_COLLISION_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.collisionRule.unchanged"));
    private static final CommandResponseTracker.Messages<ScoreHolder> RESPONSE_LEAVE = CommandResponseTracker.messages(holder, i -> {
        return Component.translatable("commands.team.leave.success.single", holder.getFeedbackDisplayName());
    }, holderCount, i2 -> {
        return Component.translatable("commands.team.leave.success.multiple", Integer.valueOf(holderCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<ScoreHolder, PlayerTeam> RESPONSE_JOIN = CommandResponseTracker.messages(holder, i, team -> {
        return Component.translatable("commands.team.join.success.single", holder.getFeedbackDisplayName(), team.getFormattedDisplayName());
    }, holderCount, i2, team2 -> {
        return Component.translatable("commands.team.join.success.multiple", Integer.valueOf(holderCount), team2.getFormattedDisplayName());
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("team").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("list").executes(c -> {
            return listTeams((CommandSourceStack) c.getSource());
        }).then(Commands.argument("team", TeamArgument.team()).executes(c2 -> {
            return listMembers((CommandSourceStack) c2.getSource(), TeamArgument.getTeam(c2, "team"));
        }))).then(Commands.literal("add").then(Commands.argument("team", StringArgument.word()).executes(c3 -> {
            return createTeam((CommandSourceStack) c3.getSource(), StringArgument.getString(c3, "team"));
        }).then(Commands.argument("displayName", ComponentArgument.textComponent()).executes(c4 -> {
            return createTeam((CommandSourceStack) c4.getSource(), StringArgument.getString(c4, "team"), ComponentArgument.getResolvedComponent(c4, "displayName"));
        })))).then(Commands.literal("remove").then(Commands.argument("team", TeamArgument.team()).executes(c5 -> {
            return deleteTeam((CommandSourceStack) c5.getSource(), TeamArgument.getTeam(c5, "team"));
        }))).then(Commands.literal("empty").then(Commands.argument("team", TeamArgument.team()).executes(c6 -> {
            return emptyTeam((CommandSourceStack) c6.getSource(), TeamArgument.getTeam(c6, "team"));
        }))).then(Commands.literal("join").then(Commands.argument("team", TeamArgument.team()).executes(c7 -> {
            return joinTeam((CommandSourceStack) c7.getSource(), TeamArgument.getTeam(c7, "team"), Collections.singleton(((CommandSourceStack) c7.getSource()).getEntityOrException()));
        }).then(Commands.argument("members", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).executes(c8 -> {
            return joinTeam((CommandSourceStack) c8.getSource(), TeamArgument.getTeam(c8, "team"), ScoreHolderArgument.getNames(c8, "members", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD));
        })))).then(Commands.literal("leave").then(Commands.argument("members", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).executes(c9 -> {
            return leaveTeam((CommandSourceStack) c9.getSource(), ScoreHolderArgument.getNames(c9, "members", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD));
        }))).then(Commands.literal("modify").then(Commands.argument("team", TeamArgument.team()).then(Commands.literal("displayName").then(Commands.argument("displayName", ComponentArgument.textComponent()).executes(c10 -> {
            return setDisplayName((CommandSourceStack) c10.getSource(), TeamArgument.getTeam(c10, "team"), ComponentArgument.getResolvedComponent(c10, "displayName"));
        }))).then(Commands.literal("color").then(Commands.literal("reset").executes(c11 -> {
            return clearColor((CommandSourceStack) c11.getSource(), TeamArgument.getTeam(c11, "team"));
        })).then(Commands.argument("value", TeamColorArgument.teamColor()).executes(c12 -> {
            return setColor((CommandSourceStack) c12.getSource(), TeamArgument.getTeam(c12, "team"), TeamColorArgument.getTeamColor(c12, "value"));
        }))).then(Commands.literal("friendlyFire").then(Commands.argument("allowed", BooleanArgument.bool()).executes(c13 -> {
            return setFriendlyFire((CommandSourceStack) c13.getSource(), TeamArgument.getTeam(c13, "team"), BooleanArgument.getBool(c13, "allowed"));
        }))).then(Commands.literal("seeFriendlyInvisibles").then(Commands.argument("allowed", BooleanArgument.bool()).executes(c14 -> {
            return setFriendlySight((CommandSourceStack) c14.getSource(), TeamArgument.getTeam(c14, "team"), BooleanArgument.getBool(c14, "allowed"));
        }))).then(Commands.literal("nametagVisibility").then(Commands.literal("never").executes(c15 -> {
            return setNameTagVisibility((CommandSourceStack) c15.getSource(), TeamArgument.getTeam(c15, "team"), Team.Visibility.NEVER);
        })).then(Commands.literal("hideForOtherTeams").executes(c16 -> {
            return setNameTagVisibility((CommandSourceStack) c16.getSource(), TeamArgument.getTeam(c16, "team"), Team.Visibility.HIDE_FOR_OTHER_TEAMS);
        })).then(Commands.literal("hideForOwnTeam").executes(c17 -> {
            return setNameTagVisibility((CommandSourceStack) c17.getSource(), TeamArgument.getTeam(c17, "team"), Team.Visibility.HIDE_FOR_OWN_TEAM);
        })).then(Commands.literal("always").executes(c18 -> {
            return setNameTagVisibility((CommandSourceStack) c18.getSource(), TeamArgument.getTeam(c18, "team"), Team.Visibility.ALWAYS);
        }))).then(Commands.literal("deathMessageVisibility").then(Commands.literal("never").executes(c19 -> {
            return setDeathMessageVisibility((CommandSourceStack) c19.getSource(), TeamArgument.getTeam(c19, "team"), Team.Visibility.NEVER);
        })).then(Commands.literal("hideForOtherTeams").executes(c20 -> {
            return setDeathMessageVisibility((CommandSourceStack) c20.getSource(), TeamArgument.getTeam(c20, "team"), Team.Visibility.HIDE_FOR_OTHER_TEAMS);
        })).then(Commands.literal("hideForOwnTeam").executes(c21 -> {
            return setDeathMessageVisibility((CommandSourceStack) c21.getSource(), TeamArgument.getTeam(c21, "team"), Team.Visibility.HIDE_FOR_OWN_TEAM);
        })).then(Commands.literal("always").executes(c22 -> {
            return setDeathMessageVisibility((CommandSourceStack) c22.getSource(), TeamArgument.getTeam(c22, "team"), Team.Visibility.ALWAYS);
        }))).then(Commands.literal("collisionRule").then(Commands.literal("never").executes(c23 -> {
            return setCollision((CommandSourceStack) c23.getSource(), TeamArgument.getTeam(c23, "team"), Team.CollisionRule.NEVER);
        })).then(Commands.literal("pushOwnTeam").executes(c24 -> {
            return setCollision((CommandSourceStack) c24.getSource(), TeamArgument.getTeam(c24, "team"), Team.CollisionRule.PUSH_OWN_TEAM);
        })).then(Commands.literal("pushOtherTeams").executes(c25 -> {
            return setCollision((CommandSourceStack) c25.getSource(), TeamArgument.getTeam(c25, "team"), Team.CollisionRule.PUSH_OTHER_TEAMS);
        })).then(Commands.literal("always").executes(c26 -> {
            return setCollision((CommandSourceStack) c26.getSource(), TeamArgument.getTeam(c26, "team"), Team.CollisionRule.ALWAYS);
        }))).then(Commands.literal("prefix").then(Commands.argument("prefix", ComponentArgument.textComponent()).executes(c27 -> {
            return setPrefix((CommandSourceStack) c27.getSource(), TeamArgument.getTeam(c27, "team"), ComponentArgument.getResolvedComponent(c27, "prefix"));
        }))).then(Commands.literal("suffix").then(Commands.argument("suffix", ComponentArgument.textComponent()).executes(c28 -> {
            return setSuffix((CommandSourceStack) c28.getSource(), TeamArgument.getTeam(c28, "team"), ComponentArgument.getResolvedComponent(c28, "suffix"));
        }))))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int leaveTeam(final CommandSourceStack source, final Collection<? extends ScoreHolder> members) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder member : members) {
            tracker.track((CommandResponseTracker<ScoreHolder>) member, scoreboard.removePlayerFromTeam(member.getScoreboardName()));
        }
        return tracker.sendFeedback(source, true, RESPONSE_LEAVE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int joinTeam(final CommandSourceStack source, final PlayerTeam team, final Collection<? extends ScoreHolder> members) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder member : members) {
            tracker.track((CommandResponseTracker<ScoreHolder>) member, scoreboard.addPlayerToTeam(member.getScoreboardName(), team));
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ScoreHolder, CommandResponseTracker.MessagesWithArg<ScoreHolder, PlayerTeam>>) RESPONSE_JOIN, (CommandResponseTracker.MessagesWithArg<ScoreHolder, PlayerTeam>) team);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setNameTagVisibility(final CommandSourceStack source, final PlayerTeam team, final Team.Visibility visibility) throws CommandSyntaxException {
        if (team.getNameTagVisibility() == visibility) {
            throw ERROR_TEAM_NAMETAG_VISIBLITY_UNCHANGED.create();
        }
        team.setNameTagVisibility(visibility);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.nametagVisibility.success", team.getFormattedDisplayName(), visibility.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setDeathMessageVisibility(final CommandSourceStack source, final PlayerTeam team, final Team.Visibility visibility) throws CommandSyntaxException {
        if (team.getDeathMessageVisibility() == visibility) {
            throw ERROR_TEAM_DEATH_MESSAGE_VISIBLITY_UNCHANGED.create();
        }
        team.setDeathMessageVisibility(visibility);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.deathMessageVisibility.success", team.getFormattedDisplayName(), visibility.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setCollision(final CommandSourceStack source, final PlayerTeam team, final Team.CollisionRule collision) throws CommandSyntaxException {
        if (team.getCollisionRule() == collision) {
            throw ERROR_TEAM_COLLISION_UNCHANGED.create();
        }
        team.setCollisionRule(collision);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.collisionRule.success", team.getFormattedDisplayName(), collision.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setFriendlySight(final CommandSourceStack source, final PlayerTeam team, final boolean allowed) throws CommandSyntaxException {
        if (team.canSeeFriendlyInvisibles() == allowed) {
            if (allowed) {
                throw ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_ENABLED.create();
            }
            throw ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_DISABLED.create();
        }
        team.setSeeFriendlyInvisibles(allowed);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.seeFriendlyInvisibles." + (allowed ? "enabled" : "disabled"), team.getFormattedDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setFriendlyFire(final CommandSourceStack source, final PlayerTeam team, final boolean allowed) throws CommandSyntaxException {
        if (team.isAllowFriendlyFire() == allowed) {
            if (allowed) {
                throw ERROR_TEAM_ALREADY_FRIENDLYFIRE_ENABLED.create();
            }
            throw ERROR_TEAM_ALREADY_FRIENDLYFIRE_DISABLED.create();
        }
        team.setAllowFriendlyFire(allowed);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.friendlyfire." + (allowed ? "enabled" : "disabled"), team.getFormattedDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setDisplayName(final CommandSourceStack source, final PlayerTeam team, final Component displayName) throws CommandSyntaxException {
        if (team.getDisplayName().equals(displayName)) {
            throw ERROR_TEAM_ALREADY_NAME.create();
        }
        team.setDisplayName(displayName);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.name.success", team.getFormattedDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setColor(final CommandSourceStack source, final PlayerTeam team, final TeamColor color) throws CommandSyntaxException {
        Optional<TeamColor> currentColor = team.getColor();
        if (currentColor.isPresent() && currentColor.get().equals(color)) {
            throw ERROR_TEAM_ALREADY_COLOR.create();
        }
        team.setColor(Optional.of(color));
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.color.success", team.getFormattedDisplayName(), color.getSerializedName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clearColor(final CommandSourceStack source, final PlayerTeam team) throws CommandSyntaxException {
        Optional<TeamColor> currentColor = team.getColor();
        if (currentColor.isEmpty()) {
            throw ERROR_TEAM_ALREADY_COLOR.create();
        }
        team.setColor(Optional.empty());
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.color.clear.success", team.getFormattedDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int emptyTeam(final CommandSourceStack source, final PlayerTeam team) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        Collection<String> members = List.copyOf(team.getPlayers());
        if (members.isEmpty()) {
            throw ERROR_TEAM_ALREADY_EMPTY.create();
        }
        for (String member : members) {
            scoreboard.removePlayerFromTeam(member, team);
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.empty.success", Integer.valueOf(members.size()), team.getFormattedDisplayName());
        }, true);
        return members.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int deleteTeam(final CommandSourceStack source, final PlayerTeam team) {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        scoreboard.removePlayerTeam(team);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.remove.success", team.getFormattedDisplayName());
        }, true);
        return scoreboard.getPlayerTeams().size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int createTeam(final CommandSourceStack source, final String name) throws CommandSyntaxException {
        return createTeam(source, name, Component.literal(name));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int createTeam(final CommandSourceStack source, final String name, final Component displayName) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        if (scoreboard.getPlayerTeam(name) != null) {
            throw ERROR_TEAM_ALREADY_EXISTS.create();
        }
        PlayerTeam team = scoreboard.addPlayerTeam(name);
        team.setDisplayName(displayName);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.add.success", team.getFormattedDisplayName());
        }, true);
        return scoreboard.getPlayerTeams().size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listMembers(final CommandSourceStack source, final PlayerTeam team) {
        Collection<String> members = team.getPlayers();
        if (members.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.team.list.members.empty", team.getFormattedDisplayName());
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.team.list.members.success", team.getFormattedDisplayName(), Integer.valueOf(members.size()), ComponentUtils.formatList(members));
            }, false);
        }
        return members.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listTeams(final CommandSourceStack source) {
        Collection<PlayerTeam> teams = source.getServer().getScoreboard().getPlayerTeams();
        if (teams.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.team.list.teams.empty");
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.team.list.teams.success", Integer.valueOf(teams.size()), ComponentUtils.formatList(teams, (v0) -> {
                    return v0.getFormattedDisplayName();
                }));
            }, false);
        }
        return teams.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setPrefix(final CommandSourceStack source, final PlayerTeam team, final Component prefix) {
        team.setPlayerPrefix(prefix);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.prefix.success", prefix);
        }, false);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setSuffix(final CommandSourceStack source, final PlayerTeam team, final Component suffix) {
        team.setPlayerSuffix(suffix);
        source.sendSuccess(() -> {
            return Component.translatable("commands.team.option.suffix.success", suffix);
        }, false);
        return 1;
    }
}
