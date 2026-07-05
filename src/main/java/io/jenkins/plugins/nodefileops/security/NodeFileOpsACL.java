package io.jenkins.plugins.nodefileops.security;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.security.ACL;
import hudson.security.Permission;
import io.jenkins.plugins.nodefileops.config.AuthorizationEntry;
import io.jenkins.plugins.nodefileops.config.NodeFileOpsNodeProperty;
import io.jenkins.plugins.nodefileops.config.PrincipalAuthorization;
import io.jenkins.plugins.nodefileops.util.PathUtils;
import io.jenkins.plugins.nodefileops.util.PrincipalUtils;
import jenkins.model.Jenkins;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;
import org.springframework.security.core.Authentication;

import java.util.List;

@Restricted(NoExternalUse.class)
public class NodeFileOpsACL extends ACL {
    private final NodeFileOpsNodeProperty property;
    private final String path;

    public NodeFileOpsACL(NodeFileOpsNodeProperty property, String path) {
        this.property = property;
        this.path = path;
    }

    @Override
    public boolean hasPermission2(@NonNull Authentication a, @NonNull Permission permission) {
        boolean result = false;
        int maxMatchLength = 0;
        // If property is null or not enabled, return false directly
        if (property == null || !property.isEnabled()) {
            return false;
        }

        Jenkins j = Jenkins.get();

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
            if ((matchLength == maxMatchLength) && result) {
                // Current match length equals maximum match length and permission already granted, no need to continue checking
                continue;
            }

            boolean currentResult = false;
            List<PrincipalAuthorization> authorizations = entry.getAuthorizations();
            if (authorizations != null && !authorizations.isEmpty()) {
                // Use node-specific authorization configuration
                // Iterate through all authorization configurations in each authorization entry
                for (PrincipalAuthorization pa : authorizations) {
                    // If current configuration has permission settings
                    if (!pa.getPermissions().isEmpty()) {
                        // Check if current user or their groups are in the principalIds list
                        boolean matched = PrincipalUtils.matchPrincipal(a, pa);
                        // If user has permission
                        if (matched) {
                            if (pa.containsPermission(permission)) {
                                currentResult = true;
                                break;
                            }
                        }
                    }
                }
            } else {
                // Use global authorization configuration
                currentResult = j.hasPermission2(a, permission);
            }

            result = currentResult;
            if (matchLength > maxMatchLength) {
                // Current match length is greater than maximum match length, update maximum match length
                maxMatchLength = matchLength;
            }
        }
        return result;
    }
}
