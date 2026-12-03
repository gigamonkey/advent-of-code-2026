package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day03_FoggyForest extends Solution<String[][], Long> {

  public Day03_FoggyForest() {
    super(3, Data::asCharacterGrid, Data::asLong);
  }

  public Long part1(String[][] grid) {
    long count = 0;
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[r].length; c++) {
        if (isTree(grid, r, c)) {
          count += countSquares(grid, r, c);
        }
      }
    }
    return count;
  }

  public Long part2(String[][] grid) {
    long count = 0;
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[r].length; c++) {
        if (isTree(grid, r, c)) {
          count += countRotatedSquares(grid, r, c);
        }
      }
    }
    return count;
  }

  private long countSquares(String[][] grid, int r, int c) {
    int max = grid[r].length - c;
    long count = 0;
    for (int size = 1; size < max; size++) {
      if (isSquare(grid, r, c, size)) count++;
    }
    return count;
  }

  private long countRotatedSquares(String[][] grid, int r, int c) {
    int maxCols = grid[r].length - c;
    int maxRows = grid.length - r;
    long count = 0;
    for (int cols = 1; cols < maxCols; cols++) {
      for (int rows = 0; rows < maxRows; rows++) {
        if (isTree(grid, r + rows, c + cols) && isRotatedSquare(grid, r, c, rows, cols)) count++;
      }
    }
    return count;
  }

  private boolean isSquare(String[][] grid, int r, int c, int size) {
    return isTree(grid, r, c + size) && isTree(grid, r + size, c) && isTree(grid, r + size, c + size);
  }

  private boolean isRotatedSquare(String[][] grid, int r, int c, int rows, int cols) {
    //IO.println("Checking rotated square r: %d c: %d rows: %d cols: %d".formatted(r, c, rows, cols));
    int row = r + rows;
    int col = c + cols;
    if (!isTree(grid, row, col)) return false;
    row += cols;
    col -= rows;
    if (!isTree(grid, row, col)) return false;
    row -= rows;
    col -= cols;
    if (!isTree(grid, row, col)) return false;

    return true;
  }

  private boolean inBounds(String[][] grid, int r, int c) {
    return 0 <= r && r < grid.length && 0 <= c && c < grid[r].length;
  }

  private boolean isTree(String[][] grid, int r, int c) {
    return inBounds(grid, r, c) && grid[r][c].equals("#");
  }
}
