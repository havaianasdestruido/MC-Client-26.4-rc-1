package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundJigsawGeneratePacket;
import net.minecraft.network.protocol.game.ServerboundSetJigsawBlockPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/JigsawBlockEditScreen.class */
public class JigsawBlockEditScreen extends Screen {
    private static final Component JOINT_LABEL = Component.translatable("jigsaw_block.joint_label");
    private static final Component POOL_LABEL = Component.translatable("jigsaw_block.pool");
    private static final Component NAME_LABEL = Component.translatable("jigsaw_block.name");
    private static final Component TARGET_LABEL = Component.translatable("jigsaw_block.target");
    private static final Component FINAL_STATE_LABEL = Component.translatable("jigsaw_block.final_state");
    private static final Component PLACEMENT_PRIORITY_LABEL = Component.translatable("jigsaw_block.placement_priority");
    private static final Component PLACEMENT_PRIORITY_TOOLTIP = Component.translatable("jigsaw_block.placement_priority.tooltip");
    private static final Component SELECTION_PRIORITY_LABEL = Component.translatable("jigsaw_block.selection_priority");
    private static final Component SELECTION_PRIORITY_TOOLTIP = Component.translatable("jigsaw_block.selection_priority.tooltip");
    private final JigsawBlockEntity jigsawEntity;
    private EditBox nameEdit;
    private EditBox targetEdit;
    private EditBox poolEdit;
    private EditBox finalStateEdit;
    private EditBox selectionPriorityEdit;
    private EditBox placementPriorityEdit;
    private int levels;
    private boolean keepJigsaws;
    private CycleButton<JigsawBlockEntity.JointType> jointButton;
    private Button doneButton;
    private Button generateButton;
    private JigsawBlockEntity.JointType joint;

    public JigsawBlockEditScreen(final JigsawBlockEntity jigsawEntity) {
        super(GameNarrator.NO_TITLE);
        this.keepJigsaws = true;
        this.jigsawEntity = jigsawEntity;
    }

    private void onDone() {
        sendToServer();
        this.minecraft.gui.setScreen(null);
    }

    private void onCancel() {
        this.minecraft.gui.setScreen(null);
    }

    private void sendToServer() {
        this.minecraft.getConnection().send(new ServerboundSetJigsawBlockPacket(this.jigsawEntity.getBlockPos(), Identifier.parse(this.nameEdit.getValue()), Identifier.parse(this.targetEdit.getValue()), Identifier.parse(this.poolEdit.getValue()), this.finalStateEdit.getValue(), this.joint, parseAsInt(this.selectionPriorityEdit.getValue()), parseAsInt(this.placementPriorityEdit.getValue())));
    }

