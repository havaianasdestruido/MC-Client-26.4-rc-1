package net.minecraft.client.model.geom.builders;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

/* loaded from: client (1).jar:net/minecraft/client/model/geom/builders/PartDefinition.class */
public class PartDefinition {
    private final List<CubeDefinition> cubes;
    private final PartPose partPose;
    private final Map<String, PartDefinition> children = new HashMap();

    /* JADX INFO: Access modifiers changed from: package-private */
    public PartDefinition(final List<CubeDefinition> cubes, final PartPose partPose) {
        this.cubes = cubes;
        this.partPose = partPose;
    }

    public PartDefinition addOrReplaceChild(final String name, final CubeListBuilder cubes, final PartPose partPose) {
        PartDefinition child = new PartDefinition(cubes.getCubes(), partPose);
        return addOrReplaceChild(name, child);
    }

    public PartDefinition addOrReplaceChild(final String name, final PartDefinition child) {
        PartDefinition previous = this.children.put(name, child);
        if (previous != null) {
            child.children.putAll(previous.children);
        }
        return child;
    }

    public PartDefinition clearRecursively() {
        for (String name : this.children.keySet()) {
            clearChild(name).clearRecursively();
        }
        return this;
    }

    public PartDefinition clearChild(final String name) {
        PartDefinition child = this.children.get(name);
        if (child == null) {
            throw new IllegalArgumentException("No child with name: " + name);
        }
        return addOrReplaceChild(name, CubeListBuilder.create(), child.partPose);
    }

    public void retainPartsAndChildren(final Set<String> parts) {
        for (Map.Entry<String, PartDefinition> entry : this.children.entrySet()) {
            PartDefinition child = entry.getValue();
            if (!parts.contains(entry.getKey())) {
                addOrReplaceChild(entry.getKey(), CubeListBuilder.create(), child.partPose).retainPartsAndChildren(parts);
            }
        }
    }

    public void retainExactParts(final Set<String> parts) {
        for (Map.Entry<String, PartDefinition> entry : this.children.entrySet()) {
            PartDefinition child = entry.getValue();
            if (parts.contains(entry.getKey())) {
                child.clearRecursively();
            } else {
                addOrReplaceChild(entry.getKey(), CubeListBuilder.create(), child.partPose).retainExactParts(parts);
            }
        }
    }

    public ModelPart bake(final int texScaleX, final int texScaleY) {
        Object2ObjectArrayMap<String, ModelPart> bakedChildren = (Object2ObjectArrayMap) this.children.entrySet().stream().collect(Collectors.toMap((v0) -> {
            return v0.getKey();
        }, e -> {
            return ((PartDefinition) e.getValue()).bake(texScaleX, texScaleY);
        }, a, b -> {
            return a;
        }, Object2ObjectArrayMap::new));
        List<ModelPart.Cube> bakedCubes = this.cubes.stream().map(definition -> {
            return definition.bake(texScaleX, texScaleY);
        }).toList();
        ModelPart result = new ModelPart(bakedCubes, bakedChildren);
        result.setInitialPose(this.partPose);
        result.loadPose(this.partPose);
        return result;
    }

    public PartDefinition getChild(final String name) {
        return this.children.get(name);
    }

    public Set<Map.Entry<String, PartDefinition>> getChildren() {
        return this.children.entrySet();
    }

    public PartDefinition transformed(final UnaryOperator<PartPose> function) {
        PartDefinition newPart = new PartDefinition(this.cubes, (PartPose) function.apply(this.partPose));
        newPart.children.putAll(this.children);
        return newPart;
    }

    public PartDefinition transformCubes(final UnaryOperator<CubeDefinition> transformer) {
        List<CubeDefinition> newCubes = (List) this.cubes.stream().map(transformer).collect(Collectors.toList());
        PartDefinition newPart = new PartDefinition(newCubes, this.partPose);
        newPart.children.putAll(this.children);
        return newPart;
    }
}
