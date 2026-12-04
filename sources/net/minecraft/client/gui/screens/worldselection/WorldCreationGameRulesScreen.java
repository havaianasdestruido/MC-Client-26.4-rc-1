package net.minecraft.client.gui.screens.worldselection;

import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldCreationGameRulesScreen.class */
public class WorldCreationGameRulesScreen extends AbstractGameRulesScreen {
    public WorldCreationGameRulesScreen(final GameRules gameRules, final Consumer<Optional<GameRules>> exitCallback) {
        super(gameRules, exitCallback);
    }

    @Override // net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen
    protected void initContent() {
        this.ruleList = (AbstractGameRulesScreen.RuleList) this.layout.addToContents(new AbstractGameRulesScreen.RuleList(this, this.gameRules));
    }

    @Override // net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen
    protected void onDone() {
        closeAndApplyChanges();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        closeAndDiscardChanges();
    }
}
