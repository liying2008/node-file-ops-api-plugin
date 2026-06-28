package io.jenkins.plugins.nodefileops.service;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * MUST be serializable for callable
 */
public class FileType implements Serializable {

    private final boolean dir;
    private final boolean symlink;
    private final String mimeType;

    public FileType(boolean dir, boolean symlink, String mimeType) {
        this.dir = dir;
        this.symlink = symlink;
        this.mimeType = mimeType;
    }

    public boolean isDir() {
        return dir;
    }

    public boolean isSymlink() {
        return symlink;
    }

    public String getMimeType() {
        return mimeType;
    }

    /**
     * Resolve the mime type of the file, do not throw exception
     *
     * @param p Path
     * @return mime type
     */
    private static String resolveContentType(Path p) {
        try {
            return Files.probeContentType(p);
        } catch (IOException e) {
            return null;
        }
    }

    public static FileType from(Path p) {
        boolean isDir = Files.isDirectory(p);
        boolean isSymlink = Files.isSymbolicLink(p);
        String mime = isDir ? "inode/directory" : resolveContentType(p);
        // if (mime == null) mime = "application/octet-stream";
        return new FileType(isDir, isSymlink, mime);
    }
}
