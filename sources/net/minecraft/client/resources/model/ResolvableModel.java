package net.minecraft.client.resources.model;

import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/resources/model/ResolvableModel.class */
public interface ResolvableModel {

    /* loaded from: client (1).jar:net/minecraft/client/resources/model/ResolvableModel$Resolver.class */
    public interface Resolver {
        void markDependency(Identifier id);
    }

    void resolveDependencies(Resolver resolver);
}
