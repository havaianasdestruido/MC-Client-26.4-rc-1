package com.mojang.blaze3d.framegraph;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import net.minecraft.network.chat.ComponentUtils;

/* loaded from: client (1).jar:com/mojang/blaze3d/framegraph/FrameGraphBuilder.class */
public class FrameGraphBuilder {
    private final List<InternalVirtualResource<?>> internalResources = new ArrayList();
    private final List<ExternalResource<?>> externalResources = new ArrayList();
    private final List<Pass> passes = new ArrayList();

    public FramePass addPass(final String name) {
        Pass pass = new Pass(this, this.passes.size(), name);
        this.passes.add(pass);
        return pass;
    }

    public <T> ResourceHandle<T> importExternal(final String name, final T resource) {
        ExternalResource<?> externalResource = new ExternalResource<>(name, null, resource);
        this.externalResources.add(externalResource);
        return externalResource.handle;
    }

    public <T> ResourceHandle<T> createInternal(final String name, final ResourceDescriptor<T> descriptor) {
        return createInternalResource(name, descriptor, null).handle;
    }

    private <T> InternalVirtualResource<T> createInternalResource(final String name, final ResourceDescriptor<T> descriptor, final Pass createdBy) {
        int id = this.internalResources.size();
        InternalVirtualResource<T> resource = new InternalVirtualResource<>(id, name, createdBy, descriptor);
        this.internalResources.add(resource);
        return resource;
    }

    public void execute(final GraphicsResourceAllocator resourceAllocator) {
        execute(resourceAllocator, Inspector.NONE);
    }

    public void execute(final GraphicsResourceAllocator resourceAllocator, final Inspector inspector) {
        BitSet passesToKeep = identifyPassesToKeep();
        List<Pass> passesInOrder = new ArrayList<>(passesToKeep.cardinality());
        BitSet visiting = new BitSet(this.passes.size());
        for (Pass pass : this.passes) {
            resolvePassOrder(pass, passesToKeep, visiting, passesInOrder);
        }
        assignResourceLifetimes(passesInOrder);
        for (Pass pass2 : passesInOrder) {
            for (InternalVirtualResource<?> resource : pass2.resourcesToAcquire) {
                inspector.acquireResource(resource.name);
                resource.acquire(resourceAllocator);
            }
            inspector.beforeExecutePass(pass2.name);
            pass2.task.run();
            inspector.afterExecutePass(pass2.name);
            int nextSetBit = pass2.resourcesToRelease.nextSetBit(0);
            while (true) {
                int id = nextSetBit;
                if (id >= 0) {
                    InternalVirtualResource<?> resource2 = this.internalResources.get(id);
                    inspector.releaseResource(resource2.name);
                    resource2.release(resourceAllocator);
                    nextSetBit = pass2.resourcesToRelease.nextSetBit(id + 1);
                }
            }
        }
    }

    private BitSet identifyPassesToKeep() {
        Deque<Pass> scratchQueue = new ArrayDeque<>(this.passes.size());
        BitSet passesToKeep = new BitSet(this.passes.size());
        for (VirtualResource<?> resource : this.externalResources) {
            Pass pass = ((Handle) resource.handle).createdBy;
            if (pass != null) {
                discoverAllRequiredPasses(pass, passesToKeep, scratchQueue);
            }
        }
        for (Pass pass2 : this.passes) {
            if (pass2.disableCulling) {
                discoverAllRequiredPasses(pass2, passesToKeep, scratchQueue);
            }
        }
        return passesToKeep;
    }

    private void discoverAllRequiredPasses(final Pass sourcePass, final BitSet visited, final Deque<Pass> passesToTrace) {
        passesToTrace.add(sourcePass);
        while (!passesToTrace.isEmpty()) {
            Pass pass = passesToTrace.poll();
            if (!visited.get(pass.id)) {
                visited.set(pass.id);
                int nextSetBit = pass.requiredPassIds.nextSetBit(0);
                while (true) {
                    int id = nextSetBit;
                    if (id >= 0) {
                        passesToTrace.add(this.passes.get(id));
                        nextSetBit = pass.requiredPassIds.nextSetBit(id + 1);
                    }
                }
            }
        }
    }

