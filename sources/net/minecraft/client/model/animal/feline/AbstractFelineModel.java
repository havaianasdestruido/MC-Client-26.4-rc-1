package net.minecraft.client.model.animal.feline;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.FelineRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/feline/AbstractFelineModel.class */
public abstract class AbstractFelineModel<S extends FelineRenderState> extends EntityModel<S> {
    protected static final String TAIL_1 = "tail1";
    protected static final String TAIL_2 = "tail2";
    protected final ModelPart leftHindLeg;
    protected final ModelPart rightHindLeg;
    protected final ModelPart leftFrontLeg;
    protected final ModelPart rightFrontLeg;
    protected final ModelPart tail1;
    protected final ModelPart tail2;
    protected final ModelPart head;
    protected final ModelPart body;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractFelineModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
        this.body = root.getChild(PartNames.BODY);
        this.tail1 = root.getChild(TAIL_1);
        this.tail2 = root.getChild(TAIL_2);
        this.leftHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.rightHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
        this.rightFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
    }
}
