package net.minecraft.client.data.models.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/data/models/model/DelegatedModel.class */
public class DelegatedModel implements ModelInstance {
    private final Identifier parent;

    public DelegatedModel(final Identifier parent) {
        this.parent = parent;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.util.function.Supplier
    public JsonElement get() {
        JsonObject result = new JsonObject();
        result.addProperty("parent", this.parent.toString());
        return result;
    }
}
