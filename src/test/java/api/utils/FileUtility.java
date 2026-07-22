package api.utils;

import api.exceptions.ApiFrameworkException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FileUtility {

    private FileUtility() {
    }

    public static String readClasspathResourceAsString(String resourcePath) {
        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourcePath)) {

            if (inputStream == null) {
                throw new ApiFrameworkException(
                        "Classpath resource not found: " + resourcePath
                );
            }

            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

        } catch (IOException exception) {
            throw new ApiFrameworkException(
                    "Failed to read classpath resource: " + resourcePath,
                    exception
            );
        }
    }

    public static String readFileAsString(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new ApiFrameworkException(
                    "Failed to read file: " + path,
                    exception
            );
        }
    }

    public static void writeString(Path path, String content) {
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            Files.writeString(path, content, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new ApiFrameworkException(
                    "Failed to write file: " + path,
                    exception
            );
        }
    }

    public static boolean exists(Path path) {
        return Files.exists(path);
    }

    public static void createDirectories(Path path) {
        try {
            Files.createDirectories(path);
        } catch (IOException exception) {
            throw new ApiFrameworkException(
                    "Failed to create directories: " + path,
                    exception
            );
        }
    }
}
