package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day03_FoggyForest extends Solution<String[][], Long> {

  private interface Counter {
    long count(String[][] grid, int r, int c);
  }

  public Day03_FoggyForest() {
    super(3, Data::asCharacterGrid, Data::asLong);
  }

  public Long part1(String[][] grid) {
    return helper(grid, this::countSquares);
  }

  public Long part2(String[][] grid) {
    return helper(grid, this::countRotatedSquares);
  }

  private Long helper(String[][] grid, Counter counter) {
    long count = 0;
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[r].length; c++) {
        count += counter.count(grid, r, c);
      }
    }
    return count;
  }

  private long countSquares(String[][] grid, int r, int c) {
    int maxSize = grid[r].length - c;
    long count = 0;
    for (int size = 1; size < maxSize; size++) {
      if (isSquare(grid, r, c, size)) count++;
    }
    return count;
  }

  private boolean isSquare(String[][] grid, int r, int c, int size) {
    for (int i = 0; i < 4; i++) {
      int rows = ((i >> 1) & 1) * size;
      int cols = (i & 1) * size;
      if (!isTree(grid, r + rows, c + cols)) return false;
    }
    return true;
  }

  private long countRotatedSquares(String[][] grid, int r, int c) {
    int maxCols = grid[r].length - c;
    int maxRows = grid.length - r;
    long count = 0;
    for (int cols = 1; cols < maxCols; cols++) {
      for (int rows = 0; rows < maxRows; rows++) {
        if (isRotatedSquare(grid, r, c, rows, cols)) count++;
      }
    }
    return count;
  }

  private boolean isRotatedSquare(String[][] grid, int r, int c, int rows, int cols) {
    return (
      isTree(grid, r, c) &&
      isTree(grid, r += rows, c += cols) &&
      isTree(grid, r += cols, c -= rows) &&
      isTree(grid, r -= rows, c -= cols)
    );
  }

  private boolean isTree(String[][] grid, int r, int c) {
    return inBounds(grid, r, c) && grid[r][c].equals("#");
  }

  private boolean inBounds(String[][] grid, int r, int c) {
    return 0 <= r && r < grid.length && 0 <= c && c < grid[r].length;
  }

}
