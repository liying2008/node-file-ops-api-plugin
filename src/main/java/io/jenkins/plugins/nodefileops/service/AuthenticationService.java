package io.jenkins.plugins.nodefileops.service;

import edu.umd.cs.findbugs.annotations.NonNull;
import io.jenkins.plugins.nodefileops.config.AuthorizationEntry;
import io.jenkins.plugins.nodefileops.config.NodeFileOpsNodeProperty;
import io.jenkins.plugins.nodefileops.config.PrincipalAuthorization;
import io.jenkins.plugins.nodefileops.security.NodeFileOpsPermissions;
import io.jenkins.plugins.nodefileops.security.NodeFilePermission;
import io.jenkins.plugins.nodefileops.util.PathUtils;
import io.jenkins.plugins.nodefileops.util.PrincipalUtils;
import org.springframework.security.core.Authentication;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


public final class AuthenticationService {
    /**
     * Get accessible paths for the user and their corresponding permission sets
     *
     * @param property Node file ops node property containing authorization configuration
     * @param auth     User authentication information containing username and groups (roles)
     * @return Returns a map where keys are accessible paths and values are corresponding permission sets
     */
    @NonNull
    public static Map<String, Set<NodeFilePermission>> getAccessiblePaths(NodeFileOpsNodeProperty property, Authentication auth) {
        // map of accessible paths to their permissions
        Map<String, Set<NodeFilePermission>> accessible = new HashMap<>();
        // If property is null or not enabled, return empty map directly
        if (property == null || !property.isEnabled()) {
            return Collections.emptyMap();
        }

        // Iterate through all authorization entries in the property
        for (AuthorizationEntry entry : property.getAuthorizationEntries()) {
            List<PrincipalAuthorization> authorizations = entry.getAuthorizations();
            if (authorizations != null && !authorizations.isEmpty()) {
                // Use node's authorization configuration
                // Iterate through all authorization configurations in each authorization entry
                for (PrincipalAuthorization pa : authorizations) {
                    // If current configuration has permission settings
                    if (!pa.getPermissions().isEmpty()) {
                        // Check if current user or their groups are in the principalIds list
                        boolean matched = PrincipalUtils.matchPrincipal(auth, pa);
                        // If user has permission
                        if (matched) {
                            // Iterate through all allowed root paths
                            for (String rootPath : entry.getAllowedRootsList()) {
                                // If path already exists in result set, add permissions; otherwise create new entry
                                if (accessible.containsKey(rootPath)) {
                                    accessible.get(rootPath).addAll(pa.getPermissions());
                                } else {
                                    accessible.put(rootPath, pa.getPermissions());
                                }
                            }
                        }
                    }
                }
            } else {
                // Use global authorization configuration
                Set<NodeFilePermission> currentPermissions = NodeFileOpsPermissions.getCurrentPermissions();
                if (!currentPermissions.isEmpty()) {
                    // Iterate through all allowed root paths
                    for (String rootPath : entry.getAllowedRootsList()) {
                        // If path already exists in result set, add permissions; otherwise create new entry
                        if (accessible.containsKey(rootPath)) {
                            accessible.get(rootPath).addAll(currentPermissions);
                        } else {
                            accessible.put(rootPath, currentPermissions);
                        }
                    }
                }
            }
        }
        return accessible;
    }

    /**
     * Get the permission set for a specific path
     *
     * @param property Node file ops node property containing authorization configuration
     * @param auth     User authentication information containing username and groups (roles)
     * @param path     Path to be checked
     * @return Returns the permission set for the path
     */
    @NonNull
    public static Set<NodeFilePermission> getPathPermissions(NodeFileOpsNodeProperty property, Authentication auth, String path) {
        Set<NodeFilePermission> permissions = EnumSet.noneOf(NodeFilePermission.class);
        int maxMatchLength = 0;
        // If property is null or not enabled, return empty set directly
        if (property == null || !property.isEnabled()) {
            return EnumSet.noneOf(NodeFilePermission.class);
        }

        // Iterate through all authorization entries in the property
        for (AuthorizationEntry entry : property.getAuthorizationEntries()) {
            int matchLength = PathUtils.matchLengthOfAny(entry.getAllowedRootsList(), path);
            if (matchLength == 0) {
                // Path does not match
                continue;
            }
            if (matchLength < maxMatchLength) {
                // Current match length is less than maximum match length, skip
                continue;
            }
            Set<NodeFilePermission> thisPermissions = EnumSet.noneOf(NodeFilePermission.class);
            List<PrincipalAuthorization> authorizations = entry.getAuthorizations();
            if (authorizations != null && !authorizations.isEmpty()) {
                // Use node's authorization configuration
                // Iterate through all authorization configurations in each authorization entry
                for (PrincipalAuthorization pa : authorizations) {
                    // If current configuration has permission settings
                    if (!pa.getPermissions().isEmpty()) {
                        // Check if current user or their groups are in the principalIds list
                        boolean matched = PrincipalUtils.matchPrincipal(auth, pa);
                        // If user has permission
                        if (matched) {
                            thisPermissions.addAll(pa.getPermissions());
                        }
                    }
                }
            } else {
                // Use global authorization configuration
                Set<NodeFilePermission> currentPermissions = NodeFileOpsPermissions.getCurrentPermissions();
                if (!currentPermissions.isEmpty()) {
                    thisPermissions.addAll(currentPermissions);
                }
            }
            if (matchLength > maxMatchLength) {
                // Current match length is greater than maximum match length, update max match length and permission set
                maxMatchLength = matchLength;
                permissions.clear();
                permissions.addAll(thisPermissions);
            } else {
                // Current match length equals maximum match length, merge permission sets
                permissions.addAll(thisPermissions);
            }
        }
        return permissions;
    }
}
