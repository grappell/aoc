package src;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Helpers {
    public static String readAll(Path p) {
        p = modifyPath(p);
        try {
            return Files.readString(p);
        } catch (IOException e) {
            System.err.println("Error reading path: " + p.toAbsolutePath());
            e.printStackTrace();
            System.exit(1);
            return null;
        }
    }

    public static List<String> readLines(Path p) {
        p = modifyPath(p);
        try {
            return Files.readAllLines(p);
        } catch (IOException e) {
            System.err.println("Error reading path: " + p.toAbsolutePath());
            e.printStackTrace();
            System.exit(1);
            return null;
        }
    }

    private static Path modifyPath(Path origin) {
        return Path.of("./src" + origin.toString());
    }
}
