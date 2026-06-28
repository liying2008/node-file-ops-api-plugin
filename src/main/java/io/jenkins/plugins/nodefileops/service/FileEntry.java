package io.jenkins.plugins.nodefileops.service;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

/**
 * MUST be serializable for callable
 */
public class FileEntry implements Serializable {
    private static final Logger LOGGER = Logger.getLogger(FileEntry.class.getName());

    private boolean exists;
    private String name;
    private FileType type;
    private long size;
    private long lastModified;   // epoch millis

    public boolean isExists() {
        return exists;
    }

    public void setExists(boolean exists) {
        this.exists = exists;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public FileType getType() {
        return type;
    }

    public void setType(FileType type) {
        this.type = type;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public long getLastModified() {
        return lastModified;
    }

    public void setLastModified(long lastModified) {
        this.lastModified = lastModified;
    }

    /**
     * Get file name from path, supports root directory
     *
     * @param p Path
     * @return file name
     */
    private static String resolveFileName(Path p) {
        Path fileName = p.getFileName();
        if (fileName == null) {
            // If fileName is null, it means that p is a root directory
            fileName = p.getRoot();
        }
        if (fileName == null) {
            return "";
        }
        String name = fileName.toString();
        if (name.endsWith("\\")) {
            name = name.substring(0, name.length() - 1);
        }
        return name;
    }

    public static FileEntry from(Path p) {
        FileEntry e = new FileEntry();
        e.exists = Files.exists(p);
        e.name = resolveFileName(p);
        e.type = FileType.from(p);
        try {
            e.size = Files.size(p);
        } catch (IOException ex) {
            LOGGER.warning("Failed to get file size: " + ex.getMessage());
        }
        try {
            e.lastModified = Files.getLastModifiedTime(p).toMillis();
        } catch (IOException ex) {
            LOGGER.warning("Failed to get file last modified time: " + ex.getMessage());
        }
        return e;
    }
}
