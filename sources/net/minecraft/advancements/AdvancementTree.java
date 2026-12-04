package net.minecraft.advancements;

import com.google.common.collect.Iterables;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/advancements/AdvancementTree.class */
public class AdvancementTree {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<Identifier, AdvancementNode> nodes = new Object2ObjectLinkedOpenHashMap();

    private void remove(final AdvancementNode node) {
        for (AdvancementNode child : node.children()) {
            remove(child);
        }
        LOGGER.info("Forgot about advancement {}", node.holder());
        this.nodes.remove(node.holder().id());
    }

    public void remove(final Set<Identifier> ids) {
        for (Identifier id : ids) {
            AdvancementNode advancement = this.nodes.get(id);
            if (advancement == null) {
                LOGGER.warn("Told to remove advancement {} but I don't know what that is", id);
            } else {
                remove(advancement);
            }
        }
    }

    public void addAll(final Iterable<AdvancementHolder> advancements) {
        List<AdvancementHolder> advancementsToAdd = new ArrayList<>();
        Objects.requireNonNull(advancementsToAdd);
        advancements.forEach((v1) -> {
            r1.add(v1);
        });
        while (true) {
            if (!advancementsToAdd.isEmpty()) {
                if (!advancementsToAdd.removeIf(this::tryInsert)) {
                    LOGGER.error("Couldn't load advancements: {}", advancementsToAdd);
                    break;
                }
            } else {
                break;
            }
        }
        LOGGER.info("Loaded {} advancements", Integer.valueOf(this.nodes.size()));
    }

    private boolean tryInsert(final AdvancementHolder holder) {
        AdvancementNode parentNode;
        Identifier parentId = holder.value().parent().orElse(null);
        if (parentId != null) {
            parentNode = this.nodes.get(parentId);
            if (parentNode == null) {
                return false;
            }
        } else {
            parentNode = null;
        }
        AdvancementNode node = new AdvancementNode(holder, parentNode);
        if (parentNode != null) {
            parentNode.addChild(node);
        }
        this.nodes.put(holder.id(), node);
        return true;
    }

    public void clear() {
        this.nodes.clear();
    }

    public Iterable<AdvancementNode> roots() {
        return Iterables.filter(nodes(), (v0) -> {
            return v0.isRoot();
        });
    }

    public Iterable<AdvancementNode> tasks() {
        return Iterables.filter(nodes(), (v0) -> {
            return v0.isTask();
        });
    }

    public Collection<AdvancementNode> nodes() {
        return this.nodes.values();
    }

    public AdvancementNode get(final Identifier id) {
        return this.nodes.get(id);
    }

    public AdvancementNode get(final AdvancementHolder advancement) {
        return this.nodes.get(advancement.id());
    }

    public void repositionNodes() {
        for (AdvancementNode root : roots()) {
            if (root.holder().value().display().isPresent()) {
                TreeNodePosition.run(root);
            }
        }
    }
}
