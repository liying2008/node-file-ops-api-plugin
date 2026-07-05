package io.jenkins.plugins.nodefileops.security;

import hudson.security.Permission;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

@Restricted(NoExternalUse.class)
public enum NodeFilePermission {
    LIST("List"),
    READ_FILE("ReadFile"),
    WRITE_FILE("WriteFile"),
    DELETE_FILE("DeleteFile"),
    ;

    /**
     * NOTE: value needs to be consistent with the Permission name in NodeFileOpsPermissions for easy conversion
     */
    private final String value;

    NodeFilePermission(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static NodeFilePermission fromPermission(Permission p) {
        for (NodeFilePermission value : NodeFilePermission.values()) {
            if (value.value.equals(p.name)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown permission: " + p);
    }

    @Override
    public String toString() {
        switch (this) {
            case LIST:
                return Messages.NodeFileOpsPermissions_permissionListShortDescription();
            case READ_FILE:
                return Messages.NodeFileOpsPermissions_permissionReadFileShortDescription();
            case WRITE_FILE:
                return Messages.NodeFileOpsPermissions_permissionWriteFileShortDescription();
            case DELETE_FILE:
                return Messages.NodeFileOpsPermissions_permissionDeleteFileShortDescription();
            default:
                return name();
        }
    }
}
