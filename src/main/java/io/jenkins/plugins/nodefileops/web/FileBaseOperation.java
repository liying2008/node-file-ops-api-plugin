package io.jenkins.plugins.nodefileops.web;

import hudson.model.Node;
import hudson.security.Permission;
import io.jenkins.plugins.nodefileops.service.InvalidParameterException;
import io.jenkins.plugins.nodefileops.service.NodeNotFoundException;
import io.jenkins.plugins.nodefileops.service.PermissionDeniedException;
import io.jenkins.plugins.nodefileops.util.NodeUtils;

public abstract class FileBaseOperation {
    private final String nodeName;
    private transient Node node;

    public FileBaseOperation(String nodeName) {
        this.nodeName = nodeName;
    }

    public void checkParameters() throws InvalidParameterException {
        if (nodeName == null) {
            throw new InvalidParameterException("Required Query parameter node is missing");
        }
    }

    public Node getNode() throws NodeNotFoundException {
        if (node == null) {
            node = NodeUtils.getNode(nodeName);
            if (node == null) {
                throw new NodeNotFoundException(nodeName + ": not found");
            }
        }
        return node;
    }

    public abstract void checkPermission(Permission p) throws NodeNotFoundException, PermissionDeniedException;
}
