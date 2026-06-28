package io.jenkins.plugins.nodefileops.config;

import hudson.Extension;
import hudson.model.Describable;
import hudson.model.Descriptor;
import jenkins.model.Jenkins;
import org.apache.commons.lang.StringUtils;
import org.kohsuke.stapler.DataBoundConstructor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class AuthorizationEntry implements Describable<AuthorizationEntry> {
    private final List<String> allowedRoots;
    private final List<PrincipalAuthorization> authorizations;

    @DataBoundConstructor
    public AuthorizationEntry(String allowedRoots, // Receive string from UI (newline separated)
                              List<PrincipalAuthorization> authorizations) {
        // Split string by newline and trim whitespace
        this.allowedRoots = allowedRoots == null ? Collections.emptyList() :
            Arrays.stream(allowedRoots.split("[\n\r]+"))
            .map(String::trim)
            .filter(StringUtils::isNotEmpty)
            .collect(Collectors.toList());
        this.authorizations = authorizations == null
            ? Collections.emptyList()
            : authorizations;
    }

    /**
     * Used for UI echo: convert List back to string
     */
    public String getAllowedRoots() {
        return String.join("\n", allowedRoots);
    }

    public List<String> getAllowedRootsList() {
        return allowedRoots;
    }

    public List<PrincipalAuthorization> getAuthorizations() {
        return authorizations;
    }

    @Override
    public Descriptor<AuthorizationEntry> getDescriptor() {
        return Jenkins.get().getDescriptorByType(DescriptorImpl.class);
    }

    @Extension
    public static class DescriptorImpl extends Descriptor<AuthorizationEntry> {
        @Override
        public String getDisplayName() {
            return Messages.AuthorizationEntry_DescriptorImpl_displayName();
        }
    }
}
