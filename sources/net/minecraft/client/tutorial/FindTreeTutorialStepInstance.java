package net.minecraft.client.tutorial;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/* loaded from: client (1).jar:net/minecraft/client/tutorial/FindTreeTutorialStepInstance.class */
public class FindTreeTutorialStepInstance implements TutorialStepInstance {
    private static final int HINT_DELAY = 6000;
    private static final Component TITLE = Component.translatable("tutorial.find_tree.title");
    private static final Component DESCRIPTION = Component.translatable("tutorial.find_tree.description");
    private final Tutorial tutorial;
    private TutorialToast toast;
    private int timeWaiting;

    public FindTreeTutorialStepInstance(final Tutorial tutorial) {
        this.tutorial = tutorial;
    }

    @Override // net.minecraft.client.tutorial.TutorialStepInstance
    public void tick() {
        LocalPlayer player;
        this.timeWaiting++;
        if (!this.tutorial.isSurvival()) {
            this.tutorial.setStep(TutorialSteps.NONE);
            return;
        }
        Minecraft minecraft = this.tutorial.getMinecraft();
        if (this.timeWaiting == 1 && (player = minecraft.player) != null && (hasCollectedTreeItems(player) || hasPunchedTreesPreviously(player))) {
            this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
        } else if (this.timeWaiting >= HINT_DELAY && this.toast == null) {
            this.toast = new TutorialToast(minecraft.font, TutorialToast.Icons.TREE, TITLE, DESCRIPTION, false);
            minecraft.gui.toastManager().addToast(this.toast);
        }
    }

    @Override // net.minecraft.client.tutorial.TutorialStepInstance
    public void clear() {
        if (this.toast != null) {
            this.toast.hide();
            this.toast = null;
        }
    }

    @Override // net.minecraft.client.tutorial.TutorialStepInstance
    public void onLookAt(final ClientLevel level, final HitResult hit) {
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockState state = level.getBlockState(((BlockHitResult) hit).getBlockPos());
            if (state.is((TagKey) BlockTags.COMPLETES_FIND_TREE_TUTORIAL)) {
                this.tutorial.setStep(TutorialSteps.PUNCH_TREE);
            }
        }
    }

    @Override // net.minecraft.client.tutorial.TutorialStepInstance
    public void onGetItem(final ItemStack itemStack) {
        if (itemStack.is((TagKey) ItemTags.COMPLETES_FIND_TREE_TUTORIAL)) {
            this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
        }
    }

    private static boolean hasCollectedTreeItems(final LocalPlayer player) {
        return player.getInventory().hasAnyMatching(item -> {
            return item.is((TagKey) ItemTags.COMPLETES_FIND_TREE_TUTORIAL);
        });
    }

    public static boolean hasPunchedTreesPreviously(final LocalPlayer player) {
        for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(BlockTags.COMPLETES_FIND_TREE_TUTORIAL)) {
            Block block = holder.value();
            if (player.getStats().getValue(Stats.BLOCK_MINED.get(block)) > 0) {
                return true;
            }
        }
        return false;
    }
}
