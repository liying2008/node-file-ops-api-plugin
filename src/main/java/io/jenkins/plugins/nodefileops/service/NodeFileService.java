package io.jenkins.plugins.nodefileops.service;

import edu.umd.cs.findbugs.annotations.Nullable;
import hudson.FilePath;
import hudson.model.Node;
import hudson.remoting.VirtualChannel;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.io.FileExistsException;
import org.apache.commons.lang.StringUtils;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class NodeFileService {

    /**
     * Generate a unique file name by appending (n) suffix if file exists
     * e.g. file.txt -> file (1).txt -> file (2).txt
     *
     * @return a new FilePath object with the unique file name
     */
    private static FilePath generateUniqueFileName(FilePath filePath) throws IOException, InterruptedException {
        VirtualChannel channel = filePath.getChannel();
        String fullPath = filePath.getRemote();
        String baseName = filePath.getName();
        String parentPath = fullPath.substring(0, fullPath.lastIndexOf(baseName));
        String name = baseName;
        String extension = "";
        int dotIndex = baseName.lastIndexOf('.');
        if (dotIndex > 0) {
            name = baseName.substring(0, dotIndex);
            extension = baseName.substring(dotIndex);
        }

        int counter = 1;
        while (true) {
            String newName = name + " (" + counter + ")" + extension;
            FilePath testPath = new FilePath(channel, parentPath + newName);
            if (!testPath.exists()) {
                return testPath;
            }
            counter++;
            // Safety limit to prevent infinite loops
            if (counter > 10000) {
                throw new IOException("Unable to generate unique file name after 10000 attempts");
            }
        }
    }

    public static FileEntry detectFile(VirtualChannel channel, String path) throws IOException, InterruptedException {
        return channel.call(new DetectFileCallable(path));
    }

    public static FileEntry detectFile(Node node, String path) throws IOException, InterruptedException, NodeOfflineException {
        VirtualChannel channel = node.getChannel();
        if (channel == null) {
            throw new NodeOfflineException(node.getNodeName() + ": is offline");
        }
        return detectFile(channel, path);
    }

    public static List<FileEntry> list(VirtualChannel channel, String path) throws IOException, InterruptedException {
        return channel.call(new ListFilesCallable(path));
    }

    public static List<FileEntry> list(Node node, String path) throws IOException, InterruptedException, NodeOfflineException {
        VirtualChannel channel = node.getChannel();
        if (channel == null) {
            throw new NodeOfflineException(node.getNodeName() + ": is offline");
        }
        return list(channel, path);
    }

    private static void saveFile(FileItem fileItem, FilePath destPath) throws IOException, InterruptedException {
        // Push the stream from Master to Agent via copyFrom
        try (InputStream is = fileItem.getInputStream()) {
            destPath.copyFrom(is);
            // copyFrom handles all serialization and remote transfer logic internally
        } finally {
            // Clean up Master temporary file
            fileItem.delete();
        }
    }

    /**
     * create an empty dir or create a file from fileItem
     *
     * @param destPath the destination path, maybe a directory or a file
     * @param isDir    whether the destPath is a directory
     * @param fileItem the file item to be saved, maybe null
     */
    private static void saveToDestPath(FilePath destPath, boolean isDir, FileItem fileItem) throws IOException, InterruptedException {
        if (isDir) {
            // Create empty directory, ignore fileItem param
            destPath.mkdirs();
        } else {
            if (fileItem == null) {
                // Create empty file
                destPath.write("", StandardCharsets.UTF_8.name());
            } else {
                // Create file from fileItem
                saveFile(fileItem, destPath);
            }
        }
    }

    public static void writeFile(Node node, String path, boolean isDir, @Nullable FileItem fileItem, FileConflictStrategy strategy) throws IOException, InterruptedException, NodeOfflineException {
        if (StringUtils.isEmpty(path)) {
            throw new PathEmptyException("Path is empty");
        }
        FilePath destPath = node.createPath(path);
        if (destPath == null) {
            throw new NodeOfflineException(node.getNodeName() + ": is offline");
        }
        if (destPath.exists()) {
            switch (strategy) {
                case OVERWRITE:
                    // Delete existing file or directory
                    destPath.deleteRecursive();
                    // Create new file or directory
                    saveToDestPath(destPath, isDir, fileItem);
                    break;
                case IGNORE:
                    break;
                case FAIL:
                    throw new FileExistsException("File already exists");
                case RENAME:
                    // Generate unique name for the new file
                    FilePath uniqueDestPath = generateUniqueFileName(destPath);
                    // Create new file or directory
                    saveToDestPath(uniqueDestPath, isDir, fileItem);
                    break;
                default:
                    // unreachable
                    throw new IllegalArgumentException("Invalid strategy: " + strategy);
            }
        } else {
            // Create new file or directory
            saveToDestPath(destPath, isDir, fileItem);
        }
    }

    public static void deleteFile(VirtualChannel channel, String path, boolean recursive) throws IOException, InterruptedException {
        channel.call(new DeleteFileCallable(path, recursive));
    }

    public static void deleteFile(Node node, String path, boolean recursive) throws IOException, InterruptedException, NodeOfflineException {
        VirtualChannel channel = node.getChannel();
        if (channel == null) {
            throw new NodeOfflineException(node.getNodeName() + ": is offline");
        }
        deleteFile(channel, path, recursive);
    }

    public static void deleteFiles(Node node, String[] paths, boolean recursive) throws IOException, InterruptedException, NodeOfflineException {
        VirtualChannel channel = node.getChannel();
        if (channel == null) {
            throw new NodeOfflineException(node.getNodeName() + ": is offline");
        }
        for (String path : paths) {
            deleteFile(channel, path, recursive);
        }
    }

    public static void writeFiles(Node node, String[] paths, FileItem[] fileItems, FileConflictStrategy strategy) throws IOException, InterruptedException, NodeOfflineException {
        if (paths == null || paths.length == 0) {
            throw new PathEmptyException("Paths array is empty");
        }

        for (int i = 0; i < paths.length; i++) {
            String path = paths[i];
            FileItem fileItem = (fileItems != null && i < fileItems.length) ? fileItems[i] : null;
            writeFile(node, path, false, fileItem, strategy);
        }
    }

    public static void copyFile(Node node, String source, String target, FileConflictStrategy strategy) throws IOException, InterruptedException, NodeOfflineException {
        if (StringUtils.isEmpty(source)) {
            throw new PathEmptyException("Source path is empty");
        }
        if (StringUtils.isEmpty(target)) {
            throw new PathEmptyException("Target path is empty");
        }

        FilePath sourcePath = node.createPath(source);
        FilePath targetPath = node.createPath(target);

        if (sourcePath == null || targetPath == null) {
            throw new NodeOfflineException(node.getNodeName() + ": is offline");
        }

        if (!sourcePath.exists()) {
            throw new FileNotFoundException(source + ": file not found");
        }

        if (targetPath.exists()) {
            switch (strategy) {
                case OVERWRITE:
                    targetPath.deleteRecursive();
                    break;
                case IGNORE:
                    return;
                case FAIL:
                    throw new FileExistsException(target + ": file already exists");
                case RENAME:
                    // Generate unique name for the target
                    targetPath = generateUniqueFileName(targetPath);
                    break;
                default:
                    throw new IllegalArgumentException("Invalid strategy: " + strategy);
            }
        }

        if (sourcePath.isDirectory()) {
            sourcePath.copyRecursiveTo(targetPath);
        } else {
            sourcePath.copyTo(targetPath);
        }
    }

    public static void moveFile(Node node, String source, String target, FileConflictStrategy strategy) throws IOException, InterruptedException, NodeOfflineException {
        if (StringUtils.isEmpty(source)) {
            throw new PathEmptyException("Source path is empty");
        }
        if (StringUtils.isEmpty(target)) {
            throw new PathEmptyException("Target path is empty");
        }

        FilePath sourcePath = node.createPath(source);
        FilePath targetPath = node.createPath(target);

        if (sourcePath == null || targetPath == null) {
            throw new NodeOfflineException(node.getNodeName() + ": is offline");
        }

        if (!sourcePath.exists()) {
            throw new FileNotFoundException(source + ": file not found");
        }

        if (targetPath.exists()) {
            switch (strategy) {
                case OVERWRITE:
                    targetPath.deleteRecursive();
                    break;
                case IGNORE:
                    return;
                case FAIL:
                    throw new FileExistsException(target + ": file already exists");
                case RENAME:
                    // Generate unique name for the target
                    targetPath = generateUniqueFileName(targetPath);
                    break;
                default:
                    throw new IllegalArgumentException("Invalid strategy: " + strategy);
            }
        }

        sourcePath.renameTo(targetPath);
    }
}
