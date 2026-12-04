package com.mojang.realmsclient.gui.screens.configuration;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.TemporalAmount;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/InviteCodeExpiration.class */
public enum InviteCodeExpiration {
    THIRTY_MINUTES(Component.translatable("mco.configure.world.invite_codes.expiration.30_minutes"), Duration.ofMinutes(30)),
    ONE_HOUR(Component.translatable("mco.configure.world.invite_codes.expiration.1_hour"), Duration.ofHours(1)),
    SIX_HOURS(Component.translatable("mco.configure.world.invite_codes.expiration.6_hours"), Duration.ofHours(6)),
    TWELVE_HOURS(Component.translatable("mco.configure.world.invite_codes.expiration.12_hours"), Duration.ofHours(12)),
    ONE_DAY(Component.translatable("mco.configure.world.invite_codes.expiration.1_day"), Duration.ofDays(1)),
    SEVEN_DAYS(Component.translatable("mco.configure.world.invite_codes.expiration.7_days"), Duration.ofDays(7)),
    NEVER(Component.translatable("mco.configure.world.invite_codes.expiration.never"), null);
    
    private final Component label;
    private final Duration duration;

    InviteCodeExpiration(final Component label, final Duration duration) {
        this.label = label;
        this.duration = duration;
    }

    public Component getLabel() {
        return this.label;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static Instant resolveExpirationDate(final Instant currentExpirationDate, final InviteCodeExpiration selectedExpiration, final boolean expirationChanged, final Instant now) {
        if (!expirationChanged) {
            return currentExpirationDate;
        }
        Duration duration = selectedExpiration.duration;
        if (duration != null) {
            return now.plus((TemporalAmount) duration);
        }
        return null;
    }

    public static InviteCodeExpiration closestTo(final Instant expirationDate) {
        InviteCodeExpiration[] values;
        long remainingMillis = Duration.between(Instant.now(), expirationDate).toMillis();
        InviteCodeExpiration closest = NEVER;
        long bestDiff = Long.MAX_VALUE;
        for (InviteCodeExpiration candidate : values()) {
            if (candidate.duration != null) {
                long diff = Math.abs(candidate.duration.toMillis() - remainingMillis);
                if (diff < bestDiff) {
                    bestDiff = diff;
                    closest = candidate;
                }
            }
        }
        return closest;
    }
}
