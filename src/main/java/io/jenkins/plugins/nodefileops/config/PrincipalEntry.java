package io.jenkins.plugins.nodefileops.config;

import hudson.Extension;
import hudson.model.AbstractDescribableImpl;
import hudson.model.AutoCompletionCandidates;
import hudson.model.Descriptor;
import hudson.model.User;
import hudson.util.FormValidation;
import jenkins.model.Jenkins;
import org.apache.commons.lang.StringUtils;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.DoNotUse;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.QueryParameter;

import java.util.Collection;

/**
 * Represents a single user or group entry in the list
 */
public class PrincipalEntry extends AbstractDescribableImpl<PrincipalEntry> {

    private final String principalId;

    @DataBoundConstructor
    public PrincipalEntry(String principalId) {
        this.principalId = principalId;
    }

    public String getPrincipalId() {
        return principalId;
    }

    /**
     * Get the detailed name for UI display
     * (e.g., input "admin", display "Administrator")
     */
    public String getDisplayName() {
        if (StringUtils.isBlank(principalId)) return "";

        // 1. Try to find user
        User u = User.getById(principalId, false);
        if (u != null) {
            return u.getDisplayName() + " (User)";
        }

        // 2. Try to find group (Jenkins core doesn't have direct Group object)
        // Simply return ID or get more information through SecurityRealm
        try {
            if (Jenkins.get().getAuthorizationStrategy().getGroups().contains(principalId)) {
                return principalId + " (Group)";
            }
        } catch (Exception ignore) {
        }

        return "Unknown ID";
    }

    @Extension
    public static class DescriptorImpl extends Descriptor<PrincipalEntry> {
        @Override
        public String getDisplayName() {
            return "User/Group Entry";
        }

        // Auto-completion (hints during input)
        @Restricted(DoNotUse.class)
        public AutoCompletionCandidates doAutoCompletePrincipalId(@QueryParameter String value) {
            AutoCompletionCandidates c = new AutoCompletionCandidates();
            if (value == null) return c;
            String v = value.toLowerCase();

            // Auto-complete users
            for (User u : User.getAll()) {
                if (u.getId().toLowerCase().contains(v)) {
                    c.add(u.getId());
                }
            }

            // Auto-complete groups
            try {
                for (String g : Jenkins.get().getAuthorizationStrategy().getGroups()) {
                    if (g.toLowerCase().contains(v)) {
                        if (!c.getValues().contains(g)) {
                            c.add(g);
                        }
                    }
                }
            } catch (Exception ignore) {
                // no op
            }

            return c;
        }

        // Validation and instant feedback
        // When user finishes input and moves focus away, the message returned will be displayed below the input field
        @Restricted(DoNotUse.class)
        public FormValidation doCheckPrincipalId(@QueryParameter String value) {
            if (StringUtils.isBlank(value)) return FormValidation.error("Required");

            User u = User.getById(value, false);
            if (u != null) {
                return FormValidation.ok("User found: " + u.getDisplayName());
            }

            try {
                Collection<String> groups = Jenkins.get().getAuthorizationStrategy().getGroups();
                for (String group : groups) {
                    if (group.equals(value)) {
                        return FormValidation.ok("Group found: " + group);
                    }
                }
            } catch (Exception ignore) {
                // no op
            }

            return FormValidation.warning("User or Group not found in local records.");
        }
    }
}
