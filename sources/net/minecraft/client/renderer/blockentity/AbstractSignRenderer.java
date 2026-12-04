package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/AbstractSignRenderer.class */
public abstract class AbstractSignRenderer<S extends SignRenderState> implements BlockEntityRenderer<SignBlockEntity, S> {
    private static final int BLACK_TEXT_OUTLINE_COLOR = -988212;
    private static final int OUTLINE_RENDER_DISTANCE = Mth.square(16);
    public static final ColorCollection<Integer> BRIGHT_TEXT_COLORS = new ColorCollection<>(-1, -38881, -65281, -6635315, Integer.valueOf((int) CommonColors.YELLOW), -4194560, -38476, Integer.valueOf((int) CommonColors.GRAY), -2894893, -16711681, -6283024, Integer.valueOf((int) CommonColors.BLUE), -7650029, Integer.valueOf((int) CommonColors.GREEN), Integer.valueOf((int) CommonColors.RED), -16777216);
    public static final ColorCollection<Integer> DARK_TEXT_COLORS = BRIGHT_TEXT_COLORS.map(c -> {
        return Integer.valueOf(ARGB.scaleRGB(c.intValue(), 0.4f));
    });
    private final Font font;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public /* bridge */ /* synthetic */ void submit(final BlockEntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        submit((AbstractSignRenderer<S>) ((SignRenderState) state), poseStack, submitNodeCollector, camera);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final SignBlockEntity blockEntity, final BlockEntityRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        extractRenderState(blockEntity, (SignBlockEntity) ((SignRenderState) state), partialTicks, cameraPosition, breakProgress);
    }

    public AbstractSignRenderer(final BlockEntityRendererProvider.Context context) {
        this.font = context.font();
    }

    public void submit(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        if (state.frontText != null) {
            poseStack.pushPose();
            poseStack.mulPose(state.transformations.frontText());
            submitSignText(state, poseStack, submitNodeCollector, state.frontText);
            poseStack.popPose();
        }
        if (state.backText != null) {
            poseStack.pushPose();
            poseStack.mulPose(state.transformations.backText());
            submitSignText(state, poseStack, submitNodeCollector, state.backText);
            poseStack.popPose();
        }
    }

    private void submitSignText(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final SignText signText) {
        int textColor;
        int lightVal;
        int outlineColor;
        int signMidpoint = (4 * state.textLineHeight) / 2;
        FormattedCharSequence[] formattedLines = signText.getRenderMessages(state.isTextFilteringEnabled, input -> {
            List<FormattedCharSequence> components = this.font.split(input, state.maxTextLineWidth);
            return components.isEmpty() ? FormattedCharSequence.EMPTY : components.get(0);
        });
        if (signText.hasGlowingText()) {
            textColor = BRIGHT_TEXT_COLORS.pick(signText.getColor()).intValue();
            lightVal = 15728880;
            if (signText.getColor() == DyeColor.BLACK) {
                outlineColor = BLACK_TEXT_OUTLINE_COLOR;
            } else {
                outlineColor = state.drawOutline ? DARK_TEXT_COLORS.pick(signText.getColor()).intValue() : 0;
            }
        } else {
            textColor = DARK_TEXT_COLORS.pick(signText.getColor()).intValue();
            lightVal = state.lightCoords;
            outlineColor = 0;
        }
        for (int i = 0; i < formattedLines.length; i++) {
            FormattedCharSequence actualLine = formattedLines[i];
            float x1 = (-this.font.width(actualLine)) / 2;
            submitNodeCollector.submitText(poseStack, x1, (i * state.textLineHeight) - signMidpoint, actualLine, false, Font.DisplayMode.POLYGON_OFFSET, lightVal, textColor, 0, outlineColor);
        }
    }

    private static boolean isOutlineVisible(final BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player != null && minecraft.options.getCameraType().isFirstPerson() && player.isScoping()) {
            return true;
        }
        Entity camera = minecraft.getCameraEntity();
        if (camera != null && camera.distanceToSqr(Vec3.atCenterOf(pos)) < OUTLINE_RENDER_DISTANCE) {
            return true;
        }
        return false;
    }

    public void extractRenderState(final SignBlockEntity blockEntity, final S state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((AbstractSignRenderer<S>) blockEntity, (SignBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        state.maxTextLineWidth = blockEntity.getMaxTextLineWidth();
        state.textLineHeight = blockEntity.getTextLineHeight();
        state.frontText = blockEntity.getText(SignTextSlot.FRONT);
        state.backText = blockEntity.getText(SignTextSlot.BACK);
        state.isTextFilteringEnabled = Minecraft.getInstance().isTextFilteringEnabled();
        state.drawOutline = isOutlineVisible(blockEntity.getBlockPos());
    }
}
