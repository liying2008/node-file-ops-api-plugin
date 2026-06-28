package io.jenkins.plugins.nodefileops.service;

/**
 * The strategy for handling file upload conflicts
 */
public enum FileConflictStrategy {
    /**
     * Delete and recreate
     */
    OVERWRITE("overwrite"),
    /**
     * Ignore, do not create
     */
    IGNORE("ignore"),
    /**
     * Report error, throw exception
     */
    FAIL("fail"),
    /**
     * Rename the file, e.g. file.txt -> file (1).txt
     */
    RENAME("rename");

    private final String id;

    FileConflictStrategy(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    /**
     * Get strategy from string, default to FAIL for safety
     */
    public static FileConflictStrategy fromString(String strategy) {
        for (FileConflictStrategy s : FileConflictStrategy.values()) {
            if (s.id.equalsIgnoreCase(strategy)) {
                return s;
            }
        }
        return FAIL;
    }
}
