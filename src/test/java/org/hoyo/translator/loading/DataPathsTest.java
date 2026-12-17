package org.hoyo.translator.loading;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class DataPathsTest {

    @TempDir
    Path tmp;

    @Test
    void createsEmptyFoldersOnFirstRunSoTheFetchCanFillThem() throws Exception {
        DataPaths paths = new DataPaths(tmp.resolve("data").toString(), new ObjectMapper());

        paths.ensureDirectories();

        assertThat(paths.assetsDir()).isDirectory();
        assertThat(paths.textMapsDir()).isDirectory();
        assertThat(paths.readAssetMetadata()).isEmpty();
        assertThat(paths.readTextMapMetadata()).isEmpty();
    }

    @Test
    void keepsFilesThatAreAlreadyThere() throws Exception {
        DataPaths paths = new DataPaths(tmp.resolve("data").toString(), new ObjectMapper());
        Files.createDirectories(paths.textMapsDir());
        Files.writeString(paths.textMapsDir().resolve("TextMapEN.json"), "{}");

        paths.ensureDirectories();

        assertThat(paths.textMapsDir().resolve("TextMapEN.json")).hasContent("{}");
    }
}
