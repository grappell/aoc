package src.day3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import src.Util;

public class Day3 {
    public void main() {

        String[][] grid = Util.asCharacterGrid("day3/in.txt");
        List<Square> squares = new ArrayList<>();

        for (int row = 0; row < grid.length; row++) {

            String[] activeRow = grid[row];
            List<Span> dist = new ArrayList<>();

            for (int col = 0; col < activeRow.length; col++) {
                
                String activeCell = activeRow[col];
                System.out.print(activeCell);
                if(!activeCell.equals("#")) continue;

                for(int rowOffset = row; rowOffset < grid.length; rowOffset++) {
                    var offsetRow = grid[rowOffset];
                    for(int lookahead = col + 1; lookahead < offsetRow.length; lookahead++) {
                        if(offsetRow[lookahead].equals("#")) dist.add(new Span(col, lookahead, rowOffset - row, row));
                    }
                }

            }

            System.out.println();
            dist.stream()
                .map(Square::fromSpan)
                .filter(e -> e.isValid(grid))
                .forEach(squares::add);

        }

        System.out.println("\nTotal squares: " + squares.size() + "\n");
        System.out.println("Squares:");
        squares.forEach(e -> System.out.println("  ->  " + e));
        
    }

    // Going clockwise
    private record Square(Point topL, Point topR, Point bottomL, Point bottomR) {

        @Override 
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Square other)) return false;
            return Set.of(
                    topL, topR, bottomL, bottomR
                ).equals(
                    Set.of(other.topL(), other.topR(), other.bottomL(), other.bottomR()
                )
            );
        }

        public static Square fromSpan(Span s) {
            int dist = s.end() - s.start();
            return new Square(
                new Point(s.start(), s.row()), 
                new Point(s.end(), s.row() + s.rowDelta()), 
                new Point(s.start() - s.rowDelta(), s.row() + dist),
                new Point(s.end() - s.rowDelta(), s.row() + dist + s.rowDelta())
            );
        }

        public boolean isValid(String[][] grid) {
            return allEquidistant(topL, topR, bottomR, bottomL) &&
                allTreesAndInBound(grid, topL, topR, bottomL, bottomR);
        }

        private boolean allEquidistant(Point ...ps) {
            double distAb = ps[0].dist(ps[1]);
            for(int i = 0; i < ps.length; i++) {
                if(!ps[i].isDist(ps[(i + 1) % ps.length], distAb)) return false; 
            }
            return true;
        }

        private boolean allTreesAndInBound(String[][] grid,  Point ...ps) {
            return Arrays.stream(ps).filter(e -> e.isValid(grid)).count() == 4;
        }

    }

    private record Point(int x, int y) {

        public boolean isValid(String[][] grid) {
            if(y >= grid.length || x >= grid[0].length || y < 0 || x < 0) return false;
            return grid[y][x].equals("#");
        }

        public boolean isDist(Point o, double dist) {
            return this.dist(o) == dist;
        }

        public double dist(Point o) {
            return Math.sqrt(Math.pow(x - o.x(), 2) + Math.pow(y - o.y(), 2));
        }

    }

    private record Span(int start, int end, int rowDelta, int row) {}

}
