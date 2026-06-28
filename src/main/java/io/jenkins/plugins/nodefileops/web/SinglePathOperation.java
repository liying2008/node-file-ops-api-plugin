package io.jenkins.plugins.nodefileops.web;

import hudson.model.Node;
import hudson.security.Permission;
import io.jenkins.plugins.nodefileops.service.FileConflictStrategy;
import io.jenkins.plugins.nodefileops.service.FileEntry;
import io.jenkins.plugins.nodefileops.service.InvalidParameterException;
import io.jenkins.plugins.nodefileops.service.NodeFileService;
import io.jenkins.plugins.nodefileops.service.NodeNotFoundException;
import io.jenkins.plugins.nodefileops.service.NodeOfflineException;
import io.jenkins.plugins.nodefileops.service.NodeService;
import io.jenkins.plugins.nodefileops.service.PermissionDeniedException;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.lang.StringUtils;

import java.io.IOException;
import java.util.List;

public final class SinglePathOperation extends FileBaseOperation {
    private final String path;

    public SinglePathOperation(String nodeName, String path) {
        super(nodeName);
        this.path = path;
    }

    @Override
    public void checkParameters() throws InvalidParameterException {
        super.checkParameters();
        if (path == null) {
            throw new InvalidParameterException("Required Query parameter path is missing");
        }
        if (StringUtils.isEmpty(path)) {
            throw new InvalidParameterException("Path is empty");
        }
    }

    @Override
    public void checkPermission(Permission p) throws NodeNotFoundException, PermissionDeniedException {
        if (!NodeService.hasPathPermission(getNode(), path, p)) {
            throw new PermissionDeniedException(p.name + ": permission denied");
        }
    }

    public List<FileEntry> listFiles() throws NodeNotFoundException, NodeOfflineException, IOException, InterruptedException {
        Node node = getNode();
        return NodeFileService.list(node, path);
    }

    public void writeFile(boolean isDir, FileItem fileItem, FileConflictStrategy strategy) throws NodeNotFoundException, NodeOfflineException, IOException, InterruptedException {
        Node node = getNode();
        NodeFileService.writeFile(node, path, isDir, fileItem, strategy);
    }

    public void deleteFile(boolean recursive) throws NodeNotFoundException, NodeOfflineException, IOException, InterruptedException {
        Node node = getNode();
        NodeFileService.deleteFile(node, path, recursive);
    }
}
