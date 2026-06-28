package io.jenkins.plugins.nodefileops.config;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import hudson.model.Node;
import hudson.slaves.NodeProperty;
import hudson.slaves.NodePropertyDescriptor;
import org.kohsuke.stapler.DataBoundConstructor;

import java.util.Collections;
import java.util.List;

public class NodeFileOpsNodeProperty extends NodeProperty<Node> {
    private final boolean enabled;
    private final List<AuthorizationEntry> authorizationEntries;

    @DataBoundConstructor
    public NodeFileOpsNodeProperty(boolean enabled, List<AuthorizationEntry> authorizationEntries) {
        this.enabled = enabled;
        this.authorizationEntries = authorizationEntries == null
            ? Collections.emptyList()
            : authorizationEntries;
    }

    public boolean isEnabled() {
        return enabled;
    }

    @NonNull
    public List<AuthorizationEntry> getAuthorizationEntries() {
        return authorizationEntries;
    }

    @Extension
    public static class DescriptorImpl extends NodePropertyDescriptor {
        @Override
        public String getDisplayName() {
            return Messages.NodeFileOpsNodeProperty_DescriptorImpl_displayName();
        }
    }
}
