package net.minecraft.world.scores;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

/* loaded from: client (1).jar:net/minecraft/world/scores/ScoreHolder.class */
public interface ScoreHolder {
    public static final String WILDCARD_NAME = "*";
    public static final ScoreHolder WILDCARD = new ScoreHolder() { // from class: net.minecraft.world.scores.ScoreHolder.1
        @Override // net.minecraft.world.scores.ScoreHolder
        public String getScoreboardName() {
            return ScoreHolder.WILDCARD_NAME;
        }
    };

    String getScoreboardName();

    default Component getDisplayName() {
        return null;
    }

    default Component getFeedbackDisplayName() {
        Component displayName = getDisplayName();
        if (displayName != null) {
            return displayName.copy().withStyle(style -> {
                return style.withHoverEvent(new HoverEvent.ShowText(Component.literal(getScoreboardName())));
            });
        }
        return Component.literal(getScoreboardName());
    }

    static ScoreHolder forNameOnly(final String name) {
        if (name.equals(WILDCARD_NAME)) {
            return WILDCARD;
        }
        final Component feedbackName = Component.literal(name);
        return new ScoreHolder() { // from class: net.minecraft.world.scores.ScoreHolder.2
            @Override // net.minecraft.world.scores.ScoreHolder
            public String getScoreboardName() {
                return name;
            }

            @Override // net.minecraft.world.scores.ScoreHolder
            public Component getFeedbackDisplayName() {
                return feedbackName;
            }
        };
    }

    static ScoreHolder fromGameProfile(final GameProfile profile) {
        final String name = profile.name();
        return new ScoreHolder() { // from class: net.minecraft.world.scores.ScoreHolder.3
            @Override // net.minecraft.world.scores.ScoreHolder
            public String getScoreboardName() {
                return name;
            }
        };
    }
}
