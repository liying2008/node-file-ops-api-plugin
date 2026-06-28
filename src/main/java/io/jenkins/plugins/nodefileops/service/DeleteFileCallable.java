package io.jenkins.plugins.nodefileops.service;

import jenkins.security.MasterToSlaveCallable;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;

public class DeleteFileCallable extends MasterToSlaveCallable<Void, IOException> {
    private static final Logger LOGGER = Logger.getLogger(DeleteFileCallable.class.getName());
    private final String path;
    private final boolean recursive;

    public DeleteFileCallable(String path, boolean recursive) {
        this.path = path;
        this.recursive = recursive;
    }

    @Override
    public Void call() throws IOException {
        if (StringUtils.isEmpty(path)) {
            throw new PathEmptyException("Path is empty");
        }
        Path p = Paths.get(path).normalize();
        if (!Files.exists(p)) {
            throw new FileNotFoundException("File not found");
        }
        if (Files.isDirectory(p)) {
            if (recursive) {
                FileUtils.deleteDirectory(p.toFile());
            } else {
                Files.delete(p);
            }
        } else {
            Files.delete(p);
        }
        return null;
    }
}
