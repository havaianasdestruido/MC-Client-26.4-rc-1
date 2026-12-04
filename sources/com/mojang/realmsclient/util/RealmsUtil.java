package com.mojang.realmsclient.util;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.ResolvableProfile;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/RealmsUtil.class */
public class RealmsUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component RIGHT_NOW = Component.translatable("mco.util.time.now");
    private static final int MINUTES = 60;
    private static final int HOURS = 3600;
    private static final int DAYS = 86400;

    @FunctionalInterface
    /* loaded from: client (1).jar:com/mojang/realmsclient/util/RealmsUtil$RealmsIoFunction.class */
    public interface RealmsIoFunction<T> {
        T apply(final RealmsClient client) throws RealmsServiceException;
    }

    public static Component convertToAgePresentation(final long timeDiff) {
        if (timeDiff < 0) {
            return RIGHT_NOW;
        }
        long timeDiffInSeconds = timeDiff / 1000;
        if (timeDiffInSeconds < 60) {
            return Component.translatable("mco.time.secondsAgo", Long.valueOf(timeDiffInSeconds));
        }
        if (timeDiffInSeconds < 3600) {
            long minutes = timeDiffInSeconds / 60;
            return Component.translatable("mco.time.minutesAgo", Long.valueOf(minutes));
        } else if (timeDiffInSeconds < 86400) {
            long hours = timeDiffInSeconds / 3600;
            return Component.translatable("mco.time.hoursAgo", Long.valueOf(hours));
        } else {
            long days = timeDiffInSeconds / 86400;
            return Component.translatable("mco.time.daysAgo", Long.valueOf(days));
        }
    }

    public static Component convertToAgePresentationFromInstant(final Instant date) {
        return convertToAgePresentation(System.currentTimeMillis() - date.toEpochMilli());
    }

    public static void extractPlayerFace(final GuiGraphicsExtractor graphics, final int x, final int y, final int size, final UUID playerId) {
        PlayerFaceExtractor.extractRenderState(graphics, ResolvableProfile.createUnresolved(playerId), x, y, size);
    }

    public static <T> CompletableFuture<T> supplyAsync(final RealmsIoFunction<T> function, final Consumer<RealmsServiceException> onFailure) {
        return CompletableFuture.supplyAsync(() -> {
            RealmsClient client = RealmsClient.getOrCreate();
            try {
                return function.apply(client);
            } catch (Throwable t) {
                if (t instanceof RealmsServiceException) {
                    RealmsServiceException e = (RealmsServiceException) t;
                    if (onFailure != null) {
                        onFailure.accept(e);
                    }
                } else {
                    LOGGER.error("Unhandled exception", t);
                }
                throw new RuntimeException(t);
            }
        }, Util.nonCriticalIoPool());
    }

    public static CompletableFuture<Void> runAsync(final RealmsIoConsumer function, final Consumer<RealmsServiceException> onFailure) {
        return supplyAsync(function, onFailure);
    }

    public static Consumer<RealmsServiceException> openScreenOnFailure(final Function<RealmsServiceException, Screen> errorScreen) {
        Minecraft minecraft = Minecraft.getInstance();
        return e -> {
            minecraft.execute(() -> {
                minecraft.gui.setScreen((Screen) errorScreen.apply(e));
            });
        };
    }

    public static Consumer<RealmsServiceException> openScreenAndLogOnFailure(final Function<RealmsServiceException, Screen> errorScreen, final String errorMessage) {
        return openScreenOnFailure(errorScreen).andThen(e -> {
            LOGGER.error("{}", errorMessage, e);
        });
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:com/mojang/realmsclient/util/RealmsUtil$RealmsIoConsumer.class */
    public interface RealmsIoConsumer extends RealmsIoFunction<Void> {
        void accept(final RealmsClient client) throws RealmsServiceException;

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.mojang.realmsclient.util.RealmsUtil.RealmsIoFunction
        default Void apply(final RealmsClient client) throws RealmsServiceException {
            accept(client);
            return null;
        }
    }
}
