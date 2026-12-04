package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Ease;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/model/HumanoidModel.class */
public class HumanoidModel<T extends HumanoidRenderState> extends EntityModel<T> implements ArmedModel<T>, HeadedModel {
    public static final float OVERLAY_SCALE = 0.25f;
    public static final float HAT_OVERLAY_SCALE = 0.5f;
    public static final float LEGGINGS_OVERLAY_SCALE = -0.1f;
    private static final float DUCK_WALK_ROTATION = 0.005f;
    private static final float SPYGLASS_ARM_ROT_Y = 0.2617994f;
    private static final float SPYGLASS_ARM_ROT_X = 1.9198622f;
    private static final float SPYGLASS_ARM_CROUCH_ROT_X = 0.2617994f;
    private static final float HIGHEST_SHIELD_BLOCKING_ANGLE = -1.3962634f;
    private static final float LOWEST_SHIELD_BLOCKING_ANGLE = 0.43633232f;
    private static final float HORIZONTAL_SHIELD_MOVEMENT_LIMIT = 0.5235988f;
    public static final float TOOT_HORN_XROT_BASE = 1.4835298f;
    public static final float TOOT_HORN_YROT_BASE = 0.5235988f;
    protected static final Map<EquipmentSlot, Set<String>> ADULT_ARMOR_PARTS_PER_SLOT = new EnumMap(Map.of(EquipmentSlot.HEAD, Set.of(PartNames.HEAD), EquipmentSlot.CHEST, Set.of(PartNames.BODY, PartNames.LEFT_ARM, PartNames.RIGHT_ARM), EquipmentSlot.LEGS, Set.of(PartNames.LEFT_LEG, PartNames.RIGHT_LEG, PartNames.BODY), EquipmentSlot.FEET, Set.of(PartNames.LEFT_LEG, PartNames.RIGHT_LEG)));
    protected static final Map<EquipmentSlot, Set<String>> BABY_ARMOR_PARTS_PER_SLOT = new EnumMap(Map.of(EquipmentSlot.HEAD, Set.of(PartNames.HEAD), EquipmentSlot.CHEST, Set.of(PartNames.BODY, PartNames.LEFT_ARM, PartNames.RIGHT_ARM), EquipmentSlot.LEGS, Set.of(PartNames.LEFT_LEG, PartNames.RIGHT_LEG, PartNames.WAIST), EquipmentSlot.FEET, Set.of(PartNames.LEFT_FOOT, PartNames.RIGHT_FOOT)));
    public final ModelPart head;
    public final ModelPart hat;
    public final ModelPart body;
    public final ModelPart rightArm;
    public final ModelPart leftArm;
    public final ModelPart rightLeg;
    public final ModelPart leftLeg;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.model.Model
    public /* bridge */ /* synthetic */ void setupAnim(final Object state) {
        setupAnim((HumanoidModel<T>) ((HumanoidRenderState) state));
    }

    /* loaded from: client (1).jar:net/minecraft/client/model/HumanoidModel$ArmPose.class */
    public enum ArmPose {
        EMPTY(false, false),
        ITEM(false, false),
        BLOCK(false, false),
        BOW_AND_ARROW(true, true),
        THROW_TRIDENT(false, true),
        CROSSBOW_CHARGE(true, true),
        CROSSBOW_HOLD(true, true),
        SPYGLASS(false, false),
        TOOT_HORN(false, false),
        BRUSH(false, false),
        SPEAR(false, false) { // from class: net.minecraft.client.model.HumanoidModel.ArmPose.1
            @Override // net.minecraft.client.model.HumanoidModel.ArmPose
            public <S extends ArmedEntityRenderState> void animateUseItem(final S state, final PoseStack poseStack, final float ticksUsingItem, final HumanoidArm arm, final ItemStack actualItem) {
                SpearAnimations.thirdPersonUseItem(state, poseStack, ticksUsingItem, arm, actualItem);
            }
        };
        
        private final boolean twoHanded;
        private final boolean affectsOffhandPose;

        ArmPose(final boolean twoHanded, final boolean affectsOffhandPose) {
            this.twoHanded = twoHanded;
            this.affectsOffhandPose = affectsOffhandPose;
        }

        public boolean isTwoHanded() {
            return this.twoHanded;
        }