    private int parseAsInt(final String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void sendGenerate() {
        this.minecraft.getConnection().send(new ServerboundJigsawGeneratePacket(this.jigsawEntity.getBlockPos(), this.levels, this.keepJigsaws));
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        onCancel();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v79, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v20, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v24, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.poolEdit = new EditBox(this.font, (this.width / 2) - 153, 20, 300, 20, POOL_LABEL);
        this.poolEdit.setMaxLength(128);
        this.poolEdit.setValue(this.jigsawEntity.getPool().identifier().toString());
        this.poolEdit.setResponder(value -> {
            updateValidity();
        });
        addWidget(this.poolEdit);
        this.nameEdit = new EditBox(this.font, (this.width / 2) - 153, 55, 300, 20, NAME_LABEL);
        this.nameEdit.setMaxLength(128);
        this.nameEdit.setValue(this.jigsawEntity.getName().toString());
        this.nameEdit.setResponder(value2 -> {
            updateValidity();
        });
        addWidget(this.nameEdit);
        this.targetEdit = new EditBox(this.font, (this.width / 2) - 153, 90, 300, 20, TARGET_LABEL);
        this.targetEdit.setMaxLength(128);
        this.targetEdit.setValue(this.jigsawEntity.getTarget().toString());
        this.targetEdit.setResponder(value3 -> {
            updateValidity();
        });
        addWidget(this.targetEdit);
        this.finalStateEdit = new EditBox(this.font, (this.width / 2) - 153, 125, 300, 20, FINAL_STATE_LABEL);
        this.finalStateEdit.setMaxLength(256);
        this.finalStateEdit.setValue(this.jigsawEntity.getFinalState());
        addWidget(this.finalStateEdit);
        this.selectionPriorityEdit = new EditBox(this.font, (this.width / 2) - 153, 160, 98, 20, SELECTION_PRIORITY_LABEL);
        this.selectionPriorityEdit.setMaxLength(3);
        this.selectionPriorityEdit.setValue(Integer.toString(this.jigsawEntity.getSelectionPriority()));
        this.selectionPriorityEdit.setTooltip(Tooltip.create(SELECTION_PRIORITY_TOOLTIP));
        addWidget(this.selectionPriorityEdit);
        this.placementPriorityEdit = new EditBox(this.font, (this.width / 2) - 50, 160, 98, 20, PLACEMENT_PRIORITY_LABEL);
        this.placementPriorityEdit.setMaxLength(3);
        this.placementPriorityEdit.setValue(Integer.toString(this.jigsawEntity.getPlacementPriority()));
        this.placementPriorityEdit.setTooltip(Tooltip.create(PLACEMENT_PRIORITY_TOOLTIP));
        addWidget(this.placementPriorityEdit);
        this.joint = this.jigsawEntity.getJoint();
        this.jointButton = (CycleButton) addRenderableWidget(CycleButton.builder((v0) -> {
            return v0.getTranslatedName();
        }, this.joint).withValues(JigsawBlockEntity.JointType.values()).displayOnlyValue().create((this.width / 2) + 54, 160, 100, 20, JOINT_LABEL, button, value4 -> {
            this.joint = value4;
        }));
        boolean vertical = JigsawBlock.getFrontFacing(this.jigsawEntity.getBlockState()).getAxis().isVertical();
        this.jointButton.active = vertical;
        this.jointButton.setVisible(vertical);
        addRenderableWidget(new AbstractSliderButton(this, (this.width / 2) - TutorialToast.PROGRESS_BAR_WIDTH, 185, 100, 20, CommonComponents.EMPTY, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) { // from class: net.minecraft.client.gui.screens.inventory.JigsawBlockEditScreen.1
            final /* synthetic */ JigsawBlockEditScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
                updateMessage();
            }

            @Override // net.minecraft.client.gui.components.AbstractSliderButton
            protected void updateMessage() {
                setMessage(Component.translatable("jigsaw_block.levels", Integer.valueOf(this.this$0.levels)));
            }

            @Override // net.minecraft.client.gui.components.AbstractSliderButton
            protected void applyValue() {
                this.this$0.levels = Mth.floor(Mth.clampedLerp(this.value, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 20.0d));
            }
        });
        addRenderableWidget(CycleButton.onOffBuilder(this.keepJigsaws).create((this.width / 2) - 50, 185, 100, 20, Component.translatable("jigsaw_block.keep_jigsaws"), button2, value5 -> {
            this.keepJigsaws = value5.booleanValue();
        }));
        this.generateButton = (Button) addRenderableWidget(Button.builder(Component.translatable("jigsaw_block.generate"), button3 -> {
            onDone();
            sendGenerate();
        }).bounds((this.width / 2) + 54, 185, 100, 20).build());
        this.doneButton = (Button) addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button4 -> {
            onDone();
        }).bounds(((this.width / 2) - 4) - 150, 210, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button5 -> {
            onCancel();
        }).bounds((this.width / 2) + 4, 210, 150, 20).build());
        updateValidity();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.poolEdit);
    }

    public static boolean isValidIdentifier(final String location) {
        return Identifier.tryParse(location) != null;
    }

    private void updateValidity() {
        boolean isValid = isValidIdentifier(this.nameEdit.getValue()) && isValidIdentifier(this.targetEdit.getValue()) && isValidIdentifier(this.poolEdit.getValue());
        this.doneButton.active = isValid;
        this.generateButton.active = isValid;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInGameUi() {
        return true;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void resize(final int width, final int height) {
        String oldNameEdit = this.nameEdit.getValue();
        String oldTargetEdit = this.targetEdit.getValue();
        String oldPoolEdit = this.poolEdit.getValue();
        String oldFinalStateEdit = this.finalStateEdit.getValue();
        String oldSelectionPriorityEdit = this.selectionPriorityEdit.getValue();
        String oldPlacementPriorityEdit = this.placementPriorityEdit.getValue();
        int oldLevels = this.levels;
        JigsawBlockEntity.JointType oldJointType = this.joint;
        init(width, height);
        this.nameEdit.setValue(oldNameEdit);
        this.targetEdit.setValue(oldTargetEdit);
        this.poolEdit.setValue(oldPoolEdit);
        this.finalStateEdit.setValue(oldFinalStateEdit);
        this.levels = oldLevels;
        this.joint = oldJointType;
        this.jointButton.setValue(oldJointType);
        this.selectionPriorityEdit.setValue(oldSelectionPriorityEdit);
        this.placementPriorityEdit.setValue(oldPlacementPriorityEdit);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }
        if (this.doneButton.active && event.isConfirmation()) {
            onDone();
            return true;
        }
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.text(this.font, POOL_LABEL, (this.width / 2) - 153, 10, CommonColors.LIGHT_GRAY);
        this.poolEdit.extractRenderState(graphics);
        graphics.text(this.font, NAME_LABEL, (this.width / 2) - 153, 45, CommonColors.LIGHT_GRAY);
        this.nameEdit.extractRenderState(graphics);
        graphics.text(this.font, TARGET_LABEL, (this.width / 2) - 153, 80, CommonColors.LIGHT_GRAY);
        this.targetEdit.extractRenderState(graphics);
        graphics.text(this.font, FINAL_STATE_LABEL, (this.width / 2) - 153, InputConstants.KEY_F24, CommonColors.LIGHT_GRAY);
        this.finalStateEdit.extractRenderState(graphics);
        graphics.text(this.font, SELECTION_PRIORITY_LABEL, (this.width / 2) - 153, 150, CommonColors.LIGHT_GRAY);
        this.placementPriorityEdit.extractRenderState(graphics);
        graphics.text(this.font, PLACEMENT_PRIORITY_LABEL, (this.width / 2) - 50, 150, CommonColors.LIGHT_GRAY);
        this.selectionPriorityEdit.extractRenderState(graphics);
        if (JigsawBlock.getFrontFacing(this.jigsawEntity.getBlockState()).getAxis().isVertical()) {
            graphics.text(this.font, JOINT_LABEL, (this.width / 2) + 53, 150, CommonColors.LIGHT_GRAY);
        }
    }
}
