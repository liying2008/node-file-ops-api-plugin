package io.jenkins.plugins.nodefileops.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EncoderUtilsTest {
    @Test
    public void testEncodeUrl() {
        assertEquals("file%20name", EncoderUtils.encodeUrl("file name"));
        assertEquals("%E4%B8%AD%E6%96%87%20%E6%96%87%E4%BB%B6%E5%90%8D%20%20abc", EncoderUtils.encodeUrl("中文 文件名  abc"));
        assertEquals("%E4%B8%AD%E6%96%87+%E6%96%87%E4%BB%B6%E5%90%8D%20abc", EncoderUtils.encodeUrl("中文+文件名 abc"));
    }
}
