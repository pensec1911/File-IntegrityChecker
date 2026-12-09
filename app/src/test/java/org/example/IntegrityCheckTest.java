package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class IntegrityCheckTest {

    @Test
    void scanFindsFilesRecursively(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("a.txt"), "a");
        Files.createDirectory(dir.resolve("sub"));
        Files.writeString(dir.resolve("sub/b.txt"), "b");

        List<Path> files = IntegrityCheck.scan(dir);

        assertEquals(2, files.size());
    }
    @Test
    void hashReturnsSHA256OfFileContent(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("a.txt");
        Files.writeString(file, "hallo");

        String hash = IntegrityCheck.hash(file);

        assertEquals("d3751d33f9cd5049c4af2b462735457e4d3baf130bcbb87f389e349fbaeb20b9", hash);
    }
}
