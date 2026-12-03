package org.example;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import com.google.common.io.Files;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public class Puzzle3_TreeCounter {
    private static final String FOREST_1_SQ = "#..#\n" +
            "....\n" +
            "....\n" +
            "#..#\n";

    private static final String FOREST_2_SQ = "#.#.#\n" +
            ".....\n" +
            "#.#..\n" +
            ".....\n" +
            "#...#\n";
    private static final String FOREST_2_1_SQ =
            "#...#\n" +
            ".....\n" +
            "#.#..\n" +
            ".....\n" +
            "#.#.#\n";
    private static final String FOREST_2_2_SQ =
            "#.#\n" +
            "##.\n" +
            "###";

    private static final String FOREST_5_SQ =
            "###\n" +
            "###\n" +
            "###";


    void main() throws IOException {
        //countTrees(FOREST_1_SQ);
//        countTrees(FOREST_2_1_SQ);
//        countTrees(FOREST_2_2_SQ);
        countTrees(Files.readLines(new java.io.File("src/main/java/org/example/puzzle3_input.txt"), java.nio.charset.StandardCharsets.UTF_8));
    }

    private void countTrees(String forest) {
        TreeCounter counter = new TreeCounter();
        AtomicInteger rowCounter = new AtomicInteger(0);
        int total = forest.lines()
                .map(line -> counter.count(rowCounter.incrementAndGet(), line))
                .reduce(0, Integer::sum);


        System.out.println("Trees counted: " + counter.stats());
        System.out.println(counter.debugInfo());
    }

    private void countTrees(List<String> forest) {
        TreeCounter counter = new TreeCounter();
        AtomicInteger rowCounter = new AtomicInteger(0);
        int total = forest.stream()
                .map(line -> counter.count(rowCounter.incrementAndGet(), line))
                .reduce(0, Integer::sum);


        System.out.println("Trees counted: " + counter.stats());
    }

    private class TreeCounter {
        ListMultimap<Integer, Square> byRow = ArrayListMultimap.create();
        ListMultimap<Integer, Square> byCol = ArrayListMultimap.create();
        AtomicInteger squareCount = new AtomicInteger(0);
        AtomicInteger treeCount = new AtomicInteger(0);

        public int count(int row, String line) {
            for (int col = 1; col <= line.length(); col++) {
                char c = line.charAt(col - 1);
                if (c == '#') {
                    treeCount.incrementAndGet();
                    Square sq = new Square(row, col);

                    int finalCol = col;
                    List<Square> addedByRow = byRow.get(row).stream().map(it -> it.tryAdd(row, finalCol)).filter(Objects::nonNull)
                            .toList();
                    byRow.put(row, sq);
                    byRow.putAll(row, addedByRow);
                    addedByRow.forEach(it -> byCol.put(it.ul.col, it));

                    List<Square> addedByCol = byCol.get(col).stream().map(it -> it.tryAdd(row, finalCol)).filter(Objects::nonNull).toList();
                    byCol.put(col, sq);
                    byCol.putAll(col, addedByCol);
                    addedByCol.forEach(it -> byRow.put(it.ul.row, it));

                    List<Square> addedDiagonals = byRow.values().stream()
                            .filter(it -> it.missingDiagonal() && it.ur.col == finalCol)
                            .filter(it -> it.bl.row == row)
                            .map(it -> it.tryAdd(row, finalCol))
                            .filter(Objects::nonNull)
                            .toList();

                    assert (addedDiagonals.isEmpty()) : "More than one diagonal square added: " + addedDiagonals;

                    List<Square> toRemove = new LinkedList<>();
                    byRow.values().stream().filter(Square::isComplete).forEach(it -> {
                        System.out.println("Complete square found: " + it);
                        toRemove.add(it);
                        byCol.remove(it.ul.col, it);
                        squareCount.incrementAndGet();
                    });
                    toRemove.forEach(it -> byRow.remove(it.ul.row, it));
                }
            }
            return squareCount.get();

        }

        public String stats() {
            return "Trees: %d, squares: %d".formatted(treeCount.get(), squareCount.get());
        }

        public String debugInfo() {
            return ("rows: " + byRow + "\ncols :" + byCol+ "\n").replace("],", "]\n").replace(": {", ": {\n ");
        }
    }

    private class Square {
        List<Tree> trees = new ArrayList<>();
        private int distance = 0;
        private Tree ul, ur, bl, br;

        public Square(int row, int col) {
            ul = new Tree(row, col);
            trees.add(ul);
        }

        public Square tryAdd(int row, int col) {
            Tree candidate = new Tree(row, col);
            boolean added = false;
            boolean emptySquare = distance == 0;

            if (br != null) {
                return null;
            }

            if (ur == null) {
                if (ul.row == row) {
                    ur = candidate;
                    distance = col - ul.col;
                    added = true;
                }
            }
            // ur must be present for column-based adding => distance > 0
            else if (distance == row - ul.row) {

                if (bl == null && ul.col == col) {
                    bl = candidate;
                    added = true;
                } else if (ur.col == col) {
                    br = candidate;
                    added = true;
                }
            }
            if (added) {
                trees.add(candidate);
            }
            Square rv = null;
            if(added && emptySquare) {
                rv = new Square(ul.row, ul.col);
            }
//            else if (added && isComplete()) {
//                rv = new Square(ul.row, ul.col);
//                rv.ur = ur;
//                rv.bl = bl;
//                rv.distance = distance;
//            }
            return rv;
        }

        public int hashCode() {
            return Objects.hash(ul, br);
        }

        public boolean equals(Object o) {
            if (o == this) return true;
            if (!(o instanceof Square other)) return false;
            return Objects.equals(ul, other.ul) && Objects.equals(br, other.br);
        }

        @Override
        public String toString() {
            return "Square{" +
                    "distance=" + distance +
                    ", ul=" + ul +
                    ", ur=" + ur +
                    ", bl=" + bl +
                    ", br=" + br +
                    '}';
        }

        public boolean isComplete() {
            return br != null;
        }

        public boolean missingDiagonal() {
            return distance > 0 && bl != null && br == null;
        }
    }

    private record Tree(int row, int col) {
        @Override
        public String toString() {
            return "(%d,%d).".formatted(row, col);
        }
    }
}
