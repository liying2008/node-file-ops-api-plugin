package io.jenkins.plugins.nodefileops.util;

import hudson.model.Node;
import jenkins.model.Jenkins;

public final class NodeUtils {
    public static Node getNode(String nodeName) {
        Jenkins jenkins = Jenkins.get();
        if (nodeName.isEmpty() || nodeName.equals("(built-in)") || nodeName.equals("(master)")) {
            return jenkins;
        }
        return jenkins.getNode(nodeName);
    }
}
