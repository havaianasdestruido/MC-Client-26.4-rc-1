package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/SimpleEquipmentLayer.class */
public class SimpleEquipmentLayer<S extends LivingEntityRenderState, RM extends EntityModel<? super S>, EM extends EntityModel<? super S>> extends RenderLayer<S, RM> {
    private final EquipmentLayerRenderer equipmentRenderer;
    private final EquipmentClientInfo.LayerType layer;
    private final Function<S, ItemStack> itemGetter;
    private final EM adultModel;
    private final EM babyModel;
    private final int order;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public /* bridge */ /* synthetic */ void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final EntityRenderState state, final float yRot, final float xRot) {
        submit(poseStack, submitNodeCollector, lightCoords, (int) ((LivingEntityRenderState) state), yRot, xRot);
    }

    public SimpleEquipmentLayer(final RenderLayerParent<S, RM> renderer, final EquipmentLayerRenderer equipmentRenderer, final EquipmentClientInfo.LayerType layer, final Function<S, ItemStack> itemGetter, final EM adultModel, final EM babyModel, final int order) {
        super(renderer);
        this.equipmentRenderer = equipmentRenderer;
        this.layer = layer;
        this.itemGetter = itemGetter;
        this.adultModel = adultModel;
        this.babyModel = babyModel;
        this.order = order;
    }

    public SimpleEquipmentLayer(final RenderLayerParent<S, RM> renderer, final EquipmentLayerRenderer equipmentRenderer, final EquipmentClientInfo.LayerType layer, final Function<S, ItemStack> itemGetter, final EM adultModel, final EM babyModel) {
        this(renderer, equipmentRenderer, layer, itemGetter, adultModel, babyModel, 0);
    }

    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final S state, final float yRot, final float xRot) {
        ItemStack equipment = this.itemGetter.apply(state);
        Equippable equippable = (Equippable) equipment.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.assetId().isEmpty()) {
            return;
        }
        if (state.isBaby && this.babyModel == null) {
            return;
        }
        EM model = state.isBaby ? this.babyModel : this.adultModel;
        this.equipmentRenderer.renderLayers(this.layer, equippable.assetId().get(), model, state, equipment, poseStack, submitNodeCollector, lightCoords, null, state.outlineColor, this.order);
    }
}
