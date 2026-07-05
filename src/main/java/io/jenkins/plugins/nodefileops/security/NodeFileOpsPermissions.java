package io.jenkins.plugins.nodefileops.security;

import hudson.security.Permission;
import hudson.security.PermissionGroup;
import hudson.security.PermissionScope;
import jenkins.model.Jenkins;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

import java.util.EnumSet;
import java.util.Set;

@Restricted(NoExternalUse.class)
public final class NodeFileOpsPermissions {

    public static final PermissionGroup GROUP = new PermissionGroup(
        NodeFileOpsPermissions.class,
        Messages._NodeFileOpsPermissions_permissionGroup()
    );

    /*
     * NOTE: Permission names need to be kept in sync with NodeFilePermission enum value
     */

    public static final Permission LIST = new Permission(
        GROUP,
        "List",
        Messages._NodeFileOpsPermissions_permissionListDescription(),
        null,
        PermissionScope.COMPUTER
    );

    public static final Permission READ_FILE = new Permission(
        GROUP,
        "ReadFile",
        Messages._NodeFileOpsPermissions_permissionReadFileDescription(),
        null,
        PermissionScope.COMPUTER
    );

    public static final Permission WRITE_FILE = new Permission(
        GROUP,
        "WriteFile",
        Messages._NodeFileOpsPermissions_permissionWriteFileDescription(),
        null,
        PermissionScope.COMPUTER
    );

    public static final Permission DELETE_FILE = new Permission(
        GROUP,
        "DeleteFile",
        Messages._NodeFileOpsPermissions_permissionDeleteFileDescription(),
        null,
        PermissionScope.COMPUTER
    );

    /**
     * Returns the current permissions of the current user.
     */
    public static Set<NodeFilePermission> getCurrentPermissions() {
        Set<NodeFilePermission> result = EnumSet.noneOf(NodeFilePermission.class);

        Jenkins j = Jenkins.get();

        if (j.hasPermission(NodeFileOpsPermissions.LIST)) {
            result.add(NodeFilePermission.LIST);
        }
        if (j.hasPermission(NodeFileOpsPermissions.READ_FILE)) {
            result.add(NodeFilePermission.READ_FILE);
        }
        if (j.hasPermission(NodeFileOpsPermissions.WRITE_FILE)) {
            result.add(NodeFilePermission.WRITE_FILE);
        }
        if (j.hasPermission(NodeFileOpsPermissions.DELETE_FILE)) {
            result.add(NodeFilePermission.DELETE_FILE);
        }

        return result;
    }

    private NodeFileOpsPermissions() {
    }

    /*
     * calls by RootAction to load the permissions
     */
    public static void init() {
    }
}
