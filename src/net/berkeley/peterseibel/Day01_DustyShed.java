package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;
import static java.util.Comparator.*;

import module java.base;

public class Day01_DustyShed extends Solution<List<String>, Long> {

  public Day01_DustyShed() {
    super(1, Data::asLines, Data::asLong);
  }

  public Long part1(List<String> lines) {
    var cmp = comparingLong(Map.Entry<Long,Long>::getValue).reversed();
    return lines.stream().map(Long::parseLong).collect(groupingBy(n -> n, counting()))
      .entrySet().stream().sorted(cmp).limit(3).mapToLong(Map.Entry::getKey).reduce(1, (a, b) -> a * b);
  }

  public Long part2(List<String> lines) {
    var cmp = comparingLong(Map.Entry<Long,Long>::getValue);
    return lines.stream().map(Long::parseLong).collect(groupingBy(n -> n, counting()))
      .entrySet().stream().sorted(cmp).limit(3).mapToLong(Map.Entry::getKey).reduce(1, (a, b) -> a * b);
  }
}
