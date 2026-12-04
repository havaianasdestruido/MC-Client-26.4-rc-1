package net.minecraft.client.gui.components.toasts;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/toasts/AdvancementToast.class */
public class AdvancementToast implements Toast {
    private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("toast/advancement");
    public static final int DISPLAY_TIME = 5000;
    private final AdvancementHolder advancement;
    private Toast.Visibility wantedVisibility = Toast.Visibility.HIDE;
    private final ItemStack iconItem;

    public AdvancementToast(final AdvancementHolder advancement) {
        this.advancement = advancement;
        this.iconItem = (ItemStack) advancement.value().display().map(d -> {
            return d.icon().create();
        }).orElse(ItemStack.EMPTY);
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public Toast.Visibility getWantedVisibility() {
        return this.wantedVisibility;
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public void update(final ToastManager manager, final long fullyVisibleForMs) {
        DisplayInfo display = this.advancement.value().display().orElse(null);
        if (display == null) {
            this.wantedVisibility = Toast.Visibility.HIDE;
        } else {
            this.wantedVisibility = ((double) fullyVisibleForMs) >= 5000.0d * manager.getNotificationDisplayTimeMultiplier() ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
        }
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public Holder<SoundEvent> getSoundEvent() {
        if (isChallengeAdvancement()) {
            return SoundEvents.UI_TOAST_CHALLENGE_COMPLETE;
        }
        return null;
    }

    private boolean isChallengeAdvancement() {
        Optional<DisplayInfo> displayInfo = this.advancement.value().display();
        return displayInfo.isPresent() && displayInfo.get().type().equals(AdvancementType.CHALLENGE);
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public void extractRenderState(final GuiGraphicsExtractor graphics, final Font font, final long fullyVisibleForMs) {
        DisplayInfo display = this.advancement.value().display().orElse(null);
        graphics.blitSprite(GuiPipeline.TEXTURED, BACKGROUND_SPRITE, 0, 0, width(), height());
        if (display == null) {
            return;
        }
        List<FormattedCharSequence> lines = font.split(display.title(), 125);
        int titleColor = display.type() == AdvancementType.CHALLENGE ? -30465 : CommonColors.YELLOW;
        if (lines.size() == 1) {
            graphics.text(font, display.type().getDisplayName(), 30, 7, titleColor, false);
            graphics.text(font, lines.get(0), 30, 18, -1, false);
        } else if (fullyVisibleForMs < 1500) {
            int alpha = Mth.floor(Math.clamp(((float) (1500 - fullyVisibleForMs)) / 300.0f, 0.0f, 1.0f) * 255.0f);
            graphics.text(font, display.type().getDisplayName(), 30, 11, ARGB.color(alpha, titleColor), false);
        } else {
            int alpha2 = Mth.floor(Math.clamp(((float) (fullyVisibleForMs - 1500)) / 300.0f, 0.0f, 1.0f) * 252.0f);
            int size = lines.size();
            Objects.requireNonNull(font);
            int y = (height() / 2) - ((size * 9) / 2);
            for (FormattedCharSequence line : lines) {
                graphics.text(font, line, 30, y, ARGB.white(alpha2), false);
                Objects.requireNonNull(font);
                y += 9;
            }
        }
        graphics.fakeItem(this.iconItem, 8, 8);
    }
}
