package io.jenkins.plugins.nodefileops.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PathUtilsTest {
    @Test
    public void testIsSubPath() {
        assertEquals(5, PathUtils.matchLength("/root", "/root"));
        assertEquals(5, PathUtils.matchLength("/root", "/root/"));
        assertEquals(5, PathUtils.matchLength("/root", "/root/file"));
        assertEquals(5, PathUtils.matchLength("/root", "/root/file/"));
        assertEquals(5, PathUtils.matchLength("/root", "/root/file/subfile"));
        assertEquals(5, PathUtils.matchLength("/root", "/root/file/subfile/"));
        assertEquals(10, PathUtils.matchLength("/root/file/", "/root/file/subfile/"));
        assertEquals(1, PathUtils.matchLength("/", "/"));
        assertEquals(1, PathUtils.matchLength("/", "/root"));
        assertEquals(0, PathUtils.matchLength("/root", "/"));
        assertEquals(0, PathUtils.matchLength("/root", "/root2"));
        assertEquals(0, PathUtils.matchLength("/root", "/root2/"));
        assertEquals(0, PathUtils.matchLength("/root", "/root2/file"));
        assertEquals(0, PathUtils.matchLength("/", "root"));
    }

    @Test
    public void testIsSubPathOfAny() {
        assertEquals(5, PathUtils.matchLengthOfAny(Arrays.asList("/root", "/root2"), "/root"));
        assertEquals(5, PathUtils.matchLengthOfAny(Arrays.asList("/root", "/root2"), "/root/"));
        assertEquals(5, PathUtils.matchLengthOfAny(Arrays.asList("/root", "/root2"), "/root/file"));
        assertEquals(5, PathUtils.matchLengthOfAny(Arrays.asList("/root", "/root2"), "/root/file/"));
        assertEquals(6, PathUtils.matchLengthOfAny(Arrays.asList("/root", "/root2"), "/root2/file/subfile"));
        assertEquals(6, PathUtils.matchLengthOfAny(Arrays.asList("/root", "/root2"), "/root2/file/subfile/"));
        assertEquals(10, PathUtils.matchLengthOfAny(Arrays.asList("/root/file/", "/root2"), "/root/file/subfile/"));
        assertEquals(1, PathUtils.matchLengthOfAny(Arrays.asList("/", "/root2"), "/"));
        assertEquals(1, PathUtils.matchLengthOfAny(Arrays.asList("/", "/root2"), "/root"));
        assertEquals(0, PathUtils.matchLengthOfAny(Arrays.asList("/root", "/root2"), "/root3"));
        assertEquals(0, PathUtils.matchLengthOfAny(Arrays.asList("/root", "/root2"), "/"));
        assertEquals(0, PathUtils.matchLengthOfAny(Arrays.asList("/", "/root2"), "root"));
    }
}
