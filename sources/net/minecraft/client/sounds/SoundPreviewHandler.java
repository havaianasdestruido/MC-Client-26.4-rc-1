package net.minecraft.client.sounds;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.cow.CowSoundVariants;

/* loaded from: client (1).jar:net/minecraft/client/sounds/SoundPreviewHandler.class */
public final class SoundPreviewHandler {
    private static SoundInstance activePreview;
    private static SoundSource previousCategory;

    public static void preview(final SoundManager soundManager, final SoundSource category, final float volume) {
        SoundInstance soundInstance;
        stopOtherCategoryPreview(soundManager, category);
        if (canPlaySound(soundManager)) {
            switch (category) {
                case RECORDS:
                    soundInstance = SimpleSoundInstance.forPreview(SoundEvents.NOTE_BLOCK_GUITAR, category, volume);
                    break;
                case WEATHER:
                    soundInstance = SimpleSoundInstance.forPreview(SoundEvents.LIGHTNING_BOLT_THUNDER, category, volume);
                    break;
                case BLOCKS:
                    soundInstance = SimpleSoundInstance.forPreview((Holder) SoundEvents.GRASS.placeSound().orElseThrow(), category, volume);
                    break;
                case HOSTILE:
                    soundInstance = SimpleSoundInstance.forPreview(SoundEvents.ZOMBIE_AMBIENT, category, volume);
                    break;
                case NEUTRAL:
                    soundInstance = SimpleSoundInstance.forPreview((Holder) SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).ambientSound().orElseThrow(), category, volume);
                    break;
                case PLAYERS:
                    soundInstance = SimpleSoundInstance.forPreview(SoundEvents.GENERIC_EAT, category, volume);
                    break;
                case AMBIENT:
                    soundInstance = SimpleSoundInstance.forPreview(SoundEvents.AMBIENT_CAVE, category, volume);
                    break;
                case UI:
                    soundInstance = SimpleSoundInstance.forPreview(SoundEvents.UI_BUTTON_CLICK, category, volume);
                    break;
                default:
                    soundInstance = null;
                    break;
            }
            SoundInstance previewSound = soundInstance;
            if (previewSound != null) {
                activePreview = previewSound;
                soundManager.play(activePreview);
            }
        }
    }

    private static void stopOtherCategoryPreview(final SoundManager soundManager, final SoundSource category) {
        if (previousCategory != category) {
            previousCategory = category;
            if (activePreview != null) {
                soundManager.stop(activePreview);
            }
        }
    }

    private static boolean canPlaySound(final SoundManager soundManager) {
        return activePreview == null || !soundManager.isActive(activePreview);
    }
}