    private void resolvePassOrder(final Pass pass, final BitSet passesToFind, final BitSet visiting, final List<Pass> output) {
        if (visiting.get(pass.id)) {
            String involvedPasses = (String) visiting.stream().mapToObj(id -> {
                return this.passes.get(id).name;
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
            throw new IllegalStateException("Frame graph cycle detected between " + involvedPasses);
        } else if (passesToFind.get(pass.id)) {
            visiting.set(pass.id);
            passesToFind.clear(pass.id);
            int nextSetBit = pass.requiredPassIds.nextSetBit(0);
            while (true) {
                int id2 = nextSetBit;
                if (id2 < 0) {
                    break;
                }
                resolvePassOrder(this.passes.get(id2), passesToFind, visiting, output);
                nextSetBit = pass.requiredPassIds.nextSetBit(id2 + 1);
            }
            for (Handle<?> handle : pass.writesFrom) {
                int nextSetBit2 = ((Handle) handle).readBy.nextSetBit(0);
                while (true) {
                    int id3 = nextSetBit2;
                    if (id3 >= 0) {
                        if (id3 != pass.id) {
                            resolvePassOrder(this.passes.get(id3), passesToFind, visiting, output);
                        }
                        nextSetBit2 = ((Handle) handle).readBy.nextSetBit(id3 + 1);
                    }
                }
            }
            output.add(pass);
            visiting.clear(pass.id);
        }
    }

    private void assignResourceLifetimes(final Collection<Pass> passesInOrder) {
        Pass[] lastPassByResource = new Pass[this.internalResources.size()];
        for (Pass pass : passesInOrder) {
            int nextSetBit = pass.requiredResourceIds.nextSetBit(0);
            while (true) {
                int id = nextSetBit;
                if (id >= 0) {
                    InternalVirtualResource<?> resource = this.internalResources.get(id);
                    Pass lastPass = lastPassByResource[id];
                    lastPassByResource[id] = pass;
                    if (lastPass == null) {
                        pass.resourcesToAcquire.add(resource);
                    } else {
                        lastPass.resourcesToRelease.clear(id);
                    }
                    pass.resourcesToRelease.set(id);
                    nextSetBit = pass.requiredResourceIds.nextSetBit(id + 1);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/framegraph/FrameGraphBuilder$Pass.class */
    public class Pass implements FramePass {
        private final int id;
        private final String name;
        private final List<Handle<?>> writesFrom;
        private final BitSet requiredResourceIds;
        private final BitSet requiredPassIds;
        private Runnable task;
        private final List<InternalVirtualResource<?>> resourcesToAcquire;
        private final BitSet resourcesToRelease;
        private boolean disableCulling;
        final /* synthetic */ FrameGraphBuilder this$0;

        public Pass(final FrameGraphBuilder this$0, final int id, final String name) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.writesFrom = new ArrayList();
            this.requiredResourceIds = new BitSet();
            this.requiredPassIds = new BitSet();
            this.task = () -> {
            };
            this.resourcesToAcquire = new ArrayList();
            this.resourcesToRelease = new BitSet();
            this.id = id;
            this.name = name;
        }

        private <T> void markResourceRequired(final Handle<T> handle) {
            VirtualResource<T> virtualResource = ((Handle) handle).holder;
            if (virtualResource instanceof InternalVirtualResource) {
                InternalVirtualResource<?> resource = (InternalVirtualResource) virtualResource;
                this.requiredResourceIds.set(((InternalVirtualResource) resource).id);
            }
        }

        private void markPassRequired(final Pass pass) {
            this.requiredPassIds.set(pass.id);
        }

        @Override // com.mojang.blaze3d.framegraph.FramePass
        public <T> ResourceHandle<T> createsInternal(final String name, final ResourceDescriptor<T> descriptor) {
            InternalVirtualResource<T> resource = this.this$0.createInternalResource(name, descriptor, this);
            this.requiredResourceIds.set(((InternalVirtualResource) resource).id);
            return resource.handle;
        }

        @Override // com.mojang.blaze3d.framegraph.FramePass
        public <T> void reads(final ResourceHandle<T> handle) {
            _reads((Handle) handle);
        }

        private <T> void _reads(final Handle<T> handle) {
            markResourceRequired(handle);
            if (((Handle) handle).createdBy != null) {
                markPassRequired(((Handle) handle).createdBy);
            }
            ((Handle) handle).readBy.set(this.id);
        }

        @Override // com.mojang.blaze3d.framegraph.FramePass
        public <T> ResourceHandle<T> readsAndWrites(final ResourceHandle<T> handle) {
            return _readsAndWrites((Handle) handle);
        }

        @Override // com.mojang.blaze3d.framegraph.FramePass
        public void requires(final FramePass pass) {
            this.requiredPassIds.set(((Pass) pass).id);
        }

        @Override // com.mojang.blaze3d.framegraph.FramePass
        public void disableCulling() {
            this.disableCulling = true;
        }

        private <T> Handle<T> _readsAndWrites(final Handle<T> handle) {
            this.writesFrom.add(handle);
            _reads(handle);
            return handle.writeAndAlias(this);
        }

        @Override // com.mojang.blaze3d.framegraph.FramePass
        public void executes(final Runnable task) {
            this.task = task;
        }

        public String toString() {
            return this.name;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/framegraph/FrameGraphBuilder$Handle.class */
    public static class Handle<T> implements ResourceHandle<T> {
        private final VirtualResource<T> holder;
        private final int version;
        private final Pass createdBy;
        private final BitSet readBy = new BitSet();
        private Handle<T> aliasedBy;

        private Handle(final VirtualResource<T> holder, final int version, final Pass createdBy) {
            this.holder = holder;
            this.version = version;
            this.createdBy = createdBy;
        }

        @Override // com.mojang.blaze3d.resource.ResourceHandle
        public T get() {
            return this.holder.get();
        }

        private Handle<T> writeAndAlias(final Pass pass) {
            if (this.holder.handle != this) {
                throw new IllegalStateException("Handle " + String.valueOf(this) + " is no longer valid, as its contents were moved into " + String.valueOf(this.aliasedBy));
            }
            Handle<T> newHandle = new Handle<>(this.holder, this.version + 1, pass);
            this.holder.handle = newHandle;
            this.aliasedBy = newHandle;
            return newHandle;
        }

        public String toString() {
            if (this.createdBy != null) {
                return String.valueOf(this.holder) + "#" + this.version + " (from " + String.valueOf(this.createdBy) + ")";
            }
            return String.valueOf(this.holder) + "#" + this.version;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/framegraph/FrameGraphBuilder$VirtualResource.class */
    public static abstract class VirtualResource<T> {
        public final String name;
        public Handle<T> handle;

        public abstract T get();

        public VirtualResource(final String name, final Pass createdBy) {
            this.name = name;
            this.handle = new Handle<>(this, 0, createdBy);
        }

        public String toString() {
            return this.name;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/framegraph/FrameGraphBuilder$InternalVirtualResource.class */
    public static class InternalVirtualResource<T> extends VirtualResource<T> {
        private final int id;
        private final ResourceDescriptor<T> descriptor;
        private T physicalResource;

        public InternalVirtualResource(final int id, final String name, final Pass createdBy, final ResourceDescriptor<T> descriptor) {
            super(name, createdBy);
            this.id = id;
            this.descriptor = descriptor;
        }

        @Override // com.mojang.blaze3d.framegraph.FrameGraphBuilder.VirtualResource
        public T get() {
            return (T) Objects.requireNonNull(this.physicalResource, "Resource is not currently available");
        }

        public void acquire(final GraphicsResourceAllocator allocator) {
            if (this.physicalResource != null) {
                throw new IllegalStateException("Tried to acquire physical resource, but it was already assigned");
            }
            this.physicalResource = (T) allocator.acquire(this.descriptor);
        }

        public void release(final GraphicsResourceAllocator allocator) {
            if (this.physicalResource == null) {
                throw new IllegalStateException("Tried to release physical resource that was not allocated");
            }
            allocator.release(this.descriptor, this.physicalResource);
            this.physicalResource = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/framegraph/FrameGraphBuilder$ExternalResource.class */
    public static class ExternalResource<T> extends VirtualResource<T> {
        private final T resource;

        public ExternalResource(final String name, final Pass createdBy, final T resource) {
            super(name, createdBy);
            this.resource = resource;
        }

        @Override // com.mojang.blaze3d.framegraph.FrameGraphBuilder.VirtualResource
        public T get() {
            return this.resource;
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/framegraph/FrameGraphBuilder$Inspector.class */
    public interface Inspector {
        public static final Inspector NONE = new Inspector() { // from class: com.mojang.blaze3d.framegraph.FrameGraphBuilder.Inspector.1
        };

        default void acquireResource(final String name) {
        }

        default void releaseResource(final String name) {
        }

        default void beforeExecutePass(final String name) {
        }

        default void afterExecutePass(final String name) {
        }
    }
}
