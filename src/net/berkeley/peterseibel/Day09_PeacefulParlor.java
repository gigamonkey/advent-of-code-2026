package net.berkeley.peterseibel;

import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;
import static net.berkeley.peterseibel.Day09_PeacefulParlor.Direction.*;

import module java.base;

/*
  F connects to the tile below it and the tile to the right.
  7 connects to the tile below it and the tile to the left.
  L connects to the tile above it and the tile to the right.
  J connects to the tile above it and the tile to the left.
*/

public class Day09_PeacefulParlor extends Solution<String[][], Long> {

  enum Direction {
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

    public int row() {
      return row;
    }

    public int column() {
      return column;
    }

    public Direction opposite() {
      return values()[(ordinal() + 2) % 4];
    }

    public String from(String[][] grid, int r, int c) {
      return grid[r + row][c + column];
    }

    private boolean inBounds(String[][] grid, int r, int c) {
      return 0 <= r + row && r + row < grid.length && 0 <= c + column && c + column < grid[r].length;
    }

    public boolean canConnect(String[][] grid, int r, int c) {
      return inBounds(grid, r, c) && connectsTo.get(from(grid, r, c)).contains(opposite());
    }

  }

  private static final Map<String, Set<Direction>> connectsTo =
      Map.of(
          "F", Set.of(EAST, SOUTH),
          "L", Set.of(EAST, NORTH),
          "7", Set.of(WEST, SOUTH),
          "J", Set.of(WEST, NORTH),
          "-", Set.of(EAST, WEST),
          "|", Set.of(NORTH, SOUTH),
          ".", stream(Direction.values()).collect(toSet()),
          "#", Set.of());

  private static final Set<String> traces =
      connectsTo.keySet().stream().filter(p -> !(p.equals(".") || p.equals("#"))).collect(toSet());

  private static final Map<Set<Direction>, String> toPrint = traces.stream().collect(toMap(connectsTo::get, p -> p));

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

  private void repair(String[][] grid) {
    boolean done = false;

    while (!done) {
      done = true;
      for (int r = 0; r < grid.length; r++) {
        for (int c = 0; c < grid[r].length; c++) {
          if (grid[r][c].equals(".")) {
            var p = toPlace(grid, r, c);
            if (p.isPresent()) {
              grid[r][c] = p.get();
              done = false;
            }
          }
        }
      }
    }
  }

  private Optional<String> toPlace(String[][] grid, int r, int c) {
    return forRequiredConnections(grid, r, c).or(() -> forAvailableConnections(grid, r, c));
  }

  private Optional<String> forRequiredConnections(String[][] grid, int r, int c) {
    return Optional.ofNullable(toPrint.get(requiredConnections(grid, r, c)));
  }

  private Optional<String> forAvailableConnections(String[][] grid, int r, int c) {
    return Optional.ofNullable(toPrint.get(allConnectable(grid, r, c)));
  }

  private Set<Direction> requiredConnections(String[][] grid, int r, int c) {
    return connectable(grid, r, c).filter(d -> !d.from(grid, r, c).equals(".")).collect(toSet());
  }

  private Set<Direction> allConnectable(String[][] grid, int r, int c) {
    return connectable(grid, r, c).collect(toSet());
  }

  private Stream<Direction> connectable(String[][] grid, int r, int c) {
    return stream(Direction.values()).filter(d -> d.canConnect(grid, r, c));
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

  private long timing(String[][] grid) {
    long total = 0;
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[r].length; c++) {
        total += baseScore(grid[r][c]) * (1 + r + 1000 * c);
      }
    }
    return total;
  }

  private long baseScore(String c) {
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
