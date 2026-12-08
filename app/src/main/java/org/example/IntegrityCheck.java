package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

public class IntegrityCheck {

    public static void main(String[] args) {
        System.out.println("File-IntegrityChecker");
        if (args.length == 0){
            System.out.println("No Path given.");
            return;
        }
        Path dir = Path.of(args[0]);
        try {
            for (Path file : scan(dir)) {
                System.out.println(file);
            }
        }catch (IOException e){
            System.out.println("Fehler beim Lesen von " + dir + ": " + e.getMessage());
        }
    }

    /** Returns all regular files in dir, including those in subfolders. */
    static List<Path> scan(Path dir) throws IOException {
        try (Stream<Path> stream = Files.walk(dir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .toList();
        }
    }
}
