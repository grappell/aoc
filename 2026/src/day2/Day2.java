package src.day2;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import src.Helpers;

public class Day2 {

    private record Longest(String character, int length) {}

    private static String waypoints = "roygbv";
    private static String program = Helpers.readAll("day2/in.txt");

    public static void main(String[] args) {

        /// Part 1 --------

        int dist = 0;
        int pos = 0;

        for(String s: program.split("")) {
            var next = waypoints.indexOf(s);
            dist += calculateDist(pos, next);
            pos = next;
        }

        System.out.println("Distance -> " + dist);

        /// Part 2 --------
        
        List<String> possibles = new ArrayList<>(List.of(program.split("")));
        
        dist = 0;
        pos = 0;
        String updated = "";

        while(!possibles.isEmpty()) {
            var longest = pop(possibles, pos);
            var next = waypoints.indexOf(longest.character());
            dist += longest.length();
            pos = next;
            updated += longest.character();
        }
        
        System.out.println("Rearranged -> " + dist + " w/ " + updated);

    }

    private static int calculateDist(int pos, int next) {
        return ((next - pos) + waypoints.length() - 1) % waypoints.length() + 1;
    }

    private static Longest pop(List<String> li, int pos) {

        int longest = -1;
        int index = 0;

        for (int i = 0; i < li.size(); i++) {
            var dist = calculateDist(pos, waypoints.indexOf(li.get(i)));
            if(dist > longest) { 
                longest = dist;
                index = i;
            }
        }
        
        return new Longest(li.remove(index), longest);

    }
}
