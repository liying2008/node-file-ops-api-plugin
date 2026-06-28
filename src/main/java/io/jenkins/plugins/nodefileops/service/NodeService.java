package io.jenkins.plugins.nodefileops.service;

import hudson.model.Node;
import hudson.security.Permission;
import io.jenkins.plugins.nodefileops.config.NodeFileOpsNodeProperty;
import io.jenkins.plugins.nodefileops.security.NodeFileOpsACL;
import io.jenkins.plugins.nodefileops.security.NodeFilePermission;
import jenkins.model.Jenkins;
import org.springframework.security.core.Authentication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

public final class NodeService {
    private static final Logger LOGGER = Logger.getLogger(NodeService.class.getName());

    /**
     * Get the list of authorized paths accessible to the current user for the specified node
     *
     * @param node Jenkins node object
     * @return List of accessible authorized paths
     */
    public static List<AuthorizedPath> getAccessiblePaths(Node node) {
        // Get the node property configuration and check if file ops is enabled
        NodeFileOpsNodeProperty prop = node.getNodeProperty(NodeFileOpsNodeProperty.class);
        // If property is null or not enabled, return empty list directly
        if (prop == null || !prop.isEnabled()) {
            return Collections.emptyList();
        }
        // Get current user authentication
        Authentication auth = Jenkins.getAuthentication2();
        Map<String, Set<NodeFilePermission>> accessiblePaths = AuthenticationService.getAccessiblePaths(prop, auth);
        // Convert the map to a list of AuthorizedPath objects
        List<AuthorizedPath> authorizedPaths = new ArrayList<>();
        for (Map.Entry<String, Set<NodeFilePermission>> entry : accessiblePaths.entrySet()) {
            String path = entry.getKey();
            FileEntry fileEntry = null;
            try {
                // Detect authorized path file info
                fileEntry = NodeFileService.detectFile(node, path);
            } catch (Exception e) {
                LOGGER.warning("Failed to detect file entry for path " + path + ": " + e.getMessage());
            }
            AuthorizedPath item = new AuthorizedPath(path, fileEntry, entry.getValue());
            authorizedPaths.add(item);
        }

        return authorizedPaths;
    }

    /**
     * Get the permissions that the current user has for the specified path on the specified node
     *
     * @param node Jenkins node object
     * @param path Path
     * @return Set of permissions
     */
    public static Set<NodeFilePermission> getPathPermissions(Node node, String path) {
        NodeFileOpsNodeProperty prop = node.getNodeProperty(NodeFileOpsNodeProperty.class);
        if (prop == null || !prop.isEnabled()) {
            return EnumSet.noneOf(NodeFilePermission.class);
        }
        Authentication auth = Jenkins.getAuthentication2();
        return AuthenticationService.getPathPermissions(prop, auth, path);
    }

    /**
     * Check if the current user has the specified permission for the specified path on the specified node
     *
     * @param node       Jenkins node object
     * @param path       Path
     * @param permission Permission
     * @return Whether the user has the specified permission
     */
    public static boolean hasPathPermission(Node node, String path, Permission permission) {
        NodeFileOpsNodeProperty prop = node.getNodeProperty(NodeFileOpsNodeProperty.class);
        if (prop == null || !prop.isEnabled()) {
            return false;
        }
        Authentication auth = Jenkins.getAuthentication2();
        NodeFileOpsACL acl = new NodeFileOpsACL(prop, path);
        return acl.hasPermission2(auth, permission);
    }
}
