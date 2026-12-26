
package com.velox.vpn;

import android.content.Context;

import java.io.File;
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

            output.write(config.getBytes(
                    StandardCharsets.UTF_8));

            output.getFD().sync();
        }

        file.setReadable(false, false);
        file.setReadable(true, true);
        file.setWritable(false, false);
        file.setWritable(true, true);
    }

    public static String load(Context context)
            throws Exception {

        File file = new File(
                context.getFilesDir(), FILE_NAME);

        if (!file.exists()) {
            throw new IllegalStateException(
                    "VPN configuration not imported");
        }

        byte[] data =
                java.nio.file.Files.readAllBytes(file.toPath());

        return new String(data, StandardCharsets.UTF_8);
    }

    public static boolean exists(Context context) {

        return new File(
                context.getFilesDir(), FILE_NAME).exists();
    }
}
