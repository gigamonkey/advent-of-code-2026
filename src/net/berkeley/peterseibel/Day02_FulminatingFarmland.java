package net.berkeley.peterseibel;

import static java.util.Comparator.*;
import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;
import static net.berkeley.peterseibel.Data.characters;

import module java.base;

public class Day02_FulminatingFarmland extends Solution<List<String>, Long> {

  private static final String SEQ = "roygbv";

  public Day02_FulminatingFarmland() {
    super(2, Data::asCharacters, Data::asLong);
  }

  public Long part1(List<String> program) {
    long distance = 0;
    int pos = 0;
    for (String c : program) {
      int i = SEQ.indexOf(c);
      distance += dist(pos, i);
      pos = i;
    }
    return distance;
  }

  public Long part2(List<String> program) {
    long[] counts = counts(program);

    long distance = 0;
    int pos = 0;

    for (int i = 0; i < counts.length; i++) {
      int p = (6 - i) % 6;
      if (counts[p] > 0) {
        distance += dist(pos, p) + (counts[p] - 1) * 6;
        pos = p;
      }
    }

    return distance;
  }

  private long dist(int from, int to) {
    return ((to - from) + 5) % 6 + 1;
  }

  private long[] counts(List<String> program) {
    var map = new HashMap<>(program.stream().collect(groupingBy(c -> c, counting())));
    return characters(SEQ).mapToLong(c -> map.getOrDefault(c, 0L)).toArray();
  }




}
