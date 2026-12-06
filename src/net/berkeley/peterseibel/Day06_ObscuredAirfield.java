package net.berkeley.peterseibel;

import static java.lang.Integer.parseInt;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day06_ObscuredAirfield extends Solution<List<String>, Integer> {

  public Day06_ObscuredAirfield() {
    super(6, Data::asLines, Data::asInteger);
  }

  public Integer part1(List<String> lines) {
    int[][] grid = layout(lines);
    return grid[grid.length / 2][grid.length / 2];
  }

  private int[][] layout(List<String> lines) {
    Map<Integer, Set<Integer>> edges = loadEdges(lines);

    Set<Integer> nums = edges.keySet();

    int size = (int) Math.sqrt(nums.size());

    if (size * size != nums.size()) {
      throw new Error("wat! %d != %d".formatted(size * size, nums.size()));
    }

    int[][] grid = new int[size][size];
    Set<Integer> placed = new HashSet<>();

    // Pick any element with just two neighbors to be our first corner.
    int corner = nums.stream().filter(n -> edges.get(n).size() == 2).findFirst().get();

    var neighbors = edges.get(corner).stream().toList();

    place(corner, 0, 0, grid, placed);
    place(neighbors.get(0), 0, 1, grid, placed);
    place(neighbors.get(1), 1, 0, grid, placed);

    for (int r = 0; r < size - 1; r++) {
      for (int c = 0; c < size; c++) {
        if (c == 0) {
          if (r > 0) { // we r = 0 by hand
            place(one(unplaced(grid[r][c], edges, placed)), r + 1, c, grid, placed);
          }
        } else {
          int a = grid[r][c];
          int b = grid[r + 1][c - 1];
          int next = common(a, b, edges, placed);
          place(next, r + 1, c, grid, placed);
          if (c < size - 1) {
            var u = unplaced(a, edges, placed);
            if (u.size() > 0) {
              place(one(u), r, c + 1, grid, placed);
            }
          }
        }
      }
    }
    return grid;
  }

  private Map<Integer, Set<Integer>> loadEdges(List<String> lines) {
    Map<Integer, Set<Integer>> edges = new HashMap<>();
    lines.stream().forEach(line -> parseLine(line, edges));
    return edges;
  }

  public Integer part2(List<String> lines) {
    int[][] grid = layout(lines);

    if (grid.length == 3) return 0;

    // Hack to deal with change in type from part 1 to part 2
    IO.println(
      solution(grid)
      .or(() ->
          solution(transpose(grid))
          .or(() ->
              solution(flipRows(grid))
              .or(() ->
                  solution(transpose(flipRows(grid)))
                  .or(() ->
                      solution(flipRows(transpose(grid)))
                      .or(() ->
                          solution(flipColumns(grid))
                          .or(() ->
                              solution(flipColumns(flipRows(grid)))
                              .or(() ->
                                  solution(flipRows(transpose(flipRows(grid)))))))))))
      .get());
    return 0;
  }

  private int[][] transpose(int[][] grid) {
    int[][] transposed = new int[grid.length][grid[0].length];
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[0].length; c++) {
        transposed[r][c] = grid[c][r];
      }
    }
    return transposed;
  }

  private int[][] flipRows(int[][] grid) {
    int[][] flipped = new int[grid.length][grid[0].length];
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[0].length; c++) {
        flipped[grid.length - 1 - r][c] = grid[r][c];
      }
    }
    return flipped;
  }

  private int[][] flipColumns(int[][] grid) {
    int[][] flipped = new int[grid.length][grid[0].length];
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[0].length; c++) {
        flipped[r][grid[r].length - 1 - c] = grid[r][c];
      }
    }
    return flipped;
  }

  record Coord(int row, int col) {}

  private Optional<Coord> solution(int[][] grid) {
    if (oriented(grid)) {
      // I don't actually understand the example in the problem. But examining
      // where one, two, and three actually are in my grid they are a fixed
      // offset from the specific coordinates given so I guess we're supposed to
      // find the right orientation and then translate.
      var one = locateN(grid, 1);
      var rowOffset = 47 - one.row();
      var colOffset = 30 - one.col();
      var target = locateN(grid, 2026);
      return Optional.of(new Coord(target.row() + rowOffset, target.col() + colOffset));
    } else {
      return Optional.empty();
    }
  }

  private boolean oriented(int[][] grid) {
    var one = locateN(grid, 1);
    var two = locateN(grid, 2);
    var three = locateN(grid, 3);
    return (two.row() < one.row() && one.row() < three.row() && one.col() < three.col() && three.col() < two.col());
  }

  private Coord locateN(int[][] grid, int n) {
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[r].length; c++) {
        if (grid[r][c] == n) return new Coord(r, c);
      }
    }
    throw new Error("%d not found!".formatted(n));
  }

  private Set<Integer> unplaced(int n, Map<Integer, Set<Integer>> edges, Set<Integer> placed) {
    var x = new HashSet<>(edges.get(n));
    x.removeAll(placed);
    return x;
  }

  private void place(int n, int r, int c, int[][] grid, Set<Integer> placed) {
    grid[r][c] = n;
    placed.add(n);
  }

  private int one(Set<Integer> nums) {
    if (nums.size() != 1) throw new Error("Should be just one element got %s".formatted(nums));
    return nums.stream().findFirst().get();
  }

  private int common(int a, int b, Map<Integer, Set<Integer>> map, Set<Integer> placed) {
    var c = new HashSet<>(map.get(a));
    c.retainAll(map.get(b));
    c.removeAll(placed);
    if (c.size() != 1) throw new Error("wat! expected size 1 got size %d for %d and %d".formatted(c.size(), a, b));
    return c.stream().findFirst().get();
  }

  private void parseLine(String line, Map<Integer, Set<Integer>> map) {
    String[] parts = line.split("-");
    int a = parseInt(parts[0]);
    int[] bs = stream(parts[1].split(",")).mapToInt(Integer::parseInt).toArray();
    for (int b : bs) {
      map.computeIfAbsent(a, n -> new HashSet<>()).add(b);
      map.computeIfAbsent(b, n -> new HashSet<>()).add(a);
    }
  }

  private void showGrid(int[][] grid) {
    if (false) {
      for (int[] row : grid) {
        for (int n : row) {
          IO.print("%d ".formatted(n));
        }
        IO.println();
      }
      IO.println();
    }
  }
}
