package net.minecraft.client.gui.screens.inventory;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.FittingMultiLineTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundTestInstanceBlockActionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CommonColors;
import net.minecraft.util.DevUtil;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/TestInstanceBlockEditScreen.class */
public class TestInstanceBlockEditScreen extends Screen {
    private static final Component ID_LABEL = Component.translatable("test_instance_block.test_id");
    private static final Component SIZE_LABEL = Component.translatable("test_instance_block.size");
    private static final Component INCLUDE_ENTITIES_LABEL = Component.translatable("test_instance_block.entities");
    private static final Component ROTATION_LABEL = Component.translatable("test_instance_block.rotation");
    private static final int BUTTON_PADDING = 8;
    private static final int WIDTH = 316;
    private final TestInstanceBlockEntity blockEntity;
    private EditBox idEdit;
    private EditBox sizeXEdit;
    private EditBox sizeYEdit;
    private EditBox sizeZEdit;
    private FittingMultiLineTextWidget infoWidget;
    private Button saveButton;
    private Button exportButton;
    private CycleButton<Boolean> includeEntitiesButton;
    private CycleButton<Rotation> rotationButton;

    public TestInstanceBlockEditScreen(final TestInstanceBlockEntity blockEntity) {
        super(blockEntity.getBlockState().getBlock().getName());
        this.blockEntity = blockEntity;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v33, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v41, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v45, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v49, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v26, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v43, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        int leftEdge = (this.width / 2) - 158;
        boolean includeExport = DevUtil.IS_RUNNING_IN_IDE;
        int actionButtonCount = includeExport ? 3 : 2;
        int buttonSize = widgetSize(actionButtonCount);
        this.idEdit = new EditBox(this.font, leftEdge, 40, WIDTH, 20, Component.translatable("test_instance_block.test_id"));
        this.idEdit.setMaxLength(128);
        Optional<ResourceKey<GameTestInstance>> test = this.blockEntity.test();
        if (test.isPresent()) {
            this.idEdit.setValue(test.get().identifier().toString());
        }
        this.idEdit.setResponder(s -> {
            updateTestInfo(false);
        });
        addRenderableWidget(this.idEdit);
        Objects.requireNonNull(this.font);
        this.infoWidget = new FittingMultiLineTextWidget(leftEdge, 70, WIDTH, 8 * 9, Component.literal(LocalTime.ROOT_LOCALE), this.font);
        addRenderableWidget(this.infoWidget);
        Vec3i size = this.blockEntity.getSize();
        int index = 0 + 1;
        this.sizeXEdit = new EditBox(this.font, widgetX(0, 5), 160, widgetSize(5), 20, Component.translatable("structure_block.size.x"));
        this.sizeXEdit.setMaxLength(15);
        addRenderableWidget(this.sizeXEdit);
        int index2 = index + 1;
        this.sizeYEdit = new EditBox(this.font, widgetX(index, 5), 160, widgetSize(5), 20, Component.translatable("structure_block.size.y"));
        this.sizeYEdit.setMaxLength(15);
        addRenderableWidget(this.sizeYEdit);
        int index3 = index2 + 1;
        this.sizeZEdit = new EditBox(this.font, widgetX(index2, 5), 160, widgetSize(5), 20, Component.translatable("structure_block.size.z"));
        this.sizeZEdit.setMaxLength(15);
        addRenderableWidget(this.sizeZEdit);
        setSize(size);
        int index4 = index3 + 1;
        this.rotationButton = (CycleButton) addRenderableWidget(CycleButton.builder(TestInstanceBlockEditScreen::rotationDisplay, this.blockEntity.getRotation()).withValues(Rotation.values()).displayOnlyValue().create(widgetX(index3, 5), 160, widgetSize(5), 20, ROTATION_LABEL, button, value -> {
            updateSaveState();
        }));
        int i = index4 + 1;
        this.includeEntitiesButton = (CycleButton) addRenderableWidget(CycleButton.onOffBuilder(!this.blockEntity.ignoreEntities()).displayOnlyValue().create(widgetX(index4, 5), 160, widgetSize(5), 20, INCLUDE_ENTITIES_LABEL));
        int index5 = 0 + 1;
        addRenderableWidget(Button.builder(Component.translatable("test_instance.action.reset"), button2 -> {
            sendToServer(ServerboundTestInstanceBlockActionPacket.Action.RESET);
            this.minecraft.gui.setScreen(null);
        }).bounds(widgetX(0, actionButtonCount), 185, buttonSize, 20).build());
        int index6 = index5 + 1;
        this.saveButton = (Button) addRenderableWidget(Button.builder(Component.translatable("test_instance.action.save"), button3 -> {
            sendToServer(ServerboundTestInstanceBlockActionPacket.Action.SAVE);
            this.minecraft.gui.setScreen(null);
        }).bounds(widgetX(index5, actionButtonCount), 185, buttonSize, 20).build());
        if (includeExport) {
            int i2 = index6 + 1;
            this.exportButton = (Button) addRenderableWidget(Button.builder(Component.literal("Export Structure"), button4 -> {
                sendToServer(ServerboundTestInstanceBlockActionPacket.Action.EXPORT);
                this.minecraft.gui.setScreen(null);
            }).bounds(widgetX(index6, actionButtonCount), 185, buttonSize, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("test_instance.action.run"), button5 -> {
            sendToServer(ServerboundTestInstanceBlockActionPacket.Action.RUN);
            this.minecraft.gui.setScreen(null);
        }).bounds(widgetX(0, 3), 210, widgetSize(3), 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button6 -> {
            onDone();
        }).bounds(widgetX(1, 3), 210, widgetSize(3), 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button7 -> {
            onCancel();
        }).bounds(widgetX(2, 3), 210, widgetSize(3), 20).build());
        updateTestInfo(true);
    }

    private void updateSaveState() {
        boolean allowSaving = this.rotationButton.getValue() == Rotation.NONE && Identifier.tryParse(this.idEdit.getValue()) != null;
        this.saveButton.active = allowSaving;
        if (this.exportButton != null) {
            this.exportButton.active = allowSaving;
        }
    }

    private static Component rotationDisplay(final Rotation rotation) {
        String str;
        switch (rotation) {
            case NONE:
                str = "0";
                break;
            case CLOCKWISE_90:
                str = "90";
                break;
            case CLOCKWISE_180:
                str = "180";
                break;
            case COUNTERCLOCKWISE_90:
                str = "270";
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        return Component.literal(str);
    }

    private void setSize(final Vec3i size) {
        this.sizeXEdit.setValue(Integer.toString(size.getX()));
        this.sizeYEdit.setValue(Integer.toString(size.getY()));
        this.sizeZEdit.setValue(Integer.toString(size.getZ()));
    }

    private int widgetX(final int index, final int count) {
        int leftEdge = (this.width / 2) - 158;
        float buttonSize = exactWidgetSize(count);
        return (int) (leftEdge + (index * (8.0f + buttonSize)));
    }

    private static int widgetSize(final int count) {
        return (int) exactWidgetSize(count);
    }

    private static float exactWidgetSize(final int count) {
        return (WIDTH - ((count - 1) * 8)) / count;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int leftEdge = (this.width / 2) - 158;
        graphics.centeredText(this.font, this.title, this.width / 2, 10, -1);
        graphics.text(this.font, ID_LABEL, leftEdge, 30, CommonColors.LIGHT_GRAY);
        graphics.text(this.font, SIZE_LABEL, leftEdge, 150, CommonColors.LIGHT_GRAY);
        graphics.text(this.font, ROTATION_LABEL, this.rotationButton.getX(), 150, CommonColors.LIGHT_GRAY);
        graphics.text(this.font, INCLUDE_ENTITIES_LABEL, this.includeEntitiesButton.getX(), 150, CommonColors.LIGHT_GRAY);
    }

    private void updateTestInfo(final boolean isInit) {
        boolean valid = sendToServer(isInit ? ServerboundTestInstanceBlockActionPacket.Action.INIT : ServerboundTestInstanceBlockActionPacket.Action.QUERY);
        if (!valid) {
            this.infoWidget.setMessage(Component.translatable("test_instance.description.invalid_id").withStyle(ChatFormatting.RED));
        }
        updateSaveState();
    }

    private void onDone() {
        sendToServer(ServerboundTestInstanceBlockActionPacket.Action.SET);
        onClose();
    }

    private boolean sendToServer(final ServerboundTestInstanceBlockActionPacket.Action action) {
        Optional<Identifier> id = Optional.ofNullable(Identifier.tryParse(this.idEdit.getValue()));
        Optional map = id.map(i -> {
            return ResourceKey.create(Registries.TEST_INSTANCE, i);
        });
        Vec3i size = new Vec3i(parseSize(this.sizeXEdit.getValue()), parseSize(this.sizeYEdit.getValue()), parseSize(this.sizeZEdit.getValue()));
        boolean ignoreEntities = !this.includeEntitiesButton.getValue().booleanValue();
        this.minecraft.getConnection().send(new ServerboundTestInstanceBlockActionPacket(this.blockEntity.getBlockPos(), action, map, size, this.rotationButton.getValue(), ignoreEntities));
        return id.isPresent();
    }

    public void setStatus(final Component status, final Optional<Vec3i> size) {
        MutableComponent description = Component.empty();
        this.blockEntity.errorMessage().ifPresent(error -> {
            description.append(Component.translatable("test_instance.description.failed", Component.empty().withStyle(ChatFormatting.RED).append(error))).append("\n\n");
        });
        description.append(status);
        this.infoWidget.setMessage(description);
        size.ifPresent(this::setSize);
    }

    private void onCancel() {
        onClose();
    }

    private static int parseSize(final String value) {
        try {
            return Math.clamp(Integer.parseInt(value), 1, 48);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isInGameUi() {
        return true;
    }
}
