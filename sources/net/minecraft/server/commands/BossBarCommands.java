package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.resources.Identifier;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/BossBarCommands.class */
public class BossBarCommands {
    private static final DynamicCommandExceptionType ERROR_ALREADY_EXISTS = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.bossbar.create.failed", id);
    });
    private static final DynamicCommandExceptionType ERROR_DOESNT_EXIST = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.bossbar.unknown", id);
    });
    private static final SimpleCommandExceptionType ERROR_NO_PLAYER_CHANGE = new SimpleCommandExceptionType(Component.translatable("commands.bossbar.set.players.unchanged"));
    private static final SimpleCommandExceptionType ERROR_NO_NAME_CHANGE = new SimpleCommandExceptionType(Component.translatable("commands.bossbar.set.name.unchanged"));
    private static final SimpleCommandExceptionType ERROR_NO_COLOR_CHANGE = new SimpleCommandExceptionType(Component.translatable("commands.bossbar.set.color.unchanged"));
    private static final SimpleCommandExceptionType ERROR_NO_STYLE_CHANGE = new SimpleCommandExceptionType(Component.translatable("commands.bossbar.set.style.unchanged"));
    private static final SimpleCommandExceptionType ERROR_NO_VALUE_CHANGE = new SimpleCommandExceptionType(Component.translatable("commands.bossbar.set.value.unchanged"));
    private static final SimpleCommandExceptionType ERROR_NO_MAX_CHANGE = new SimpleCommandExceptionType(Component.translatable("commands.bossbar.set.max.unchanged"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_HIDDEN = new SimpleCommandExceptionType(Component.translatable("commands.bossbar.set.visibility.unchanged.hidden"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_VISIBLE = new SimpleCommandExceptionType(Component.translatable("commands.bossbar.set.visibility.unchanged.visible"));
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_BOSS_BAR = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggestResource(server.getCustomBossEvents().getIds(), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("bossbar").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("add").then(Commands.argument("id", IdentifierArgument.id()).then(Commands.argument(JigsawBlockEntity.NAME, ComponentArgument.textComponent()).executes(c -> {
            return createBar((CommandSourceStack) c.getSource(), IdentifierArgument.getId(c, "id"), ComponentArgument.getResolvedComponent(c, JigsawBlockEntity.NAME));
        })))).then(Commands.literal("remove").then(Commands.argument("id", IdentifierArgument.id()).suggests(SUGGEST_BOSS_BAR).executes(c2 -> {
            return removeBar((CommandSourceStack) c2.getSource(), getBossBar(c2));
        }))).then(Commands.literal("list").executes(c3 -> {
            return listBars((CommandSourceStack) c3.getSource());
        })).then(Commands.literal("set").then(Commands.argument("id", IdentifierArgument.id()).suggests(SUGGEST_BOSS_BAR).then(Commands.literal(JigsawBlockEntity.NAME).then(Commands.argument(JigsawBlockEntity.NAME, ComponentArgument.textComponent()).executes(c4 -> {
            return setName((CommandSourceStack) c4.getSource(), getBossBar(c4), ComponentArgument.getResolvedComponent(c4, JigsawBlockEntity.NAME));
        }))).then(Commands.literal("color").then(Commands.literal("pink").executes(c5 -> {
            return setColor((CommandSourceStack) c5.getSource(), getBossBar(c5), BossEvent.BossBarColor.PINK);
        })).then(Commands.literal("blue").executes(c6 -> {
            return setColor((CommandSourceStack) c6.getSource(), getBossBar(c6), BossEvent.BossBarColor.BLUE);
        })).then(Commands.literal("red").executes(c7 -> {
            return setColor((CommandSourceStack) c7.getSource(), getBossBar(c7), BossEvent.BossBarColor.RED);
        })).then(Commands.literal("green").executes(c8 -> {
            return setColor((CommandSourceStack) c8.getSource(), getBossBar(c8), BossEvent.BossBarColor.GREEN);
        })).then(Commands.literal("yellow").executes(c9 -> {
            return setColor((CommandSourceStack) c9.getSource(), getBossBar(c9), BossEvent.BossBarColor.YELLOW);
        })).then(Commands.literal("purple").executes(c10 -> {
            return setColor((CommandSourceStack) c10.getSource(), getBossBar(c10), BossEvent.BossBarColor.PURPLE);
        })).then(Commands.literal("white").executes(c11 -> {
            return setColor((CommandSourceStack) c11.getSource(), getBossBar(c11), BossEvent.BossBarColor.WHITE);
        }))).then(Commands.literal("style").then(Commands.literal("progress").executes(c12 -> {
            return setStyle((CommandSourceStack) c12.getSource(), getBossBar(c12), BossEvent.BossBarOverlay.PROGRESS);
        })).then(Commands.literal("notched_6").executes(c13 -> {
            return setStyle((CommandSourceStack) c13.getSource(), getBossBar(c13), BossEvent.BossBarOverlay.NOTCHED_6);
        })).then(Commands.literal("notched_10").executes(c14 -> {
            return setStyle((CommandSourceStack) c14.getSource(), getBossBar(c14), BossEvent.BossBarOverlay.NOTCHED_10);
        })).then(Commands.literal("notched_12").executes(c15 -> {
            return setStyle((CommandSourceStack) c15.getSource(), getBossBar(c15), BossEvent.BossBarOverlay.NOTCHED_12);
        })).then(Commands.literal("notched_20").executes(c16 -> {
            return setStyle((CommandSourceStack) c16.getSource(), getBossBar(c16), BossEvent.BossBarOverlay.NOTCHED_20);
        }))).then(Commands.literal("value").then(Commands.argument("value", IntegerArgument.integer(0)).executes(c17 -> {
            return setValue((CommandSourceStack) c17.getSource(), getBossBar(c17), IntegerArgument.getInteger(c17, "value"));
        }))).then(Commands.literal("max").then(Commands.argument("max", IntegerArgument.integer(1)).executes(c18 -> {
            return setMax((CommandSourceStack) c18.getSource(), getBossBar(c18), IntegerArgument.getInteger(c18, "max"));
        }))).then(Commands.literal("visible").then(Commands.argument("visible", BooleanArgument.bool()).executes(c19 -> {
            return setVisible((CommandSourceStack) c19.getSource(), getBossBar(c19), BooleanArgument.getBool(c19, "visible"));
        }))).then(Commands.literal("players").executes(c20 -> {
            return setPlayers((CommandSourceStack) c20.getSource(), getBossBar(c20), Collections.emptyList());
        }).then(Commands.argument("targets", EntityArgument.players()).executes(c21 -> {
            return setPlayers((CommandSourceStack) c21.getSource(), getBossBar(c21), EntityArgument.getOptionalPlayers(c21, "targets"));
        }))))).then(Commands.literal("get").then(Commands.argument("id", IdentifierArgument.id()).suggests(SUGGEST_BOSS_BAR).then(Commands.literal("value").executes(c22 -> {
            return getValue((CommandSourceStack) c22.getSource(), getBossBar(c22));
        })).then(Commands.literal("max").executes(c23 -> {
            return getMax((CommandSourceStack) c23.getSource(), getBossBar(c23));
        })).then(Commands.literal("visible").executes(c24 -> {
            return getVisible((CommandSourceStack) c24.getSource(), getBossBar(c24));
        })).then(Commands.literal("players").executes(c25 -> {
            return getPlayers((CommandSourceStack) c25.getSource(), getBossBar(c25));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getValue(final CommandSourceStack source, final CustomBossEvent bossBar) {
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.get.value", bossBar.getDisplayName(), Integer.valueOf(bossBar.value()));
        }, true);
        return bossBar.value();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getMax(final CommandSourceStack source, final CustomBossEvent bossBar) {
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.get.max", bossBar.getDisplayName(), Integer.valueOf(bossBar.max()));
        }, true);
        return bossBar.max();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getVisible(final CommandSourceStack source, final CustomBossEvent bossBar) {
        if (bossBar.isVisible()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.bossbar.get.visible.visible", bossBar.getDisplayName());
            }, true);
            return 1;
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.get.visible.hidden", bossBar.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getPlayers(final CommandSourceStack source, final CustomBossEvent bossBar) {
        if (bossBar.getPlayers().isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.bossbar.get.players.none", bossBar.getDisplayName());
            }, true);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.bossbar.get.players.some", bossBar.getDisplayName(), Integer.valueOf(bossBar.getPlayers().size()), ComponentUtils.formatList(bossBar.getPlayers(), (v0) -> {
                    return v0.getDisplayName();
                }));
            }, true);
        }
        return bossBar.getPlayers().size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setVisible(final CommandSourceStack source, final CustomBossEvent bossBar, final boolean visible) throws CommandSyntaxException {
        if (bossBar.isVisible() == visible) {
            if (visible) {
                throw ERROR_ALREADY_VISIBLE.create();
            }
            throw ERROR_ALREADY_HIDDEN.create();
        }
        bossBar.setVisible(visible);
        if (visible) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.bossbar.set.visible.success.visible", bossBar.getDisplayName());
            }, true);
            return 0;
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.set.visible.success.hidden", bossBar.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setValue(final CommandSourceStack source, final CustomBossEvent bossBar, final int value) throws CommandSyntaxException {
        if (bossBar.value() == value) {
            throw ERROR_NO_VALUE_CHANGE.create();
        }
        bossBar.setValue(value);
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.set.value.success", bossBar.getDisplayName(), Integer.valueOf(value));
        }, true);
        return value;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setMax(final CommandSourceStack source, final CustomBossEvent bossBar, final int value) throws CommandSyntaxException {
        if (bossBar.max() == value) {
            throw ERROR_NO_MAX_CHANGE.create();
        }
        bossBar.setMax(value);
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.set.max.success", bossBar.getDisplayName(), Integer.valueOf(value));
        }, true);
        return value;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setColor(final CommandSourceStack source, final CustomBossEvent bossBar, final BossEvent.BossBarColor color) throws CommandSyntaxException {
        if (bossBar.getColor().equals(color)) {
            throw ERROR_NO_COLOR_CHANGE.create();
        }
        bossBar.setColor(color);
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.set.color.success", bossBar.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setStyle(final CommandSourceStack source, final CustomBossEvent bossBar, final BossEvent.BossBarOverlay style) throws CommandSyntaxException {
        if (bossBar.getOverlay().equals(style)) {
            throw ERROR_NO_STYLE_CHANGE.create();
        }
        bossBar.setOverlay(style);
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.set.style.success", bossBar.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setName(final CommandSourceStack source, final CustomBossEvent bossBar, final Component name) throws CommandSyntaxException {
        Component replaced = ComponentUtils.resolve(ResolutionContext.builder().withSource(source).withEntityOverride(null).build(), name);
        if (bossBar.getName().equals(replaced)) {
            throw ERROR_NO_NAME_CHANGE.create();
        }
        bossBar.setName(replaced);
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.set.name.success", bossBar.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setPlayers(final CommandSourceStack source, final CustomBossEvent bossBar, final Collection<ServerPlayer> targets) throws CommandSyntaxException {
        boolean changed = bossBar.setPlayers(targets);
        if (!changed) {
            throw ERROR_NO_PLAYER_CHANGE.create();
        }
        if (bossBar.getPlayers().isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.bossbar.set.players.success.none", bossBar.getDisplayName());
            }, true);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.bossbar.set.players.success.some", bossBar.getDisplayName(), Integer.valueOf(targets.size()), ComponentUtils.formatList(targets, (v0) -> {
                    return v0.getDisplayName();
                }));
            }, true);
        }
        return bossBar.getPlayers().size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listBars(final CommandSourceStack source) {
        Collection<CustomBossEvent> events = source.getServer().getCustomBossEvents().getEvents();
        if (events.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.bossbar.list.bars.none");
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.bossbar.list.bars.some", Integer.valueOf(events.size()), ComponentUtils.formatList(events, (v0) -> {
                    return v0.getDisplayName();
                }));
            }, false);
        }
        return events.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int createBar(final CommandSourceStack source, final Identifier id, final Component name) throws CommandSyntaxException {
        CustomBossEvents events = source.getServer().getCustomBossEvents();
        if (events.get(id) != null) {
            throw ERROR_ALREADY_EXISTS.create(id.toString());
        }
        CustomBossEvent event = events.create(source.getLevel().getRandom(), id, ComponentUtils.resolve(ResolutionContext.builder().withSource(source).withEntityOverride(null).build(), name));
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.create.success", event.getDisplayName());
        }, true);
        return events.getEvents().size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removeBar(final CommandSourceStack source, final CustomBossEvent bossBar) {
        CustomBossEvents events = source.getServer().getCustomBossEvents();
        bossBar.removeAllPlayers();
        events.remove(bossBar);
        source.sendSuccess(() -> {
            return Component.translatable("commands.bossbar.remove.success", bossBar.getDisplayName());
        }, true);
        return events.getEvents().size();
    }

    public static CustomBossEvent getBossBar(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Identifier id = IdentifierArgument.getId(context, "id");
        CustomBossEvent event = ((CommandSourceStack) context.getSource()).getServer().getCustomBossEvents().get(id);
        if (event == null) {
            throw ERROR_DOESNT_EXIST.create(id.toString());
        }
        return event;
    }
}
