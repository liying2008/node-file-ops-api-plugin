package io.jenkins.plugins.nodefileops.util;

import edu.umd.cs.findbugs.annotations.NonNull;
import org.apache.commons.lang.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

public final class EncoderUtils {
    private static final Logger LOGGER = Logger.getLogger(EncoderUtils.class.getName());

    private EncoderUtils() {
        // Utility class
    }

    @NonNull
    public static String encodeUrl(@NonNull String url) {
        if (url.isEmpty()) {
            return url;
        }
        String encoded = url;
        try {
            encoded = URLEncoder.encode(url, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            LOGGER.severe("Failed to encode url: " + url);
        }
        encoded = StringUtils.replace(encoded, "+", "%20");
        encoded = StringUtils.replace(encoded, "%2B", "+");
        return encoded;
    }
}
