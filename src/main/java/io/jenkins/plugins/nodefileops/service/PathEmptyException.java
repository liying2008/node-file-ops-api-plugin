package io.jenkins.plugins.nodefileops.service;

import java.io.IOException;

public class PathEmptyException extends IOException {
    public PathEmptyException(String message) {
        super(message);
    }

    private PathEmptyException(String path, String reason) {
        super(path + ((reason == null)
            ? ""
            : " (" + reason + ")"));
    }
}
