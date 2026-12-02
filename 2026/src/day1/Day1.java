package src.day1;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

import src.Helpers;

public class Day1 {
    public static void main(String[] args) {

        var counts = Helpers
            .readLines(Path.of("/day1/in.txt"))
            .stream()
            .collect(Collectors.groupingBy(Integer::parseInt, Collectors.counting()));
        
        var largest = counts.entrySet().stream()
            .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
            .map(e -> e.getKey()).limit(3)
            .reduce(Math::multiplyExact).orElse(0);
        
        var smallest = counts.entrySet().stream()
            .sorted(Map.Entry.comparingByValue())
            .map(e -> e.getKey()).limit(3)
            .reduce(Math::multiplyExact).orElse(0);
        
        System.out.println("Largest: " + largest + " - Smallest: " + smallest);
        
    }
}
