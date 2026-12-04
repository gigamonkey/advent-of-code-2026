package net.berkeley.peterseibel;

import static java.lang.Math.*;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;
import static net.berkeley.peterseibel.Data.*;

import module java.base;

public class Day04_PerilousPier extends Solution<List<String>, Long> {

  public Day04_PerilousPier() {
    super(4, Data::asLines, Data::asLong);
  }

  public Long part1(List<String> lines) {
    return lines.stream().mapToLong(this::instructions).sum();
  }

  public Long part2(List<String> lines) {
    return instructions(lines.stream().collect(joining()));
  }

  private long instructions(String barcode) {
    String base = barcode.replaceAll("^\\?+|\\?+$", "");
    int unique = countUniqueLetters(base);
    for (int size = unique; size < base.length(); size++) {
      if (fitsIn(size, base)) return size;
    }
    return max(base.length(), 1);
  }

  private int countUniqueLetters(String barcode) {
    return (int) characters(barcode).filter(c -> !c.equals("?")).distinct().count();
  }

  private boolean fitsIn(int size, String base) {
    String[] buf = new String[size];
    for (int i = 0; i < base.length(); i++) {
      String c = letter(base, i);
      int idx = i % size;

      if (c.equals("?") || c.equals(buf[idx])) {
        continue;
      } else if (buf[idx] == null) {
        buf[idx] = c;
      } else {
        return false;
      }
    }
    return true;
  }
}
