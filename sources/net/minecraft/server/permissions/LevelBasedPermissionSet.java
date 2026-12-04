package net.minecraft.server.permissions;

import net.minecraft.server.permissions.Permission;

/* loaded from: client (1).jar:net/minecraft/server/permissions/LevelBasedPermissionSet.class */
public interface LevelBasedPermissionSet extends PermissionSet {
    @Deprecated
    public static final LevelBasedPermissionSet ALL = create(PermissionLevel.ALL);
    public static final LevelBasedPermissionSet MODERATOR = create(PermissionLevel.MODERATORS);
    public static final LevelBasedPermissionSet GAMEMASTER = create(PermissionLevel.GAMEMASTERS);
    public static final LevelBasedPermissionSet ADMIN = create(PermissionLevel.ADMINS);
    public static final LevelBasedPermissionSet OWNER = create(PermissionLevel.OWNERS);

    PermissionLevel level();

    @Override // net.minecraft.server.permissions.PermissionSet
    default boolean hasPermission(final Permission permission) {
        if (permission instanceof Permission.HasCommandLevel) {
            Permission.HasCommandLevel levelCheck = (Permission.HasCommandLevel) permission;
            return level().isEqualOrHigherThan(levelCheck.level());
        } else if (permission.equals(Permissions.COMMANDS_ENTITY_SELECTORS)) {
            return level().isEqualOrHigherThan(PermissionLevel.GAMEMASTERS);
        } else {
            return false;
        }
    }

    @Override // net.minecraft.server.permissions.PermissionSet
    default PermissionSet union(final PermissionSet other) {
        if (other instanceof LevelBasedPermissionSet) {
            LevelBasedPermissionSet otherSet = (LevelBasedPermissionSet) other;
            if (level().isEqualOrHigherThan(otherSet.level())) {
                return otherSet;
            }
            return this;
        }
        return super.union(other);
    }

    static LevelBasedPermissionSet forLevel(final PermissionLevel level) {
        switch (level) {
            case ALL:
                return ALL;
            case MODERATORS:
                return MODERATOR;
            case GAMEMASTERS:
                return GAMEMASTER;
            case ADMINS:
                return ADMIN;
            case OWNERS:
                return OWNER;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private static LevelBasedPermissionSet create(final PermissionLevel level) {
        return new LevelBasedPermissionSet() { // from class: net.minecraft.server.permissions.LevelBasedPermissionSet.1
            @Override // net.minecraft.server.permissions.LevelBasedPermissionSet
            public PermissionLevel level() {
                return PermissionLevel.this;
            }

            public String toString() {
                return "permission level: " + PermissionLevel.this.name();
            }
        };
    }
}
