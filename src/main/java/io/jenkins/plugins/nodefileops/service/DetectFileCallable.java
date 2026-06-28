package io.jenkins.plugins.nodefileops.service;

import jenkins.security.MasterToSlaveCallable;
import org.apache.commons.lang.StringUtils;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;

public class DetectFileCallable extends MasterToSlaveCallable<FileEntry, IOException> {
    private static final Logger LOGGER = Logger.getLogger(DetectFileCallable.class.getName());
    private final String path;

    public DetectFileCallable(String path) {
        this.path = path;
    }

    @Override
    public FileEntry call() throws IOException {
        if (StringUtils.isEmpty(path)) {
            throw new PathEmptyException("Path is empty");
        }
        Path p = Paths.get(path);
        return FileEntry.from(p);
    }
}
