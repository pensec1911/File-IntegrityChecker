package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;
import java.security.MessageDigest;
import java.io.InputStream;
import java.util.HexFormat;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.TreeMap;
import java.util.ArrayList;
import java.util.List;

public class IntegrityCheck {

    public static void main(String[] args) {
        System.out.println("File-IntegrityChecker");
        if (args.length == 0){
            System.out.println("No Path given.");
            return;
        }
        Path dir = Path.of(args[0]);
        try {
            Map<Path, String> hashes = hashAll(dir);
            save(hashes, Path.of("../testordner.baseline"));
            for(Map.Entry<Path, String> entry : hashes.entrySet()) {
                System.out.println(entry.getValue() + " " + entry.getKey());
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

    static String hash(Path file) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    static Map<Path, String> hashAll(Path dir) throws IOException{
        Map<Path, String> result = new TreeMap<>();

        for (Path file : scan(dir)) {
            Path relative = dir.relativize(file);
            result.put(relative,hash(file));
        }
        return result;
    }

    static void save(Map<Path, String> hashes, Path baselineFile) throws IOException {
        List<String> lines = new ArrayList<>();

        for (Map.Entry<Path, String> entry : hashes.entrySet()) {
            lines.add(entry.getValue() + "  " + entry.getKey());
        }
        Files.write(baselineFile, lines);
    }

    static Map<Path, String> load(Path baselineFile) throws IOException{
        Map<Path, String> result = new TreeMap<>();

        List<String> lines = Files.readAllLines(baselineFile);

        int pos;
        String hash;
        Path path;
        for (String line : lines){
            pos = line.indexOf("  ");
            hash = line.substring(0,pos);
            path = Path.of(line.substring(pos + 2));

            result.put(path, hash);
        }

        return result;
    }
}
