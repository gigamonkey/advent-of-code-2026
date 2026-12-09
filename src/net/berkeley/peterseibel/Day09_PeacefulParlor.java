package net.berkeley.peterseibel;

import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

/*
  F connects to the tile below it and the tile to the right.
  7 connects to the tile below it and the tile to the left.
  L connects to the tile above it and the tile to the right.
  J connects to the tile above it and the tile to the left.
*/

public class Day09_PeacefulParlor extends Solution<String[][], Long> {

  public Day09_PeacefulParlor() {
    super(9, Data::asCharacterGrid, Data::asLong);
  }

  public Long part1(String[][] grid) {
    repair(grid);
    return timing(grid);
  }

  public Long part2(String[][] grid) {
    repair(grid);
    repair2(grid);
    return timing(grid);
  }

  private enum Direction {
    NORTH(-1, 0),
    EAST(0, 1),
    SOUTH(1, 0),
    WEST(0, -1);

    private int row;
    private int column;

    private Direction(int row, int column) {
      this.row = row;
      this.column = column;
    }

    public Direction opposite() {
      return values()[(ordinal() + 2) % 4];
    }

    public int row() {
      return row;
    }

    public int column() {
      return column;
    }

    public String at(String[][] grid, int r, int c) {
      return grid[r + row][c + column];
    }
  }

  private static final Map<String, Set<Direction>> connectsTo =
      Map.of(
          "F", Set.of(Direction.EAST, Direction.SOUTH),
          "L", Set.of(Direction.EAST, Direction.NORTH),
          "7", Set.of(Direction.WEST, Direction.SOUTH),
          "J", Set.of(Direction.WEST, Direction.NORTH),
          "-", Set.of(Direction.EAST, Direction.WEST),
          "|", Set.of(Direction.NORTH, Direction.SOUTH),
          ".", stream(Direction.values()).collect(toSet()),
          "#", Set.of());

  private static final Set<String> traces =
      connectsTo.keySet().stream().filter(p -> !(p.equals(".") || p.equals("#"))).collect(toSet());

  private static final Map<Set<Direction>, String> toPrint = traces.stream().collect(toMap(connectsTo::get, p -> p));

  private void repair(String[][] grid) {
    // Data.dumpGrid(grid);
    boolean done = false;

    while (!done) {
      // IO.println("Starting iteration");
      done = true;
      for (int r = 0; r < grid.length; r++) {
        for (int c = 0; c < grid[r].length; c++) {
          if (grid[r][c].equals(".")) {
            // Collect possible connection directions.
            int fr = r;
            int fc = c;
            Set<Direction> reqConnections =
                stream(Direction.values())
                    .filter(d -> canConnect(grid, fr, fc, d))
                    .filter(d -> !d.at(grid, fr, fc).equals("."))
                    .collect(toSet());

            String p = toPrint.get(reqConnections);
            if (p == null) {
              Set<Direction> allConnections =
                  stream(Direction.values()).filter(d -> canConnect(grid, fr, fc, d)).collect(toSet());
              p = toPrint.get(allConnections);
            }

            if (p != null) {
              grid[r][c] = p;
              done = false;
              // IO.println("Printed %s".formatted(p));
            }
          }
        }
      }
    }
    // Data.dumpGrid(grid);
  }

  private void repair2(String[][] grid) {
    // Any unrepared cells have more than three possible connections. (Probably
    // next to one non-dot cell with two dots so it could take one of two
    // pieces.)
    //
    // Final board needs to have a single loop that is the length of all the
    // unobstructed cells.
    //
    // One, strategy, search with constraint propagation: place one of the
    // possible pieces, and propogate whatever effects that has. After each
    // piece check for a loop shorter than required. If there is one, that is a
    // fail; backtrack and try another piece.

    // Alt: place a piece. That may dictate another piece according to the
    // two-mandatory connection rule. Place that piece, which must connect two
    // traces and check that for a short loop.
  }

  private boolean canConnect(String[][] grid, int r, int c, Direction d) {
    int nr = r + d.row();
    int nc = c + d.column();
    return inBounds(grid, nr, nc) && connectsTo.get(grid[nr][nc]).contains(d.opposite());
  }

  private long timing(String[][] grid) {
    long total = 0;
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[r].length; c++) {
        total += base(grid[r][c]) * (1 + r + 1000 * c);
      }
    }
    return total;
  }

  private boolean inBounds(String[][] grid, int r, int c) {
    return 0 <= r && r < grid.length && 0 <= c && c < grid[r].length;
  }

  private long base(String c) {
    return switch (c) {
      case "|" -> 2;
      case "-" -> 3;
      case "F" -> 5;
      case "7" -> 7;
      case "L" -> 11;
      case "J" -> 13;
      case "#", "." -> 0;
      default -> throw new Error("Can't time %s".formatted(c));
    };
  }
}
