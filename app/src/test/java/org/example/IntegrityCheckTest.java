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
}
