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
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.lang.StringUtils;

import java.io.IOException;

public final class MultiPathOperation extends FileBaseOperation {
    private final String[] paths;

    public MultiPathOperation(String nodeName, String[] paths) {
        super(nodeName);
        this.paths = paths;
    }

    @Override
    public void checkParameters() throws InvalidParameterException {
        super.checkParameters();
        if (paths == null || paths.length == 0) {
            throw new InvalidParameterException("Required Query parameter paths is missing");
        }
        for (String path : paths) {
            if (StringUtils.isEmpty(path)) {
                throw new InvalidParameterException("There is an empty path in paths");
            }
        }
    }

    @Override
    public void checkPermission(Permission p) throws NodeNotFoundException, PermissionDeniedException {
        Node node = getNode();
        for (String path : paths) {
            if (!NodeService.hasPathPermission(node, path, p)) {
                throw new PermissionDeniedException(p.name + ": permission denied");
            }
        }
    }

    public void writeFiles(FileItem[] fileItems, FileConflictStrategy strategy) throws NodeNotFoundException, NodeOfflineException, IOException, InterruptedException {
        Node node = getNode();
        NodeFileService.writeFiles(node, paths, fileItems, strategy);
    }

    public void deleteFiles(boolean recursive) throws NodeNotFoundException, NodeOfflineException, IOException, InterruptedException {
        Node node = getNode();
        NodeFileService.deleteFiles(node, paths, recursive);
    }
}
