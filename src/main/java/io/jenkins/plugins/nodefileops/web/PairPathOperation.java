package io.jenkins.plugins.nodefileops.web;

import hudson.model.Node;
import hudson.security.Permission;
import io.jenkins.plugins.nodefileops.service.FileConflictStrategy;
import io.jenkins.plugins.nodefileops.service.InvalidParameterException;
import io.jenkins.plugins.nodefileops.service.NodeFileService;
import io.jenkins.plugins.nodefileops.service.NodeNotFoundException;
import io.jenkins.plugins.nodefileops.service.NodeOfflineException;
import io.jenkins.plugins.nodefileops.service.NodeService;
import io.jenkins.plugins.nodefileops.service.PermissionDeniedException;
import org.apache.commons.lang.StringUtils;

import java.io.IOException;

public final class PairPathOperation extends FileBaseOperation {
    private final String sourcePath;
    private final String targetPath;

    public PairPathOperation(String nodeName, String sourcePath, String targetPath) {
        super(nodeName);
        this.sourcePath = sourcePath;
        this.targetPath = targetPath;
    }

    @Override
    public void checkParameters() throws InvalidParameterException {
        super.checkParameters();
        if (StringUtils.isEmpty(sourcePath)) {
            throw new InvalidParameterException("Source path is empty");
        }
        if (StringUtils.isEmpty(targetPath)) {
            throw new InvalidParameterException("Target path is empty");
        }
    }

    /**
     * DO NOT USE this method to check permission, use checkPermission(Permission, String) instead.
     * @param p permission
     * @throws NodeNotFoundException
     * @throws PermissionDeniedException
     */
    @Override
    public void checkPermission(Permission p) throws NodeNotFoundException, PermissionDeniedException {
        throw new PermissionDeniedException("DO NOT USE");
    }

    /**
     * Check permission for the given path.
     * @param p permission to check
     * @param path path to check permission for
     * @throws NodeNotFoundException
     * @throws PermissionDeniedException
     */
    public void checkPermission(Permission p, String path) throws NodeNotFoundException, PermissionDeniedException {
        Node node = getNode();
        if (!NodeService.hasPathPermission(node, path, p)) {
            throw new PermissionDeniedException(p.name + ": permission denied");
        }
    }

    public void copyFile(FileConflictStrategy strategy) throws NodeNotFoundException, NodeOfflineException, IOException, InterruptedException {
        Node node = getNode();
        NodeFileService.copyFile(node, sourcePath, targetPath, strategy);
    }

    public void moveFile(FileConflictStrategy strategy) throws NodeNotFoundException, NodeOfflineException, IOException, InterruptedException {
        Node node = getNode();
        NodeFileService.moveFile(node, sourcePath, targetPath, strategy);
    }
}
