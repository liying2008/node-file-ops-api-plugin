package io.jenkins.plugins.nodefileops.service;

import jenkins.security.MasterToSlaveCallable;
import org.apache.commons.lang.StringUtils;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ListFilesCallable extends MasterToSlaveCallable<List<FileEntry>, IOException> {
    private final String path;

    public ListFilesCallable(String path) {
        this.path = path;
    }

    @Override
    public List<FileEntry> call() throws IOException {
        if (StringUtils.isEmpty(path)) {
            throw new PathEmptyException("Path is empty");
        }
        Path dir = Paths.get(path).normalize();
        if (!Files.isDirectory(dir)) throw new NotDirectoryException("Not a directory");

        List<FileEntry> entries = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
            for (Path p : ds) {
                entries.add(FileEntry.from(p));
            }
        }
        return entries;
    }
}
