package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.shulker.ShulkerModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ShulkerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ShulkerRenderer.class */
public class ShulkerRenderer extends MobRenderer<Shulker, ShulkerRenderState, ShulkerModel> {
    private static final Identifier DEFAULT_TEXTURE_LOCATION = Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION.texture().withPath(path -> {
        return "textures/" + path + ".png";
    });
    private static final Identifier[] TEXTURE_LOCATION = (Identifier[]) Sheets.SHULKER_TEXTURE_LOCATION.stream().map(location -> {
        return location.texture().withPath(path -> {
            return "textures/" + path + ".png";
        });
    }).toArray(x$0 -> {
        return new Identifier[x$0];
    });

    public ShulkerRenderer(final EntityRendererProvider.Context context) {
        super(context, new ShulkerModel(context.bakeLayer(ModelLayers.SHULKER)), 0.0f);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public Vec3 getRenderOffset(final ShulkerRenderState state) {
        return state.renderOffset;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public boolean shouldRender(final Shulker entity, final Frustum culler, final double camX, final double camY, final double camZ, final float partialTicks) {
        if (super.shouldRender((ShulkerRenderer) entity, culler, camX, camY, camZ, partialTicks)) {
            return true;
        }
        Vec3 startPos = entity.getRenderPosition(0.0f);
        if (startPos == null) {
            return false;
        }
        EntityType<?> type = entity.getType();
        float halfHeight = type.getHeight() / 2.0f;
        float halfWidth = type.getWidth() / 2.0f;
        Vec3 targetPos = Vec3.atBottomCenterOf(entity.blockPosition());
        return culler.isVisible(new AABB(startPos.x, startPos.y + halfHeight, startPos.z, targetPos.x, targetPos.y + halfHeight, targetPos.z).inflate(halfWidth, halfHeight, halfWidth));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final ShulkerRenderState state) {
        return getTextureLocation(state.color);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ShulkerRenderState createRenderState() {
        return new ShulkerRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Shulker entity, final ShulkerRenderState state, final float partialTicks) {
        super.extractRenderState((ShulkerRenderer) entity, (Shulker) state, partialTicks);
        state.renderOffset = (Vec3) Objects.requireNonNullElse(entity.getRenderPosition(partialTicks), Vec3.ZERO);
        state.color = entity.getColor();
        state.peekAmount = entity.getClientPeekAmount(partialTicks);
        state.yHeadRot = entity.yHeadRot;
        state.yBodyRot = entity.yBodyRot;
        state.attachFace = entity.getAttachFace();
    }

    public static Identifier getTextureLocation(final DyeColor color) {
        if (color == null) {
            return DEFAULT_TEXTURE_LOCATION;
        }
        return TEXTURE_LOCATION[color.getId()];
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final ShulkerRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        super.setupRotations((ShulkerRenderer) state, poseStack, bodyRot + 180.0f, entityScale);
        poseStack.rotateAround(state.attachFace.getOpposite().getRotation(), 0.0f, 0.5f, 0.0f);
    }
}
