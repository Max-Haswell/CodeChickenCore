package codechicken.lib.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFileTest {

    @TempDir
    Path tempDir;

    @Test
    void createsMissingParentsAndRoundTripsValues() {
        File file = tempDir.resolve("nested/config.cfg").toFile();
        ConfigFile config = new ConfigFile(file);
        config.getTag("answer").setValue("42");
        config.saveConfig();

        assertTrue(file.isFile());
        ConfigFile loaded = new ConfigFile(file);
        assertEquals("42", loaded.getTag("answer").getValue());
    }

    @Test
    void supportsAFilenameWithoutAParentDirectory() throws Exception {
        File file = new File("ccc-config-" + UUID.randomUUID() + ".cfg");
        try {
            new ConfigFile(file);
            assertTrue(file.isFile());
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }
}
