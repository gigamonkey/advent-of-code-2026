package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;
import static net.berkeley.peterseibel.Data.*;

import module java.base;

public class Day04_PerilousPier extends Solution<List<String>, Long> {

  public Day04_PerilousPier() {
    super(4, Data::asLines, Data::asLong);
  }
  // 01234567
  // o??v???y

  // 0 % 3 = 0
  // 3 % 3 = 0

  // 0 % 4 = 0
  // 3 % 4 = 3
  // 7 % 4 = 3

  // 0 % 5 = 0
  // 3 % 5 = 3
  // 7 % 5 = 2

  // oryv

  // v???y - 5
  // v?o?y - 5
  // vrory - 5
  // oryvrory
  // o??v???y

  // ??v?y?

  // yrvryr


  // ???v??y?
  // yvyvyvyv
  // yv

  public Long part1(List<String> lines) {
    return lines.stream().mapToLong(this::instructions).sum();
  }

  public Long part2(List<String> lines) {
    long count = 0;
    return count;
  }

  private long foo(String barcode) {
    long r = instructions(barcode);
    IO.println("%s -> %d".formatted(barcode, r));
    return r;
  }


  private long instructions(String barcode) {
    String base = stripWildcards(barcode);
    int unique = countUniqueLetters(base);

    //IO.println("%d unique in %s".formatted(unique, base));


    for (int s = unique; s < base.length(); s++) {
      if (fitsIn(s, base)) return s;
    }
    return max(base.length(), 1);
  }

  private String stripWildcards(String barcode) {
    while (!barcode.isEmpty() && barcode.startsWith("?")) {
      barcode = barcode.substring(1);
    }
    while (!barcode.isEmpty() && barcode.endsWith("?")) {
      barcode = barcode.substring(0, barcode.length() - 1);
    }
    return barcode;
  }

  private int countUniqueLetters(String barcode) {
    return (int) characters(barcode).filter(c -> !c.equals("?")).distinct().count();
  }

  private boolean fitsIn(int size, String base) {
    String[] instructions = new String[size];
    for (int i = 0; i < base.length(); i++) {
      String c = letter(base, i);
      String current = instructions[i % size];

      if (c.equals("?")) {
        // nothing
      } else if (current == null || current.equals(c)) {
        instructions[i % size] = c;
      } else {
        //IO.println("size %d letter %s at %d doesn't match %s".formatted(size, c, i, current));
        return false;
      }
    }
    return true;
  }

}
