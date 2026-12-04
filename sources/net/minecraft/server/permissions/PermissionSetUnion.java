package net.minecraft.server.permissions;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;

/* loaded from: client (1).jar:net/minecraft/server/permissions/PermissionSetUnion.class */
public class PermissionSetUnion implements PermissionSet {
    private final ReferenceSet<PermissionSet> permissions = new ReferenceArraySet();

    /* JADX INFO: Access modifiers changed from: package-private */
    public PermissionSetUnion(final PermissionSet first, final PermissionSet second) {
        this.permissions.add(first);
        this.permissions.add(second);
        ensureNoUnionsWithinUnions();
    }

    private PermissionSetUnion(final ReferenceSet<PermissionSet> oldPermissions, final PermissionSet other) {
        this.permissions.addAll(oldPermissions);
        this.permissions.add(other);
        ensureNoUnionsWithinUnions();
    }

    private PermissionSetUnion(final ReferenceSet<PermissionSet> oldPermissions, final ReferenceSet<PermissionSet> other) {
        this.permissions.addAll(oldPermissions);
        this.permissions.addAll(other);
        ensureNoUnionsWithinUnions();
    }

    @Override // net.minecraft.server.permissions.PermissionSet
    public boolean hasPermission(final Permission permission) {
        ObjectIterator it = this.permissions.iterator();
        while (it.hasNext()) {
            PermissionSet set = (PermissionSet) it.next();
            if (set.hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.server.permissions.PermissionSet
    public PermissionSet union(final PermissionSet other) {
        if (other instanceof PermissionSetUnion) {
            PermissionSetUnion otherUnion = (PermissionSetUnion) other;
            return new PermissionSetUnion(this.permissions, otherUnion.permissions);
        }
        return new PermissionSetUnion(this.permissions, other);
    }

    @VisibleForTesting
    public ReferenceSet<PermissionSet> getPermissions() {
        return new ReferenceArraySet(this.permissions);
    }

    private void ensureNoUnionsWithinUnions() {
        ObjectIterator it = this.permissions.iterator();
        while (it.hasNext()) {
            PermissionSet set = (PermissionSet) it.next();
            if (set instanceof PermissionSetUnion) {
                throw new IllegalArgumentException("Cannot have PermissionSetUnion within another PermissionSetUnion");
            }
        }
    }
}
