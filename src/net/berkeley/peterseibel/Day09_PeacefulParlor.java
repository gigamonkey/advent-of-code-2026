package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day09_PeacefulParlor extends Solution<String[][], Long> {

  public Day09_PeacefulParlor() {
    super(9, Data::asCharacterGrid, Data::asLong);
  }

  public Long part1(String[][] grid) {
    return timing(grid);
  }

  public Long part2(String[][] lines) {
    return 0L;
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

  /*
     | takes 2 microseconds to print.
     - takes 3 microseconds to print.
     F takes 5 microseconds to print.
     7 takes 7 microseconds to print.
     L takes 11 microseconds to print.
     J takes 13 microseconds to print.
  */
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
