package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Map;
import java.util.Map;
import java.util.TreeMap;

class IntegrityCheckTest {
    private static final String HALLO_HASH = "d3751d33f9cd5049c4af2b462735457e4d3baf130bcbb87f389e349fbaeb20b9";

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

        assertEquals(HALLO_HASH, hash);
    }
    @Test
    void hashAllReturnsRelativePathsWithHashes(@TempDir Path dir) throws IOException{
        Files.writeString(dir.resolve("a.txt"),"hallo");
        Files.createDirectory(dir.resolve("sub"));
        Files.writeString(dir.resolve("sub/b.txt"), "hallo");

        Map<Path, String> result = IntegrityCheck.hashAll(dir);

        assertEquals(2, result.size());
        assertEquals(HALLO_HASH, result.get(Path.of("a.txt")));
        assertEquals(HALLO_HASH, result.get(Path.of("sub/b.txt")));
    }
    @Test
    void saveWritesSha256sumFormat(@TempDir Path dir) throws IOException {

        Map<Path, String> hashes = new TreeMap<>();
        hashes.put(Path.of("a.txt"), HALLO_HASH);
        hashes.put(Path.of("sub/b.txt"), HALLO_HASH);
        Path baselineFile = dir.resolve("test.baseline");

        IntegrityCheck.save(hashes, baselineFile);

        List<String> lines = Files.readAllLines(baselineFile);
        assertEquals(List.of(
                HALLO_HASH + "  a.txt",
                HALLO_HASH + "  sub/b.txt"
        ), lines);
    }

    @Test
    void saveAndLoadRoundtrip(@TempDir Path dir) throws IOException {

        Map<Path, String> original = new TreeMap<>();
        original.put(Path.of("a.txt"), HALLO_HASH);
        original.put(Path.of("sub/b.txt"), HALLO_HASH);
        Path baselineFile = dir.resolve("test.baseline");

        IntegrityCheck.save(original, baselineFile);
        Map<Path, String> loaded = IntegrityCheck.load(baselineFile);

        assertEquals(original, loaded);
    }
}
