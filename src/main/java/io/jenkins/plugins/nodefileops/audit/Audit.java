package io.jenkins.plugins.nodefileops.audit;

import jenkins.model.Jenkins;

import java.util.logging.Logger;

public final class Audit {
    private static final Logger LOGGER = Logger.getLogger(Audit.class.getName());

    public static void audit(String node, String action, String message) {
        String user = Jenkins.getAuthentication2().getName();
        LOGGER.fine(String.format("[NFB] user=%s node=%s action=%s message=%s", user, node, action, message));
    }
}
