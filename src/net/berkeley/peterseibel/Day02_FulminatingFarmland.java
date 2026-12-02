package net.berkeley.peterseibel;

import static java.util.Comparator.*;
import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day02_FulminatingFarmland extends Solution<String, Long> {

  private static final String SEQ = "roygbv";

  public Day02_FulminatingFarmland() {
    super(2, Data::asString, Data::asLong);
  }

  public Long part1(String program) {
    long distance = 0;
    int pos = 0;
    for (String c : program.trim().split("")) {
      int i = SEQ.indexOf(c);
      distance += dist(pos, i);
      pos = i;
    }
    return distance;
  }

  public Long part2(String program) {
    long distance = 0;
    var counts = new HashMap<>(
      program.trim()
      .codePoints()
      .mapToObj(Character::toString).collect(groupingBy(c -> c, counting())));
    IO.println(counts);
    int pos = 0;
    while (!counts.isEmpty()) {
      String c = farthest(pos, counts.keySet());
      long num = counts.get(c);
      int i = SEQ.indexOf(c);
      distance += dist(pos, i);
      distance += (num - 1) * 6;
      counts.remove(c);
      pos = i;
    }
    return distance;
  }

  private long dist(int from, int to) {
    long x = floorMod(to - from, SEQ.length());
    return x == 0 ? SEQ.length() : x;
  }

  private String farthest(int from, Set<String> cs) {
    Comparator<String> cmp = comparingLong(c -> dist(from, SEQ.indexOf(c)));
    return cs.stream().collect(maxBy(cmp)).get();
  }

}
