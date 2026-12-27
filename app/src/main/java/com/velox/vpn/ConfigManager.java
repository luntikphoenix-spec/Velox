
package com.velox.vpn;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class ConfigManager {

    private static final String FILE_NAME = "velox.conf";

    public static void save(Context context, String config)
            throws Exception {

        if (config == null ||
                !config.contains("[Interface]") ||
                !config.contains("[Peer]") ||
                !config.contains("PrivateKey =")) {

            throw new IllegalArgumentException(
                    "Invalid WireGuard configuration");
        }

        File file = new File(
                context.getFilesDir(), FILE_NAME);

        try (FileOutputStream output =
                     new FileOutputStream(file)) {

            output.write(config.getBytes(StandardCharsets.UTF_8));
            output.getFD().sync();
        }
    }

    public static String load(Context context)
            throws Exception {

        File file = new File(
                context.getFilesDir(), FILE_NAME);

        if (!file.exists()) {
            throw new IllegalStateException(
                    "Configuration not imported");
        }

        try (FileInputStream input =
                     new FileInputStream(file)) {

            byte[] data = input.readAllBytes();

            return new String(
                    data, StandardCharsets.UTF_8);
        }
    }

    public static boolean exists(Context context) {

        return new File(
                context.getFilesDir(), FILE_NAME).exists();
    }

    public static void delete(Context context) {

        File file = new File(
                context.getFilesDir(), FILE_NAME);

        if (file.exists()) {
            file.delete();
        }
    }
}

