package net.minecraft.client.renderer.item;

import java.util.ArrayList;
import java.util.List;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/TrackingItemStackRenderState.class */
public class TrackingItemStackRenderState extends ItemStackRenderState {
    private final List<Object> modelIdentityElements = new ArrayList();

    @Override // net.minecraft.client.renderer.item.ItemStackRenderState
    public void appendModelIdentityElement(final Object element) {
        this.modelIdentityElements.add(element);
    }

    public Object getModelIdentity() {
        return this.modelIdentityElements;
    }
}
