package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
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
    // Four corners have only two connections
    // Edges have only three connections
    // Interior lights have four connections
    // Edges have to lie between two corners
    // Each corner is connected via a chain of edges to two other corners.
    // Can assign an arbitrary corner to the top-left
    // And an arbitrary corner it's connected to to the top right
    // And then the other two are determined, and all the edges.
    // Middle light is equidistant from all four edges via the shortest path.

    // Place top-left corner
    // Place edges from top-left

    Map<Integer, Set<Integer>> edges = new HashMap<>();

    for (String line : lines) {
      parseLine(line, edges);
    }
    //IO.println(edges);

    // IO.println(edges.keySet().size());
    // IO.println(edges.keySet().stream().mapToInt(n -> n).min().getAsInt());
    // IO.println(edges.keySet().stream().mapToInt(n -> n).max().getAsInt());

    Set<Integer> nums = edges.keySet();

    int size = (int) Math.sqrt(nums.size());

    if (size * size != nums.size()) {
      throw new Error("wat! %d != %d".formatted(size * size , nums.size()));
    }

    int[][] grid = new int[size][size];

    int corner = nums.stream().filter(n -> edges.get(n).size() == 2).findFirst().get();

    // Put corner element in 0,0
    // Two edges can be at 0,1 and 1,0
    // Then the common element between those two must be at 1,1
    // Then last num connected to 0,1 goes in 0,2
    // And common element between 0,2 and 1,1 goes in 1,2

    var neighbors = edges.get(corner).stream().toList();

    Set<Integer> placed = new HashSet<>();

    place(corner, 0, 0, grid, placed);
    place(neighbors.get(0), 0, 1, grid, placed);
    place(neighbors.get(1), 1, 0, grid, placed);

    showGrid(grid);

    for (int r = 0; r < size - 1; r++) {
      for (int c = 0; c < size; c++) {
        //IO.println("r: %d; c: %d".formatted(r, c));
        if (c == 0) {
          if (r > 0) { // we did that one by hand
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
          showGrid(grid);
        }
      }
    }

    // Set<Integer> all = new HashSet<>(edges.keySet());
    // all.removeAll(placed);
    // place(one(all), size - 1, size - 1, grid, placed);

    showGrid(grid);


    return grid[size / 2][size / 2];
  }


  public Integer part2(List<String> lines) {
    return 0;
  }

  private Set<Integer> unplaced(int n, Map<Integer, Set<Integer>> edges, Set<Integer> placed) {
    var x = new HashSet<>(edges.get(n));
    //IO.println("placed %s".formatted(placed));
    //IO.println("Unplaced before for %d -> %s".formatted(n, x));
    x.removeAll(placed);
    //IO.println("Unplaced for %d -> %s".formatted(n, x));
    return x;
  }


  private void place(int n, int r, int c, int[][] grid, Set<Integer> placed) {
    //IO.println("Placing %d at %d, %d".formatted(n, r, c));
    grid[r][c] = n;
    placed.add(n);
  }

  private int one(Set<Integer> nums) {
    if (nums.size() != 1) throw new Error("Should be just one element got %s".formatted(nums));
    return nums.stream().findFirst().get();
  }


  private int common(int a, int b, Map<Integer, Set<Integer>> map, Set<Integer> placed) {
    //IO.println("Getting common %d %d".formatted(a, b));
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
