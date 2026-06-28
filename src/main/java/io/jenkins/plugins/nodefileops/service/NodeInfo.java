package io.jenkins.plugins.nodefileops.service;

import edu.umd.cs.findbugs.annotations.CheckForNull;

import java.util.List;

public class NodeInfo {
    /**
     * Node name
     */
    private final String name;
    /**
     * Node display name
     */
    private final String displayName;
    /**
     * Node URL
     */
    private final String url;
    /**
     * Whether the node is offline
     */
    private final boolean offline;
    /**
     * Whether the node is a Unix system (not Windows)
     * null if the computer is disconnected and therefore we don't know whether it is Unix or not.
     */
    private final Boolean isUnix;
    /**
     * List of authorized paths
     */
    private final List<AuthorizedPath> authorizedPaths;

    public NodeInfo(String name, String displayName, String url, boolean offline, Boolean isUnix, List<AuthorizedPath> authorizedPaths) {
        this.name = name;
        this.displayName = displayName;
        this.url = url;
        this.offline = offline;
        this.isUnix = isUnix;
        this.authorizedPaths = authorizedPaths;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getUrl() {
        return url;
    }

    public boolean isOffline() {
        return offline;
    }

    @CheckForNull
    public Boolean getUnix() {
        return isUnix;
    }

    public List<AuthorizedPath> getAuthorizedPaths() {
        return authorizedPaths;
    }
}