        public boolean affectsOffhandPose() {
            return this.affectsOffhandPose;
        }

        public <S extends ArmedEntityRenderState> void animateUseItem(final S state, final PoseStack poseStack, final float ticksUsingItem, final HumanoidArm arm, final ItemStack actualItem) {
        }
    }

    public HumanoidModel(final ModelPart root) {
        this(root, RenderTypes::entityCutout);
    }

    public HumanoidModel(final ModelPart root, final Function<Identifier, RenderType> renderType) {
        super(root, renderType);
        this.head = root.getChild(PartNames.HEAD);
        this.hat = this.head.getChild(PartNames.HAT);
        this.body = root.getChild(PartNames.BODY);
        this.rightArm = root.getChild(PartNames.RIGHT_ARM);
        this.leftArm = root.getChild(PartNames.LEFT_ARM);
        this.rightLeg = root.getChild(PartNames.RIGHT_LEG);
        this.leftLeg = root.getChild(PartNames.LEFT_LEG);
    }

    public static MeshDefinition createMesh(final CubeDeformation g, final float yOffset) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, g), PartPose.offset(0.0f, 0.0f + yOffset, 0.0f));
        head.addOrReplaceChild(PartNames.HAT, CubeListBuilder.create().texOffs(32, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, g.extend(0.5f)), PartPose.ZERO);
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(16, 16).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, g), PartPose.offset(0.0f, 0.0f + yOffset, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(40, 16).addBox(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, g), PartPose.offset(-5.0f, 2.0f + yOffset, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, g), PartPose.offset(5.0f, 2.0f + yOffset, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, g), PartPose.offset(-1.9f, 12.0f + yOffset, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, g), PartPose.offset(1.9f, 12.0f + yOffset, 0.0f));
        return mesh;
    }

    public static LayerDefinition createBodyLayerWithCustomLeftArmsAndLegs(final CubeDeformation g) {
        MeshDefinition mesh = createMesh(g, 0.0f);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(32, 48).addBox(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, g), PartPose.offset(5.0f, 2.0f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(16, 48).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, g), PartPose.offset(1.9f, 12.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static ArmorModelSet<MeshDefinition> createArmorMeshSet(final CubeDeformation innerDeformation, final CubeDeformation outerDeformation) {
        return createArmorMeshSet(HumanoidModel::createBaseArmorMesh, ADULT_ARMOR_PARTS_PER_SLOT, innerDeformation, outerDeformation);
    }

    public static ArmorModelSet<MeshDefinition> createBabyArmorMeshSet(final CubeDeformation innerDeformation, final CubeDeformation outerDeformation, final PartPose armOffset) {
        return createArmorMeshSet(cube -> {
            return createBabyArmorMesh(cube, armOffset);
        }, BABY_ARMOR_PARTS_PER_SLOT, innerDeformation, outerDeformation);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static ArmorModelSet<MeshDefinition> createArmorMeshSet(final Function<CubeDeformation, MeshDefinition> baseFactory, final Map<EquipmentSlot, Set<String>> partsPerSlot, final CubeDeformation innerDeformation, final CubeDeformation outerDeformation) {
        MeshDefinition head = baseFactory.apply(outerDeformation);
        head.getRoot().retainPartsAndChildren(partsPerSlot.get(EquipmentSlot.HEAD));
        MeshDefinition chest = baseFactory.apply(outerDeformation);
        chest.getRoot().retainExactParts(partsPerSlot.get(EquipmentSlot.CHEST));
        MeshDefinition legs = baseFactory.apply(innerDeformation);
        legs.getRoot().retainExactParts(partsPerSlot.get(EquipmentSlot.LEGS));
        MeshDefinition feet = baseFactory.apply(outerDeformation);
        feet.getRoot().retainExactParts(partsPerSlot.get(EquipmentSlot.FEET));
        return new ArmorModelSet<>(head, chest, legs, feet);
    }

    private static MeshDefinition createBaseArmorMesh(final CubeDeformation g) {
        MeshDefinition mesh = createMesh(g, 0.0f);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, g.extend(-0.1f)), PartPose.offset(-1.9f, 12.0f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, g.extend(-0.1f)), PartPose.offset(1.9f, 12.0f, 0.0f));
        return mesh;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static MeshDefinition createBabyArmorMesh(final CubeDeformation g, final PartPose armOffset) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, -7.0f, -4.5f, 9.0f, 8.0f, 8.0f, g), PartPose.offset(0.0f, 15.0f, 0.0f));
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 17).addBox(-3.0f, -3.0f, -1.5f, 6.0f, 5.0f, 3.0f, g), PartPose.offset(0.0f, 18.0f, 0.0f));
        root.addOrReplaceChild(PartNames.WAIST, CubeListBuilder.create().texOffs(0, 36).addBox(-3.0f, -1.2f, -1.49f, 5.9f, 2.0f, 2.9f, g.extend(-0.1f)), PartPose.offset(0.0f, 19.0f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(30, 25).addBox(-1.0f, 0.0f, -1.53f, 2.0f, 5.0f, 3.0f, g), PartPose.offset((-3.5f) - armOffset.x(), 15.5f + armOffset.y(), 0.0f + armOffset.z()));
        root.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(30, 17).addBox(-1.0f, 0.0f, -1.53f, 2.0f, 5.0f, 3.0f, g), PartPose.offset(3.5f + armOffset.x(), 15.5f + armOffset.y(), 0.0f + armOffset.z()));
        root.addOrReplaceChild(PartNames.INNER_BODY, CubeListBuilder.create().texOffs(0, 17).addBox(-3.0f, -3.0f, -1.5f, 6.0f, 5.0f, 3.0f, g), PartPose.offset(0.0f, 18.0f, 0.0f));
        PartDefinition rightLeg = root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(18, 24).addBox(-2.0f, -0.2f, -2.0f, 3.0f, 4.0f, 3.0f, g.extend(-0.1f)), PartPose.offset(1.5f, 20.0f, 0.5f));
        PartDefinition leftLeg = root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(18, 17).addBox(-1.0f, -0.2f, -2.0f, 3.0f, 4.0f, 3.0f, g.extend(-0.1f)), PartPose.offset(-1.5f, 20.0f, 0.5f));
        rightLeg.addOrReplaceChild(PartNames.RIGHT_FOOT, CubeListBuilder.create().texOffs(0, 25).addBox(-2.0f, 2.9f, -2.0f, 3.0f, 1.0f, 3.0f, g), PartPose.offset(0.0f, 0.0f, 0.0f));
        leftLeg.addOrReplaceChild(PartNames.LEFT_FOOT, CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-1.0f, 2.9f, -2.0f, 3.0f, 1.0f, 3.0f, g).mirror(false), PartPose.offset(0.0f, 0.0f, 0.0f));
        head.addOrReplaceChild(PartNames.HAT, CubeListBuilder.create(), PartPose.ZERO);
        return mesh;
    }

    public void setupAnim(final T state) {
        HumanoidArm prioritizeArm;
        super.setupAnim((HumanoidModel<T>) state);
        float swimAmount = state.swimAmount;
        this.head.xRot = state.xRot * 0.017453292f;
        this.head.yRot = state.yRot * 0.017453292f;
        if (state.isFallFlying) {
            this.head.xRot = -0.7853982f;
        }
        float animationPos = state.walkAnimationPos;
        float animationSpeed = state.walkAnimationSpeed;
        this.rightArm.xRot = (((Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 2.0f) * animationSpeed) * 0.5f) / state.speedValue;
        this.leftArm.xRot = (((Mth.cos(animationPos * 0.6662f) * 2.0f) * animationSpeed) * 0.5f) / state.speedValue;
        this.rightLeg.xRot = ((Mth.cos(animationPos * 0.6662f) * 1.4f) * animationSpeed) / state.speedValue;
        this.leftLeg.xRot = ((Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f) * animationSpeed) / state.speedValue;
        this.rightLeg.yRot = 0.005f;
        this.leftLeg.yRot = -0.005f;
        this.rightLeg.zRot = 0.005f;
        this.leftLeg.zRot = -0.005f;
        if (state.isPassenger) {
            ModelPart modelPart = this.rightArm;
            modelPart.xRot -= 0.62831855f;
            ModelPart modelPart2 = this.leftArm;
            modelPart2.xRot -= 0.62831855f;
            this.rightLeg.xRot = -1.4137167f;
            this.rightLeg.yRot = 0.31415927f;
            this.rightLeg.zRot = 0.07853982f;
            this.leftLeg.xRot = -1.4137167f;
            this.leftLeg.yRot = -0.31415927f;
            this.leftLeg.zRot = -0.07853982f;
        }
        if (state.isUsingItem) {
            prioritizeArm = state.useItemHand.asArm(state.mainArm);
        } else {
            HumanoidArm offHandArm = InteractionHand.OFF_HAND.asArm(state.mainArm);
            prioritizeArm = state.getArmPose(offHandArm).isTwoHanded() ? state.mainArm : offHandArm;
        }
        if (prioritizeArm == HumanoidArm.RIGHT) {
            poseRightArm(state);
            if (!state.rightArmPose.affectsOffhandPose()) {
                poseLeftArm(state);
            }
        } else {
            poseLeftArm(state);
            if (!state.leftArmPose.affectsOffhandPose()) {
                poseRightArm(state);
            }
        }
        setupAttackAnimation(state);
        if (state.isCrouching) {
            this.body.xRot = 0.5f;
            this.rightArm.xRot += 0.4f;
            this.leftArm.xRot += 0.4f;
            this.rightLeg.z += 4.0f;
            this.leftLeg.z += 4.0f;
            this.head.y += 4.2f;
            this.body.y += 3.2f;
            this.leftArm.y += 3.2f;
            this.rightArm.y += 3.2f;
        }
        if (state.rightArmPose != ArmPose.SPYGLASS) {
            AnimationUtils.bobModelPart(this.rightArm, state.ageInTicks, 1.0f);
        }
        if (state.leftArmPose != ArmPose.SPYGLASS) {
            AnimationUtils.bobModelPart(this.leftArm, state.ageInTicks, -1.0f);
        }
        if (swimAmount > 0.0f) {
            setupSwimAnimation(state, animationPos, swimAmount);
        }
    }

    protected void setupSwimAnimation(final T state, final float animationPos, final float swimAmount) {
        if (!state.isFallFlying) {
            this.head.xRot = Mth.rotLerpRad(swimAmount, this.head.xRot, -0.7853982f);
        }
        float swimPos = animationPos % 26.0f;
        HumanoidArm swingArm = state.currentSwing != null ? state.currentSwing.hand().asArm(state.mainArm) : null;
        float rightArmSwimAmount = (state.rightArmPose == ArmPose.SPEAR || swingArm == HumanoidArm.RIGHT) ? 0.0f : swimAmount;
        float leftArmSwimAmount = (state.leftArmPose == ArmPose.SPEAR || swingArm == HumanoidArm.LEFT) ? 0.0f : swimAmount;
        if (!state.isUsingItem) {
            if (swimPos < 14.0f) {
                this.leftArm.xRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.xRot, 0.0f);
                this.rightArm.xRot = Mth.lerp(rightArmSwimAmount, this.rightArm.xRot, 0.0f);
                this.leftArm.yRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.yRot, 3.1415927f);
                this.rightArm.yRot = Mth.lerp(rightArmSwimAmount, this.rightArm.yRot, 3.1415927f);
                this.leftArm.zRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.zRot, 3.1415927f + ((1.8707964f * quadraticArmUpdate(swimPos)) / quadraticArmUpdate(14.0f)));
                this.rightArm.zRot = Mth.lerp(rightArmSwimAmount, this.rightArm.zRot, 3.1415927f - ((1.8707964f * quadraticArmUpdate(swimPos)) / quadraticArmUpdate(14.0f)));
            } else if (swimPos >= 14.0f && swimPos < 22.0f) {
                float internalSwimPos = (swimPos - 14.0f) / 8.0f;
                this.leftArm.xRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.xRot, 1.5707964f * internalSwimPos);
                this.rightArm.xRot = Mth.lerp(rightArmSwimAmount, this.rightArm.xRot, 1.5707964f * internalSwimPos);
                this.leftArm.yRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.yRot, 3.1415927f);
                this.rightArm.yRot = Mth.lerp(rightArmSwimAmount, this.rightArm.yRot, 3.1415927f);
                this.leftArm.zRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.zRot, 5.012389f - (1.8707964f * internalSwimPos));
                this.rightArm.zRot = Mth.lerp(rightArmSwimAmount, this.rightArm.zRot, 1.2707963f + (1.8707964f * internalSwimPos));
            } else if (swimPos >= 22.0f && swimPos < 26.0f) {
                float internalSwimPos2 = (swimPos - 22.0f) / 4.0f;
                this.leftArm.xRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.xRot, 1.5707964f - (1.5707964f * internalSwimPos2));
                this.rightArm.xRot = Mth.lerp(rightArmSwimAmount, this.rightArm.xRot, 1.5707964f - (1.5707964f * internalSwimPos2));
                this.leftArm.yRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.yRot, 3.1415927f);
                this.rightArm.yRot = Mth.lerp(rightArmSwimAmount, this.rightArm.yRot, 3.1415927f);
                this.leftArm.zRot = Mth.rotLerpRad(leftArmSwimAmount, this.leftArm.zRot, 3.1415927f);
                this.rightArm.zRot = Mth.lerp(rightArmSwimAmount, this.rightArm.zRot, 3.1415927f);
            }
        }
        this.leftLeg.xRot = Mth.lerp(swimAmount, this.leftLeg.xRot, 0.3f * Mth.cos((animationPos * 0.33333334f) + 3.1415927f));
        this.rightLeg.xRot = Mth.lerp(swimAmount, this.rightLeg.xRot, 0.3f * Mth.cos(animationPos * 0.33333334f));
    }

    private void poseRightArm(final T state) {
        switch (state.rightArmPose.ordinal()) {
            case 0:
                this.rightArm.yRot = 0.0f;
                return;
            case 1:
                this.rightArm.xRot = (this.rightArm.xRot * 0.5f) - 0.31415927f;
                this.rightArm.yRot = 0.0f;
                return;
            case 2:
                poseBlockingArm(this.rightArm, true);
                return;
            case 3:
                this.rightArm.yRot = (-0.1f) + this.head.yRot;
                this.leftArm.yRot = 0.1f + this.head.yRot + 0.4f;
                this.rightArm.xRot = (-1.5707964f) + this.head.xRot;
                this.leftArm.xRot = (-1.5707964f) + this.head.xRot;
                return;
            case 4:
                this.rightArm.xRot = (this.rightArm.xRot * 0.5f) - 3.1415927f;
                this.rightArm.yRot = 0.0f;
                return;
            case 5:
                AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, state.maxCrossbowChargeDuration, state.ticksUsingItem, true);
                return;
            case 6:
                AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
                return;
            case 7:
                this.rightArm.xRot = Math.clamp((this.head.xRot - SPYGLASS_ARM_ROT_X) - (state.isCrouching ? 0.2617994f : 0.0f), -2.4f, 3.3f);
                this.rightArm.yRot = this.head.yRot - 0.2617994f;
                return;
            case 8:
                this.rightArm.xRot = Math.clamp(this.head.xRot, -1.2f, 1.2f) - 1.4835298f;
                this.rightArm.yRot = this.head.yRot - 0.5235988f;
                return;
            case 9:
                this.rightArm.xRot = (this.rightArm.xRot * 0.5f) - 0.62831855f;
                this.rightArm.yRot = 0.0f;
                return;
            case 10:
                SpearAnimations.thirdPersonHandUse(this.rightArm, this.head, HumanoidArm.RIGHT, state.getUseItemStackForArm(HumanoidArm.RIGHT), state);
                return;
            default:
                return;
        }
    }

    private void poseLeftArm(final T state) {
        switch (state.leftArmPose.ordinal()) {
            case 0:
                this.leftArm.yRot = 0.0f;
                return;
            case 1:
                this.leftArm.xRot = (this.leftArm.xRot * 0.5f) - 0.31415927f;
                this.leftArm.yRot = 0.0f;
                return;
            case 2:
                poseBlockingArm(this.leftArm, false);
                return;
            case 3:
                this.rightArm.yRot = ((-0.1f) + this.head.yRot) - 0.4f;
                this.leftArm.yRot = 0.1f + this.head.yRot;
                this.rightArm.xRot = (-1.5707964f) + this.head.xRot;
                this.leftArm.xRot = (-1.5707964f) + this.head.xRot;
                return;
            case 4:
                this.leftArm.xRot = (this.leftArm.xRot * 0.5f) - 3.1415927f;
                this.leftArm.yRot = 0.0f;
                return;
            case 5:
                AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, state.maxCrossbowChargeDuration, state.ticksUsingItem, false);
                return;
            case 6:
                AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, false);
                return;
            case 7:
                this.leftArm.xRot = Math.clamp((this.head.xRot - SPYGLASS_ARM_ROT_X) - (state.isCrouching ? 0.2617994f : 0.0f), -2.4f, 3.3f);
                this.leftArm.yRot = this.head.yRot + 0.2617994f;
                return;
            case 8:
                this.leftArm.xRot = Math.clamp(this.head.xRot, -1.2f, 1.2f) - 1.4835298f;
                this.leftArm.yRot = this.head.yRot + 0.5235988f;
                return;
            case 9:
                this.leftArm.xRot = (this.leftArm.xRot * 0.5f) - 0.62831855f;
                this.leftArm.yRot = 0.0f;
                return;
            case 10:
                SpearAnimations.thirdPersonHandUse(this.leftArm, this.head, HumanoidArm.LEFT, state.getUseItemStackForArm(HumanoidArm.LEFT), state);
                return;
            default:
                return;
        }
    }

    private void poseBlockingArm(final ModelPart arm, final boolean right) {
        arm.xRot = ((arm.xRot * 0.5f) - 0.9424779f) + Math.clamp(this.head.xRot, HIGHEST_SHIELD_BLOCKING_ANGLE, LOWEST_SHIELD_BLOCKING_ANGLE);
        arm.yRot = ((right ? -30.0f : 30.0f) * 0.017453292f) + Math.clamp(this.head.yRot, -0.5235988f, 0.5235988f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setupAttackAnimation(final T state) {
        float swingAnimation = state.swingAnimation;
        LivingEntity.SwingDescription swing = state.currentSwing;
        if (swingAnimation <= 0.0f || swing == null) {
            return;
        }
        HumanoidArm swingArm = swing.hand().asArm(state.mainArm);
        this.body.yRot = Mth.sin(Mth.sqrt(swingAnimation) * 6.2831855f) * 0.2f;
        if (swingArm == HumanoidArm.LEFT) {
            this.body.yRot *= -1.0f;
        }
        float ageScale = state.ageScale;
        this.rightArm.z = Mth.sin(this.body.yRot) * 5.0f * ageScale;
        this.rightArm.x = (-Mth.cos(this.body.yRot)) * 5.0f * ageScale;
        this.leftArm.z = (-Mth.sin(this.body.yRot)) * 5.0f * ageScale;
        this.leftArm.x = Mth.cos(this.body.yRot) * 5.0f * ageScale;
        this.rightArm.yRot += this.body.yRot;
        this.leftArm.yRot += this.body.yRot;
        this.leftArm.xRot += this.body.yRot;
        switch (swing.animation().type()) {
            case WHACK:
                float aa = Mth.sin(Ease.outQuart(swingAnimation) * 3.1415927f);
                float bb = Mth.sin(swingAnimation * 3.1415927f) * (-(this.head.xRot - 0.7f)) * 0.75f;
                ModelPart attackArm = getArm(swingArm);
                attackArm.xRot -= (aa * 1.2f) + bb;
                attackArm.yRot += this.body.yRot * 2.0f;
                attackArm.zRot += Mth.sin(swingAnimation * 3.1415927f) * (-0.4f);
                return;
            case NONE:
            default:
                return;
            case STAB:
                SpearAnimations.thirdPersonAttackHand(this, swingAnimation, swingArm);
                return;
        }
    }

    private float quadraticArmUpdate(final float x) {
        return ((-65.0f) * x) + (x * x);
    }

    @Override // net.minecraft.client.model.ArmedModel
    public void translateToHand(final HumanoidRenderState state, final HumanoidArm arm, final PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        getArm(arm).translateAndRotate(poseStack);
    }

    public ModelPart getArm(final HumanoidArm arm) {
        if (arm == HumanoidArm.LEFT) {
            return this.leftArm;
        }
        return this.rightArm;
    }

    @Override // net.minecraft.client.model.HeadedModel
    public ModelPart getHead() {
        return this.head;
    }
}
