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

  public Long part1(List<String> lines) {
    return lines.stream().mapToLong(this::instructions).sum();
  }

  public Long part2(List<String> lines) {
    return instructions(lines.stream().collect(joining()));
  }

  private long foo(String barcode) {
    long r = instructions(barcode);
    IO.println("%s -> %d".formatted(barcode, r));
    return r;
  }


  private long instructions(String barcode) {
    String base = stripWildcards(barcode);
    int unique = countUniqueLetters(base);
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

      if (c.equals("?")) continue;

      String current = instructions[i % size];
      if (current == null || current.equals(c)) {
        instructions[i % size] = c;
      } else {
        return false;
      }
    }
    return true;
  }

}
