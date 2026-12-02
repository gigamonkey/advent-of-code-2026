package net.berkeley.peterseibel;

import static java.util.Comparator.*;
import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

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
    long distance = 0;
    int pos = 0;
    var counts = new HashMap<>(program.stream().collect(groupingBy(c -> c, counting())));
    while (!counts.isEmpty()) {
      var c = farthest(pos, counts.keySet());
      var i = SEQ.indexOf(c);
      distance += dist(pos, i) + (counts.remove(c) - 1) * 6;
      pos = i;
    }
    return distance;
  }

  private long dist(int from, int to) {
    return ((to - from) + 5) % 6 + 1;
  }

  private String farthest(int from, Set<String> cs) {
    return cs.stream().collect(maxBy(comparingLong(c -> dist(from, SEQ.indexOf(c))))).get();
  }

}
