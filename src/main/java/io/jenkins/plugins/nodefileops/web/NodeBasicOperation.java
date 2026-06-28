package io.jenkins.plugins.nodefileops.web;

import hudson.model.Computer;
import hudson.model.Node;
import io.jenkins.plugins.nodefileops.service.AuthorizedPath;
import io.jenkins.plugins.nodefileops.service.NodeInfo;
import io.jenkins.plugins.nodefileops.service.NodeService;

import java.util.List;

public final class NodeBasicOperation {
    public static NodeInfo getNodeInfo(Node node) {
        String name = null;
        String displayName = null;
        String url = null;
        boolean isOffline = true;
        Boolean isUnix = null;

        Computer computer = node.toComputer();
        if (computer != null) {
            isOffline = computer.isOffline();
            name = computer.getName();
            displayName = computer.getDisplayName();
            url = computer.getUrl();
            isUnix = computer.isUnix();
        }

        // get all accessible path of current user
        List<AuthorizedPath> authorizedPaths = NodeService.getAccessiblePaths(node);

        return new NodeInfo(name, displayName, url, isOffline, isUnix, authorizedPaths);
    }
}
