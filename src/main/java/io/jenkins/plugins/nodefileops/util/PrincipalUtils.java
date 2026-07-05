package io.jenkins.plugins.nodefileops.util;

import io.jenkins.plugins.nodefileops.config.PrincipalAuthorization;
import org.springframework.security.core.Authentication;

import java.util.List;

public final class PrincipalUtils {

    /**
     * Check if the authenticated principal matches the authorization rules
     *
     * @param auth Current authentication information, containing user ID and group (role) information
     * @param pa   Authorization rules, containing the list of allowed principal IDs
     * @return true if the user ID or the user's role/group is in the allowed principal ID list; otherwise false
     */
    public static boolean matchPrincipal(Authentication auth, PrincipalAuthorization pa) {
        // Get the list of principal IDs from authorization rules
        List<String> principalIds = pa.getPrincipalIdsList();
        // If the principal ID list is empty, return false directly
        if (principalIds.isEmpty()) {
            return false;
        }

        String userId = auth.getName();
        // 1. Check user ID match
        if (principalIds.contains(userId)) {
            return true;
        }

        // 2. Check group (role) match
        // TBD : Make sure this is correct ?
        return auth.getAuthorities().stream()
            .anyMatch(authority -> principalIds.contains(authority.getAuthority()));
    }
}
