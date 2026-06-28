package io.jenkins.plugins.nodefileops.config;

import hudson.Extension;
import hudson.model.Describable;
import hudson.model.Descriptor;
import hudson.security.Permission;
import hudson.util.FormValidation;
import io.jenkins.plugins.nodefileops.security.NodeFilePermission;
import jenkins.model.Jenkins;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.QueryParameter;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PrincipalAuthorization implements Describable<PrincipalAuthorization> {

    private final List<PrincipalEntry> principals;
    private final Set<NodeFilePermission> permissions;

    @DataBoundConstructor
    public PrincipalAuthorization(List<PrincipalEntry> principals,
                                  Set<NodeFilePermission> permissions) {
        this.principals = principals == null ? Collections.emptyList() : principals;
        this.permissions = permissions == null
            ? EnumSet.noneOf(NodeFilePermission.class)
            : permissions;
    }

    public List<PrincipalEntry> getPrincipals() {
        return principals;
    }

    public List<String> getPrincipalIdsList() {
        return principals.stream()
            .map(PrincipalEntry::getPrincipalId)
            .collect(Collectors.toList());
    }

    public Set<NodeFilePermission> getPermissions() {
        return permissions;
    }

    public boolean containsPermission(NodeFilePermission p) {
        return permissions.contains(p);
    }

    public boolean containsPermission(Permission p) {
        return containsPermission(NodeFilePermission.fromPermission(p));
    }

    public boolean canList() {
        return permissions.contains(NodeFilePermission.LIST);
    }

    public boolean canRead() {
        return permissions.contains(NodeFilePermission.READ_FILE);
    }

    public boolean canDelete() {
        return permissions.contains(NodeFilePermission.DELETE_FILE);
    }

    @Override
    public Descriptor<PrincipalAuthorization> getDescriptor() {
        return Jenkins.get().getDescriptorByType(DescriptorImpl.class);
    }

    @Extension
    public static class DescriptorImpl extends Descriptor<PrincipalAuthorization> {

        @Override
        public String getDisplayName() {
            return Messages.PrincipalAuthorization_DescriptorImpl_displayName();
        }

        public FormValidation doCheckPermissions(@QueryParameter String[] value) {
            if (value == null || value.length == 0) {
                return FormValidation.warning("At least one permission should be granted.");
            }
            return FormValidation.ok();
        }
    }
}
