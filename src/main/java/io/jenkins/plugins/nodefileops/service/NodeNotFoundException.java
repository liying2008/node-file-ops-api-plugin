package io.jenkins.plugins.nodefileops.service;

public class NodeNotFoundException extends Exception {
    public NodeNotFoundException(String message) {
        super(message);
    }
}
