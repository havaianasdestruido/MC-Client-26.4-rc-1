package net.minecraft.server.permissions;

/* loaded from: client (1).jar:net/minecraft/server/permissions/PermissionSet.class */
public interface PermissionSet {
    public static final PermissionSet NO_PERMISSIONS = permission -> {
        return false;
    };
    public static final PermissionSet ALL_PERMISSIONS = permission -> {
        return true;
    };

    boolean hasPermission(Permission permission);

    default PermissionSet union(final PermissionSet other) {
        if (other instanceof PermissionSetUnion) {
            return other.union(this);
        }
        return new PermissionSetUnion(this, other);
    }
}
