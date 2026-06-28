package io.jenkins.plugins.nodefileops.util;

import java.util.Collection;

public final class PathUtils {

    private PathUtils() {
        /* utility class */
    }

    /**
     * Remove trailing slash and duplicate slashes
     *
     * @param path path
     * @return normalized path
     */
    private static String normalize(String path) {
        String p = path.trim();

        // Normalize path separators
        p = p.replace('\\', '/');

        // Remove duplicate /
        while (p.contains("//")) {
            p = p.replace("//", "/");
        }

        // Remove trailing /
        if (p.length() > 1 && p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }

        return p;
    }

    private static String trimLeadingSlash(String path) {
        if (path.startsWith("/") || path.startsWith("\\")) {
            return path.substring(1);
        }
        return path;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /**
     * Returns the "match length" of childPath relative to basePath
     * <p>
     * Rules:
     * - If childPath is a subpath of basePath or the same path → return the normalized length of basePath
     * - Otherwise return 0
     * </p>
     * <p>
     * Normalization:
     * - Path separators are unified to / (automatically convert \ to /)
     * - Remove trailing /
     * - Do not resolve symbolic links
     * - Do not resolve `..` to prevent path traversal
     * </p>
     *
     * @param basePath  parent path
     * @param childPath child path
     * @return true indicates it's a subpath or the same path, false indicates it's not
     */
    public static int matchLength(String basePath, String childPath) {
        if (isBlank(basePath) || isBlank(childPath)) {
            return 0;
        }

        String base = normalize(basePath);
        String child = normalize(childPath);

        // Exactly equal
        if (base.equals(child)) {
            return base.length();
        }

        // Special handling for root path
        if ("/".equals(base)) {
            return child.startsWith("/") ? 1 : 0;
        }

        // Must match at directory boundary
        if (child.startsWith(base + "/")) {
            return base.length();
        }

        return 0;
    }

    /**
     * Returns the "longest path length" matching path among roots
     * <p>
     * Process:
     * - 1. If path is a subpath of root or the same path, record the normalized length of root; otherwise record 0
     * - 2. After comparing all roots, return the longest recorded length
     * </p>
     *
     * @param roots list of root paths
     * @param path  path to be checked as subpath
     */
    public static int matchLengthOfAny(Collection<String> roots, String path) {
        if (roots == null || roots.isEmpty() || isBlank(path)) {
            return 0;
        }

        int max = 0;

        for (String root : roots) {
            int len = matchLength(root, path);
            if (len > max) {
                max = len;
            }
        }

        return max;
    }

    public static String detectOsSeparator(String path) {
        if (path.contains("\\")) {
            return "\\";
        } else {
            return "/";
        }
    }

    /**
     * Join path with OS separator
     *
     * @param basePath  base path
     * @param childPath child path
     * @return joined path
     */
    public static String joinPath(String basePath, String childPath) {
        String osSep = detectOsSeparator(basePath);
        return normalize(basePath) + osSep + trimLeadingSlash(childPath);
    }
}
