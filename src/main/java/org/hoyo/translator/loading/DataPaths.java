package org.hoyo.translator.loading;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * Resolves where the runtime-refreshed asset/TextMap files and their
 * metadata live on disk.
 */
@Component
public class DataPaths {

    private final Path baseDir;
    private final ObjectMapper objectMapper;

    public DataPaths(@Value("${translator.data.directory:./data}") String baseDir, ObjectMapper objectMapper) {
        this.baseDir = Paths.get(baseDir);
        this.objectMapper = objectMapper;
    }

    public Path baseDir() {
        return baseDir;
    }

    public Path assetsDir() {
        return baseDir.resolve("assets");
    }

    public Path textMapsDir() {
        return baseDir.resolve("textMaps");
    }

    public Path assetMetadataFile() {
        return assetsDir().resolve(".asset_metadata.json");
    }

    public Path textMapMetadataFile() {
        return textMapsDir().resolve(".sync_metadata.json");
    }

    public Map<String, String> readAssetMetadata() {
        return readMetadata(assetMetadataFile());
    }

    public Map<String, String> readTextMapMetadata() {
        return readMetadata(textMapMetadataFile());
    }

    private Map<String, String> readMetadata(Path file) {
        try {
            if (!Files.exists(file)) {
                return Map.of();
            }
            try (InputStream in = Files.newInputStream(file)) {
                return objectMapper.readValue(in, new TypeReference<>() {});
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read metadata file " + file, e);
        }
    }

    /**
     * Makes sure the data folders exist. On a first run they start empty, the
     * metadata reads as empty, and AssetFetchService downloads every file.
     * Nothing is bundled in the jar any more (the build-time Python sync was removed).
     */
    public void ensureDirectories() throws IOException {
        Files.createDirectories(assetsDir());
        Files.createDirectories(textMapsDir());
    }
}
