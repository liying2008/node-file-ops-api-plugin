package io.jenkins.plugins.nodefileops.service;

import io.jenkins.plugins.nodefileops.security.NodeFilePermission;

import java.util.Set;

/**
 * Represents an authorized path and its associated permissions.
 */
public class AuthorizedPath {
    /**
     * The path that is authorized.
     */
    private final String path;
    /**
     * The file info associated with the authorized path.
     */
    private final FileEntry file;
    /**
     * The permissions granted to the authorized path. CAN NOT be empty.
     */
    private final Set<NodeFilePermission> permissions;

    public AuthorizedPath(String path, FileEntry file, Set<NodeFilePermission> permissions) {
        this.path = path;
        this.file = file;
        this.permissions = permissions;
    }

    public String getPath() {
        return path;
    }

    public FileEntry getFile() {
        return file;
    }

    public Set<NodeFilePermission> getPermissions() {
        return permissions;
    }
}
