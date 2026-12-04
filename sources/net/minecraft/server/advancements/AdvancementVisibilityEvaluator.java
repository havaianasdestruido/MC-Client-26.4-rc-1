package net.minecraft.server.advancements;

import it.unimi.dsi.fastutil.Stack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.DisplayInfo;

/* loaded from: client (1).jar:net/minecraft/server/advancements/AdvancementVisibilityEvaluator.class */
public class AdvancementVisibilityEvaluator {
    private static final int VISIBILITY_DEPTH = 2;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output.class */
    public interface Output {
        void accept(AdvancementNode advancement, boolean visible);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/advancements/AdvancementVisibilityEvaluator$VisibilityRule.class */
    public enum VisibilityRule {
        SHOW,
        HIDE,
        NO_CHANGE
    }

    private static VisibilityRule evaluateVisibilityRule(final Advancement advancement, final boolean isDone) {
        Optional<DisplayInfo> display = advancement.display();
        if (display.isEmpty()) {
            return VisibilityRule.HIDE;
        }
        if (isDone) {
            return VisibilityRule.SHOW;
        }
        if (display.get().hidden()) {
            return VisibilityRule.HIDE;
        }
        return VisibilityRule.NO_CHANGE;
    }

    private static boolean evaluateVisiblityForUnfinishedNode(final Stack<VisibilityRule> ascendants) {
        for (int i = 0; i <= 2; i++) {
            VisibilityRule visibility = (VisibilityRule) ascendants.peek(i);
            if (visibility == VisibilityRule.SHOW) {
                return true;
            }
            if (visibility == VisibilityRule.HIDE) {
                return false;
            }
        }
        return false;
    }

    private static boolean evaluateVisibility(final AdvancementNode node, final Stack<VisibilityRule> ascendants, final Predicate<AdvancementNode> isDoneTest, final Output output) {
        boolean isSelfDone = isDoneTest.test(node);
        VisibilityRule descendantVisibility = evaluateVisibilityRule(node.advancement(), isSelfDone);
        boolean isSelfOrDescendantDone = isSelfDone;
        ascendants.push(descendantVisibility);
        for (AdvancementNode child : node.children()) {
            isSelfOrDescendantDone |= evaluateVisibility(child, ascendants, isDoneTest, output);
        }
        boolean visiblity = isSelfOrDescendantDone || evaluateVisiblityForUnfinishedNode(ascendants);
        ascendants.pop();
        output.accept(node, visiblity);
        return isSelfOrDescendantDone;
    }

    public static void evaluateVisibility(final AdvancementNode node, final Predicate<AdvancementNode> isDone, final Output output) {
        AdvancementNode root = node.root();
        ObjectArrayList objectArrayList = new ObjectArrayList();
        for (int i = 0; i <= 2; i++) {
            objectArrayList.push(VisibilityRule.NO_CHANGE);
        }
        evaluateVisibility(root, objectArrayList, isDone, output);
    }
}
