package com.apexclient.request.util;

/**
 * Static formatting utilities used from Thymeleaf templates.
 */
public class FormatUtil {

    private FormatUtil() {}

    public static String formatBytes(long bytes) {
        if (bytes <= 0) return "0 B";
        String[] units = {"B", "KB", "MB", "GB"};
        int i = (int) (Math.log(bytes) / Math.log(1024));
        if (i >= units.length) i = units.length - 1;
        return String.format("%.1f %s", bytes / Math.pow(1024, i), units[i]);
    }
}
