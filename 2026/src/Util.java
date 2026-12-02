package src;

import module java.base;

public class Util {

    private static final String PATH_PREFIX = "./src/";

    public static String asString(String path) {
        Path p = Path.of(PATH_PREFIX + path);
        try {
            return Files.readString(p);
        } catch (IOException e) {
            System.err.println("Error reading path: " + p.toAbsolutePath());
            throw new RuntimeException(e);
        }
    }

    public static List<String> asLines(String path) {
        Path p = Path.of(PATH_PREFIX + path);
        try {
            return Files.readAllLines(p);
        } catch (IOException e) {
            System.err.println("Error reading path: " + p.toAbsolutePath());
            throw new RuntimeException(e);
        }
    }

    /**
     * Contents of path as List of characters.
     */
    public static List<String> asCharacters(String p) {
        return characters(asString(p).trim()).toList();
    }

    /**
     * Contents of path as a two-dimensional arary of one-letter Strings.
     */
    public static String[][] asCharacterGrid(String p) {
        try {
        return Files.lines(Path.of(PATH_PREFIX + p)).map(s -> s.split("")).toArray(String[][]::new);
        } catch (IOException ioe) {
        throw new RuntimeException(ioe);
        }
    }

    /**
     * Contents of path as a two-dimensional arary of Strings trimmed and then
     * split on whitespace.
     */
    public static String[][] asStringGrid(String p) {
        try {
        return Files.lines(Path.of(PATH_PREFIX + p)).map(s -> s.trim().split("\\s+")).toArray(String[][]::new);
        } catch (IOException ioe) {
        throw new RuntimeException(ioe);
        }
    }

    /**
     * Contents of path parsed as an int.
     */
    public static Integer asInteger(String p) {
        return Integer.valueOf(asString(p).trim());
    }

    /**
     * Contents of path parsed as a long.
     */
    public static Long asLong(String p) {
        return Long.valueOf(asString(p).trim());
    }

    public static Stream<String> characters(String s) {
        return s.codePoints().mapToObj(Character::toString);
    }
}
